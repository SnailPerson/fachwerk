package com.syl.fachwerk.compat.sable;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.Optional;
import java.util.function.BiFunction;

public final class SableRayCompat {
    private SableRayCompat() {}

    public static Vec3[] localizeFor(Level level, BlockPos pos, Vec3 from, Vec3 to) {
        return null;
    }

    public static Optional<BlockHitResult> bestSubLevelHit(Level level, Vec3 from, Vec3 to, double distance,
                                                           BiFunction<Vec3, Vec3, BlockHitResult> clip) {
        return Optional.empty();
    }

    public static Vec3 toRenderSpace(Level level, BlockPos pos, float partialTick, Vec3 point) {
        return point;
    }

    public static boolean sameSubLevel(Level level, BlockPos a, BlockPos b) {
        return true;
    }
}
