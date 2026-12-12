package com.heihun.toolkits.antiboom;

import com.heihun.toolkits.GammaMod;
import com.heihun.toolkits.antiboom.ExplosionSettings;
import com.heihun.toolkits.antiboom.ProtectionMode;
import it.unimi.dsi.fastutil.ints.IntList;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.HangingEntity;
import net.minecraft.world.entity.monster.Ghast;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import net.minecraft.world.entity.projectile.LargeFireball;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.FireworkExplosion;
import net.minecraft.world.item.component.Fireworks;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.EntityMobGriefingEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.level.ExplosionEvent;

import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Server-side AntiBoom runtime for NeoForge 1.21.1; same listener set as the
 * Forge build, plus Breeze wind-charge protection (that entity only exists on
 * modern versions).
 */
@EventBusSubscriber(modid = GammaMod.MOD_ID, bus = EventBusSubscriber.Bus.GAME)
public final class AntiBoomServer {
    private static final String GHAST_TAG = "htoolkits_antiboom_ghast";
    private static Path configFile;

    private AntiBoomServer() {}

    public static void init() {
        configFile = FMLPaths.CONFIGDIR.get().resolve(AntiBoomStore.FILE_NAME);
        AntiBoomStore.load(configFile);
    }

    @SubscribeEvent
    public static void onExplosionStart(ExplosionEvent.Start event) {
        Level level = event.getLevel();
        if (level.isClientSide) return;
        ExplosionSettings settings = AntiBoomStore.settings();
        if (!settings.hasRegions()) return;
        Entity source = event.getExplosion().getDirectSourceEntity();
        if (source == null || !isRegionExplosive(typePath(source))) return;
        BlockPos pos = source.blockPosition();
        ProtectionMode mode = settings.region(level.dimension().location().getPath(), pos.getX(), pos.getY(), pos.getZ());
        if (mode == null || !mode.suppressBlocks()) return;
        if (mode.spawnFirework()) spawnFirework(level, source, null);
        event.setCanceled(true);
        source.discard();
    }

    @SubscribeEvent
    public static void onExplosionDetonate(ExplosionEvent.Detonate event) {
        Level level = event.getLevel();
        if (level.isClientSide) return;
        Entity source = event.getExplosion().getDirectSourceEntity();
        ExplosionSettings settings = AntiBoomStore.settings();
        List<BlockPos> blocks = event.getAffectedBlocks();
        List<Entity> entities = event.getAffectedEntities();
        if (!entities.isEmpty()) {
            entities.removeIf(entity -> settings.explosionProtected(typePath(entity)));
        }
        String world = level.dimension().location().getPath();
        ProtectionMode mode = resolveMode(settings, source, blocks, world);
        if (mode != null && mode.suppressBlocks()) {
            if (!blocks.isEmpty()) {
                if (mode.spawnFirework()) spawnFirework(level, source, blocks.get(0));
                blocks.clear();
            }
            return;
        }
        if (settings.hasRegions() && !blocks.isEmpty()) {
            blocks.removeIf(pos -> {
                ProtectionMode region = settings.region(world, pos.getX(), pos.getY(), pos.getZ());
                return region != null && region.suppressBlocks();
            });
        }
        filterAttachedSupportBlocks(level, settings, blocks);
    }

    private static ProtectionMode resolveMode(ExplosionSettings settings, Entity source, List<BlockPos> blocks, String world) {
        if (source != null) {
            BlockPos pos = source.blockPosition();
            ProtectionMode region = settings.region(world, pos.getX(), pos.getY(), pos.getZ());
            if (region != null) return region;
            return settings.sourceMode(typePath(source), isGhastFireball(source));
        }
        for (BlockPos pos : blocks) {
            ProtectionMode region = settings.region(world, pos.getX(), pos.getY(), pos.getZ());
            if (region != null) return region;
        }
        return null;
    }

    @SubscribeEvent
    public static void onMobGriefing(EntityMobGriefingEvent event) {
        Entity entity = event.getEntity();
        if (entity.level().isClientSide) return;
        String path = typePath(entity);
        if (!path.equals("ender_dragon") && !path.equals("wither")) return;
        ExplosionSettings settings = AntiBoomStore.settings();
        BlockPos pos = entity.blockPosition();
        ProtectionMode mode = settings.region(entity.level().dimension().location().getPath(), pos.getX(), pos.getY(), pos.getZ());
        if (mode == null && path.equals("ender_dragon")) mode = settings.sourceMode("ender_dragon", false);
        if (mode != null && mode.suppressBlocks()) event.setCanGrief(false);
    }

