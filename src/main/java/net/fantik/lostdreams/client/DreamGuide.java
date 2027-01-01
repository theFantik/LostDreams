package net.fantik.lostdreams.client;

import net.fantik.lostdreams.LostDreams;
import net.fantik.lostdreams.block.ModBlocks;
import net.fantik.lostdreams.item.ModItems;
import net.fantik.lostdreams.item.DreamKnowledge;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import static net.fantik.lostdreams.item.DreamKnowledge.*;

final class DreamGuide {
    record Chapter(Component name, ItemStack icon, List<Page> pages) {}
    record Page(Component title, Component text, ItemStack icon,
                @Nullable Recipe<?> recipe, @Nullable DreamRitual ritual) {}

    private final List<Page> recipes = new ArrayList<>();
    private final DreamKnowledge knowledge;
    private final List<DreamRitual> rituals;

    DreamKnowledge knowledge() {
        return knowledge;
    }

    // Keep the catalogue, in-world rituals and chapter pages in sync. JEI remains independent.
    private boolean available(String id) {
        if (id.startsWith("surreal_")) return knowledge.knows(ASTEROIDS);
        if (id.startsWith("dusty_")) return knowledge.knows(APARTMENTS);
        if (id.startsWith("duskwillow_") || id.startsWith("stripped_duskwillow_")) return knowledge.knows(SKYBLOCK);
        if (id.startsWith("chess_") || id.equals("sturdy_torch")) return knowledge.knows(CHESS);
        if (id.startsWith("retrowave_") || id.startsWith("stripped_retrowave_palm_")) return knowledge.knows(RETROWAVE);
        return switch (id) {
            case "dream_mythology", "pillow", "bound_thread", "dream_generator", "feather", "feather_block" -> true;
            case "asteroid_portal", "meteor_mount_item" -> knowledge.knows(ASTEROIDS);
            case "skyblock_portal" -> knowledge.knows(SKYBLOCK);
            case "giga_apartments_portal" -> knowledge.knows(APARTMENTS);
            case "strange_staff", "strange_pillow", "strange_bound_thread", "blue_claw_sword" -> knowledge.knows(TIER_ONE);
            case "lucid_catcher", "dream_elite_generator" -> knowledge.knows(NULL_ZONE)
                    && knowledge.knows(ASTEROIDS) && knowledge.knows(SKYBLOCK);
            default -> knowledge.knows(NULL_ZONE);
        };
    }

    // Use the server's active recipes, including changes made by data packs.
    DreamGuide(Level level, DreamKnowledge knowledge) {
        this.knowledge = knowledge;
        rituals = DreamRitual.all().stream()
                .filter(r -> available(BuiltInRegistries.ITEM.getKey(r.result().getItem()).getPath())).toList();
        level.getRecipeManager().getRecipes().stream()
                .filter(holder -> holder.id().getNamespace().equals(LostDreams.MOD_ID))
                .filter(holder -> available(holder.id().getPath()))
                .sorted(Comparator.comparing(RecipeHolder::id))
                .map(RecipeHolder::value)
                .filter(recipe -> recipe instanceof CraftingRecipe || recipe instanceof AbstractCookingRecipe)
                .forEach(recipe -> {
                    ItemStack result = recipe.getResultItem(level.registryAccess());
                    if (!result.isEmpty()) {
                        recipes.add(new Page(result.getHoverName(), Component.empty(), result, recipe, null));
                    }
                });
        for (var ritual : rituals) {
            var result = ritual.result();
            recipes.add(new Page(result.getHoverName(), ritual.instruction(), result, null, ritual));
        }
        if (recipes.isEmpty()) {
            recipes.add(new Page(label("chapter.recipes"), label("empty"), new ItemStack(Items.CRAFTING_TABLE), null, null));
        }
    }

