package com.syl.fachwerk;

import com.syl.fachwerk.attachment.FachwerkAttachments;
import com.syl.fachwerk.compat.everycomp.EveryCompatLoader;
import com.syl.fachwerk.compat.create.CreateCompat;
import com.syl.fachwerk.network.FachwerkNetworking;
import com.syl.fachwerk.platform.BeamRecipes;
import com.syl.fachwerk.registry.FachwerkBlockEntities;
import com.syl.fachwerk.registry.FachwerkBlocks;
import com.syl.fachwerk.registry.FachwerkCreativeTab;
import com.syl.fachwerk.registry.FachwerkItems;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;

@Mod(FachwerkMod.MOD_ID)
public class FachwerkMod {

    public static final String MOD_ID = "fachwerk";
    // old saves use these ids so leave the content under beams
    public static final String CONTENT_NAMESPACE = "beams";

    public FachwerkMod(IEventBus modEventBus, ModContainer modContainer) {
        FachwerkBlocks.BLOCKS.register(modEventBus);
        FachwerkBlockEntities.BLOCK_ENTITIES.register(modEventBus);
        FachwerkItems.ITEMS.register(modEventBus);
        FachwerkCreativeTab.TABS.register(modEventBus);
        FachwerkAttachments.register(modEventBus);
        BeamRecipes.SERIALIZERS.register(modEventBus);

        modEventBus.addListener(FachwerkNetworking::register);
        modEventBus.addListener(FachwerkMod::commonSetup);

        modContainer.registerConfig(ModConfig.Type.CLIENT, FachwerkConfig.SPEC, "beams-client.toml");

        EveryCompatLoader.init();
    }

    public static boolean isLoaded(String modId) {
        return ModList.get().isLoaded(modId);
    }

    private static void commonSetup(FMLCommonSetupEvent event) {
        if (CreateCompat.isLoaded()) {
            com.syl.fachwerk.compat.create.CreateCompatLoader.init();
        }
    }
}
