package com.syl.beams;

import com.syl.beams.platform.BeamRecipes;
import com.syl.beams.platform.PortRegistries;
import com.syl.beams.registry.BeamsBlocks;
import com.syl.beams.registry.BeamsBlockEntities;
import com.syl.beams.registry.BeamsItems;

public final class BeamsMod {
    public static final String MOD_ID = "beams";

    private BeamsMod() {}

    public static boolean isLoaded(String modId) {
        return PortRegistries.isModLoaded(modId);
    }

    public static void registerContent() {
        BeamsBlocks.register();
        BeamsItems.register();
        BeamsBlockEntities.register();
        BeamRecipes.register();
    }
}
