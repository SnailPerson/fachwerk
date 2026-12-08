package com.syl.beams.fabric;

import com.syl.beams.BeamsMod;
import com.syl.beams.blocks.beam.BeamAnchorBlock;
import com.syl.beams.event.BeamBreakHandler;
import com.syl.beams.event.BeamHeldItemWatcher;
import com.syl.beams.items.BeamMaterial;
import com.syl.beams.network.PortNetwork;
import com.syl.beams.platform.BeamRuntime;
import com.syl.beams.platform.PortCompatibility;
import com.syl.beams.registry.BeamsItems;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

public final class BeamsFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        BeamsMod.registerContent();
        PortNetwork.register();
        PortCompatibility.register();
        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, ResourceLocation.tryParse("beams:beams_tab"),
                FabricItemGroup.builder()
                        .title(Component.translatable("itemGroup.beams"))
                        .icon(() -> new ItemStack(BeamsItems.getBeamItem(new BeamMaterial("oak", false))))
                        .displayItems((params, output) -> BeamsItems.addToCreativeTab(output))
                        .build());

        PlayerBlockBreakEvents.BEFORE.register((level, player, pos, state, entity) -> {
            if (!(state.getBlock() instanceof BeamAnchorBlock) || !(player instanceof ServerPlayer serverPlayer)) {
                return true;
            }
            return BeamBreakHandler.breakOneLinkAt(serverPlayer, (ServerLevel) level, pos)
                    == BeamBreakHandler.Outcome.NOT_APPLICABLE;
        });
        ServerTickEvents.END_SERVER_TICK.register(server ->
                server.getPlayerList().getPlayers().forEach(BeamHeldItemWatcher::checkHeldItem));
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> BeamRuntime.onLogout(handler.player));
    }
}
