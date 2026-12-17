package com.heihun.toolkits.mixin.client;

import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.achievement.StatsScreen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Filters only screen-owned rows; never changes the player's statistics. */
@Mixin(StatsScreen.class)
public abstract class StatsSearchMixin extends Screen {
    @Shadow private ObjectSelectionList<?> activeList;
    @Unique private EditBox htk$search;
    @Unique private String htk$query = "";
    @Unique private final Map<ObjectSelectionList<?>, List<?>> htk$rows = new IdentityHashMap<>();

    protected StatsSearchMixin(Component title) { super(title); }

    @Inject(method = "initButtons", at = @At("TAIL"))
    private void htk$addSearch(CallbackInfo ci) {
        if (htk$search != null) removeWidget(htk$search);
        int boxWidth = Math.max(60, Math.min(140, width / 2 - 50));
        htk$search = new EditBox(font, width - boxWidth - 8, 6, boxWidth, 20,
                Component.translatable("gui.htoolkits.stats.search"));
        htk$search.setMaxLength(100);
        htk$search.setHint(Component.translatable("gui.htoolkits.stats.search"));
        htk$search.setValue(htk$query);
        htk$search.setResponder(value -> { htk$query = value; htk$filter(); });
        addRenderableWidget(htk$search);
        htk$filter();
    }

    @Inject(method = "initLists", at = @At("HEAD"))
    private void htk$resetLists(CallbackInfo ci) { htk$rows.clear(); }

    @Inject(method = "setActiveList", at = @At("TAIL"))
    private void htk$changeTab(ObjectSelectionList<?> list, CallbackInfo ci) { htk$filter(); }

    @Unique
    @SuppressWarnings({"rawtypes", "unchecked"})
    private void htk$filter() {
        if (activeList == null) return;
        List all = htk$rows.computeIfAbsent(activeList, list -> new ArrayList<>(list.children()));
        if (activeList instanceof StatsItemSortAccessor sorted) all.sort((java.util.Comparator) sorted.htk$itemSorter());
        String needle = htk$query.trim().toLowerCase(Locale.ROOT);
        List children = activeList.children();
        children.clear();
        for (Object row : all) {
            ObjectSelectionList.Entry<?> entry = (ObjectSelectionList.Entry<?>) row;
            if (com.heihun.toolkits.config.core.PinyinSearch.matches(entry.getNarration().getString(), needle)) children.add(row);
        }
        activeList.setScrollAmount(0);
        activeList.setSelected(null);
    }
}
