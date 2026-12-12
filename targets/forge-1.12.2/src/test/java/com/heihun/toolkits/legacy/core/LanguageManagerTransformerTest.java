package com.heihun.toolkits.legacy.core;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import org.junit.Test;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Label;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.*;
import org.objectweb.asm.tree.analysis.Analyzer;
import org.objectweb.asm.tree.analysis.BasicValue;
import org.objectweb.asm.tree.analysis.BasicVerifier;
import static org.junit.Assert.*;

public class LanguageManagerTransformerTest {
    private static final String NAME = "net.minecraft.client.resources.LanguageManager";
    private static final String INTERNAL_NAME = NAME.replace('.', '/');
    private static final String HOOK = "com/heihun/toolkits/legacy/core/UnicodePolicy";
    private final LanguageManagerTransformer transformer = new LanguageManagerTransformer();

    @Test
    public void ignoresUnrelatedClassesAndMissingBytecode() {
        byte[] bytes = {1, 2, 3};
        assertSame(bytes, transformer.transform("Other", "Other", bytes));
        assertNull(transformer.transform(NAME, NAME, null));
    }

    @Test
    public void developmentNamesPreserveBranchesReturnsAndOtherMethods() throws Exception {
        verifyFixture("isCurrentLocaleUnicode", "currentLanguage");
    }

    @Test
    public void productionSrgNamesPreserveBranchesReturnsAndOtherMethods() throws Exception {
        verifyFixture("func_135042_a", "field_135048_c");
    }

    @Test
    public void usesTransformedNameEvenWhenOriginalNameIsObfuscated() {
        byte[] fixture = fixture("func_135042_a", "field_135048_c");
        assertEquals(2, hookCount(transformer.transform("obfuscated", NAME, fixture)));
    }

    @Test
    public void alsoAcceptsTheUnchangedDevelopmentClassName() {
        assertEquals(2, hookCount(transformer.transform(NAME, null, fixture("isCurrentLocaleUnicode", "currentLanguage"))));
    }

    @Test
    public void repeatedTransformationDoesNotDuplicateHooks() {
        byte[] patched = transformer.transform(NAME, NAME, fixture("isCurrentLocaleUnicode", "currentLanguage"));
        assertSame(patched, transformer.transform(NAME, NAME, patched));
        assertEquals(2, hookCount(patched));
    }

    @Test
    public void actualMinecraftDependencyPatchesAndPassesStackVerificationWithoutLoadingGameClasses() throws Exception {
        byte[] original;
        try (InputStream input = getClass().getClassLoader().getResourceAsStream(INTERNAL_NAME + ".class")) {
            assertNotNull("Actual Minecraft dependency must be available as class bytes", input);
            ByteArrayOutputStream output = new ByteArrayOutputStream();
            byte[] buffer = new byte[4096];
            int count;
            while ((count = input.read(buffer)) != -1) output.write(buffer, 0, count);
            original = output.toByteArray();
        }
        byte[] patched = transformer.transform(NAME, NAME, original);
        assertEquals(1, hookCount(patched));
        assertEquals(structure(original), structure(patched));
        verifyMethods(patched);
        assertSame(patched, transformer.transform(NAME, NAME, patched));
    }

    @Test(expected = IllegalStateException.class)
    public void reportsMissingTargetMethod() {
        transformer.transform(NAME, NAME, fixture("unexpectedMethod", "currentLanguage"));
    }

    @Test(expected = IllegalStateException.class)
    public void reportsMissingLanguageField() {
        transformer.transform(NAME, NAME, fixture("isCurrentLocaleUnicode", "unexpectedField"));
    }

    @Test(expected = IllegalStateException.class)
    public void refusesStaticTargetMethods() {
        ClassNode node = parse(fixture("isCurrentLocaleUnicode", "currentLanguage"));
        findCheck(node).access |= Opcodes.ACC_STATIC;
        transformer.transform(NAME, NAME, write(node));
    }

    @Test(expected = IllegalStateException.class)
    public void refusesStaticLanguageFields() {
        ClassNode node = parse(fixture("isCurrentLocaleUnicode", "currentLanguage"));
        ((FieldNode) node.fields.get(0)).access |= Opcodes.ACC_STATIC;
        transformer.transform(NAME, NAME, write(node));
    }

    @Test(expected = IllegalStateException.class)
    public void refusesLanguageFieldsWithUnexpectedType() {
        ClassNode node = parse(fixture("isCurrentLocaleUnicode", "currentLanguage"));
        ((FieldNode) node.fields.get(0)).desc = "I";
        transformer.transform(NAME, NAME, write(node));
    }

    @Test(expected = IllegalStateException.class)
    public void reportsMethodsWithoutBooleanReturns() {
        ClassNode node = parse(fixture("isCurrentLocaleUnicode", "currentLanguage"));
        MethodNode method = findCheck(node);
        method.instructions.clear();
        method.instructions.add(new InsnNode(Opcodes.ACONST_NULL));
        method.instructions.add(new InsnNode(Opcodes.ATHROW));
        transformer.transform(NAME, NAME, write(node));
    }

    private void verifyFixture(String methodName, String fieldName) throws Exception {
        byte[] original = fixture(methodName, fieldName);
        byte[] patched = transformer.transform(NAME, NAME, original);
        assertEquals(structure(original), structure(patched));
        assertEquals(2, hookCount(patched));
        verifyMethods(patched);
        Class<?> type = new FixtureLoader().define(patched);
        Method check = type.getMethod(methodName);
        Method unrelated = type.getMethod("unrelated");
        for (String language : new String[]{"zh_cn", "zh_tw", "ZH-HK", "zh"})
            assertFalse((Boolean) check.invoke(type.getConstructor(String.class).newInstance(language)));
        for (String language : new String[]{"ja_jp", "en_us"})
            assertTrue((Boolean) check.invoke(type.getConstructor(String.class).newInstance(language)));
        Object unknown = type.getConstructor(String.class).newInstance(new Object[]{null});
        assertFalse((Boolean) check.invoke(unknown));
        assertTrue((Boolean) unrelated.invoke(unknown));
    }

