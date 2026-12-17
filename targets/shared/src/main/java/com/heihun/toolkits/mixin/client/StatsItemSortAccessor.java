package com.heihun.toolkits.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import java.util.Comparator;

@Mixin(targets = "net.minecraft.client.gui.screens.achievement.StatsScreen$ItemStatisticsList")
public interface StatsItemSortAccessor {
    @Accessor("itemStatSorter") Comparator<?> htk$itemSorter();
}
