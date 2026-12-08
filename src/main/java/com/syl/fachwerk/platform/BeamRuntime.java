package com.syl.fachwerk.platform;

import com.syl.fachwerk.attachment.BeamPlacementData;
import com.syl.fachwerk.attachment.FachwerkAttachments;
import com.syl.fachwerk.network.beam.BeamBreakRequestPayload;
import com.syl.fachwerk.network.beam.BeamSyncPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.Optional;

public final class BeamRuntime {
    private BeamRuntime() {}

    public static Optional<BeamPlacementData> pending(Player player) {
        return player.getData(FachwerkAttachments.BEAM_PLACEMENT);
    }

    public static void setPending(ServerPlayer player, Optional<BeamPlacementData> placement) {
        player.setData(FachwerkAttachments.BEAM_PLACEMENT, placement);
        PacketDistributor.sendToPlayer(player, new BeamSyncPayload(placement));
    }

    public static double reach(Player player) {
        return player.blockInteractionRange();
    }

    public static boolean creative(Player player) {
        return player.hasInfiniteMaterials();
    }

    public static void sendBreakRequest() {
        PacketDistributor.sendToServer(new BeamBreakRequestPayload());
    }
}
