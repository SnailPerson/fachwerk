package com.syl.fachwerk.compat.everycomp;

import com.syl.fachwerk.FachwerkMod;
import com.syl.fachwerk.items.BeamItem;
import com.syl.fachwerk.items.BeamMaterial;
import com.syl.fachwerk.recipe.BeamCarvingRecipe;
import com.syl.fachwerk.registry.FachwerkItems;
import com.syl.fachwerk.registry.FachwerkWoodTypeRegistry;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.mehvahdjukaar.every_compat.EveryCompat;
import net.mehvahdjukaar.every_compat.api.EveryCompatAPI;
import net.mehvahdjukaar.every_compat.api.ItemOnlyEntrySet;
import net.mehvahdjukaar.every_compat.api.SimpleModule;
import net.mehvahdjukaar.moonlight.api.events.AfterLanguageLoadEvent;
import net.mehvahdjukaar.moonlight.api.resources.RPUtils;
import net.mehvahdjukaar.moonlight.api.resources.ResType;
import net.mehvahdjukaar.moonlight.api.resources.pack.ResourceGenTask;
import net.mehvahdjukaar.moonlight.api.set.BlockType;
import net.mehvahdjukaar.moonlight.api.set.wood.VanillaWoodTypes;
import net.mehvahdjukaar.moonlight.api.set.wood.WoodType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.level.block.Block;

import java.io.FileNotFoundException;
import java.util.List;
import java.util.function.Consumer;

public final class FachwerkEveryCompatModule extends SimpleModule {

    private static final TagKey<Item> COMPAT_NORMAL_BEAMS = TagKey.create(Registries.ITEM,
            ResourceLocation.tryParse(FachwerkMod.MOD_ID + ":compat_normal_beams"));

    private final ItemOnlyEntrySet<WoodType, BeamItem> beamItems;
    private final List<ItemOnlyEntrySet<WoodType, BeamItem>> logBeamSets;

    public FachwerkEveryCompatModule() {

        super(FachwerkMod.MOD_ID, "bm", EveryCompat.MOD_ID);

        beamItems = addEntry(beamEntry(false, false));
        logBeamSets = List.of(addEntry(beamEntry(true, false)), addEntry(beamEntry(true, true)));
    }

