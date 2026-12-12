package com.heihun.toolkits.legacy.particles;

import com.heihun.toolkits.particles.EffectParticleFilter;
import com.heihun.toolkits.particles.EffectParticleSettings;
import com.heihun.toolkits.module.BuiltinModuleRuntime;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.potion.PotionEffect;
import net.minecraft.potion.PotionUtils;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.registry.ForgeRegistries;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public final class LegacyEffectParticles {
    private static EffectParticleSettings settings;
    private LegacyEffectParticles() {}

    public static EffectParticleSettings settings() {
        if (settings == null) {
            settings = new EffectParticleSettings(Minecraft.getMinecraft().mcDataDir.toPath()
                    .resolve("config").resolve(EffectParticleSettings.FILE_NAME));
            try { settings.load(); }
            catch (IOException | IllegalArgumentException error) {
                Logger.getLogger("HToolKits.EffectParticles").log(Level.WARNING,
                        "Could not load effect particle settings; preserving file, using defaults", error);
            }
        }
        return settings;
    }
    public static void configure(EffectParticleSettings.Values values) {
        try { settings().apply(values); }
        catch (IOException error) { throw new UncheckedIOException("Could not save effect particle settings", error); }
    }
    public static List<String> ids() {
        List<String> ids = new ArrayList<>();
        for (ResourceLocation key : ForgeRegistries.POTIONS.getKeys()) ids.add(key.toString());
        Collections.sort(ids);
        return ids;
    }
    public static boolean contains(String id) { return ForgeRegistries.POTIONS.containsKey(new ResourceLocation(id)); }

    private static List<PotionEffect> remaining(Object raw) {
        if (!BuiltinModuleRuntime.isEnabled("htk:particle_control")) return null;
        if (!(raw instanceof EntityLivingBase)) return null;
        EntityLivingBase entity = (EntityLivingBase) raw;
        if (!entity.world.isRemote || entity != Minecraft.getMinecraft().player) return null;
        return EffectParticleFilter.remaining(entity.getActivePotionEffects(), settings().values(), effect -> {
            ResourceLocation key = ForgeRegistries.POTIONS.getKey(effect.getPotion());
            return key == null ? null : key.toString();
        }, PotionEffect::doesShowParticles);
    }
    public static Object filterColor(Object original, Object entity) {
        List<PotionEffect> remaining = remaining(entity);
        return remaining == null ? original : Integer.valueOf(remaining.isEmpty() ? 0 : PotionUtils.getPotionColorFromEffectList(remaining));
    }
    public static Object filterAmbient(Object original, Object entity) {
        List<PotionEffect> remaining = remaining(entity);
        return remaining == null ? original : Boolean.valueOf(EntityLivingBase.areAllPotionsAmbient(remaining));
    }
}
