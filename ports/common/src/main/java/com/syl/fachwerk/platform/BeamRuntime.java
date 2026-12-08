package com.syl.fachwerk.platform;

import com.syl.fachwerk.attachment.BeamPlacementData;
import com.syl.fachwerk.event.BeamBreakHandler;
import com.syl.fachwerk.event.BeamHeldItemWatcher;
import com.syl.fachwerk.items.BeamItem;
import com.syl.fachwerk.network.PortNetwork;
import com.syl.fachwerk.targeting.BeamTargeting;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

import java.util.Collections;
import java.util.Map;
import java.util.Optional;
import java.util.WeakHashMap;

public final class BeamRuntime {
    private static final Map<Player, BeamPlacementData> PENDING = Collections.synchronizedMap(new WeakHashMap<>());

    private BeamRuntime() {}

    public static Optional<BeamPlacementData> pending(Player player) {
        return Optional.ofNullable(PENDING.get(player));
    }

    public static void setPending(ServerPlayer player, Optional<BeamPlacementData> placement) {
        applyPending(player, placement);
        PortNetwork.sync(player, placement);
    }

    public static void applyPending(Player player, Optional<BeamPlacementData> placement) {
        if (placement.isPresent()) {
            PENDING.put(player, placement.get());
        } else {
            PENDING.remove(player);
        }
    }

    public static void onLogout(ServerPlayer player) {
        BeamItem.cancelPending(player);
        BeamHeldItemWatcher.clearSuppression(player);
        BeamBreakHandler.clearCooldown(player);
    }

    public static double reach(Player player) {
        return PortMinecraft.reach(player);
    }

    public static boolean creative(Player player) {
        return player.getAbilities().instabuild;
    }

    public static void sendBreakRequest() {
        PortNetwork.requestBreak();
    }

    public static void breakTarget(ServerPlayer player) {
        if (player.isSpectator() || pending(player).isPresent()) return;
        Vec3 origin = player.getEyePosition();
        Vec3 end = origin.add(player.getViewVector(1).scale(reach(player)));
        BeamTargeting.findServer(player.serverLevel(), origin, end)
                .ifPresent(result -> BeamBreakHandler.breakOneLinkAt(player, player.serverLevel(), result.pos()));
    }
}
