package com.heihun.toolkits.client.freelook;

import com.heihun.toolkits.client.config.OptionalConfigScreens;
import net.minecraft.client.gui.screens.Screen;
import net.minecraftforge.fml.ModList;

final class FreeLookScreens {
    private FreeLookScreens() {}
    static Screen create(Screen parent) {
        return ModList.get().isLoaded(OptionalConfigScreens.YACL_MOD_ID) ? OptionalConfigScreens.create(parent) : new FreeLookScreen(parent);
    }
}
