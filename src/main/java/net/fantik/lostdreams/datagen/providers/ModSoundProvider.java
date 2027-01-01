package net.fantik.lostdreams.datagen.providers;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import net.fantik.lostdreams.LostDreams;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import org.jetbrains.annotations.NotNull;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

public class ModSoundProvider implements DataProvider {

    private final PackOutput output;
    // РєР»СЋС‡ вЂ” РёРјСЏ СЃРѕР±С‹С‚РёСЏ (Р±РµР· modid), Р·РЅР°С‡РµРЅРёРµ вЂ” СЃРїРёСЃРѕРє РїСѓС‚РµР№ Рє С„Р°Р№Р»Р°Рј
    private final Map<String, List<String>> sounds = new LinkedHashMap<>();

    public ModSoundProvider(PackOutput output) {
        this.output = output;
    }

    private void registerSounds() {
        for (String mob : List.of("sleep_paralysis", "null_sleep_paralysis", "strange_sleep_paralysis")) {
            String event = "entity." + mob + ".";
            String path = "lostdreams:entity/" + mob + "/";
            add(event + "appear", path + "appear");
            add(event + "ambient", path + "ambient1", path + "ambient2", path + "ambient3");
            add(event + "attack", path + "attack1", path + "attack2");
            add(event + "hurt", path + "hurt1", path + "hurt2");
            add(event + "death", path + "death");
            add(event + "step", path + "step1", path + "step2", path + "step3");
        }

        add("entity.lucid_stalker.hurt", "lostdreams:entity/lucid_stalker/hurt1", "lostdreams:entity/lucid_stalker/hurt2");
        add("entity.lucid_stalker.spikes", "lostdreams:entity/lucid_stalker/spikes");
        add("entity.lucid_stalker.wave", "lostdreams:entity/lucid_stalker/wave");
        add("entity.lucid_stalker.impact", "lostdreams:entity/lucid_stalker/impact");
        add("entity.lucid_stalker.death", "lostdreams:entity/lucid_stalker/death");

        // РњРѕР±: null_bug
        add("entity.null_bug.ambient", "lostdreams:entity/null_bug/ambient");
        add("entity.null_bug.hurt",    "lostdreams:entity/null_bug/hurt");
        add("entity.null_bug.death",   "lostdreams:entity/null_bug/death");

        // РњРѕР±: lucid_wisp
        add("entity.lucid_waste.ambient", "lostdreams:entity/lucid_waste/ambient");

        // Р‘Р»РѕРє: null_ground
        add("block.null_ground.break", "lostdreams:block/null_ground/break");
        add("block.null_ground.step",  "lostdreams:block/null_ground/step");
        add("block.null_ground.place", "lostdreams:block/null_ground/place");
        add("block.null_ground.hit",   "lostdreams:block/null_ground/hit");
        add("block.null_ground.fall",  "lostdreams:block/null_ground/fall");

        add("block.surreal_glowcrystal.break", "lostdreams:block/surreal_glowcrystal/break");
        add("block.surreal_glowcrystal.step", "lostdreams:block/surreal_glowcrystal/step");
        add("block.surreal_glowcrystal.place", "lostdreams:block/surreal_glowcrystal/place");
    }

    // Р”РѕР±Р°РІРёС‚СЊ СЃРѕР±С‹С‚РёРµ СЃ РѕРґРЅРёРј РёР»Рё РЅРµСЃРєРѕР»СЊРєРёРјРё Р·РІСѓРєР°РјРё
    private void add(String event, String... paths) {
        sounds.put(event, List.of(paths));
    }

    @Override
    public @NotNull CompletableFuture<?> run(@NotNull CachedOutput cache) {
        registerSounds();

        JsonObject root = new JsonObject();

        for (var entry : sounds.entrySet()) {
            JsonObject eventObj = new JsonObject();
            JsonArray array = new JsonArray();
            for (String path : entry.getValue()) {
                array.add(path);
            }
            if (entry.getKey().contains("sleep_paralysis.")) {
                eventObj.addProperty("subtitle", "subtitles.lostdreams." + entry.getKey());
            }
            eventObj.add("sounds", array);
            root.add(entry.getKey(), eventObj);
        }

        Path path = output
                .getOutputFolder(PackOutput.Target.RESOURCE_PACK)
                .resolve(LostDreams.MOD_ID)
                .resolve("sounds.json");

        return DataProvider.saveStable(cache, root, path);
    }

    @Override
    public @NotNull String getName() {
        return "LostDreams Sound Provider";
    }
}
