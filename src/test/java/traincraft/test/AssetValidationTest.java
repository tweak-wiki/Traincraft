package traincraft.test;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

/**
 * Layer 0: asset/data validation without booting the game.
 * Derives registered ids from the registration sources, then asserts every
 * id resolves in lang, models, blockstates, and recipes.
 */
public class AssetValidationTest {
    private static final Path ROOT = Paths.get("").toAbsolutePath();
    private static final Path JAVA = ROOT.resolve("src/main/java/traincraft");
    private static final Path RES = ROOT.resolve("src/main/resources");
    private static final Path ASSETS = RES.resolve("assets/traincraft");
    private static final Path DATA = RES.resolve("data/traincraft");

    private record Reg(String type, String id) {}
    private static final Pattern DIRECT = Pattern.compile("\\bregister\\(\"([a-z0-9_]+)\"");
    private static final Pattern SIMPLE = Pattern.compile("\\bregisterSimpleItem\\(\"([a-z0-9_]+)\"\\)");
    private static final Pattern BLOCK_ITEM = Pattern.compile("\\bregisterBlockItem\\(TCBlocks\\.(\\w+)\\)");

    /** All registrations scraped from sources. Block items are tracked separately (block lang key covers them). */
    private static Set<Reg> registrations() throws IOException {
        Set<Reg> out = new LinkedHashSet<>();
        scan(JAVA.resolve("blocks/TCBlocks.java"), DIRECT, "block", out);
        scan(JAVA.resolve("items/TCItems.java"), DIRECT, "item", out);
        scan(JAVA.resolve("items/TCItems.java"), SIMPLE, "item", out);
        scan(JAVA.resolve("entity/TCEntities.java"), DIRECT, "entity", out);
        scan(JAVA.resolve("items/armor/TCArmor.java"), DIRECT, "item", out);
        scan(JAVA.resolve("liquids/TCLiquids.java"), DIRECT, "fluid", out);
        return out;
    }

    private static Set<String> blockItemIds() throws IOException {
        Set<String> out = new LinkedHashSet<>();
        Matcher m = BLOCK_ITEM.matcher(Files.readString(JAVA.resolve("items/TCItems.java")));
        while (m.find()) {
            out.add(m.group(1).toLowerCase(Locale.ROOT));
        }
        return out;
    }

    private static void scan(Path file, Pattern pattern, String type, Set<Reg> out) throws IOException {
        Matcher m = pattern.matcher(Files.readString(file));
        while (m.find()) {
            out.add(new Reg(type, m.group(1)));
        }
    }

    private static JsonObject lang() throws IOException {
        return JsonParser.parseString(Files.readString(ASSETS.resolve("lang/en_us.json"))).getAsJsonObject();
    }

    @Test
    void langKeysPresent() throws IOException {
        Set<String> blockItems = blockItemIds();
        JsonObject keys = lang();
        List<String> missing = new ArrayList<>();
        for (Reg r : registrations()) {
            String key = switch (r.type()) {
                case "block" -> "block.traincraft." + r.id();
                case "entity" -> "entity.traincraft." + r.id();
                case "fluid" -> r.id().endsWith("_flowing") ? null : "fluid_type.traincraft." + r.id();
                default -> blockItems.contains(r.id()) ? null : "item.traincraft." + r.id();
            };
            if (key != null && !keys.has(key)) {
                missing.add(key);
            }
        }
        assertTrue(missing.isEmpty(), "missing lang keys: " + missing);
    }

    @Test
    void blockstatesExist() throws IOException {
        List<String> missing = new ArrayList<>();
        for (Reg r : registrations()) {
            if (r.type().equals("block") && !Files.exists(ASSETS.resolve("blockstates/" + r.id() + ".json"))) {
                missing.add(r.id());
            }
        }
        assertTrue(missing.isEmpty(), "missing blockstates: " + missing);
    }

    @Test
    void blockstateModelsResolve() throws IOException {
        Pattern model = Pattern.compile("\"model\"\\s*:\\s*\"([a-z0-9_]+):([a-z0-9_/.-]+)\"");
        List<String> missing = new ArrayList<>();
        try (Stream<Path> states = Files.list(ASSETS.resolve("blockstates"))) {
            for (Path state : states.filter(p -> p.toString().endsWith(".json")).toList()) {
                Matcher m = model.matcher(Files.readString(state));
                while (m.find()) {
                    if (m.group(1).equals("traincraft")
                        && !Files.exists(ASSETS.resolve("models/" + m.group(2) + ".json"))) {
                        missing.add(state.getFileName() + " -> " + m.group(2));
                    }
                }
            }
        }
        assertTrue(missing.isEmpty(), "dangling blockstate models: " + missing);
    }

