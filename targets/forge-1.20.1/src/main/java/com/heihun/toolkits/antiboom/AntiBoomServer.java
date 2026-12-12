package com.heihun.toolkits.antiboom;

import com.heihun.toolkits.GammaMod;
import com.heihun.toolkits.antiboom.ExplosionSettings;
import com.heihun.toolkits.antiboom.ProtectionMode;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntArrayTag;
import net.minecraft.nbt.ListTag;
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
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.entity.EntityMobGriefingEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.level.ExplosionEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.registries.ForgeRegistries;

import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Server-side AntiBoom runtime for Forge 1.20.1, mirroring the original plugin's
 * listeners: region pre-clearing on Start, block suppression/filtering and
 * protected-entity damage removal on Detonate, mob-griefing gating for the
 * ender dragon, explosion/dragon-breath damage protection for listed entities,
 * and the /antiboom reload command.
 */
@Mod.EventBusSubscriber(modid = GammaMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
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
        if (mode != null && mode.suppressBlocks()) event.setResult(net.minecraftforge.eventbus.api.Event.Result.DENY);
    }

    @SubscribeEvent
    public static void onLivingHurt(LivingHurtEvent event) {
        if (event.getEntity().level().isClientSide) return;
        ExplosionSettings settings = AntiBoomStore.settings();
        DamageSource source = event.getSource();
        if ((source.is(DamageTypeTags.IS_EXPLOSION) || source.is(DamageTypes.DRAGON_BREATH))
                && settings.explosionProtected(typePath(event.getEntity()))) {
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
        return ForgeRegistries.ENTITY_TYPES.getKey(entity.getType()).getPath();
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
        ItemStack stack = new ItemStack(Items.FIREWORK_ROCKET);
        CompoundTag explosion = new CompoundTag();
        explosion.putByte("Type", (byte) (creeper ? 3 : 0));
        explosion.put("Colors", new IntArrayTag(new int[]{color}));
        explosion.put("FadeColors", new IntArrayTag(new int[]{0x787878}));
        ListTag explosions = new ListTag();
        explosions.add(explosion);
        CompoundTag fireworks = new CompoundTag();
        fireworks.put("Explosions", explosions);
        fireworks.putByte("Flight", (byte) 0);
        stack.getOrCreateTag().put("Fireworks", fireworks);
        FireworkRocketEntity rocket = new FireworkRocketEntity(level, x, y, z, stack);
        level.addFreshEntity(rocket);
        // Instant visual burst without ticking the rocket, so it can never deal
        // fireworks damage — the Bukkit plugin tags and cancels its own fireworks.
        level.broadcastEntityEvent(rocket, (byte) 17);
        rocket.discard();
    }
}
