package com.syl.fachwerk;

import com.syl.fachwerk.platform.BeamRecipes;
import com.syl.fachwerk.platform.PortRegistries;
import com.syl.fachwerk.registry.FachwerkBlocks;
import com.syl.fachwerk.registry.FachwerkBlockEntities;
import com.syl.fachwerk.registry.FachwerkItems;

public final class FachwerkMod {
    public static final String MOD_ID = "fachwerk";
    // old saves use these ids so leave the content under beams
    public static final String CONTENT_NAMESPACE = "beams";

    private FachwerkMod() {}

    public static boolean isLoaded(String modId) {
        return PortRegistries.isModLoaded(modId);
    }

    public static void registerContent() {
        FachwerkBlocks.register();
        FachwerkItems.register();
        FachwerkBlockEntities.register();
        BeamRecipes.register();
    }
}
