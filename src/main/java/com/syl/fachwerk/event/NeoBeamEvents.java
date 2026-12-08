package com.syl.fachwerk.event;

import com.syl.fachwerk.FachwerkMod;
import com.syl.fachwerk.blocks.beam.BeamAnchorBlock;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingEquipmentChangeEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.level.BlockEvent;

@EventBusSubscriber(modid = FachwerkMod.MOD_ID)
public final class NeoBeamEvents {
    private NeoBeamEvents() {}

    @SubscribeEvent
    public static void onBreak(BlockEvent.BreakEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        if (!(event.getPlayer() instanceof ServerPlayer sp)) return;
        if (!(event.getState().getBlock() instanceof BeamAnchorBlock)) return;

        BeamBreakHandler.Outcome outcome = BeamBreakHandler.breakOneLinkAt(sp, level, event.getPos());
        switch (outcome) {

            case ON_COOLDOWN, REMOVED_ONE, REMOVED_LAST -> event.setCanceled(true);
            case NOT_APPLICABLE -> {  }
        }
    }

    @SubscribeEvent
    public static void onEquipmentChange(LivingEquipmentChangeEvent event) {
        if (event.getSlot() != EquipmentSlot.MAINHAND) return;
        if (!(event.getEntity() instanceof ServerPlayer sp)) return;

        BeamHeldItemWatcher.checkHeldItem(sp);
    }

    @SubscribeEvent
    public static void onLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            BeamHeldItemWatcher.clearSuppression(player);
            BeamBreakHandler.clearCooldown(player);
        }
    }
}
