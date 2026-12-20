package net.fantik.lostdreams.datagen.providers;

import net.fantik.lostdreams.LostDreams;
import net.fantik.lostdreams.block.ModBlocks;
import net.fantik.lostdreams.effect.ModEffects;
import net.fantik.lostdreams.item.ModItems;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.LanguageProvider;

public class ModLanguageProvider extends LanguageProvider {

    public ModLanguageProvider(PackOutput output) {
        super(output, LostDreams.MOD_ID, "en_us");
    }

    @Override
    protected void addTranslations() {

        add(ModBlocks.DREAM_GENERATOR.get(), "Dream Generator");
        add(ModBlocks.DREAM_ADVANCED_GENERATOR.get(), "Dream Advanced Generator");
        add(ModBlocks.DREAM_ELITE_GENERATOR.get(), "Dream Elite Generator");
        add("container.lostdreams.dream_generator", "Dream Generator");

        // Items
        add(ModItems.STRANGE_PILLOW.get(), "Strange Pillow");
        add(ModBlocks.CHESS_GRAY_FENCE.get(), "Gray Chess Fence");
        add(ModBlocks.STURDY_TORCH.get(), "Sturdy Torch");
        add(ModBlocks.TEST_PORTAL.get(), "Test Portal");
        add(ModItems.PILLOW.get(), "Pillow");
        add(ModItems.NULL_PILLOW.get(), "Null Pillow");
        add(ModItems.NULL_BERRY.get(), "Null Berry");
        add(ModItems.NULL_SEED.get(), "Null Seed");
        add(ModItems.ZIRCON.get(), "Zircon");
        add(ModItems.ZIRCON_FERTILIZER.get(), "Zircon Fertilizer");
        add(ModItems.ZIRCON_TORCH_ITEM.get(), "Zircon Torch");
        add(ModItems.NULL_SIGN_ITEM.get(), "Null Sign");
        add(ModItems.NULL_HANGING_SIGN_ITEM.get(), "Null Hanging Sign");
        add(ModItems.BUG_ANTENNA.get(), "Null Bug Antenna");
        add("block.lostdreams.lucid_altar", "Lucid Altar");
        add("block.lostdreams.ember_rune", "Ember Rune");
        add("item.lostdreams.fire_vortex", "Fire Vortex");
        add("message.lostdreams.altar.peaceful", "The Stalker cannot appear on Peaceful difficulty.");
        add("message.lostdreams.altar.active", "A Lucid Stalker is already nearby.");
        add("message.lostdreams.altar.cost", "The altar requires %s Lucid Essence.");
        add("message.lostdreams.altar.blocked", "Clear the space above the altar.");
        add("message.lostdreams.fire_vortex.ground", "Stand on solid ground to release the wave.");
        add("tooltip.lostdreams.fire_vortex.wind", "Use to ride the wind for 7 seconds. Look to steer.");
        add("tooltip.lostdreams.fire_vortex.wave", "Sneak and use to release a ring of fire.");
        add("tooltip.lostdreams.fire_vortex.cooldown", "Shared cooldown of 10 seconds");
        add(ModItems.LUCID_ESSENCE.get(), "Lucid Essence");
        add(ModItems.DREAM_CATCHER.get(), "Dream Catcher");
        add(ModItems.LUCID_CATCHER.get(), "Lucid Catcher");
        add(ModItems.NULL_BUG_SPAWN_EGG.get(), "Null Bug Spawn Egg");
        add(ModItems.LUCID_WASTE_SPAWN_EGG.get(), "Lucid Waste Spawn Egg");
        add(ModItems.LUCID_STALKER_SPAWN_EGG.get(), "Lucid Stalker Spawn Egg");
        add(ModItems.METEOR_SPAWN_EGG.get(), "Meteor Spawn Egg");
        add(ModItems.METEOR_WATCHER_SPAWN_EGG.get(), "Meteor Watcher Spawn Egg");
        add(ModItems.METEOR_CORE.get(), "Meteor Core");
        add(ModItems.METEOR_MOUNT_ITEM.get(), "Meteor Mount Item");
        add(ModItems.STRANGE_ESSENCE.get(), "Strange Essence");

        // Null Zone блоки
        add(ModBlocks.FEATHER_BLOCK.get(), "Feather Block");
        add(ModBlocks.NULL_GROUND.get(), "Null Ground");
        add(ModBlocks.NULL_STONE.get(), "Null Stone");
        add(ModBlocks.NULL_STONE_STAIRS.get(), "Null Stone Stairs");
        add(ModBlocks.NULL_STONE_SLAB.get(), "Null Stone Slab");
        add(ModBlocks.NULL_BRICKS.get(), "Null Bricks");
        add(ModBlocks.NULL_CRACKED_BRICKS.get(), "Null Cracked Bricks");
        add(ModBlocks.NULL_BLOSSOM.get(),"Null Blossom");
        add(ModBlocks.NULL_GRASS.get(),"Null Grass");
        add(ModBlocks.NULL_BERRY_BUSH.get(),"Null Berry Bush");
        add(ModBlocks.NULL_CROP.get(),"Null Crop");
        add(ModBlocks.ZIRCON_ORE.get(),"Zircon Ore");
        add(ModBlocks.ZIRCON_CAMPFIRE.get(),"Zircon Campfire");

        add(ModBlocks.NULL_ZONE_PORTAL.get(), "Null Zone Portal");
        add(ModBlocks.ASTEROID_PORTAL.get(), "Asteroid Portal");
        add(ModBlocks.SKYBLOCK_PORTAL.get(), "Skyblock Portal");
        add(ModBlocks.GIGA_APARTMENTS_PORTAL.get(), "Giga Apartments Portal");
        add(ModBlocks.CHESS_PORTAL.get(), "Chess Dimension Portal");
        add(ModBlocks.DUSTY_STONE.get(), "Dusty Stone");

        // Knowledge блоки
        add(ModBlocks.PINK_KNOWLEDGE_BLOCK.get(), "Pink Knowledge Block");
        add(ModBlocks.BLUE_KNOWLEDGE_BLOCK.get(), "Blue Knowledge Block");
        add(ModBlocks.GREEN_KNOWLEDGE_BLOCK.get(), "Green Knowledge Block");

        //  дерево
        add(ModBlocks.DUSKWILLOW_LOG.get(), "Duskwillow Log");
        add(ModBlocks.DUSKWILLOW_WOOD.get(), "Duskwillow Wood");
        add(ModBlocks.STRIPPED_DUSKWILLOW_LOG.get(), "Stripped Duskwillow Log");
        add(ModBlocks.STRIPPED_DUSKWILLOW_WOOD.get(), "Stripped Duskwillow Wood");
        add(ModBlocks.DUSKWILLOW_LEAVES.get(), "Duskwillow Leaves");
        add(ModBlocks.DUSKWILLOW_SAPLING.get(), "Duskwillow Sapling");
        add(ModBlocks.DUSKWILLOW_PLANKS.get(), "Duskwillow Planks");
        add(ModBlocks.DUSKWILLOW_STAIRS.get(), "Duskwillow Stairs");
        add(ModBlocks.DUSKWILLOW_SLAB.get(), "Duskwillow Slab");
        add(ModBlocks.DUSKWILLOW_FENCE.get(), "Duskwillow Fence");
        add(ModBlocks.DUSKWILLOW_FENCE_GATE.get(), "Duskwillow Fence Gate");
        add(ModBlocks.DUSKWILLOW_DOOR.get(), "Duskwillow Door");
        add(ModBlocks.DUSKWILLOW_TRAPDOOR.get(), "Duskwillow Trapdoor");
        add(ModBlocks.DUSKWILLOW_BUTTON.get(), "Duskwillow Button");
        add(ModBlocks.DUSKWILLOW_PRESSURE_PLATE.get(), "Duskwillow Pressure Plate");

        add(ModBlocks.NULL_LOG.get(), "Null Log");
        add(ModBlocks.NULL_WOOD.get(), "Null Wood");
        add(ModBlocks.STRIPPED_NULL_LOG.get(), "Stripped Null Log");
        add(ModBlocks.STRIPPED_NULL_WOOD.get(), "Stripped Null Wood");
        add(ModBlocks.NULL_PLANKS.get(), "Null Planks");
        add(ModBlocks.NULL_STAIRS.get(), "Null Stairs");
        add(ModBlocks.NULL_SLAB.get(), "Null Slab");
        add(ModBlocks.NULL_FENCE.get(), "Null Fence");
        add(ModBlocks.NULL_FENCE_GATE.get(), "Null Fence Gate");
        add(ModBlocks.NULL_DOOR.get(), "Null Door");
        add(ModBlocks.NULL_TRAPDOOR.get(), "Null Trapdoor");
        add(ModBlocks.NULL_BUTTON.get(), "Null Button");
        add(ModBlocks.NULL_PRESSURE_PLATE.get(), "Null Pressure Plate");



        // Сюр блоки

        add(ModBlocks.SURREAL_BLUE_ROCK.get(), "Surreal Blue Rock");
        add(ModBlocks.SURREAL_RED_ROCK.get(), "Surreal Red Rock");
        add(ModBlocks.SURREAL_YELLOW_ROCK.get(), "Surreal Yellow Rock");
        add(ModBlocks.SURREAL_LIGHTBLUE_ROCK.get(), "Surreal Light Blue Rock");
        add(ModBlocks.SURREAL_GREEN_ROCK.get(), "Surreal Green Rock");
        add(ModBlocks.SURREAL_PURPLE_ROCK.get(), "Surreal Purple Rock");
        add(ModBlocks.SURREAL_GLOWCRYSTAL.get(), "Surreal Glow Crystal");

        add(ModBlocks.SURREAL_BLUE_RANDOMITE_ORE.get(), "Blue Randomite Ore");
        add(ModBlocks.SURREAL_LIGHTBLUE_RANDOMITE_ORE.get(), "Light Blue Randomite Ore");
        add(ModBlocks.SURREAL_GREEN_RANDOMITE_ORE.get(), "Green Randomite Ore");
        add(ModBlocks.SURREAL_PURPLE_RANDOMITE_ORE.get(), "Purple Randomite Ore");
        add(ModBlocks.SURREAL_RED_RANDOMITE_ORE.get(), "Red Randomite Ore");
        add(ModBlocks.SURREAL_YELLOW_RANDOMITE_ORE.get(), "Yellow Randomite Ore");

        // Шахматное измерение

        add(ModBlocks.CHESS_WHITE_PART.get(), "White Chess Part");
        add(ModBlocks.CHESS_BLACK_PART.get(), "Black Chess Part");
        add(ModBlocks.CHESS_GRAY_PART.get(), "Gray Chess Part");
        add(ModBlocks.CHESS_LIGHTGRAY_PART.get(), "Light Gray Chess Part");

        // Effects

        add(ModEffects.AFTER_DREAMING.get(), "After Dreaming");

        // Other
        add("creativetab.lostdreams.dream_items", "Dream Items");
        add("creativetab.lostdreams.dream_blocks", "Dream Blocks");
        add("creativetab.lostdreams.dream_mobs", "Dream Mobs");
        add("message.lostdreams.no_safe_landing", "No safe place to land was found.");
        add("message.lostdreams.sleep_warning", "Sleeping within a dream is troublesome...");
        add("message.lostdreams.curse_warning", "This bed is already cursed");
        add("entity.lostdreams.null_bug","Null Bug");
        add("entity.lostdreams.lucid_waste","Lucid Waste");
        add("entity.lostdreams.lucid_stalker", "Lucid Stalker");
        add("entity.lostdreams.stalker_spell", "Stalker's Flame");
        add("entity.lostdreams.meteor","Meteor");
        add("entity.lostdreams.meteor_watcher","Meteor Watcher");
        add("entity.lostdreams.meteor_mount.boost_activated","§6Meteor boost activated! §e(15s)");
        add("entity.lostdreams.meteor_mount.boost_already_active","§cBoost is already active!");
        add("entity.lostdreams.meteor_mount.boost_expired","§7Meteor boost expired.");
    }
}