    @Test
    void resourcePathsValid() throws IOException {
        // 1.21.1 pack validation rejects uppercase/space paths outright;
        // every asset file and every traincraft: reference must be lowercase.
        Pattern valid = Pattern.compile("[a-z0-9/._-]+");
        List<String> bad = new ArrayList<>();
        try (Stream<Path> files = Files.walk(ASSETS)) {
            for (Path f : files.filter(Files::isRegularFile).toList()) {
                String rel = ASSETS.relativize(f).toString().replace('\\', '/');
                if (!valid.matcher(rel).matches()) {
                    bad.add(rel);
                }
            }
        }
        Pattern ref = Pattern.compile("\"traincraft:([^\"]+)\"");
        try (Stream<Path> files = Files.walk(ASSETS)) {
            for (Path f : files.filter(p -> p.toString().endsWith(".json")).toList()) {
                Matcher m = ref.matcher(Files.readString(f));
                while (m.find()) {
                    if (!valid.matcher(m.group(1)).matches()) {
                        bad.add(f.getFileName() + " -> traincraft:" + m.group(1));
                    }
                }
            }
        }
        assertTrue(bad.isEmpty(), "invalid resource paths: " + bad);
    }

    @Test
    void payloadsRegistered() throws IOException {
        // Every payload constructed for sendToServer must have a matching
        // playToServer registration in TCPackets, or NeoForge cannot
        // dispatch it and the feature silently does nothing in-game
        // (direct setX calls in GameTests cannot see this).
        Pattern sent = Pattern.compile("new (?:[a-zA-Z0-9_.]*\\.)?([A-Za-z]+Payload)\\s*\\(");
        Pattern registered = Pattern.compile("playToServer\\(([A-Za-z]+Payload)\\.TYPE");
        Set<String> sentPayloads = new LinkedHashSet<>();
        try (Stream<Path> files = Files.walk(JAVA)) {
            for (Path f : files.filter(p -> p.toString().endsWith(".java")).toList()) {
                Matcher m = sent.matcher(Files.readString(f));
                while (m.find()) {
                    sentPayloads.add(m.group(1));
                }
            }
        }
        Set<String> registeredPayloads = new LinkedHashSet<>();
        Matcher r = registered.matcher(
                Files.readString(JAVA.resolve("network/TCPackets.java")));
        while (r.find()) {
            registeredPayloads.add(r.group(1));
        }
        sentPayloads.removeAll(registeredPayloads);
        assertTrue(sentPayloads.isEmpty(), "unregistered payloads: " + sentPayloads);
    }

    @Test
    void itemModelsExist() throws IOException {
        Set<String> ids = new LinkedHashSet<>(blockItemIds());
        for (Reg r : registrations()) {
            if (r.type().equals("item")) {
                ids.add(r.id());
            }
        }
        List<String> missing = new ArrayList<>();
        for (String id : ids) {
            if (!Files.exists(ASSETS.resolve("models/item/" + id + ".json"))) {
                missing.add(id);
            }
        }
        assertTrue(missing.isEmpty(), "missing item models: " + missing);
    }

    @Test
    void recipesValid() throws IOException {
        Set<String> known = new LinkedHashSet<>();
        for (Reg r : registrations()) {
            known.add("traincraft:" + r.id());
        }
        Pattern ref = Pattern.compile("\"(?:item|id)\"\\s*:\\s*\"((?:minecraft|traincraft):[a-z0-9_./-]+)\"");
        Pattern tag = Pattern.compile("\"tag\"\\s*:\\s*\"([a-z0-9_]+:[a-z0-9_./-]+)\"");
        Pattern type = Pattern.compile("\"type\"\\s*:\\s*\"traincraft:([a-z0-9_]+)\"");
        String recipeTypes = Files.readString(JAVA.resolve("recipe/TCRecipes.java"));
        List<String> problems = new ArrayList<>();
        try (Stream<Path> recipes = Files.walk(DATA.resolve("recipe"))) {
            for (Path recipe : recipes.filter(p -> p.toString().endsWith(".json")).toList()) {
                String json;
                try {
                    json = Files.readString(recipe);
                    JsonParser.parseString(json);
                } catch (Exception e) {
                    problems.add(recipe.getFileName() + " unparseable: " + e.getMessage());
                    continue;
                }
                Matcher m = ref.matcher(json);
                while (m.find()) {
                    String id = m.group(1);
                    if (id.startsWith("traincraft:") && !known.contains(id)) {
                        problems.add(recipe.getFileName() + " unknown id " + id);
                    }
                }
                Matcher t = tag.matcher(json);
                while (t.find()) {
                    if (!tagExists(t.group(1))) {
                        problems.add(recipe.getFileName() + " missing tag " + t.group(1));
                    }
                }
                Matcher ty = type.matcher(stripConditions(json));
                while (ty.find()) {
                    if (!recipeTypes.contains("\"" + ty.group(1) + "\"")) {
                        problems.add(recipe.getFileName() + " unknown recipe type " + ty.group(1));
                    }
                }
            }
        }
        assertTrue(problems.isEmpty(), "recipe problems: " + problems);
    }

