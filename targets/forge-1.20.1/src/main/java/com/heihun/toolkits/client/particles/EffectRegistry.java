package com.heihun.toolkits.client.particles;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraftforge.fml.ModList;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;

import java.util.List;
import java.util.stream.Collectors;

/** Look up the live effect registry, including entries supplied by mods. No fixed effect list. */
public final class EffectRegistry {
    private EffectRegistry() {}
    public static String modName(String namespace) {
        return ModList.get().getModContainerById(namespace).map(mod -> mod.getModInfo().getDisplayName()).orElse(namespace);
    }

    public static List<String> ids() {
        return BuiltInRegistries.MOB_EFFECT.keySet().stream().map(ResourceLocation::toString).sorted().collect(Collectors.toList());
    }
    public static boolean contains(String id) {
        ResourceLocation key = ResourceLocation.tryParse(id);
        return key != null && BuiltInRegistries.MOB_EFFECT.containsKey(key);
    }
    public static String id(MobEffectInstance effect) {
        ResourceLocation key = BuiltInRegistries.MOB_EFFECT.getKey(effect.getEffect());
        return key == null ? null : key.toString();
    }
    public static Component name(String id) {
        ResourceLocation key = ResourceLocation.tryParse(id);
        MobEffect effect = key == null ? null : BuiltInRegistries.MOB_EFFECT.get(key);
        return effect == null ? Component.literal(id) : effect.getDisplayName();
    }
}
