package com.syl.beams.forge;

import com.syl.beams.BeamsMod;
import com.syl.beams.blocks.beam.BeamAnchorBlock;
import com.syl.beams.event.BeamBreakHandler;
import com.syl.beams.event.BeamHeldItemWatcher;
import com.syl.beams.compat.everycomp.BeamsEveryCompatModule;
import com.syl.beams.items.BeamMaterial;
import com.syl.beams.network.PortNetwork;
import com.syl.beams.platform.BeamRuntime;
import com.syl.beams.platform.PortRegistries;
import com.syl.beams.registry.BeamsItems;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;

@Mod(BeamsMod.MOD_ID)
public final class BeamsForge {
    public BeamsForge() {
        BeamsMod.registerContent();
        PortRegistries.register(BuiltInRegistries.CREATIVE_MODE_TAB, "beams_tab", () ->
                CreativeModeTab.builder()
                        .title(Component.translatable("itemGroup.beams"))
                        .icon(() -> new ItemStack(BeamsItems.getBeamItem(new BeamMaterial("oak", false))))
                        .displayItems((params, output) -> BeamsItems.addToCreativeTab(output))
                        .build());
        var bus = FMLJavaModLoadingContext.get().getModEventBus();
        PortRegistries.attach(bus);
        bus.addListener(BeamsForge::setup);
        if (BeamsMod.isLoaded("everycomp")) BeamsEveryCompatModule.registerIfPresent();
        PortNetwork.register();
        MinecraftForge.EVENT_BUS.addListener(BeamsForge::onBreak);
        MinecraftForge.EVENT_BUS.addListener(BeamsForge::onPlayerTick);
        MinecraftForge.EVENT_BUS.addListener(BeamsForge::onLogout);
    }

    private static void setup(FMLCommonSetupEvent event) {
        if (BeamsMod.isLoaded("create")) {
            event.enqueueWork(com.syl.beams.compat.create.CreateCompatLoader::init);
        }
    }

    private static void onBreak(BlockEvent.BreakEvent event) {
        if (event.getState().getBlock() instanceof BeamAnchorBlock && event.getPlayer() instanceof ServerPlayer player
                && event.getLevel() instanceof ServerLevel level
                && BeamBreakHandler.breakOneLinkAt(player, level, event.getPos()) != BeamBreakHandler.Outcome.NOT_APPLICABLE) {
            event.setCanceled(true);
        }
    }

    private static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase == TickEvent.Phase.END && event.player instanceof ServerPlayer player) {
            BeamHeldItemWatcher.checkHeldItem(player);
        }
    }

    private static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) BeamRuntime.onLogout(player);
    }
}
