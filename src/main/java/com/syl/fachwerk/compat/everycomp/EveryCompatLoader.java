package com.syl.fachwerk.compat.everycomp;

import net.neoforged.fml.ModList;

public final class EveryCompatLoader {

    public static void init() {
        if (ModList.get().isLoaded("everycomp")) {
            FachwerkEveryCompatModule.registerIfPresent();
        }
    }

    private EveryCompatLoader() {}
}