    private static MethodNode findCheck(ClassNode node) {
        for (Object entry : node.methods) {
            MethodNode method = (MethodNode) entry;
            if ("isCurrentLocaleUnicode".equals(method.name)) return method;
        }
        throw new AssertionError("Fixture check missing");
    }

    private static ClassNode parse(byte[] bytes) {
        ClassNode node = new ClassNode(Opcodes.ASM5);
        new ClassReader(bytes).accept(node, 0);
        return node;
    }

    private static byte[] write(ClassNode node) {
        ClassWriter writer = new ClassWriter(0);
        node.accept(writer);
        return writer.toByteArray();
    }

    private static List<String> structure(byte[] bytes) {
        ClassNode node = parse(bytes);
        List<String> result = new ArrayList<>();
        result.add(node.name + ":" + node.superName + ":" + node.interfaces);
        for (Object entry : node.fields) {
            FieldNode field = (FieldNode) entry;
            result.add("F:" + field.access + ":" + field.name + ":" + field.desc);
        }
        for (Object entry : node.methods) {
            MethodNode method = (MethodNode) entry;
            result.add("M:" + method.access + ":" + method.name + ":" + method.desc);
        }
        return result;
    }

    private static int hookCount(byte[] bytes) {
        int count = 0;
        for (Object entry : parse(bytes).methods) {
            MethodNode method = (MethodNode) entry;
            for (AbstractInsnNode instruction : method.instructions.toArray()) {
                if (instruction instanceof MethodInsnNode) {
                    MethodInsnNode call = (MethodInsnNode) instruction;
                    if (HOOK.equals(call.owner) && "filterAutomaticUnicode".equals(call.name)) {
                        assertEquals("(ZLjava/lang/String;)Z", call.desc);
                        assertTrue("isCurrentLocaleUnicode".equals(method.name) || "func_135042_a".equals(method.name));
                        count++;
                    }
                }
            }
        }
        return count;
    }

    private static void verifyMethods(byte[] bytes) throws Exception {
        ClassNode node = parse(bytes);
        for (Object entry : node.methods) {
            MethodNode method = (MethodNode) entry;
            if ((method.access & (Opcodes.ACC_ABSTRACT | Opcodes.ACC_NATIVE)) == 0)
                new Analyzer<BasicValue>(new BasicVerifier()).analyze(node.name, method);
        }
    }

    private static byte[] fixture(String methodName, String fieldName) {
        ClassWriter writer = new ClassWriter(ClassWriter.COMPUTE_FRAMES | ClassWriter.COMPUTE_MAXS);
        writer.visit(Opcodes.V1_8, Opcodes.ACC_PUBLIC, INTERNAL_NAME, null, "java/lang/Object", null);
        writer.visitField(Opcodes.ACC_PRIVATE, fieldName, "Ljava/lang/String;", null, null).visitEnd();
        MethodVisitor constructor = writer.visitMethod(Opcodes.ACC_PUBLIC, "<init>", "(Ljava/lang/String;)V", null, null);
        constructor.visitCode();
        constructor.visitVarInsn(Opcodes.ALOAD, 0);
        constructor.visitMethodInsn(Opcodes.INVOKESPECIAL, "java/lang/Object", "<init>", "()V", false);
        constructor.visitVarInsn(Opcodes.ALOAD, 0);
        constructor.visitVarInsn(Opcodes.ALOAD, 1);
        constructor.visitFieldInsn(Opcodes.PUTFIELD, INTERNAL_NAME, fieldName, "Ljava/lang/String;");
        constructor.visitInsn(Opcodes.RETURN);
        constructor.visitMaxs(0, 0); constructor.visitEnd();
        MethodVisitor check = writer.visitMethod(Opcodes.ACC_PUBLIC, methodName, "()Z", null, null);
        check.visitCode();
        Label nonNull = new Label();
        check.visitVarInsn(Opcodes.ALOAD, 0);
        check.visitFieldInsn(Opcodes.GETFIELD, INTERNAL_NAME, fieldName, "Ljava/lang/String;");
        check.visitJumpInsn(Opcodes.IFNONNULL, nonNull);
        check.visitInsn(Opcodes.ICONST_0); check.visitInsn(Opcodes.IRETURN);
        check.visitLabel(nonNull);
        check.visitInsn(Opcodes.ICONST_1); check.visitInsn(Opcodes.IRETURN);
        check.visitMaxs(0, 0); check.visitEnd();
        MethodVisitor unrelated = writer.visitMethod(Opcodes.ACC_PUBLIC, "unrelated", "()Z", null, null);
        unrelated.visitCode(); unrelated.visitInsn(Opcodes.ICONST_1); unrelated.visitInsn(Opcodes.IRETURN);
        unrelated.visitMaxs(0, 0); unrelated.visitEnd();
        writer.visitEnd();
        return writer.toByteArray();
    }

    private static final class FixtureLoader extends ClassLoader {
        FixtureLoader() { super(LanguageManagerTransformerTest.class.getClassLoader()); }
        Class<?> define(byte[] bytes) { return defineClass(NAME, bytes, 0, bytes.length); }
    }
}
