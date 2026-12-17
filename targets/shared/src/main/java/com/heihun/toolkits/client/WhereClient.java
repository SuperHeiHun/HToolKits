package com.heihun.toolkits.client;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import com.heihun.toolkits.server.WhereCommand;
import com.heihun.toolkits.text.ChatPrefix;

final class WhereClient {
    static int query() {
        var mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || mc.getConnection() == null) return 0;
        if (mc.getConnection().getCommands().getRoot().getChild("htoolkits:htkwhere") != null) {
            mc.getConnection().sendCommand("htoolkits:htkwhere");
            return 1;
        }
        var pos = BlockPos.containing(mc.player.getX(), mc.player.getY() - 0.01, mc.player.getZ());
        mc.player.displayClientMessage(ChatPrefix.decorate(Component.translatable("message.htoolkits.where.pos", pos.getX(), pos.getY(), pos.getZ()), ClientState.isChatPrefixEnabled()), false);
        mc.level.getBiome(pos).unwrapKey().ifPresent(key -> mc.player.displayClientMessage(ChatPrefix.decorate(
                Component.translatable("message.htoolkits.where.biome").append(WhereCommand.entry("biome", key.location())), ClientState.isChatPrefixEnabled()), false));
        mc.player.displayClientMessage(ChatPrefix.decorate(Component.translatable("message.htoolkits.where.unknown"), ClientState.isChatPrefixEnabled()), false);
        return 1;
    }
}
