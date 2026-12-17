package com.heihun.toolkits.legacy;

import net.minecraft.command.CommandBase;
import net.minecraft.command.ICommandSender;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.*;

/** 旧版结构没有统一注册表，不能伪造现代版结构注册名。 */
public class LegacyWhereCommand extends CommandBase {
    @Override public String getName() { return "htkwhere"; }
    @Override public java.util.List<String> getAliases() { return java.util.Arrays.asList("hw"); }
    @Override public String getUsage(ICommandSender sender) { return "/htkwhere"; }
    @Override public int getRequiredPermissionLevel() { return 0; }

    @Override public void execute(MinecraftServer server, ICommandSender sender, String[] args) {
        show(sender);
    }

    public static void show(ICommandSender sender) {
        net.minecraft.entity.Entity entity = sender.getCommandSenderEntity();
        if (entity == null) return;
        BlockPos pos = new BlockPos(entity.posX, entity.posY - 0.01, entity.posZ);
        sender.sendMessage(LegacyState.prefixChat(new TextComponentTranslation("message.htoolkits.where.pos", pos.getX(), pos.getY(), pos.getZ())));
        showBiome(sender, pos);
    }

    private static void showBiome(ICommandSender sender, BlockPos pos) {
        net.minecraft.world.biome.Biome biome = sender.getEntityWorld().getBiome(pos);
        net.minecraft.util.ResourceLocation id = biome.getRegistryName();
        if (id != null) {
            ITextComponent registry = new TextComponentString(id.toString());
            registry.setStyle(new Style().setColor(TextFormatting.GREEN).setClickEvent(
                    new net.minecraft.util.text.event.ClickEvent(net.minecraft.util.text.event.ClickEvent.Action.RUN_COMMAND, "/htkcopy " + id)));
            sender.sendMessage(LegacyState.prefixChat(new TextComponentTranslation("message.htoolkits.where.biome").appendText(" ").appendSibling(registry)
                    .appendText(" [" + biome.getBiomeName() + "]")));
        }
        sender.sendMessage(LegacyState.prefixChat(new TextComponentTranslation("message.htoolkits.where.legacy")));
    }
}
