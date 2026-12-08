package com.syl.beams;

import com.syl.beams.attachment.BeamsAttachments;
import com.syl.beams.compat.everycomp.EveryCompatLoader;
import com.syl.beams.compat.create.CreateCompat;
import com.syl.beams.network.BeamsNetworking;
import com.syl.beams.recipe.BeamCarvingRecipe;
import com.syl.beams.registry.BeamsBlockEntities;
import com.syl.beams.registry.BeamsBlocks;
import com.syl.beams.registry.BeamsCreativeTab;
import com.syl.beams.registry.BeamsItems;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;

@Mod(BeamsMod.MOD_ID)
public class BeamsMod {

    public static final String MOD_ID = "beams";

    public BeamsMod(IEventBus modEventBus, ModContainer modContainer) {
        BeamsBlocks.BLOCKS.register(modEventBus);
        BeamsBlockEntities.BLOCK_ENTITIES.register(modEventBus);
        BeamsItems.ITEMS.register(modEventBus);
        BeamsCreativeTab.TABS.register(modEventBus);
        BeamsAttachments.register(modEventBus);
        BeamCarvingRecipe.SERIALIZERS.register(modEventBus);

        modEventBus.addListener(BeamsNetworking::register);
        modEventBus.addListener(BeamsMod::commonSetup);

        modContainer.registerConfig(ModConfig.Type.CLIENT, BeamsConfig.SPEC);

        EveryCompatLoader.init();
    }

    private static void commonSetup(FMLCommonSetupEvent event) {
        
        if (CreateCompat.isLoaded()) {
            com.syl.beams.compat.create.CreateCompatLoader.init();
        }
    }
}
