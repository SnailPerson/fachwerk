package com.syl.fachwerk.compat.sable;

import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.companion.math.BoundingBox3d;
import dev.ryanhcode.sable.sublevel.ClientSubLevel;
import dev.ryanhcode.sable.sublevel.SubLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.Optional;

public final class SableRayCompat {

    private SableRayCompat() {}

    public static Vec3[] localizeFor(Level level, BlockPos pos, Vec3 from, Vec3 to) {
        SubLevel subLevel = Sable.HELPER.getContaining(level, pos);
        if (subLevel == null) return null;

        return new Vec3[]{
                subLevel.logicalPose().transformPositionInverse(from),
                subLevel.logicalPose().transformPositionInverse(to)
        };
    }

    @FunctionalInterface
    public interface LocalRayTest {
        BlockHitResult test(Vec3 localFrom, Vec3 localTo);
    }

    public static Optional<BlockHitResult> bestSubLevelHit(
            Level level, Vec3 from, Vec3 to, double currentBestDistSq, LocalRayTest tester
    ) {
        double pad = 0.001;
        BoundingBox3d bounds = new BoundingBox3d(
                Math.min(from.x, to.x) - pad, Math.min(from.y, to.y) - pad, Math.min(from.z, to.z) - pad,
                Math.max(from.x, to.x) + pad, Math.max(from.y, to.y) + pad, Math.max(from.z, to.z) + pad);

        BlockHitResult best = null;
        double bestDistSq = currentBestDistSq;

        for (SubLevel subLevel : Sable.HELPER.getAllIntersecting(level, bounds)) {
            Vec3 localFrom = subLevel.logicalPose().transformPositionInverse(from);
            Vec3 localTo = subLevel.logicalPose().transformPositionInverse(to);

            BlockHitResult result = tester.test(localFrom, localTo);
            if (result.getType() != HitResult.Type.BLOCK) continue;

            double distSq = localFrom.distanceToSqr(result.getLocation());
            if (distSq < bestDistSq) {
                bestDistSq = distSq;
                best = result;
            }
        }

        return Optional.ofNullable(best);
    }

    public static Vec3 toRenderSpace(Level level, BlockPos pos, float partialTick, Vec3 local) {
        SubLevel subLevel = Sable.HELPER.getContaining(level, pos);
        if (!(subLevel instanceof ClientSubLevel clientSubLevel)) return local;
        return clientSubLevel.renderPose(partialTick).transformPosition(local);
    }

    public static boolean sameSubLevel(Level level, BlockPos a, BlockPos b) {
        SubLevel subA = Sable.HELPER.getContaining(level, a);
        SubLevel subB = Sable.HELPER.getContaining(level, b);
        return subA == subB;
    }
}