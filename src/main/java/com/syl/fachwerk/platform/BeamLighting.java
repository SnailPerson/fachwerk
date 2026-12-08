package com.syl.fachwerk.platform;

import net.minecraft.world.level.BlockAndTintGetter;

public final class BeamLighting {
    private BeamLighting() {}

    public static float shade(BlockAndTintGetter level, float nx, float ny, float nz) {
        return level.getShade(nx, ny, nz, true);
    }
}
