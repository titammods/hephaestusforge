package com.titammods.datagen;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.titammods.TitamMods;
import com.titammods.registry.HephaestusFluids;
import com.titammods.titamlib.datagen.DataJson;
import com.titammods.titamlib.datagen.JsonProvider;
import net.minecraft.data.PackOutput;

import java.util.List;
import java.util.Map;

public class ModModelProvider extends JsonProvider {

    private static final String BLOCK_MODELS = "models/block";
    private static final String ITEM_MODELS = "models/item";
    private static final String BLOCKSTATES = "blockstates";
    private static final String ITEMS = "items";

    private static final Map<String, String> BLOCK_TEX = Map.ofEntries(
            Map.entry("cobalt_block",           "block/ores/cobalt_block"),
            Map.entry("raw_cobalt_block",       "block/ores/raw_cobalt_block"),
            Map.entry("steel_block",            "block/ores/steel_block"),
            Map.entry("seared_stone",           "block/smeltery/seared/stone"),
            Map.entry("seared_cobble",          "block/smeltery/seared/cobble"),
            Map.entry("seared_paver",           "block/smeltery/seared/paver"),
            Map.entry("seared_bricks",          "block/smeltery/seared/bricks"),
            Map.entry("seared_cracked_bricks",  "block/smeltery/seared/cracked_bricks"),
            Map.entry("seared_fancy_bricks",    "block/smeltery/seared/fancy_bricks"),
            Map.entry("seared_triangle_bricks", "block/smeltery/seared/triangle_bricks"),
            Map.entry("seared_creeper",         "block/smeltery/seared/creeper"),
            Map.entry("seared_road",            "block/smeltery/seared/road"),
            Map.entry("seared_small_bricks",    "block/smeltery/seared/small_bricks"),
            Map.entry("seared_square_bricks",   "block/smeltery/seared/square_bricks"),
            Map.entry("seared_tile",            "block/smeltery/seared/tile"),
            Map.entry("seared_lamp",            "block/smeltery/seared/lamp")
    );

    private static final Map<String, String> GLASS_TEX = Map.of(
            "clear_glass",         "block/smeltery/glass/clear_glass",
            "clear_stained_glass", "block/smeltery/glass/clear_stained_glass",
            "clear_tinted_glass",  "block/smeltery/glass/clear_tinted_glass",
            "seared_glass",        "block/smeltery/glass/seared_glass",
            "seared_tinted_glass", "block/smeltery/glass/seared_tinted_glass"
    );

    private static final String[] FLAT_ITEMS = {
            "raw_cobalt", "cobalt_ingot", "cobalt_nugget", "cobalt_powder",
            "raw_steel",  "steel_ingot",  "steel_nugget",  "steel_powder",
            "forge_brick",
            "blank_cast", "coin_cast", "gear_cast", "gem_cast",
            "ingot_cast", "nugget_cast", "plate_cast", "rod_cast"
    };

    private static final Map<String, String> TANK_MODELS = Map.of(
            "seared_ingot_tank", "block/smeltery/tank/ingot_tank",
            "seared_fuel_tank",  "block/smeltery/tank/fuel_tank"
    );

    private static final String[] MOD_FLUIDS = {
            "molten_cobalt", "molten_quartz", "molten_diamond",
            "molten_emerald", "molten_amethyst", "molten_blaze"
    };

    private static final String[] COMPLEX_BLOCKS = {
            "seared_melter",
            "seared_table",
            "seared_basin",
            "seared_faucet",
            "smeltery_controller",
            "seared_chute",
            "seared_drain",
            "seared_battery",
            "seared_energy_port",
    };

    private static final String[] SEARED_VARIANTS = {
            "stone", "cobble", "paver", "bricks", "cracked_bricks", "fancy_bricks",
            "triangle_bricks", "creeper", "road", "small_bricks", "square_bricks", "tile"
    };

    public ModModelProvider(PackOutput output) {
        super(output, TitamMods.MODID, "Hephaestus Models");
    }

