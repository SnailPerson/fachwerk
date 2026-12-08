package com.syl.fachwerk.platform;

import com.syl.fachwerk.compat.everycomp.FachwerkEveryCompatModule;

public final class PortCompatibility {
    private PortCompatibility() {}

    public static void register() {
        if (PortRegistries.isModLoaded("create")) {
            com.syl.fachwerk.compat.create.CreateCompatLoader.init();
        }
        if (PortRegistries.isModLoaded("everycomp")) FachwerkEveryCompatModule.registerIfPresent();
    }
}
