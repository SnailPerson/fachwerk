package com.syl.beams.compat.everycomp;

import com.syl.beams.BeamsMod;
import com.syl.beams.compat.create.CreateCompat;
import com.syl.beams.compat.create.CreateCompatLoader;
import com.syl.beams.items.BeamItem;
import com.syl.beams.items.BeamMaterial;
import com.syl.beams.recipe.BeamCarvingRecipe;
import com.syl.beams.registry.BeamsItems;
import com.syl.beams.registry.BeamsWoodTypeRegistry;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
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
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.ShapedRecipePattern;
import net.minecraft.world.level.block.Block;

import java.io.FileNotFoundException;
import java.util.Map;
import java.util.function.Consumer;

public final class BeamsEveryCompatModule extends SimpleModule {

    private final ItemOnlyEntrySet<WoodType, BeamItem> beamItems;
    private final ItemOnlyEntrySet<WoodType, BeamItem> logBeamItems;

    public BeamsEveryCompatModule() {

        super(BeamsMod.MOD_ID, "bm", EveryCompat.MOD_ID);

        beamItems = addEntry(beamEntry(false));
        logBeamItems = addEntry(beamEntry(true));
    }

    private static ItemOnlyEntrySet<WoodType, BeamItem> beamEntry(boolean log) {
        var builder = ItemOnlyEntrySet.builder(WoodType.class, "", log ? "log_beam" : "beam",
                        () -> BeamsItems.getBeamItem(new BeamMaterial("oak", log)),
                        () -> VanillaWoodTypes.OAK,
                        woodType -> new BeamItem(new Item.Properties(), new BeamMaterial(woodType.getId().toString(), log)))
                .setTab(() -> BuiltInRegistries.CREATIVE_MODE_TAB.get(CreativeModeTabs.BUILDING_BLOCKS));

        if (!log) {
            builder.addTag(BeamsItems.NORMAL_BEAMS, Registries.ITEM);
        }
        return builder.build();
    }

    @Override
    public boolean isEntryAlreadyRegistered(String entrySetId, ResourceLocation blockId, BlockType blockType, net.minecraft.core.Registry<?> registry) {
        if (blockType.isVanilla()) return true;
        return super.isEntryAlreadyRegistered(entrySetId, blockId, blockType, registry);
    }

    @Override
    public void addTranslations(net.mehvahdjukaar.every_compat.dynamicpack.ClientDynamicResourcesHandler handler,
                                AfterLanguageLoadEvent lang) {
        beamItems.items.forEach((wood, item) -> lang.addEntry(item.getDescriptionId(), wood.getReadableName() + " Beam"));
        logBeamItems.items.forEach((wood, item) -> lang.addEntry(item.getDescriptionId(), wood.getReadableName() + " Log Beam"));
    }

    @Override
    public void onModSetup() {
        super.onModSetup();
        beamItems.items.forEach((wood, item) -> BeamsWoodTypeRegistry.register(item, wood.planks));
        logBeamItems.items.forEach((wood, item) -> BeamsWoodTypeRegistry.register(item, wood.log));
    }

    @Override
    public void addDynamicServerResources(Consumer<ResourceGenTask> executor) {
        super.addDynamicServerResources(executor);
        executor.accept((manager, sink) -> {
            boolean createLoaded = CreateCompat.isLoaded();
            beamItems.items.forEach((woodType, item) -> {
                ResourceLocation itemId = BuiltInRegistries.ITEM.getKey(item);
                Ingredient plank = Ingredient.of(woodType.planks);
                ItemStack beams = new ItemStack(item, 4);
                sink.addRecipe(new BeamCarvingRecipe(plank, beams), itemId);
                if (createLoaded) {
                    ResourceLocation deployingId = itemId.withPrefix("deploying/");
                    sink.addRecipe(CreateCompatLoader.deployingRecipe(deployingId, plank, beams), deployingId);
                }
            });
            logBeamItems.items.forEach((woodType, item) -> {
                var pattern = ShapedRecipePattern.of(
                        Map.of('L', Ingredient.of(woodType.log), 'B', Ingredient.of(BeamsItems.NORMAL_BEAMS)),
                        "L", "B");
                sink.addRecipe(new ShapedRecipe("", CraftingBookCategory.BUILDING, pattern, new ItemStack(item, 4)),
                        BuiltInRegistries.ITEM.getKey(item));
            });
        });
    }

    @Override
    public void addDynamicClientResources(Consumer<ResourceGenTask> executor) {
        executor.accept((manager, sink) -> {
            beamItems.items.forEach((wood, item) -> {
                var textures = resolveTextures(manager, wood.planks, false);
                BeamsWoodTypeRegistry.registerResolved(item, wood.planks, textures);
                sink.addItemModel(BuiltInRegistries.ITEM.getKey(item), beamItemModel(textures.side()));
            });
            logBeamItems.items.forEach((wood, item) -> {
                var textures = resolveTextures(manager, wood.log, true);
                BeamsWoodTypeRegistry.registerResolved(item, wood.log, textures);
                sink.addItemModel(BuiltInRegistries.ITEM.getKey(item), logBeamItemModel(textures));
            });
        });
    }

    private static BeamsWoodTypeRegistry.Textures resolveTextures(ResourceManager manager, Block block, boolean log) {
        var defaults = BeamsWoodTypeRegistry.defaultTextures(block, log);
        ResourceLocation side;
        try {
            side = RPUtils.findFirstBlockTextureLocation(manager, block, texture -> !log || !isLogEndTexture(texture));
        } catch (FileNotFoundException e) {
            side = defaults.side();
        }
        ResourceLocation end = side;
        if (log) {
            try {
                end = RPUtils.findFirstBlockTextureLocation(manager, block, BeamsEveryCompatModule::isLogEndTexture);
            } catch (FileNotFoundException e) {
                if (manager.getResource(defaults.end().withPath(path -> "textures/" + path + ".png")).isPresent()) {
                    end = defaults.end();
                }
            }
        }
        return new BeamsWoodTypeRegistry.Textures(side, end);
    }

    private static boolean isLogEndTexture(String texture) {
        return texture.endsWith("_top") || texture.endsWith("_end");
    }

    private static JsonObject logBeamItemModel(BeamsWoodTypeRegistry.Textures textures) {
        JsonObject model = new JsonObject();
        model.addProperty("parent", "beams:item/log_beam");
        JsonObject slots = new JsonObject();
        slots.addProperty("side", textures.side().toString());
        slots.addProperty("end", textures.end().toString());
        model.add("textures", slots);
        return model;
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
        return beamItems.items.size() + logBeamItems.items.size();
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
