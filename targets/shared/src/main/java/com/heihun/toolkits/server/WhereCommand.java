package com.heihun.toolkits.server;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.ChatFormatting;
import net.minecraft.resources.ResourceLocation;

/** 只查询玩家脚下位置的已加载结构，不搜索或生成远处区块。 */
public final class WhereCommand {
    private WhereCommand() {}

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("htkwhere").executes(context -> query(context.getSource())));
        dispatcher.register(Commands.literal("hw").executes(context -> query(context.getSource())));
        dispatcher.register(Commands.literal("htoolkits:htkwhere").executes(context -> query(context.getSource())));
        dispatcher.register(Commands.literal("htk").then(Commands.literal("where").executes(context -> query(context.getSource()))));
    }

    public static MutableComponent id(ResourceLocation id) {
        return Component.literal(id.toString()).withStyle(style -> style.withColor(ChatFormatting.GREEN)
                .withClickEvent(new ClickEvent(ClickEvent.Action.COPY_TO_CLIPBOARD, id.toString())));
    }

    public static MutableComponent entry(String kind, ResourceLocation id) {
        return Component.empty().append(id(id)).append(" [").append(Component.translatableWithFallback(kind + "." + id.getNamespace() + "."
                + id.getPath().replace('/', '.'), englishName(id.getPath()))).append("]");
    }

    public static String englishName(String path) {
        StringBuilder result = new StringBuilder();
        for (String word : path.split("[/_.-]+")) {
            if (word.isEmpty()) continue;
            if (result.length() > 0) result.append(' ');
            result.append(Character.toUpperCase(word.charAt(0))).append(word.substring(1));
        }
        return result.toString();
    }

    private static int query(CommandSourceStack source) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        var player = source.getPlayerOrException();
        var level = source.getLevel();
        BlockPos pos = BlockPos.containing(player.getX(), player.getY() - 0.01, player.getZ());
        source.sendSuccess(() -> com.heihun.toolkits.text.ChatPrefix.decorate(
                Component.translatable("message.htoolkits.where.pos", pos.getX(), pos.getY(), pos.getZ()), true), false);
        var biome = level.getBiome(pos).unwrapKey().orElseThrow().location();
        source.sendSuccess(() -> com.heihun.toolkits.text.ChatPrefix.decorate(
                Component.translatable("message.htoolkits.where.biome").append(entry("biome", biome)), true), false);
        var registry = level.registryAccess().registryOrThrow(Registries.STRUCTURE);
        var manager = level.structureManager();
        var structures = new java.util.TreeSet<ResourceLocation>();
        for (var structure : manager.getAllStructuresAt(pos).keySet()) {
            var start = manager.getStructureAt(pos, structure);
            if (start.isValid() && start.getBoundingBox().isInside(pos)) structures.add(registry.getKey(structure));
        }
        MutableComponent result = Component.translatable("message.htoolkits.where.structure");
        if (structures.isEmpty()) result.append(Component.translatable("message.htoolkits.where.none"));
        for (var structure : structures) {
            if (result.getSiblings().size() > 0) result.append(", ");
            result.append(entry("structure", structure));
        }
        source.sendSuccess(() -> com.heihun.toolkits.text.ChatPrefix.decorate(result, true), false);
        return 1;
    }
}