    @Override
    protected void gather() {
        assets("atlases", "blocks", fluidAtlas());

        for (var entry : TANK_MODELS.entrySet()) {
            assets(BLOCKSTATES, entry.getKey(), tankBlockstate(entry.getValue()));
            assets(ITEMS, entry.getKey(), tankClientItem(entry.getValue()));
        }

        for (String name : COMPLEX_BLOCKS) {
            assets(ITEMS, name, DataJson.clientModel(ref("item/" + name)));
        }

        for (var e : BLOCK_TEX.entrySet()) {
            String name = e.getKey();
            assets(BLOCK_MODELS, name, DataJson.model("minecraft:block/cube_all", Map.of("all", ref(e.getValue()))));
            assets(BLOCKSTATES, name, blockstate(name));
            assets(ITEMS, name, DataJson.clientModel(ref("block/" + name)));
        }

        for (var e : GLASS_TEX.entrySet()) {
            String name = e.getKey();
            String tex = ref(e.getValue());
            JsonObject glass = DataJson.model("minecraft:block/glass", Map.of("all", tex));
            glass.addProperty("ambientocclusion", false);
            assets(BLOCK_MODELS, name, glass);
            assets(ITEM_MODELS, name, DataJson.layeredModel("minecraft:item/generated", List.of(tex)));
            assets(BLOCKSTATES, name, blockstate(name));
            assets(ITEMS, name, DataJson.clientModel(ref("item/" + name)));
        }

        for (String name : FLAT_ITEMS) {
            assets(ITEM_MODELS, name, DataJson.layeredModel("minecraft:item/generated", List.of(ref("item/" + name))));
            assets(ITEMS, name, DataJson.clientModel(ref("item/" + name)));
        }

        for (HephaestusFluids.Material mat : HephaestusFluids.Material.values()) {
            fluid("molten_" + mat.name);
        }

        for (String name : MOD_FLUIDS) {
            fluid(name);
        }

        searedLadder();

        for (String variant : SEARED_VARIANTS) {
            String tex = ref("block/smeltery/seared/" + variant);
            searedStairs("seared_" + variant + "_stairs", tex);
            searedSlab("seared_" + variant + "_slab", tex, ref("block/seared_" + variant));
            searedWall("seared_" + variant + "_wall", tex);
        }
    }

    private void fluid(String name) {
        assets(BLOCKSTATES, name + "_block", blockstate(name + "_block"));
        assets(ITEMS, name + "_bucket", fluidContainerItem(name));
    }

    private JsonObject blockstate(String name) {
        return variants(Map.of("", variant(ref("block/" + name), 0, 0, false)));
    }

    private static JsonObject variant(String model, int x, int y, boolean uvlock) {
        JsonObject json = new JsonObject();
        json.addProperty("model", model);
        if (x != 0) json.addProperty("x", x);
        if (y != 0) json.addProperty("y", y);
        if (uvlock) json.addProperty("uvlock", true);
        return json;
    }

    private static JsonObject variants(Map<String, JsonObject> entries) {
        JsonObject variants = new JsonObject();
        entries.forEach(variants::add);
        JsonObject json = new JsonObject();
        json.add("variants", variants);
        return json;
    }

    private static JsonObject fluidAtlas() {
        JsonObject dir = new JsonObject();
        dir.addProperty("type", "directory");
        dir.addProperty("source", "fluid");
        dir.addProperty("prefix", "fluid/");
        JsonArray sources = new JsonArray();
        sources.add(dir);
        JsonObject json = new JsonObject();
        json.add("sources", sources);
        return json;
    }

    private JsonObject fluidContainerItem(String fluid) {
        JsonObject model = new JsonObject();
        model.addProperty("type", "neoforge:fluid_container");
        model.addProperty("fluid", ref(fluid));
        model.addProperty("apply_fluid_luminosity", false);
        model.add("textures", DataJson.object(Map.of(
                "base", "minecraft:item/bucket",
                "fluid", "neoforge:item/mask/bucket_fluid",
                "particle", "minecraft:item/bucket")));
        JsonObject json = new JsonObject();
        json.add("model", model);
        return json;
    }

