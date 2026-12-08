package com.syl.fachwerk.event;

import com.syl.fachwerk.attachment.BeamPlacementData;
import com.syl.fachwerk.platform.BeamRuntime;
import com.syl.fachwerk.items.BeamItem;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class BeamHeldItemWatcher {

    private BeamHeldItemWatcher() {}

    private static final Set<UUID> SUPPRESS_NEXT_CANCEL =
            java.util.Collections.newSetFromMap(new ConcurrentHashMap<>());

    public static void suppressNextCancel(ServerPlayer player) {
        SUPPRESS_NEXT_CANCEL.add(player.getUUID());
    }

    public static void checkHeldItem(ServerPlayer sp) {
        ItemStack to = sp.getMainHandItem();

        if (SUPPRESS_NEXT_CANCEL.remove(sp.getUUID())) {
            return;
        }

        if (to.getItem() instanceof BeamItem beamItem) {

            Optional<BeamPlacementData> pending = BeamRuntime.pending(sp);
            if (pending.isPresent() && !pending.get().material().equals(beamItem.material())) {
                BeamItem.cancelPending(sp);
            }
            return;
        }

        BeamItem.cancelPending(sp);
    }

    public static void clearSuppression(ServerPlayer player) {
        SUPPRESS_NEXT_CANCEL.remove(player.getUUID());
    }
}
