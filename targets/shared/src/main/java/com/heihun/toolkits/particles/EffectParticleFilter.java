package com.heihun.toolkits.particles;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.function.Predicate;

/** Filters by effect identity, never by particle type/color. Does not mutate effect instances. */
public final class EffectParticleFilter {
    private EffectParticleFilter() {}

    /** Null means preserve the native metadata unchanged; an empty list means no particles remain. */
    public static <T> List<T> remaining(Iterable<T> effects, EffectParticleSettings.Values settings,
                                       Function<T, String> registryId, Predicate<T> visible) {
        if (!settings.enabled || settings.hiddenEffects.isEmpty()) return null;
        List<T> remaining = new ArrayList<>();
        boolean changed = false;
        for (T effect : effects) {
            if (!visible.test(effect)) continue;
            if (settings.hides(registryId.apply(effect))) changed = true;
            else remaining.add(effect);
        }
        return changed ? remaining : null;
    }
}