    /** Remove neoforge:conditions blocks so condition types are not mistaken for recipe types. */
    private static String stripConditions(String json) {
        StringBuilder out = new StringBuilder(json);
        int start = out.indexOf("\"neoforge:conditions\"");
        while (start >= 0) {
            int open = out.indexOf("[", start);
            int depth = 0;
            int end = open;
            for (; end < out.length(); end++) {
                char c = out.charAt(end);
                if (c == '[') depth++;
                if (c == ']') depth--;
                if (depth == 0) break;
            }
            out.delete(start, end + 1);
            start = out.indexOf("\"neoforge:conditions\"");
        }
        return out.toString();
    }

    private static boolean tagExists(String tag) {
        // Vanilla tags are Minecraft's contract; only mod tags need local definitions.
        if (tag.startsWith("minecraft:")) return true;
        String[] parts = tag.split(":", 2);
        String path = parts[1] + ".json";
        return Files.exists(RES.resolve("data/" + parts[0] + "/tags/item/" + path))
            || Files.exists(RES.resolve("data/" + parts[0] + "/tags/items/" + path))
            || Files.exists(RES.resolve("data/" + parts[0] + "/tags/block/" + path))
            || Files.exists(RES.resolve("data/" + parts[0] + "/tags/blocks/" + path));
    }

    @Test
    void modsTomlValid() throws IOException {
        String toml = Files.readString(RES.resolve("META-INF/neoforge.mods.toml"));
        assertTrue(!toml.contains("mandatory"), "legacy mandatory= syntax");
        String props = Files.readString(ROOT.resolve("gradle.properties"));
        String modVersion = Pattern.compile("(?m)^modVersion=(.+)$").matcher(props).results()
            .findFirst().orElseThrow().group(1).trim();
        assertTrue(toml.contains("version=\"" + modVersion + "\"") || toml.contains("version=\"${modVersion}\""),
            "mods.toml version must match gradle.properties (" + modVersion + ")");
        assertTrue(toml.contains("modId=\"jei\"") && toml.contains("type=\"optional\""),
            "JEI must be declared as an optional dependency");
    }

    @Test
    void lootTablesExist() throws IOException {
        // Curved rail is tool-placed/removed by design; liquids are retrieved by bucket/canister
        // (vanilla fluid pattern) — everything else must drop.
        Set<String> noLoot = Set.of("curved_rail", "oil", "refined_fuel", "diesel");
        List<String> missing = new ArrayList<>();
        for (Reg r : registrations()) {
            if (r.type().equals("block") && !noLoot.contains(r.id())
                && !Files.exists(DATA.resolve("loot_table/blocks/" + r.id() + ".json"))) {
                missing.add(r.id());
            }
        }
        assertTrue(missing.isEmpty(), "missing loot tables: " + missing);
    }

    @Test
    void worldgenPresent() throws IOException {
        for (String ore : List.of("copper_ore", "petrol_ore", "oil_sand")) {
            Path configured = DATA.resolve("worldgen/configured_feature/" + ore + ".json");
            Path placed = DATA.resolve("worldgen/placed_feature/" + ore + ".json");
            assertTrue(Files.exists(configured), "missing configured feature: " + ore);
            assertTrue(Files.exists(placed), "missing placed feature: " + ore);
            JsonParser.parseString(Files.readString(configured));
            JsonParser.parseString(Files.readString(placed));
        }
        Path modifier = RES.resolve("data/traincraft/neoforge/biome_modifier/ores.json");
        assertTrue(Files.exists(modifier), "missing ore biome modifier");
        JsonParser.parseString(Files.readString(modifier));
    }