    private static ItemOnlyEntrySet<WoodType, BeamItem> beamEntry(boolean log, boolean stripped) {
        String name = stripped ? "stripped_log_beam" : log ? "log_beam" : "beam";
        var builder = ItemOnlyEntrySet.builder(WoodType.class, "", name,
                        () -> FachwerkItems.getBeamItem(new BeamMaterial("oak", log, stripped)),
                        () -> VanillaWoodTypes.OAK,
                        woodType -> new BeamItem(new Item.Properties(),
                                new BeamMaterial(woodType.getId().toString(), log, stripped)))
                .setTab(() -> BuiltInRegistries.CREATIVE_MODE_TAB.get(CreativeModeTabs.BUILDING_BLOCKS));

        if (!log) {
            builder.addTag(COMPAT_NORMAL_BEAMS, Registries.ITEM);
        }
        if (stripped) {
            builder.addCondition(wood -> wood.getChild("stripped_log") instanceof Block);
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
        for (var entry : logBeamSets) {
            entry.items.forEach((wood, item) -> lang.addEntry(item.getDescriptionId(),
                    (item.material().stripped() ? "Stripped " : "") + wood.getReadableName() + " Log Beam"));
        }
    }

    @Override
    public void onModSetup() {
        super.onModSetup();
        beamItems.items.forEach((wood, item) -> FachwerkWoodTypeRegistry.register(item, wood.planks));
        for (var entry : logBeamSets) {
            entry.items.forEach((wood, item) -> FachwerkWoodTypeRegistry.register(item, logSource(wood, item)));
        }
    }

    private static Block logSource(WoodType wood, BeamItem item) {
        return item.material().stripped() ? (Block) wood.getChild("stripped_log") : wood.log;
    }

    @Override
    public void addDynamicServerResources(Consumer<ResourceGenTask> executor) {
        super.addDynamicServerResources(executor);
        executor.accept((manager, sink) -> {
            boolean createLoaded = FachwerkMod.isLoaded("create");
            beamItems.items.forEach((woodType, item) -> {
                ResourceLocation itemId = BuiltInRegistries.ITEM.getKey(item);
                JsonObject plank = itemIngredient(woodType.planks);
                JsonObject result = result(item);
                JsonObject carving = new JsonObject();
                carving.addProperty("type", "beams:carving");
                carving.add("plank", plank);
                carving.add("result", result);
                sink.addJson(itemId, carving, ResType.RECIPES);
                if (createLoaded) {
                    JsonArray ingredients = new JsonArray();
                    ingredients.add(plank);
                    ingredients.add(tagIngredient("minecraft:axes"));
                    JsonArray results = new JsonArray();
                    results.add(result);
                    JsonObject deploying = new JsonObject();
                    deploying.addProperty("type", "create:deploying");
                    deploying.add("ingredients", ingredients);
                    deploying.add("results", results);
                    sink.addJson(itemId.withPrefix("deploying/"), deploying, ResType.RECIPES);
                }
            });
            for (var entry : logBeamSets) {
                entry.items.forEach((woodType, item) -> {
                    JsonObject keys = new JsonObject();
                    keys.add("L", itemIngredient(logSource(woodType, item)));
                    keys.add("B", tagIngredient(FachwerkItems.NORMAL_BEAMS.location().toString()));
                    JsonArray pattern = new JsonArray();
                    pattern.add("L");
                    pattern.add("B");
                    JsonObject recipe = new JsonObject();
                    recipe.addProperty("type", "minecraft:crafting_shaped");
                    recipe.addProperty("category", "building");
                    recipe.add("pattern", pattern);
                    recipe.add("key", keys);
                    recipe.add("result", result(item));
                    sink.addJson(BuiltInRegistries.ITEM.getKey(item), recipe, ResType.RECIPES);
                });
            }
        });
    }

    private static JsonObject itemIngredient(Block block) {
        JsonObject ingredient = new JsonObject();
        ingredient.addProperty("item", BuiltInRegistries.ITEM.getKey(block.asItem()).toString());
        return ingredient;
    }

    private static JsonObject tagIngredient(String tag) {
        JsonObject ingredient = new JsonObject();
        ingredient.addProperty("tag", tag);
        return ingredient;
    }

    private static JsonObject result(BeamItem item) {
        JsonObject output = new JsonObject();
        output.addProperty(BeamCarvingRecipe.RESULT_ITEM_KEY, BuiltInRegistries.ITEM.getKey(item).toString());
        output.addProperty("count", 4);
        return output;
    }

    @Override
    public void addDynamicClientResources(Consumer<ResourceGenTask> executor) {
        executor.accept((manager, sink) -> {
            beamItems.items.forEach((wood, item) -> {
                var textures = resolveTextures(manager, wood.planks, false);
                FachwerkWoodTypeRegistry.registerResolved(item, wood.planks, textures);
                sink.addItemModel(BuiltInRegistries.ITEM.getKey(item), beamItemModel(textures.side()));
            });
            for (var entry : logBeamSets) {
                entry.items.forEach((wood, item) -> {
                    Block source = logSource(wood, item);
                    var textures = resolveTextures(manager, source, true);
                    FachwerkWoodTypeRegistry.registerResolved(item, source, textures);
                    sink.addItemModel(BuiltInRegistries.ITEM.getKey(item), logBeamItemModel(textures));
                });
            }
        });
    }

    private static FachwerkWoodTypeRegistry.Textures resolveTextures(ResourceManager manager, Block block, boolean log) {
        var defaults = FachwerkWoodTypeRegistry.defaultTextures(block, log);
        ResourceLocation side;
        try {
            side = RPUtils.findFirstBlockTextureLocation(manager, block, texture -> !log || !isLogEndTexture(texture));
        } catch (FileNotFoundException e) {
            side = defaults.side();
        }
        ResourceLocation end = side;
        if (log) {
            try {
                end = RPUtils.findFirstBlockTextureLocation(manager, block, FachwerkEveryCompatModule::isLogEndTexture);
            } catch (FileNotFoundException e) {
                if (manager.getResource(defaults.end().withPath(path -> "textures/" + path + ".png")).isPresent()) {
                    end = defaults.end();
                }
            }
        }
        return new FachwerkWoodTypeRegistry.Textures(side, end);
    }

    private static boolean isLogEndTexture(String texture) {
        return texture.endsWith("_top") || texture.endsWith("_end");
    }

    private static JsonObject logBeamItemModel(FachwerkWoodTypeRegistry.Textures textures) {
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
        return beamItems.items.size() + logBeamSets.stream().mapToInt(entry -> entry.items.size()).sum();
    }

    @Override
    public void registerItemsToExistingTabs(net.mehvahdjukaar.moonlight.api.platform.RegHelper.ItemToTabEvent event) {

    }

    public static void registerIfPresent() {
        if (FachwerkMod.isLoaded("everycomp")) {
            EveryCompatAPI.registerModule(new FachwerkEveryCompatModule());
        }
    }
}