    private JsonObject tankClientItem(String modelPath) {
        String model = ref(modelPath);
        JsonObject special = DataJson.clientSpecial(model, ref("seared_tank_fluid")).getAsJsonObject("model");
        JsonObject regular = DataJson.clientModel(model).getAsJsonObject("model");
        JsonArray models = new JsonArray();
        models.add(special);
        models.add(regular);
        JsonObject composite = new JsonObject();
        composite.addProperty("type", "minecraft:composite");
        composite.add("models", models);
        JsonObject json = new JsonObject();
        json.add("model", composite);
        return json;
    }

    private JsonObject tankBlockstate(String modelPath) {
        JsonObject model = variant(ref(modelPath), 0, 0, false);
        return variants(Map.of("emits_light=false", model, "emits_light=true", model));
    }

    private void searedStairs(String name, String tex) {
        String base = ref("block/" + name);
        String inner = base + "_inner";
        String outer = base + "_outer";
        Object[][] table = {
                {"east",  "bottom", "inner_left",  inner, 0,   270, true },
                {"east",  "bottom", "inner_right", inner, 0,   0,   false},
                {"east",  "bottom", "outer_left",  outer, 0,   270, true },
                {"east",  "bottom", "outer_right", outer, 0,   0,   false},
                {"east",  "bottom", "straight",    base,  0,   0,   false},
                {"east",  "top",    "inner_left",  inner, 180, 0,   true },
                {"east",  "top",    "inner_right", inner, 180, 90,  true },
                {"east",  "top",    "outer_left",  outer, 180, 0,   true },
                {"east",  "top",    "outer_right", outer, 180, 90,  true },
                {"east",  "top",    "straight",    base,  180, 0,   true },
                {"north", "bottom", "inner_left",  inner, 0,   180, true },
                {"north", "bottom", "inner_right", inner, 0,   270, true },
                {"north", "bottom", "outer_left",  outer, 0,   180, true },
                {"north", "bottom", "outer_right", outer, 0,   270, true },
                {"north", "bottom", "straight",    base,  0,   270, true },
                {"north", "top",    "inner_left",  inner, 180, 270, true },
                {"north", "top",    "inner_right", inner, 180, 0,   true },
                {"north", "top",    "outer_left",  outer, 180, 270, true },
                {"north", "top",    "outer_right", outer, 180, 0,   true },
                {"north", "top",    "straight",    base,  180, 270, true },
                {"south", "bottom", "inner_left",  inner, 0,   0,   false},
                {"south", "bottom", "inner_right", inner, 0,   90,  false},
                {"south", "bottom", "outer_left",  outer, 0,   0,   false},
                {"south", "bottom", "outer_right", outer, 0,   90,  false},
                {"south", "bottom", "straight",    base,  0,   90,  false},
                {"south", "top",    "inner_left",  inner, 180, 90,  true },
                {"south", "top",    "inner_right", inner, 180, 180, true },
                {"south", "top",    "outer_left",  outer, 180, 90,  true },
                {"south", "top",    "outer_right", outer, 180, 180, true },
                {"south", "top",    "straight",    base,  180, 90,  true },
                {"west",  "bottom", "inner_left",  inner, 0,   90,  false},
                {"west",  "bottom", "inner_right", inner, 0,   180, true },
                {"west",  "bottom", "outer_left",  outer, 0,   90,  false},
                {"west",  "bottom", "outer_right", outer, 0,   180, true },
                {"west",  "bottom", "straight",    base,  0,   180, true },
                {"west",  "top",    "inner_left",  inner, 180, 180, true },
                {"west",  "top",    "inner_right", inner, 180, 270, true },
                {"west",  "top",    "outer_left",  outer, 180, 180, true },
                {"west",  "top",    "outer_right", outer, 180, 270, true },
                {"west",  "top",    "straight",    base,  180, 180, true },
        };
        JsonObject variants = new JsonObject();
        for (Object[] row : table) {
            variants.add("facing=" + row[0] + ",half=" + row[1] + ",shape=" + row[2],
                    variant((String) row[3], (int) row[4], (int) row[5], (boolean) row[6]));
        }
        JsonObject blockstate = new JsonObject();
        blockstate.add("variants", variants);

        Map<String, String> textures = Map.of("bottom", tex, "top", tex, "side", tex);
        assets(BLOCKSTATES, name, blockstate);
        assets(BLOCK_MODELS, name, DataJson.model("minecraft:block/stairs", textures));
        assets(BLOCK_MODELS, name + "_inner", DataJson.model("minecraft:block/inner_stairs", textures));
        assets(BLOCK_MODELS, name + "_outer", DataJson.model("minecraft:block/outer_stairs", textures));
        assets(ITEMS, name, DataJson.clientModel(ref("block/" + name)));
    }

