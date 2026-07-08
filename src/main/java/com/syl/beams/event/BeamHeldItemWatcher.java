package com.syl.beams.event;

import com.syl.beams.BeamsMod;
import com.syl.beams.attachment.BeamPlacementData;
import com.syl.beams.attachment.BeamsAttachments;
import com.syl.beams.items.BeamItem;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingEquipmentChangeEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@EventBusSubscriber(modid = BeamsMod.MOD_ID)
public final class BeamHeldItemWatcher {

    private BeamHeldItemWatcher() {}

    private static final Set<UUID> SUPPRESS_NEXT_CANCEL =
            java.util.Collections.newSetFromMap(new ConcurrentHashMap<>());

    public static void suppressNextCancel(ServerPlayer player) {
        SUPPRESS_NEXT_CANCEL.add(player.getUUID());
    }

    @SubscribeEvent
    public static void onEquipmentChange(LivingEquipmentChangeEvent event) {
        if (event.getSlot() != EquipmentSlot.MAINHAND) return;
        if (!(event.getEntity() instanceof ServerPlayer sp)) return;

        ItemStack to = event.getTo();

        if (SUPPRESS_NEXT_CANCEL.remove(sp.getUUID())) {
            return;
        }

        if (to.getItem() instanceof BeamItem beamItem) {

            Optional<BeamPlacementData> pending = sp.getData(BeamsAttachments.BEAM_PLACEMENT);
            if (pending.isPresent() && !pending.get().woodType().equals(beamItem.getWoodType())) {
                BeamItem.cancelPending(sp);
            }
            return;
        }

        BeamItem.cancelPending(sp);
    }

    @SubscribeEvent
    public static void onLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        SUPPRESS_NEXT_CANCEL.remove(event.getEntity().getUUID());
    }
}
