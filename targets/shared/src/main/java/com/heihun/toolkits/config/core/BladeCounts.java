package com.heihun.toolkits.config.core;

/** 同一把刀的客户端计数，不保留物品引用。 */
public final class BladeCounts {
    public final int kills, souls;

    public BladeCounts(int kills, int souls) {
        this.kills = kills;
        this.souls = souls;
    }

    public static boolean isBlade(Object item) {
        for (Class<?> type = item.getClass(); type != null; type = type.getSuperclass()) {
            if (type.getName().equals("mods.flammpfeil.slashblade.item.ItemSlashBlade")) return true;
        }
        return false;
    }
}
