package com.heihun.toolkits.smoke;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.heihun.toolkits.client.ClientMessages;
import com.heihun.toolkits.client.ClientModEvents;
import com.heihun.toolkits.client.ClientState;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.commands.CommandSource;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.event.RegisterClientCommandsEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.fml.common.Mod;

import java.lang.reflect.Method;
import java.util.Arrays;

@Mod("htoolkitssmoke")
public final class ClientSmokeMod {
    private boolean finished;

    public ClientSmokeMod() {
        MinecraftForge.EVENT_BUS.addListener(this::tick);
    }

    private void tick(TickEvent.ClientTickEvent event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (finished || event.phase != TickEvent.Phase.END || !(minecraft.screen instanceof TitleScreen)
                || minecraft.getOverlay() != null) {
            return;
        }
        finished = true;
        try {
            check(Arrays.asList(minecraft.options.keyMappings).contains(ClientModEvents.TOGGLE_GAMMA), "gamma key registration");
            check(Arrays.asList(minecraft.options.keyMappings).contains(ClientModEvents.TOGGLE_NIGHT_VISION), "night vision key registration");
            check(ClientModEvents.TOGGLE_GAMMA.getDefaultKey().getValue() == 71, "G default key");
            check(ClientModEvents.TOGGLE_NIGHT_VISION.getDefaultKey().getValue() == 78, "N default key");

            boolean originalGammaEnabled = ClientState.isGammaEnabled();
            double originalGamma = ClientState.getGammaValue();
            boolean originalNightVision = ClientState.isNightVisionEnabled();
            try {
                CommandDispatcher<CommandSourceStack> dispatcher = new CommandDispatcher<>();
                MinecraftForge.EVENT_BUS.post(new RegisterClientCommandsEvent(dispatcher, null));
                CommandSourceStack source = new CommandSourceStack(CommandSource.NULL, Vec3.ZERO, Vec2.ZERO,
                        null, 0, "GammaSmoke", Component.literal("GammaSmoke"), null, null);
                dispatcher.execute("gamma 0.5", source);
                check(ClientState.isGammaEnabled() && ClientState.getGammaValue() == 0.5D, "decimal gamma command");
                dispatcher.execute("gamma 10", source);
                check(ClientState.getGammaValue() == 10.0D, "high gamma command");

                LightTexture lightTexture = minecraft.gameRenderer.lightTexture();
                Method readGamma = findHandler(LightTexture.class, "gamma$readGamma");
                check((double) readGamma.invoke(lightTexture, minecraft.options.gamma()) == 10.0D, "transformed gamma redirect");
                dispatcher.execute("gamma off", source);
                check((double) readGamma.invoke(lightTexture, minecraft.options.gamma()) == minecraft.options.gamma().get(), "vanilla gamma restoration");
                dispatcher.execute("gamma on", source);
                dispatcher.execute("gamma toggle", source);
                check(!ClientState.isGammaEnabled() && ClientState.getGammaValue() == 10.0D, "gamma toggle remembers value");
                dispatcher.execute("gamma", source);
                dispatcher.execute("gamma status", source);
                boolean negativeRejected = false;
                try {
                    dispatcher.execute("gamma -1", source);
                } catch (CommandSyntaxException expected) {
                    negativeRejected = true;
                }
                check(negativeRejected, "negative gamma rejected");

                dispatcher.execute("nightvision on", source);
                check(ClientState.isNightVisionEnabled(), "night vision on command");
                Method lightNightVision = findHandler(LightTexture.class, "gamma$visualNightVision");
                check((boolean) lightNightVision.invoke(lightTexture, null, MobEffects.NIGHT_VISION), "visual effect check without potion instance");
                Method lightScale = findHandler(LightTexture.class, "gamma$steadyNightVision");
                check((float) lightScale.invoke(lightTexture, null, 0.0F) == 1.0F, "infinite steady night vision");
                // Loading FogRenderer forces its production mixin targets to be validated too.
                findHandler(FogRenderer.class, "gamma$visualNightVision");
                findHandler(FogRenderer.class, "gamma$steadyNightVision");
                dispatcher.execute("nightvision off", source);
                check(!ClientState.isNightVisionEnabled(), "night vision off command");
                dispatcher.execute("nightvision", source);
                check(ClientState.isNightVisionEnabled(), "bare night vision toggles");
                dispatcher.execute("nightvision toggle", source);
                check(!ClientState.isNightVisionEnabled(), "explicit night vision toggle");
                dispatcher.execute("nightvision status", source);
                check(!ClientMessages.gammaStatus().getString().contains("message.gamma.status"), "localized gamma feedback");

                KeyMapping.click(ClientModEvents.TOGGLE_GAMMA.getKey());
                KeyMapping.click(ClientModEvents.TOGGLE_NIGHT_VISION.getKey());
                com.heihun.toolkits.client.ClientGameEvents.clientTick(event);
                check(!ClientState.isGammaEnabled() && !ClientState.isNightVisionEnabled(), "title screen ignores hotkeys");
            } finally {
                ClientState.setGamma(originalGamma);
                ClientState.setGammaEnabled(originalGammaEnabled);
                ClientState.setNightVisionEnabled(originalNightVision);
            }
            System.out.println("GAMMA_CLIENT_SMOKE_PASSED: keys, client commands, configuration, localization and both transformed mixins");
            minecraft.stop();
        } catch (Exception exception) {
            throw new IllegalStateException("Gamma client smoke test failed", exception);
        }
    }

    private static Method findHandler(Class<?> type, String name) {
        for (Method method : type.getDeclaredMethods()) {
            if (method.getName().contains(name)) {
                method.setAccessible(true);
                return method;
            }
        }
        throw new AssertionError("Mixin handler not applied: " + type.getName() + "." + name);
    }

    private static void check(boolean condition, String description) {
        if (!condition) {
            throw new AssertionError("Failed: " + description);
        }
    }
}
