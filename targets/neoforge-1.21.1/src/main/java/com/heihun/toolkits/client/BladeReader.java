package com.heihun.toolkits.client;

import com.heihun.toolkits.config.core.BladeCounts;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import java.lang.reflect.Method;

final class BladeReader {
    // 直接读取现有组件；上游 BladeStateAccess.of 会给缺少组件的物品写入默认值。
    private static final DataComponentType<?> TYPE = BuiltInRegistries.DATA_COMPONENT_TYPE
            .get(ResourceLocation.fromNamespaceAndPath("slashblade", "blade_state"));
    private record Access(Method kills, Method souls) {}
    private static final Access ACCESS = resolve();

    private static Access resolve() {
        if (TYPE == null) return null;
        try {
            Class<?> data = Class.forName("mods.flammpfeil.slashblade.capability.slashblade.BladeStateData");
            return new Access(data.getMethod("killCount"), data.getMethod("proudSoul"));
        } catch (ReflectiveOperationException | RuntimeException | LinkageError unavailable) { return null; }
    }

    static BladeCounts read(ItemStack stack) {
        if (ACCESS == null) return null;
        try {
            Object data = stack.get(TYPE);
            return data == null ? new BladeCounts(0, 0) : new BladeCounts((int) ACCESS.kills().invoke(data), (int) ACCESS.souls().invoke(data));
        } catch (ReflectiveOperationException | RuntimeException | LinkageError unavailable) { return null; }
    }
}
