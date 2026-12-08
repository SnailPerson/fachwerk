package com.syl.fachwerk.platform;

import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockAndTintGetter;

public final class BeamLighting {
    private BeamLighting() {}

    public static float shade(BlockAndTintGetter level, float nx, float ny, float nz) {
        float x = level.getShade(nx > 0 ? Direction.EAST : Direction.WEST, true);
        float y = level.getShade(ny > 0 ? Direction.UP : Direction.DOWN, true);
        float z = level.getShade(nz > 0 ? Direction.SOUTH : Direction.NORTH, true);
        return x * nx * nx + y * ny * ny + z * nz * nz;
    }
}
