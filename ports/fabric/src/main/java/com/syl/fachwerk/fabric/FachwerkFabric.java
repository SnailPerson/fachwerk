package com.syl.fachwerk.fabric;

import com.syl.fachwerk.FachwerkMod;
import com.syl.fachwerk.blocks.beam.BeamAnchorBlock;
import com.syl.fachwerk.event.BeamBreakHandler;
import com.syl.fachwerk.event.BeamHeldItemWatcher;
import com.syl.fachwerk.items.BeamMaterial;
import com.syl.fachwerk.network.PortNetwork;
import com.syl.fachwerk.platform.BeamRuntime;
import com.syl.fachwerk.platform.PortCompatibility;
import com.syl.fachwerk.registry.FachwerkItems;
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

public final class FachwerkFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        FachwerkMod.registerContent();
        PortNetwork.register();
        PortCompatibility.register();
        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, ResourceLocation.tryParse(FachwerkMod.MOD_ID + ":beams_tab"),
                FabricItemGroup.builder()
                        .title(Component.translatable("itemGroup.fachwerk"))
                        .icon(() -> new ItemStack(FachwerkItems.getBeamItem(new BeamMaterial("oak", false))))
                        .displayItems((params, output) -> FachwerkItems.addToCreativeTab(output))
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
