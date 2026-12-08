package com.syl.fachwerk.event;

import com.syl.fachwerk.platform.BeamRuntime;
import com.syl.fachwerk.blockentities.BeamBlockEntity;
import com.syl.fachwerk.blocks.beam.BeamAnchorBlock;
import com.syl.fachwerk.compat.sable.SableCompat;
import com.syl.fachwerk.compat.sable.SableRayCompat;
import com.syl.fachwerk.registry.FachwerkItems;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.Vec3;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class BeamBreakHandler {

    private BeamBreakHandler() {}

    private static final long COOLDOWN_MS = 250L;

    private static final Map<UUID, Long> LAST_REMOVAL_MS = new ConcurrentHashMap<>();

    public enum Outcome {

        NOT_APPLICABLE,

        ON_COOLDOWN,

        REMOVED_ONE,

        REMOVED_LAST
    }

    public static Outcome breakOneLinkAt(ServerPlayer sp, ServerLevel level, BlockPos pos) {
        if (!(level.getBlockState(pos).getBlock() instanceof BeamAnchorBlock)) {
            return Outcome.NOT_APPLICABLE;
        }
        if (!(level.getBlockEntity(pos) instanceof BeamBlockEntity be) || be.getLinks().isEmpty()) {
            return Outcome.NOT_APPLICABLE;
        }

        long now = System.currentTimeMillis();
        Long last = LAST_REMOVAL_MS.get(sp.getUUID());
        if (last != null && now - last < COOLDOWN_MS) {
            return Outcome.ON_COOLDOWN;
        }

        Vec3 origin = sp.getEyePosition(1.0F);
        Vec3 look = sp.getViewVector(1.0F);
        Vec3 end = origin.add(look.scale(BeamRuntime.reach(sp)));

        Vec3 localOrigin = origin;
        Vec3 localEnd = end;
        if (SableCompat.isLoaded()) {
            Vec3[] localized = SableRayCompat.localizeFor(level, pos, origin, end);
            if (localized != null) {
                localOrigin = localized[0];
                localEnd = localized[1];
            }
        }

        BeamBlockEntity.BeamLink target = BeamAnchorBlock.findTargetedLink(be, localOrigin, localEnd);
        if (target == null) {
            return Outcome.NOT_APPLICABLE;
        }

        BeamAnchorBlock.spawnBreakParticles(level, target);
        level.playSound(null, pos, SoundEvents.WOOD_BREAK, SoundSource.BLOCKS, 1.0F, 1.0F);

        if (!BeamRuntime.creative(sp)) {
            Block.popResource(level, pos, new ItemStack(FachwerkItems.getBeamItem(target.material),
                    BeamBlockEntity.itemCountFor(level, target)));
        }

        if (target.partnerPos != null
                && level.getBlockEntity(target.partnerPos) instanceof BeamBlockEntity partnerBE) {

            partnerBE.findLink(target.partnerLinkId).ifPresent(partnerLink -> {
                boolean reciprocal = pos.equals(partnerLink.partnerPos) && partnerLink.partnerLinkId == target.id;
                if (reciprocal) {
                    partnerBE.removeLink(target.partnerLinkId);
                    if (partnerBE.hasNoLinks() && !target.partnerPos.equals(pos)) {
                        level.removeBlock(target.partnerPos, false);
                    }
                }
            });
        }

        be.removeLink(target.id);
        LAST_REMOVAL_MS.put(sp.getUUID(), now);

        if (be.hasNoLinks()) {

            level.removeBlock(pos, false);
            return Outcome.REMOVED_LAST;
        }
        return Outcome.REMOVED_ONE;
    }

    public static void clearCooldown(ServerPlayer player) {
        LAST_REMOVAL_MS.remove(player.getUUID());
    }
}