    @Test
    void manifestMapped() throws IOException {
        Pattern row = Pattern.compile("`(block|item|entity|fluid|behavior|parity):[^`]+`");
        List<String> unmapped = new ArrayList<>();
        for (String line : Files.readAllLines(ROOT.resolve("docs/COMPLETION.md"))) {
            if (row.matcher(line).find() && !line.contains("test:")) {
                unmapped.add(line.trim());
            }
        }
        assertTrue(unmapped.isEmpty(), "manifest rows without test links: " + unmapped);
    }

    @Test
    void stockSliceComplete() throws IOException {
        // Every catalogue stock: baked model, skins, recipe, lang, egg model.
        var manifest = JsonParser.parseString(Files.readString(ROOT.resolve("tools/stock_manifest.json"))).getAsJsonObject();
        var lang = JsonParser.parseString(Files.readString(ASSETS.resolve("lang/en_us.json"))).getAsJsonObject();
        List<String> missing = new ArrayList<>();
        for (String eid : manifest.keySet()) {
            var entry = manifest.getAsJsonObject(eid);
            Path tmt = ASSETS.resolve(entry.get("tmt").getAsString());
            if (!Files.exists(tmt)) {
                missing.add(eid + ": no tmt");
                continue;
            }
            var groups = JsonParser.parseString(Files.readString(tmt)).getAsJsonObject().getAsJsonArray("groups");
            int quads = 0;
            for (var g : groups) {
                var go = g.getAsJsonObject();
                String tex = go.has("texture") && !go.get("texture").isJsonNull() ? go.get("texture").getAsString() : null;
                if (tex != null && !Files.exists(ASSETS.resolve(tex))) missing.add(eid + ": no group tex " + tex);
                for (var p : go.getAsJsonArray("parts")) {
                    quads += p.getAsJsonObject().getAsJsonArray("quads").size();
                }
            }
            if (quads == 0) missing.add(eid + ": empty tmt");
            for (var s : entry.getAsJsonArray("skins")) {
                if (!Files.exists(ASSETS.resolve("textures/trains/" + s.getAsString()))) missing.add(eid + ": no skin " + s);
            }
            Path recipe = DATA.resolve("recipe/" + eid + ".json");
            if (!Files.exists(recipe)) missing.add(eid + ": no recipe");
            else JsonParser.parseString(Files.readString(recipe));
            if (!lang.has("entity.traincraft." + eid)) missing.add(eid + ": no entity lang");
            if (!lang.has("item.traincraft." + eid + "_spawn_egg")) missing.add(eid + ": no egg lang");
            if (!Files.exists(ASSETS.resolve("models/item/" + eid + "_spawn_egg.json"))) missing.add(eid + ": no egg model");
        }
        assertTrue(missing.isEmpty(), "incomplete stock slices: " + missing);
    }

    @Test
    void manifestCoversStock() throws IOException {
        // Every COMPLETION entity row is generated catalogue stock or the hand-built bogie.
        var manifest = JsonParser.parseString(Files.readString(ROOT.resolve("tools/stock_manifest.json"))).getAsJsonObject();
        Pattern row = Pattern.compile("`entity:traincraft:([a-z0-9_]+)`");
        List<String> uncovered = new ArrayList<>();
        java.util.Set<String> rows = new java.util.HashSet<>();
        for (String line : Files.readAllLines(ROOT.resolve("docs/COMPLETION.md"))) {
            var m = row.matcher(line);
            if (m.find()) {
                rows.add(m.group(1));
                if (!manifest.has(m.group(1)) && !m.group(1).equals("bogie")) {
                    uncovered.add(m.group(1));
                }
            }
        }
        for (String eid : manifest.keySet()) {
            if (!rows.contains(eid)) uncovered.add("manifest:" + eid);
        }
        assertTrue(uncovered.isEmpty(), "manifest rows without generated stock: " + uncovered);
    }

