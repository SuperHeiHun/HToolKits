package com.heihun.toolkits.antiboom;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Minimal YAML-subset parser covering the AntiBoom config shape: nested maps,
 * lists of maps, booleans, integers and plain/quoted strings, with full-line
 * and trailing comments. No third-party dependency, so all three loaders share
 * one Java 8 implementation instead of bundling SnakeYAML.
 *
 * A "key:" with no value stays pending until its first child line arrives;
 * the child's indent decides whether it becomes a map or a list of maps.
 */
public final class AntiBoomYaml {
    private AntiBoomYaml() {}

    public static Map<String, Object> parse(String text) {
        List<String> contents = new ArrayList<>();
        List<Integer> indents = new ArrayList<>();
        for (String raw : text.replace("\r\n", "\n").replace('\t', ' ').split("\n")) {
            String line = stripComment(raw);
            if (line.trim().isEmpty()) continue;
            int indent = 0;
            while (indent < line.length() && line.charAt(indent) == ' ') indent++;
            contents.add(line.substring(indent));
            indents.add(Integer.valueOf(indent));
        }

        List<Node> stack = new ArrayList<>();
        Node root = Node.container(-1, new LinkedHashMap<String, Object>(), null, false);
        stack.add(root);
        for (int i = 0; i < contents.size(); i++) {
            int indent = indents.get(i).intValue();
            String content = contents.get(i);
            while (stack.size() > 1 && stack.get(stack.size() - 1).indent > indent) stack.remove(stack.size() - 1);
            Node top = stack.get(stack.size() - 1);
            boolean listItem = content.startsWith("- ") || content.equals("-");
            if (top.pending && !listItem && indent <= top.indent) {
                // A sibling line closes the dangling "key:" section as an empty map.
                Node closed = resolvePending(stack, top, " {}", top.indent);
                stack.remove(stack.size() - 1);
                top = closed.parent == null ? stack.get(stack.size() - 1) : closed.parent;
            }
            if (top.pending) top = resolvePending(stack, top, content, indent);
            if (listItem) {
                if (!(top.value instanceof List)) throw new IllegalArgumentException("List item outside a list: " + content);
                String rest = content.equals("-") ? "" : content.substring(2).trim();
                Map<String, Object> item = new LinkedHashMap<String, Object>();
                ((List<Object>) top.value).add(item);
                if (rest.equals("{}")) continue; // empty inline map item
                Node itemNode = Node.container(indent + 2, item, top, false);
                stack.add(itemNode);
                if (!rest.isEmpty()) applyKeyValue(itemNode, rest, indent + 2, stack);
            } else {
                applyKeyValue(top, content, indent, stack);
            }
        }
        // A trailing "key:" with no children resolves to an empty map.
        if (stack.get(stack.size() - 1).pending) {
            Node pending = stack.get(stack.size() - 1);
            resolvePending(stack, pending, " {}", pending.indent);
        }
        return (Map<String, Object>) root.value;
    }

    private static Node resolvePending(List<Node> stack, Node pending, String nextLine, int indent) {
        boolean list = nextLine.startsWith("- ") || nextLine.equals("-");
        Object container = list ? (Object) new ArrayList<Object>() : (Object) new LinkedHashMap<String, Object>();
        attach(pending.parent, pending.key, container);
        Node node = Node.container(indent, container, pending.parent, false);
        stack.set(stack.size() - 1, node);
        return node;
    }

    private static void applyKeyValue(Node target, String content, int indent, List<Node> stack) {
        int split = splitKey(content);
        if (split < 0) throw new IllegalArgumentException("Expected 'key: value': " + content);
        String key = content.substring(0, split).trim();
        String value = content.substring(split + 1).trim();
        if (key.isEmpty()) throw new IllegalArgumentException("Empty key: " + content);
        if (!(target.value instanceof Map)) throw new IllegalArgumentException("Key outside a map: " + content);
        if (value.isEmpty()) {
            // A dangling "key:" becomes a pending node; its container shape is
            // decided by the next line (map children or "- " list items).
            stack.add(Node.pending(indent, (Node) stack.get(stack.size() - 1), key));
        } else if (value.startsWith("{") && value.endsWith("}")) {
            ((Map<String, Object>) target.value).put(key, flowMap(value));
        } else if (value.equals("[]")) {
            ((Map<String, Object>) target.value).put(key, new ArrayList<Object>());
        } else {
            ((Map<String, Object>) target.value).put(key, scalar(value));
        }
    }

    /** Serializes a parsed configuration back to YAML in this parser's supported subset. */
    public static String write(Map<?, ?> root) {
        StringBuilder out = new StringBuilder();
        writeMap(root, 0, out);
        return out.toString();
    }

    private static void writeMap(Map<?, ?> map, int indent, StringBuilder out) {
        String pad = pad(indent);
        for (Map.Entry<?, ?> entry : map.entrySet()) {
            String key = scalarText(entry.getKey());
            Object value = entry.getValue();
            if (value instanceof Map) {
                Map<?, ?> nested = (Map<?, ?>) value;
                if (nested.isEmpty()) out.append(pad).append(key).append(": {}\n");
                else {
                    out.append(pad).append(key).append(":\n");
                    writeMap(nested, indent + 2, out);
                }
            } else if (value instanceof List) {
                List<?> list = (List<?>) value;
                if (list.isEmpty()) out.append(pad).append(key).append(": []\n");
                else {
                    out.append(pad).append(key).append(":\n");
                    for (Object item : list) writeListItem(item, indent + 2, out);
                }
            } else {
                out.append(pad).append(key).append(": ").append(scalarText(value)).append('\n');
            }
        }
    }