    private void searedSlab(String name, String tex, String fullBlock) {
        Map<String, String> textures = Map.of("bottom", tex, "top", tex, "side", tex);
        assets(BLOCKSTATES, name, variants(Map.of(
                "type=bottom", variant(ref("block/" + name), 0, 0, false),
                "type=top", variant(ref("block/" + name + "_top"), 0, 0, false),
                "type=double", variant(fullBlock, 0, 0, false))));
        assets(BLOCK_MODELS, name, DataJson.model("minecraft:block/slab", textures));
        assets(BLOCK_MODELS, name + "_top", DataJson.model("minecraft:block/slab_top", textures));
        assets(ITEMS, name, DataJson.clientModel(ref("block/" + name)));
    }

    private void searedWall(String name, String tex) {
        JsonArray multipart = new JsonArray();
        JsonObject post = new JsonObject();
        post.add("apply", variant(ref("block/" + name + "_post"), 0, 0, false));
        multipart.add(post);
        String[] sides = {"north", "east", "south", "west"};
        for (int i = 0; i < sides.length; i++) {
            multipart.add(wallPart(sides[i], "low", ref("block/" + name + "_side"), i * 90));
            multipart.add(wallPart(sides[i], "tall", ref("block/" + name + "_side_tall"), i * 90));
        }
        JsonObject blockstate = new JsonObject();
        blockstate.add("multipart", multipart);

        Map<String, String> textures = Map.of("wall", tex);
        assets(BLOCKSTATES, name, blockstate);
        assets(BLOCK_MODELS, name + "_post", DataJson.model("minecraft:block/template_wall_post", textures));
        assets(BLOCK_MODELS, name + "_side", DataJson.model("minecraft:block/template_wall_side", textures));
        assets(BLOCK_MODELS, name + "_side_tall", DataJson.model("minecraft:block/template_wall_side_tall", textures));
        assets(BLOCK_MODELS, name + "_inventory", DataJson.model("minecraft:block/wall_inventory", textures));
        assets(ITEMS, name, DataJson.clientModel(ref("block/" + name + "_inventory")));
    }

    private static JsonObject wallPart(String side, String height, String model, int y) {
        JsonObject when = new JsonObject();
        when.addProperty(side, height);
        JsonObject part = new JsonObject();
        part.add("when", when);
        part.add("apply", variant(model, 0, y, true));
        return part;
    }

    private void searedLadder() {
        Map<String, String> textures = Map.of(
                "top", ref("block/smeltery/seared/fancy_bricks"),
                "side", ref("block/smeltery/seared/ladder"),
                "bottom", ref("block/smeltery/seared/ladder"));

        JsonObject variants = new JsonObject();
        String[] dirs = {"north", "east", "south", "west"};
        for (int i = 0; i < dirs.length; i++) {
            for (boolean bottom : new boolean[]{true, false}) {
                variants.add("bottom=" + bottom + ",facing=" + dirs[i],
                        variant(ref(bottom ? "block/seared_ladder_base" : "block/seared_ladder"), 0, i * 90, false));
            }
        }
        JsonObject blockstate = new JsonObject();
        blockstate.add("variants", variants);

        assets(BLOCKSTATES, "seared_ladder", blockstate);
        assets(BLOCK_MODELS, "seared_ladder", DataJson.model(ref("block/template/ladder"), textures));
        assets(BLOCK_MODELS, "seared_ladder_base", DataJson.model(ref("block/template/ladder_base"), textures));
        assets(ITEMS, "seared_ladder", DataJson.clientModel(ref("block/seared_ladder")));
    }
}
