package com.heihun.toolkits.client;

import com.heihun.toolkits.config.core.BladeCounts;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.capabilities.Capability;
import java.lang.reflect.Method;

final class BladeReader {
    private record Access(Capability<?> capability, Method kills, Method souls) {}
    private static final Access ACCESS = resolve();

    private static Access resolve() {
        try {
            Class<?> item = Class.forName("mods.flammpfeil.slashblade.item.ItemSlashBlade");
            Class<?> state = Class.forName("mods.flammpfeil.slashblade.capability.slashblade.ISlashBladeState");
            return new Access((Capability<?>) item.getField("BLADESTATE").get(null),
                    state.getMethod("getKillCount"), state.getMethod("getProudSoulCount"));
        } catch (ReflectiveOperationException | RuntimeException | LinkageError unavailable) { return null; }
    }

    static BladeCounts read(ItemStack stack) {
        if (ACCESS == null) return null;
        try {
            Object state = stack.getCapability(ACCESS.capability()).resolve().orElse(null);
            return state == null ? null : new BladeCounts((int) ACCESS.kills().invoke(state), (int) ACCESS.souls().invoke(state));
        } catch (ReflectiveOperationException | RuntimeException | LinkageError unavailable) { return null; }
    }
}
