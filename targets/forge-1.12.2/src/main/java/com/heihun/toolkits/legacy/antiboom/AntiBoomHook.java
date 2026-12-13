package com.heihun.toolkits.legacy.antiboom;

import com.heihun.toolkits.antiboom.AntiBoomStore;
import com.heihun.toolkits.antiboom.ExplosionSettings;
import com.heihun.toolkits.antiboom.ProtectionMode;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.boss.EntityDragon;
import net.minecraft.entity.boss.EntityWither;
import net.minecraft.entity.item.EntityFireworkRocket;
import net.minecraft.entity.item.EntityMinecartTNT;
import net.minecraft.entity.item.EntityTNTPrimed;
import net.minecraft.entity.monster.EntityCreeper;
import net.minecraft.entity.monster.EntityGhast;
import net.minecraft.entity.projectile.EntityFireball;
import net.minecraft.entity.projectile.EntityLargeFireball;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Explosion;
import net.minecraft.world.World;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.event.entity.EntityMobGriefingEvent;

import java.io.File;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

/**
 * Runtime hooks called by {@link AntiBoomTransformer}. Loaded only inside the
 * game; mirrors the original AntiBoom listeners on Forge 1.12.2. Region mode
 * wins over the source mode, decorative fireworks never damage anything, and
 * the firework burst is the replacement visual for suppressed explosions.
 */
public final class AntiBoomHook {
    private static boolean registered;
    private static File configDirectory;

    private AntiBoomHook() {}

    public static void init(File directory) {
        configDirectory = directory;
        Path config = directory.toPath().resolve(AntiBoomStore.FILE_NAME);
        AntiBoomStore.load(config);
        if (!registered) {
            registered = true;
            MinecraftForge.EVENT_BUS.register(new GriefListener(directory));
        }
    }

    public static File directory() { return configDirectory; }

    public static long reload(File configDirectory) {
        return AntiBoomStore.reload(configDirectory.toPath().resolve(AntiBoomStore.FILE_NAME));
    }

    /**
     * Explosion.doExplosionA head. Cancels the whole explosion for the region
     * list's TNT, TNT minecarts, creepers and sulfur cubes (and beds), so no
     * damage, knockback or explosion packet happens; the entity is consumed
     * exactly like the plugin removing it before priming.
     */
    public static boolean preExplosionA(Object explosionObj, Object worldObj, double x, double y, double z, Object exploderObj) {
        World world = (World) worldObj;
        if (world.isRemote) return false;
        ExplosionSettings settings = AntiBoomStore.settings();
        if (!settings.hasRegions()) return false;
        Entity exploder = (Entity) exploderObj;
        if (exploder != null && !isRegionExplosive(exploder)) return false;
        ProtectionMode mode = settings.region(worldName(world), floor(x), floor(y), floor(z));
        if (mode == null || !mode.suppressBlocks()) return false;
        if (mode.spawnFirework()) spawnFirework(world, x, y, z, exploder);
        if (exploder != null) exploder.setDead();
        return true;
    }

    /**
     * After doExplosionA collects affected entities. Removes entities listed in
     * explosion-protection.entities so they take no explosion damage or knockback.
     */
    public static void filterEntities(List raw) {
        if (raw == null || raw.isEmpty()) return;
        ExplosionSettings settings = AntiBoomStore.settings();
        Iterator iterator = raw.iterator();
        while (iterator.hasNext()) {
            Entity entity = (Entity) iterator.next();
            if (settings.explosionProtected(EntityList.getEntityString(entity))) iterator.remove();
        }
    }

    /**
     * Explosion.doExplosionB head. Applies protect/firework semantics: clear
     * affected blocks (plus the decorative firework), or only filter region and
     * attached-support blocks for allow mode.
     */
    public static void preExplosionB(Object explosionObj, Object worldObj, double x, double y, double z, Object exploderObj) {
        World world = (World) worldObj;
        if (world.isRemote) return;
        Explosion explosion = (Explosion) explosionObj;
        Entity exploder = (Entity) exploderObj;
        List blocks = explosion.getAffectedBlockPositions();
        ExplosionSettings settings = AntiBoomStore.settings();
        ProtectionMode mode = null;
        if (settings.hasRegions()) {
            mode = settings.region(worldName(world), floor(x), floor(y), floor(z));
        }
        if (mode == null) {
            mode = settings.sourceMode(entityName(exploder), isGhast(exploder));
        }
        if (mode != null && mode.suppressBlocks()) {
            if (!blocks.isEmpty() && mode.spawnFirework()) spawnFirework(world, x, y, z, exploder);
            blocks.clear();
            return;
        }
        if (settings.hasRegions() && !blocks.isEmpty()) {
            Iterator iterator = blocks.iterator();
            while (iterator.hasNext()) {
                BlockPos pos = (BlockPos) iterator.next();
                ProtectionMode region = settings.region(worldName(world), pos.getX(), pos.getY(), pos.getZ());
                if (region != null && region.suppressBlocks()) iterator.remove();
            }
        }
        filterAttachedSupportBlocks(world, settings, blocks);
    }