    List<Chapter> chapters() {
        List<Chapter> chapters = new ArrayList<>();
        chapters.add(chapter("start",
                craft("welcome", ModItems.DREAM_MYTHOLOGY),
                craft("route", ModBlocks.FEATHER_BLOCK),
                read("return", Items.COMPASS)));

        List<Page> beds = new ArrayList<>();
        beds.add(craft("pillow", ModItems.PILLOW));
        beds.add(read("paralysis", ModItems.SLEEP_PARALYSIS_BLOOD));
        beds.add(craft("thread", ModItems.BOUND_THREAD));
        if (knowledge.knows(NULL_ZONE)) {
            beds.add(craft("null_pillow", ModItems.NULL_PILLOW));
            beds.add(read("null_paralysis", ModItems.NULL_SLEEP_PARALYSIS_BLOOD));
            beds.add(craft("null_thread", ModItems.NULL_BOUND_THREAD));
        }
        if (knowledge.knows(TIER_ONE)) {
            beds.add(craft("strange_pillow", ModItems.STRANGE_PILLOW));
            beds.add(read("strange_paralysis", ModItems.STRANGE_SLEEP_PARALYSIS_BLOOD));
            beds.add(craft("strange_thread", ModItems.STRANGE_BOUND_THREAD));
            beds.add(craft("claw_sword", ModItems.BLUE_CLAW_SWORD));
        }
        chapters.add(chapter("beds", beds));

        List<Page> generators = new ArrayList<>();
        generators.add(craft("generator", ModBlocks.DREAM_GENERATOR));
        if (knowledge.knows(NULL_ZONE)) generators.add(craft("advanced", ModBlocks.DREAM_ADVANCED_GENERATOR));
        if (available("dream_elite_generator")) generators.add(craft("elite", ModBlocks.DREAM_ELITE_GENERATOR));
        generators.add(read("bonus", Items.RED_BED));
        chapters.add(chapter("generators", generators));

        if (knowledge.knows(NULL_ZONE)) {
            List<Page> zone = new ArrayList<>(List.of(
                    read("caves", ModItems.ZIRCON), read("bug", ModItems.BUG_ANTENNA),
                    read("wisp", ModItems.LUCID_ESSENCE), craft("camp", ModBlocks.ZIRCON_CAMPFIRE),
                    craft("catcher", ModItems.DREAM_CATCHER)));
            if (available("lucid_catcher")) zone.add(craft("lucid_catcher", ModItems.LUCID_CATCHER));
            chapters.add(chapter("null_zone", zone));
            chapters.add(chapter("garden", read("farm", ModItems.NULL_SEED),
                    read("berries", ModItems.NULL_BERRY), craft("fertilizer", ModItems.ZIRCON_FERTILIZER)));
            chapters.add(chapter("sanctum", read("sanctuary", ModBlocks.LUCID_ALTAR),
                    ritual("altar", ModItems.FIRE_VORTEX), read("boss", ModItems.LUCID_STALKER_SPAWN_EGG),
                    read("vortex", ModItems.FIRE_VORTEX)));
        }
        List<Page> portals = new ArrayList<>();
        if (knowledge.knows(NULL_ZONE)) {
            portals.add(ritual("frames", ModBlocks.NULL_ZONE_PORTAL));
            portals.add(ritual("coal", ModItems.ACTIVATED_COAL));
        }
        if (knowledge.knows(TIER_ONE)) portals.add(ritual("staff", ModItems.STRANGE_STAFF));
        if (knowledge.knows(TIER_TWO)) {
            portals.add(read("heart", ModItems.KINGS_HEART));
            portals.add(read("nightmare", ModItems.NIGHTMARE_ESSENCE));
        }
        if (!portals.isEmpty()) chapters.add(chapter("portals", portals));

        if (knowledge.knows(ASTEROIDS)) chapters.add(chapter("asteroids",
                ritual("rocks", ModBlocks.ASTEROID_PORTAL), read("meteors", ModItems.METEOR_CORE),
                craft("mount", ModItems.METEOR_MOUNT_ITEM)));
        if (knowledge.knows(SKYBLOCK)) chapters.add(chapter("sky",
                ritual("islands", ModBlocks.SKYBLOCK_PORTAL), read("bridges", ModBlocks.BLUE_KNOWLEDGE_BLOCK)));
        if (knowledge.knows(APARTMENTS)) chapters.add(chapter("apartments",
                ritual("estate", ModBlocks.GIGA_APARTMENTS_PORTAL), read("fields", Items.POTATO),
                read("dust_caves", ModBlocks.DUST), read("flats", Items.CHEST),
                craft("dust", ModBlocks.DUSTY_STONE), craft("dust_bricks", ModBlocks.DUSTY_STONE_BRICKS)));
        if (knowledge.knows(CHESS)) chapters.add(chapter("chess",
                ritual("board", ModBlocks.CHESS_PORTAL), read("chess_armies", ModBlocks.CHESS_WHITE_PART),
                read("chess_vanguard", ModBlocks.CHESS_BLACK_PART), read("chess_court", ModItems.KINGS_HEART),
                read("fused_king", ModItems.FUSED_CHESS_KING_SPAWN_EGG), read("royal_attacks", ModItems.KINGS_HEART),
                read("fusion_eye", ModItems.CHESS_FUSION_EYE), read("grimoire", ModItems.SUMMONING_GRIMOIRE),
                craft("torch", ModItems.STURDY_TORCH_ITEM)));
        if (knowledge.knows(RETROWAVE)) chapters.add(chapter("retrowave",
                ritual("retrowave", ModBlocks.RETROWAVE_PORTAL), read("nodes", ModBlocks.RETROWAVE_NODE),
                read("palms", ModBlocks.RETROWAVE_PALM_SAPLING)));
        chapters.add(new Chapter(label("chapter.recipes"), new ItemStack(Items.CRAFTING_TABLE), recipes));
        return List.copyOf(chapters);
    }

    private static Chapter chapter(String key, Page... pages) {
        return chapter(key, List.of(pages));
    }

    private static Chapter chapter(String key, List<Page> pages) {
        return new Chapter(label("chapter." + key), pages.getFirst().icon(), List.copyOf(pages));
    }

    static Component label(String key, Object... args) {
        return Component.translatable("guide.lostdreams." + key, args);
    }

    private static Page read(String key, ItemLike item) {
        return new Page(label(key + ".title"), label(key + ".text"), new ItemStack(item), null, null);
    }

    private Page craft(String key, ItemLike item) {
        for (var page : recipes) {
            if (page.recipe() != null && page.icon().is(item.asItem())) {
                return new Page(label(key + ".title"), label(key + ".text"), page.icon(), page.recipe(), null);
            }
        }
        return new Page(label(key + ".title"), label(key + ".text").copy().append("\n").append(label("missing")),
                new ItemStack(item), null, null);
    }

    private Page ritual(String key, ItemLike item) {
        for (var ritual : rituals) {
            if (ritual.result().is(item.asItem())) {
                return new Page(label(key + ".title"), label(key + ".text"), ritual.result(), null, ritual);
            }
        }
        return read(key, item);
    }
}
