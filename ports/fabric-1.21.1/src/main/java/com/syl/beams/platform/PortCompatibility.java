package com.syl.beams.platform;

import com.syl.beams.compat.everycomp.BeamsEveryCompatModule;

public final class PortCompatibility {
    private PortCompatibility() {}

    public static void register() {
        if (PortRegistries.isModLoaded("everycomp")) BeamsEveryCompatModule.registerIfPresent();
    }
}
