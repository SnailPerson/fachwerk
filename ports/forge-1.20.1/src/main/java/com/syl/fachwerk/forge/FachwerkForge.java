package com.syl.fachwerk.forge;

import com.syl.fachwerk.FachwerkMod;
import com.syl.fachwerk.blocks.beam.BeamAnchorBlock;
import com.syl.fachwerk.event.BeamBreakHandler;
import com.syl.fachwerk.event.BeamHeldItemWatcher;
import com.syl.fachwerk.compat.everycomp.FachwerkEveryCompatModule;
import com.syl.fachwerk.items.BeamMaterial;
import com.syl.fachwerk.network.PortNetwork;
import com.syl.fachwerk.platform.BeamRuntime;
import com.syl.fachwerk.platform.PortRegistries;
import com.syl.fachwerk.registry.FachwerkItems;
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

@Mod(FachwerkMod.MOD_ID)
public final class FachwerkForge {
    public FachwerkForge() {
        FachwerkMod.registerContent();
        PortRegistries.register(BuiltInRegistries.CREATIVE_MODE_TAB, "beams_tab", () ->
                CreativeModeTab.builder()
                        .title(Component.translatable("itemGroup.fachwerk"))
                        .icon(() -> new ItemStack(FachwerkItems.getBeamItem(new BeamMaterial("oak", false))))
                        .displayItems((params, output) -> FachwerkItems.addToCreativeTab(output))
                        .build());
        var bus = FMLJavaModLoadingContext.get().getModEventBus();
        PortRegistries.attach(bus);
        bus.addListener(FachwerkForge::setup);
        if (FachwerkMod.isLoaded("everycomp")) FachwerkEveryCompatModule.registerIfPresent();
        PortNetwork.register();
        MinecraftForge.EVENT_BUS.addListener(FachwerkForge::onBreak);
        MinecraftForge.EVENT_BUS.addListener(FachwerkForge::onPlayerTick);
        MinecraftForge.EVENT_BUS.addListener(FachwerkForge::onLogout);
    }

    private static void setup(FMLCommonSetupEvent event) {
        if (FachwerkMod.isLoaded("create")) {
            event.enqueueWork(com.syl.fachwerk.compat.create.CreateCompatLoader::init);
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