    private static void filterAttachedSupportBlocks(World world, ExplosionSettings settings, List blocks) {
        if (blocks.isEmpty() || !settings.protectSupportBlocks() || !settings.protectsHanging()) return;
        double minX = Double.MAX_VALUE, minY = Double.MAX_VALUE, minZ = Double.MAX_VALUE;
        double maxX = -Double.MAX_VALUE, maxY = -Double.MAX_VALUE, maxZ = -Double.MAX_VALUE;
        Iterator iterator = blocks.iterator();
        while (iterator.hasNext()) {
            BlockPos pos = (BlockPos) iterator.next();
            minX = Math.min(minX, pos.getX()); minY = Math.min(minY, pos.getY()); minZ = Math.min(minZ, pos.getZ());
            maxX = Math.max(maxX, pos.getX()); maxY = Math.max(maxY, pos.getY()); maxZ = Math.max(maxZ, pos.getZ());
        }
        AxisAlignedBB box = new AxisAlignedBB(minX - 1, minY - 1, minZ - 1, maxX + 1, maxY + 1, maxZ + 1);
        Set supports = new HashSet();
        List hanging = world.getEntitiesWithinAABB(net.minecraft.entity.EntityHanging.class, box);
        Iterator hangingIterator = hanging.iterator();
        while (hangingIterator.hasNext()) {
            net.minecraft.entity.EntityHanging entity = (net.minecraft.entity.EntityHanging) hangingIterator.next();
            if (settings.explosionProtected(entityName(entity))) supports.add(entity.getHangingPosition());
        }
        if (!supports.isEmpty()) blocks.removeAll(supports);
    }

    private static void spawnFirework(World world, double x, double y, double z, Entity source) {
        boolean creeper = source instanceof EntityCreeper;
        int color = creeper ? 0x54FF54 : isGhast(source) ? 0xF02020 : 0xFFF0C8;
        // The Bukkit plugin spawns the firework above the source entity; for
        // sourceless (bed) explosions the passed coordinates are already the
        // block centre, so only the height offset remains.
        if (source != null) {
            y = source.posY + source.height + 0.3D;
        } else {
            y += 0.5D;
        }
        ItemStack stack = new ItemStack(Items.FIREWORKS);
        NBTTagCompound explosion = new NBTTagCompound();
        explosion.setByte("Type", (byte) (creeper ? 3 : 0));
        explosion.setIntArray("Colors", new int[]{color});
        explosion.setIntArray("FadeColors", new int[]{0x787878});
        NBTTagList explosions = new NBTTagList();
        explosions.appendTag(explosion);
        NBTTagCompound fireworks = new NBTTagCompound();
        fireworks.setTag("Explosions", explosions);
        fireworks.setByte("Flight", (byte) 0);
        stack.setTagInfo("Fireworks", fireworks);
        EntityFireworkRocket rocket = new EntityFireworkRocket(world, x, y, z, stack);
        world.spawnEntity(rocket);
        // Instant visual burst; never ticks, so it can never deal fireworks damage.
        world.setEntityState(rocket, (byte) 17);
        rocket.setDead();
    }

    private static boolean isRegionExplosive(Entity entity) {
        return entity instanceof EntityCreeper || entity instanceof EntityTNTPrimed || entity instanceof EntityMinecartTNT;
    }

    private static boolean isGhast(Entity source) {
        // 1.12.2 keeps the shooter as a public field on EntityFireball.
        return source instanceof EntityLargeFireball && ((EntityFireball) source).shootingEntity instanceof EntityGhast;
    }

    private static String entityName(Entity entity) {
        return entity == null ? null : EntityList.getEntityString(entity);
    }

    private static String worldName(World world) {
        return world.provider.getDimensionType().getName();
    }

    private static int floor(double value) {
        return (int) Math.floor(value);
    }

    /** Blocks the ender dragon's (and region withers') direct block destruction. */
    // Forge 在其他包生成事件包装器，因此监听器类型必须公开。
    public static final class GriefListener {
        private final File configDirectory;

        private GriefListener(File configDirectory) { this.configDirectory = configDirectory; }

        @SubscribeEvent
        public void onMobGriefing(EntityMobGriefingEvent event) {
            Entity entity = event.getEntity();
            if (entity.world.isRemote) return;
            boolean dragon = entity instanceof EntityDragon;
            if (!dragon && !(entity instanceof EntityWither)) return;
            ExplosionSettings settings = AntiBoomStore.settings();
            ProtectionMode mode = null;
            if (settings.hasRegions()) {
                mode = settings.region(worldName(entity.world), floor(entity.posX), floor(entity.posY), floor(entity.posZ));
            }
            if (mode == null && dragon) mode = settings.sourceMode("ender_dragon", false);
            if (mode != null && mode.suppressBlocks()) event.setResult(net.minecraftforge.fml.common.eventhandler.Event.Result.DENY);
        }
    }
}
