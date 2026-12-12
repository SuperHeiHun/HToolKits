package com.heihun.toolkits.mixin.client;

import net.minecraft.client.OptionInstance;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value = OptionInstance.class, remap = false)
public interface OptionInstanceAccessor {
    @Accessor("value")
    void gamma$setValue(Object value);
}
