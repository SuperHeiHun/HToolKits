package com.heihun.toolkits.client;

import com.heihun.toolkits.mixin.client.OptionInstanceAccessor;
import net.minecraft.client.OptionInstance;

/** Applies configuration modification mode to the game gamma option, including custom lightmaps. */
public final class EnhancedGammaController {
    private final GammaLockTimer lockTimer = new GammaLockTimer();
    private boolean wasActive;
    private double lastAppliedValue = Double.NaN;

    public void tick(OptionInstance<Double> gammaOption) {
        long nowNanos = System.nanoTime();
        boolean active = ClientState.isGammaRuntimeEnabled() && ClientState.isEnhancedGammaEnabled();
        if (!active) {
            restoreOriginalGamma(gammaOption);
            wasActive = false;
            lastAppliedValue = Double.NaN;
            lockTimer.reset();
            return;
        }

        if (!ClientState.hasOriginalGammaCaptured()) {
            ClientState.captureOriginalGamma(gammaOption.get());
        }

        double target = GammaValues.forRendering(ClientState.getGammaValue());
        boolean targetChanged = !wasActive || Double.compare(lastAppliedValue, target) != 0;
        wasActive = true;
        lastAppliedValue = target;

        if (targetChanged) {
            writeGamma(gammaOption, target);
            lockTimer.reset(nowNanos);
        } else if (lockTimer.isDue(nowNanos, ClientState.isGammaLockEnabled())
                && Double.compare(gammaOption.get(), target) != 0) {
            writeGamma(gammaOption, target);
        }
    }

    private static void restoreOriginalGamma(OptionInstance<Double> gammaOption) {
        if (ClientState.hasOriginalGammaCaptured()) {
            writeGamma(gammaOption, ClientState.getOriginalGammaValue());
            ClientState.clearOriginalGamma();
        }
    }

    private static void writeGamma(OptionInstance<Double> gammaOption, double value) {
        ((OptionInstanceAccessor) (Object) gammaOption).gamma$setValue(value);
    }
}