    @Test
    void advancementsValid() throws IOException {
        // 37 files, parents resolve, titles in lang, item ids have models.
        Path dir = DATA.resolve("advancement");
        List<Path> files;
        try (Stream<Path> s = Files.list(dir)) {
            files = s.filter(p -> p.toString().endsWith(".json")).toList();
        }
        assertTrue(files.size() == 37, "expected 37 advancements, found " + files.size());
        var lang = JsonParser.parseString(Files.readString(ASSETS.resolve("lang/en_us.json"))).getAsJsonObject();
        Set<String> keys = new LinkedHashSet<>();
        for (Path p : files) keys.add(p.getFileName().toString().replace(".json", ""));
        List<String> bad = new ArrayList<>();
        for (Path p : files) {
            String key = p.getFileName().toString().replace(".json", "");
            JsonObject adv;
            try {
                adv = JsonParser.parseString(Files.readString(p)).getAsJsonObject();
            } catch (Exception e) {
                bad.add(key + ": bad json");
                continue;
            }
            if (adv.has("parent")) {
                String parent = adv.get("parent").getAsString();
                if (!parent.startsWith("traincraft:") || !keys.contains(parent.substring(11))) {
                    bad.add(key + ": bad parent " + parent);
                }
            }
            if (!lang.has("advancement.traincraft." + key)
                    || !lang.has("advancement.traincraft." + key + ".desc")) {
                bad.add(key + ": lang missing");
            }
            for (String id : itemIdsIn(adv)) {
                if (!id.startsWith("traincraft:")) continue;
                String path = id.substring(11);
                if (!knownIds().contains(id)) bad.add(key + ": unregistered " + id);
                if (!Files.exists(ASSETS.resolve("models/item/" + path + ".json"))) {
                    bad.add(key + ": no model for " + id);
                }
            }
        }
        assertTrue(bad.isEmpty(), "advancement problems: " + bad);
    }

    private static Set<String> knownIds() throws IOException {
        Set<String> ids = new LinkedHashSet<>();
        for (Reg r : registrations()) ids.add("traincraft:" + r.id());
        return ids;
    }


    private static List<String> itemIdsIn(JsonObject adv) {
        List<String> ids = new ArrayList<>();
        if (adv.has("display")) {
            var icon = adv.getAsJsonObject("display").getAsJsonObject("icon");
            if (icon != null && icon.has("id")) ids.add(icon.get("id").getAsString());
        }
        if (adv.has("criteria")) {
            var criteria = adv.getAsJsonObject("criteria");
            for (String name : criteria.keySet()) {
                var crit = criteria.getAsJsonObject(name);
                if (crit.has("conditions") && crit.getAsJsonObject("conditions").has("item")) {
                    var items = crit.getAsJsonObject("conditions").getAsJsonObject("item");
                    if (items.has("items")) {
                        for (var e : items.getAsJsonArray("items")) ids.add(e.getAsString());
                    }
                }
            }
        }
        return ids;
    }

    @Test
    void soundsValid() throws IOException {
        // 34 events, every file exists, every event registered, table refs resolve.
        var sounds = JsonParser.parseString(Files.readString(ASSETS.resolve("sounds.json")))
                .getAsJsonObject();
        assertTrue(sounds.size() == 34, "expected 34 sound events, found " + sounds.size());
        String reg = Files.readString(JAVA.resolve("sound/TCSounds.java"));
        List<String> bad = new ArrayList<>();
        for (String event : sounds.keySet()) {
            var spec = sounds.getAsJsonObject(event).getAsJsonArray("sounds")
                    .get(0).getAsJsonObject();
            String name = spec.get("name").getAsString();
            if (!name.startsWith("traincraft:")) {
                bad.add(event + ": bad name " + name);
                continue;
            }
            // Resolve exactly as the runtime does: assets/traincraft/<path>.ogg.
            if (!Files.exists(ASSETS.resolve(name.substring(11) + ".ogg"))) {
                bad.add(event + ": missing ogg");
            }
            if (!reg.contains("SOUNDS.register(\"" + event + "\"")) {
                bad.add(event + ": unregistered");
            }
        }
        Set<String> consts = new LinkedHashSet<>();
        Matcher cm = Pattern.compile("public static final DeferredHolder<SoundEvent, SoundEvent> (\\w+)")
                .matcher(reg);
        while (cm.find()) consts.add(cm.group(1));
        String table = Files.readString(JAVA.resolve("sound/TCSoundTable.java"));
        Matcher tm = Pattern.compile("(\\w+)\\.get\\(\\)").matcher(table);
        while (tm.find()) {
            if (!consts.contains(tm.group(1))) bad.add("table: unknown " + tm.group(1));
        }
        assertTrue(bad.isEmpty(), "sound problems: " + bad);
    }
}