    @SubscribeEvent
    public static void onIncomingDamage(LivingIncomingDamageEvent event) {
        if (event.getEntity().level().isClientSide) return;
        ExplosionSettings settings = AntiBoomStore.settings();
        DamageSource source = event.getSource();
        String path = typePath(event.getEntity());
        if ((source.is(DamageTypeTags.IS_EXPLOSION) || source.is(DamageTypes.DRAGON_BREATH))
                && settings.explosionProtected(path)) {
            event.setCanceled(true);
        } else if (source.is(DamageTypes.WIND_CHARGE) && settings.windChargeProtected(path)) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("antiboom")
                .requires(source -> source.hasPermission(2))
                .executes(context -> {
                    context.getSource().sendSuccess(() -> Component.literal("用法: /antiboom reload").withStyle(ChatFormatting.YELLOW), false);
                    return 1;
                })
                .then(Commands.literal("reload").executes(context -> {
                    long milliseconds = AntiBoomStore.reload(configFile);
                    context.getSource().sendSuccess(() -> Component.literal("AntiBoom 配置已重新加载 (" + milliseconds + "ms)。").withStyle(ChatFormatting.GREEN), false);
                    return 1;
                })));
    }

    private static void filterAttachedSupportBlocks(Level level, ExplosionSettings settings, List<BlockPos> blocks) {
        if (blocks.isEmpty() || !settings.protectSupportBlocks() || !settings.protectsHanging()) return;
        int minX = Integer.MAX_VALUE, minY = Integer.MAX_VALUE, minZ = Integer.MAX_VALUE;
        int maxX = Integer.MIN_VALUE, maxY = Integer.MIN_VALUE, maxZ = Integer.MIN_VALUE;
        for (BlockPos pos : blocks) {
            minX = Math.min(minX, pos.getX()); minY = Math.min(minY, pos.getY()); minZ = Math.min(minZ, pos.getZ());
            maxX = Math.max(maxX, pos.getX()); maxY = Math.max(maxY, pos.getY()); maxZ = Math.max(maxZ, pos.getZ());
        }
        AABB box = new AABB(minX - 1, minY - 1, minZ - 1, maxX + 1.0D, maxY + 1.0D, maxZ + 1.0D);
        Set<BlockPos> supports = new HashSet<>();
        for (HangingEntity hanging : level.getEntitiesOfClass(HangingEntity.class, box,
                hanging -> settings.explosionProtected(typePath(hanging)))) {
            supports.add(hanging.getPos());
        }
        if (!supports.isEmpty()) blocks.removeIf(supports::contains);
    }

    private static boolean isRegionExplosive(String path) {
        return path.equals("creeper") || path.equals("tnt") || path.equals("tnt_minecart") || path.equals("sulfur_cube");
    }

    private static boolean isGhastFireball(Entity source) {
        if (!(source instanceof LargeFireball)) return false;
        if (source.getPersistentData().getByte(GHAST_TAG) == 1) return true;
        if (((LargeFireball) source).getOwner() instanceof Ghast) {
            source.getPersistentData().putByte(GHAST_TAG, (byte) 1);
            return true;
        }
        return false;
    }

    private static String typePath(Entity entity) {
        if (entity == null) return "";
        return BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).getPath();
    }

    private static void spawnFirework(Level level, Entity source, BlockPos fallbackBlock) {
        double x, y, z;
        if (source != null) {
            x = source.getX();
            y = source.getY() + source.getBbHeight() + 0.3D;
            z = source.getZ();
        } else if (fallbackBlock != null) {
            x = fallbackBlock.getX() + 0.5D;
            y = fallbackBlock.getY() + 1.0D;
            z = fallbackBlock.getZ() + 0.5D;
        } else {
            return;
        }
        boolean creeper = "creeper".equals(typePath(source));
        int color = creeper ? 0x54FF54 : isGhastFireball(source) ? 0xF02020 : 0xFFF0C8;
        FireworkExplosion explosion = new FireworkExplosion(
                creeper ? FireworkExplosion.Shape.CREEPER : FireworkExplosion.Shape.SMALL_BALL,
                IntList.of(color), IntList.of(0x787878), false, false);
        ItemStack stack = new ItemStack(Items.FIREWORK_ROCKET);
        stack.set(DataComponents.FIREWORKS, new Fireworks(0, List.of(explosion)));
        FireworkRocketEntity rocket = new FireworkRocketEntity(level, x, y, z, stack);
        level.addFreshEntity(rocket);
        // Instant visual burst without ticking the rocket, so it can never deal
        // fireworks damage — the Bukkit plugin tags and cancels its own fireworks.
        level.broadcastEntityEvent(rocket, (byte) 17);
        rocket.discard();
    }
}
