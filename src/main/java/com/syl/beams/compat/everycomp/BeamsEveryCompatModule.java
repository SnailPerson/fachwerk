package com.syl.beams.compat.everycomp;

import com.syl.beams.BeamsMod;
import com.syl.beams.items.BeamItem;
import com.syl.beams.registry.BeamsItems;
import com.syl.beams.registry.BeamsWoodTypeRegistry;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import net.mehvahdjukaar.every_compat.EveryCompat;
import net.mehvahdjukaar.every_compat.api.EveryCompatAPI;
import net.mehvahdjukaar.every_compat.api.ItemOnlyEntrySet;
import net.mehvahdjukaar.every_compat.api.SimpleModule;
import net.mehvahdjukaar.moonlight.api.events.AfterLanguageLoadEvent;
import net.mehvahdjukaar.moonlight.api.resources.RPUtils;
import net.mehvahdjukaar.moonlight.api.resources.pack.ResourceGenTask;
import net.mehvahdjukaar.moonlight.api.set.BlockType;
import net.mehvahdjukaar.moonlight.api.set.wood.VanillaWoodTypes;
import net.mehvahdjukaar.moonlight.api.set.wood.WoodType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.item.Item;

import java.io.FileNotFoundException;
import java.util.function.Consumer;

public final class BeamsEveryCompatModule extends SimpleModule {

    private final ItemOnlyEntrySet<WoodType, BeamItem> beamItems;

    public BeamsEveryCompatModule() {

        super(BeamsMod.MOD_ID, "bm", EveryCompat.MOD_ID);

        beamItems = ItemOnlyEntrySet.builder(WoodType.class, "", "beam",
                        () -> (BeamItem) BeamsItems.getOakBeamItem(),
                        () -> VanillaWoodTypes.OAK,
                        woodType -> new BeamItem(new Item.Properties().stacksTo(64), woodType.getId().toString()))

                .setTab(() -> net.minecraft.core.registries.BuiltInRegistries.CREATIVE_MODE_TAB
                        .get(net.minecraft.world.item.CreativeModeTabs.BUILDING_BLOCKS))

                .addTag(ResourceLocation.fromNamespaceAndPath(BeamsMod.MOD_ID, "beams"),
                        net.minecraft.core.registries.Registries.ITEM)

                .addRecipe(ResourceLocation.fromNamespaceAndPath(BeamsMod.MOD_ID, "beam_oak"))

                .build();
        this.addEntry(beamItems);
    }

    @Override
    public boolean isEntryAlreadyRegistered(String entrySetId, ResourceLocation blockId, BlockType blockType, net.minecraft.core.Registry<?> registry) {
        if (blockType.isVanilla()) return true;
        return super.isEntryAlreadyRegistered(entrySetId, blockId, blockType, registry);
    }

    @Override
    public void addTranslations(net.mehvahdjukaar.every_compat.dynamicpack.ClientDynamicResourcesHandler handler,
                                AfterLanguageLoadEvent lang) {
        for (var entry : beamItems.items.entrySet()) {
            WoodType woodType = entry.getKey();
            BeamItem item = entry.getValue();
            lang.addEntry(item.getDescriptionId(), woodType.getReadableName() + " Beam");
        }
    }

    @Override
    public void onModSetup() {
        super.onModSetup();
        for (var entry : beamItems.items.entrySet()) {
            WoodType woodType = entry.getKey();
            BeamItem item = entry.getValue();

            ResourceLocation planksId = BuiltInRegistries.BLOCK.getKey(woodType.planks);
            ResourceLocation planksTexture = ResourceLocation.fromNamespaceAndPath(
                    planksId.getNamespace(), "block/" + planksId.getPath());

            BeamsWoodTypeRegistry.register(woodType.getId().toString(), item, planksTexture);
        }
    }

    @Override
    public void addDynamicClientResources(Consumer<ResourceGenTask> executor) {
        executor.accept((manager, sink) -> {
            for (var entry : beamItems.items.entrySet()) {
                WoodType woodType = entry.getKey();
                BeamItem item = entry.getValue();

                ResourceLocation texture = resolvePlanksTexture(manager, woodType);

                BeamsWoodTypeRegistry.registerResolved(woodType.getId().toString(), item, texture);

                ResourceLocation itemId = BuiltInRegistries.ITEM.getKey(item);
                ResourceLocation modelId = ResourceLocation.fromNamespaceAndPath(
                        itemId.getNamespace(), itemId.getPath());

                sink.addItemModel(modelId, beamItemModel(texture));
            }
        });
    }

    private static ResourceLocation resolvePlanksTexture(ResourceManager manager, WoodType woodType) {
        ResourceLocation planksId = BuiltInRegistries.BLOCK.getKey(woodType.planks);
        try {
            return RPUtils.findFirstBlockTextureLocation(manager, woodType.planks);
        } catch (FileNotFoundException e) {
            return ResourceLocation.fromNamespaceAndPath(
                    planksId.getNamespace(), "block/" + planksId.getPath());
        }
    }

    private static JsonElement beamItemModel(ResourceLocation planksTexture) {
        String json = """
                {
                  "format_version": "1.21.11",
                  "credit": "Made with Blockbench",
                  "parent": "block/block",
                  "textures": { "1": "%s" },
                  "elements": [
                    {
                      "from": [6, 6, 0],
                      "to": [10, 10, 16],
                      "rotation": {"angle": 0, "axis": "y", "origin": [6, 6, 0]},
                      "faces": {
                        "north": {"uv": [0, 0, 4, 4], "texture": "#1"},
                        "east": {"uv": [0, 0, 16, 4], "texture": "#1"},
                        "south": {"uv": [0, 0, 4, 4], "texture": "#1"},
                        "west": {"uv": [0, 0, 16, 4], "texture": "#1"},
                        "up": {"uv": [0, 0, 16, 4], "rotation": 90, "texture": "#1"},
                        "down": {"uv": [0, 0, 16, 4], "rotation": 90, "texture": "#1"}
                      }
                    }
                  ],
                  "display": {
                    "gui": {
                      "rotation": [30, 135, 0],
                      "scale": [0.625, 0.625, 0.625]
                    },
                    "fixed": {
                      "rotation": [0, 90, 0],
                      "scale": [0.5, 0.5, 0.5]
                    }
                  }
                }
                """.formatted(planksTexture.toString());
        return JsonParser.parseString(json);
    }

    @Override
    public int bloatAmount() {
        return beamItems.items.size();
    }

    @Override
    public void registerItemsToExistingTabs(net.mehvahdjukaar.moonlight.api.platform.RegHelper.ItemToTabEvent event) {

    }

    public static void registerIfPresent() {
        if (net.neoforged.fml.ModList.get().isLoaded("everycomp")) {
            EveryCompatAPI.registerModule(new BeamsEveryCompatModule());
        }
    }
}