    private static void writeListItem(Object item, int indent, StringBuilder out) {
        String pad = pad(indent);
        if (!(item instanceof Map)) {
            out.append(pad).append("- ").append(scalarText(item)).append('\n');
            return;
        }
        Map<?, ?> map = (Map<?, ?>) item;
        boolean first = true;
        for (Map.Entry<?, ?> entry : map.entrySet()) {
            String key = scalarText(entry.getKey());
            Object value = entry.getValue();
            String prefix = first ? pad + "- " : pad(indent + 2);
            first = false;
            if (value instanceof Map) {
                Map<?, ?> nested = (Map<?, ?>) value;
                if (nested.isEmpty()) out.append(prefix).append(key).append(": {}\n");
                else {
                    out.append(prefix).append(key).append(":\n");
                    writeMap(nested, indent + 4, out);
                }
            } else if (value instanceof List) {
                List<?> list = (List<?>) value;
                if (list.isEmpty()) out.append(prefix).append(key).append(": []\n");
                else {
                    out.append(prefix).append(key).append(":\n");
                    for (Object nestedItem : list) writeListItem(nestedItem, indent + 4, out);
                }
            } else {
                out.append(prefix).append(key).append(": ").append(scalarText(value)).append('\n');
            }
        }
    }

    private static String pad(int indent) {
        StringBuilder spaces = new StringBuilder();
        for (int i = 0; i < indent; i++) spaces.append(' ');
        return spaces.toString();
    }

    private static String scalarText(Object value) {
        if (value instanceof Boolean || value instanceof Number) return String.valueOf(value);
        String text = String.valueOf(value);
        boolean needsQuote = text.isEmpty() || "null".equalsIgnoreCase(text) || "~".equals(text)
                || "true".equalsIgnoreCase(text) || "false".equalsIgnoreCase(text)
                || "yes".equalsIgnoreCase(text) || "no".equalsIgnoreCase(text)
                || text.matches("-?\\d+")
                || !text.matches("[A-Za-z0-9_./+ -]+");
        if (!needsQuote) return text;
        return '"' + text.replace("\\", "\\\\").replace("\"", "\\\"") + '"';
    }

    /** Shallow inline map ("{}" or "{k: v, k2: v2}") used by the AntiBoom config. */
    private static Map<String, Object> flowMap(String value) {
        Map<String, Object> map = new LinkedHashMap<String, Object>();
        String inner = value.substring(1, value.length() - 1).trim();
        if (inner.isEmpty()) return map;
        for (String raw : inner.split(",")) {
            String entry = raw.trim();
            int split = splitKey(entry);
            if (split < 0) throw new IllegalArgumentException("Unsupported inline map: " + value);
            map.put(entry.substring(0, split).trim(), scalar(entry.substring(split + 1).trim()));
        }
        return map;
    }

    private static void attach(Node parent, String key, Object child) {
        if (parent == null || key == null) return;
        if (parent.value instanceof Map) ((Map<String, Object>) parent.value).put(key, child);
        else if (parent.value instanceof List) ((List<Object>) parent.value).add(child);
    }

    private static int splitKey(String content) {
        boolean inQuote = false;
        for (int i = 0; i < content.length(); i++) {
            char c = content.charAt(i);
            if (c == '"') inQuote = !inQuote;
            if (c == ':' && !inQuote && (i + 1 == content.length() || content.charAt(i + 1) == ' ')) return i;
        }
        return -1;
    }

    private static Object scalar(String value) {
        if (value.length() >= 2 && ((value.startsWith("\"") && value.endsWith("\""))
                || (value.startsWith("'") && value.endsWith("'")))) {
            return value.substring(1, value.length() - 1);
        }
        if ("true".equalsIgnoreCase(value) || "yes".equalsIgnoreCase(value)) return Boolean.TRUE;
        if ("false".equalsIgnoreCase(value) || "no".equalsIgnoreCase(value)) return Boolean.FALSE;
        if ("null".equalsIgnoreCase(value) || "~".equals(value)) return null;
        if (value.matches("-?\\d+")) {
            try { return Integer.valueOf(value); } catch (NumberFormatException ignored) { }
        }
        return value;
    }

    private static String stripComment(String raw) {
        boolean inQuote = false;
        for (int i = 0; i < raw.length(); i++) {
            char c = raw.charAt(i);
            if (c == '"') inQuote = !inQuote;
            if (c == '#' && !inQuote && (i == 0 || raw.charAt(i - 1) == ' ' || raw.charAt(i - 1) == '\t')) return raw.substring(0, i);
        }
        return raw;
    }

    private static final class Node {
        final int indent;
        final Object value;
        final Node parent;
        final boolean pending;
        final String key;

        private Node(int indent, Object value, Node parent, boolean pending, String key) {
            this.indent = indent;
            this.value = value;
            this.parent = parent;
            this.pending = pending;
            this.key = key;
        }

        static Node container(int indent, Object value, Node parent, boolean pending) {
            return new Node(indent, value, parent, pending, null);
        }

        static Node pending(int indent, Node parent, String key) {
            return new Node(indent, key, parent, true, key);
        }
    }
}
