package net.fantik.lostdreams.datagen.providers;

import net.fantik.lostdreams.LostDreams;
import net.fantik.lostdreams.block.ModBlocks;
import net.fantik.lostdreams.item.ModItems;
import net.fantik.lostdreams.util.ModTags;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.ItemTagsProvider;
import net.minecraft.tags.ItemTags;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.data.ExistingFileHelper;


import java.util.concurrent.CompletableFuture;

import static net.minecraft.tags.TagEntry.tag;

public class ModItemTagProvider extends ItemTagsProvider {

    public ModItemTagProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider,
                              ModBlockTagProvider blockTagProvider, ExistingFileHelper existingFileHelper) {
        super(output, lookupProvider, blockTagProvider.contentsGetter(), LostDreams.MOD_ID, existingFileHelper);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        tag(ItemTags.SWORDS).add(ModItems.BLUE_CLAW_SWORD.get());
        for (var family : ModBlocks.STONE_FAMILIES) {
            tag(ItemTags.SLABS).add(family.slab().get().asItem(), family.brickSlab().get().asItem());
            tag(ItemTags.STAIRS).add(family.stairs().get().asItem(), family.brickStairs().get().asItem());
            tag(ItemTags.STONE_BRICKS).add(family.bricks().get().asItem());
        }

        tag(ItemTags.FENCE_GATES).add(ModBlocks.DUSKWILLOW_FENCE_GATE.get().asItem());
        tag(ItemTags.FENCE_GATES).add(ModBlocks.RETROWAVE_PALM_FENCE_GATE.get().asItem());
        tag(ItemTags.WOODEN_PRESSURE_PLATES).add(ModBlocks.DUSKWILLOW_PRESSURE_PLATE.get().asItem(),
                ModBlocks.RETROWAVE_PALM_PRESSURE_PLATE.get().asItem());
        tag(ItemTags.SIGNS).add(ModItems.RETROWAVE_PALM_SIGN_ITEM.get())
                .add(ModItems.DUSKWILLOW_SIGN_ITEM.get());
        tag(ItemTags.HANGING_SIGNS).add(ModItems.RETROWAVE_PALM_HANGING_SIGN_ITEM.get())
                .add(ModItems.DUSKWILLOW_HANGING_SIGN_ITEM.get());
        tag(ItemTags.BOATS).add(ModItems.NULL_BOAT.get(), ModItems.DUSKWILLOW_BOAT.get(),
                ModItems.RETROWAVE_PALM_BOAT.get());
        tag(ItemTags.CHEST_BOATS).add(ModItems.NULL_CHEST_BOAT.get(), ModItems.DUSKWILLOW_CHEST_BOAT.get(),
                ModItems.RETROWAVE_PALM_CHEST_BOAT.get());

        tag(ItemTags.LOGS).add(
                ModBlocks.DUSKWILLOW_LOG.get().asItem(),
                ModBlocks.RETROWAVE_PALM_LOG.get().asItem(),
                ModBlocks.DUSKWILLOW_WOOD.get().asItem(),
                ModBlocks.RETROWAVE_PALM_WOOD.get().asItem(),
                ModBlocks.STRIPPED_DUSKWILLOW_LOG.get().asItem(),
                ModBlocks.STRIPPED_RETROWAVE_PALM_LOG.get().asItem(),
                ModBlocks.STRIPPED_DUSKWILLOW_WOOD.get().asItem(),
                ModBlocks.STRIPPED_RETROWAVE_PALM_WOOD.get().asItem(),
                ModBlocks.NULL_LOG.get().asItem(),
                ModBlocks.NULL_WOOD.get().asItem(),
                ModBlocks.STRIPPED_NULL_LOG.get().asItem(),
                ModBlocks.STRIPPED_NULL_WOOD.get().asItem())

        ;



        tag(ItemTags.LOGS_THAT_BURN).add(
                ModBlocks.DUSKWILLOW_LOG.get().asItem(),
                ModBlocks.RETROWAVE_PALM_LOG.get().asItem(),
                ModBlocks.DUSKWILLOW_WOOD.get().asItem(),
                ModBlocks.RETROWAVE_PALM_WOOD.get().asItem(),
                ModBlocks.STRIPPED_DUSKWILLOW_LOG.get().asItem(),
                ModBlocks.STRIPPED_RETROWAVE_PALM_LOG.get().asItem(),
                ModBlocks.STRIPPED_DUSKWILLOW_WOOD.get().asItem(),
                ModBlocks.STRIPPED_RETROWAVE_PALM_WOOD.get().asItem(),
                ModBlocks.NULL_LOG.get().asItem(),
                ModBlocks.NULL_WOOD.get().asItem(),
                ModBlocks.STRIPPED_NULL_LOG.get().asItem(),
                ModBlocks.STRIPPED_NULL_WOOD.get().asItem());



        tag(ItemTags.PLANKS).add(ModBlocks.DUSKWILLOW_PLANKS.get().asItem(),
                ModBlocks.RETROWAVE_PALM_PLANKS.get().asItem(),ModBlocks.NULL_PLANKS.get().asItem());
        tag(ItemTags.FENCES).add(ModBlocks.CHESS_GRAY_FENCE.get().asItem());
        tag(ItemTags.WOODEN_FENCES).add(ModBlocks.DUSKWILLOW_FENCE.get().asItem(),
                ModBlocks.RETROWAVE_PALM_FENCE.get().asItem(),ModBlocks.NULL_FENCE.get().asItem());
        tag(ItemTags.WOODEN_DOORS).add(ModBlocks.DUSKWILLOW_DOOR.get().asItem(),
                ModBlocks.RETROWAVE_PALM_DOOR.get().asItem(),ModBlocks.NULL_DOOR.get().asItem());
        tag(ItemTags.WOODEN_TRAPDOORS).add(ModBlocks.DUSKWILLOW_TRAPDOOR.get().asItem(),
                ModBlocks.RETROWAVE_PALM_TRAPDOOR.get().asItem(),ModBlocks.NULL_TRAPDOOR.get().asItem());
        tag(ItemTags.WOODEN_BUTTONS).add(ModBlocks.DUSKWILLOW_BUTTON.get().asItem(),
                ModBlocks.RETROWAVE_PALM_BUTTON.get().asItem(),ModBlocks.NULL_BUTTON.get().asItem());
        tag(ItemTags.WOODEN_SLABS).add(ModBlocks.DUSKWILLOW_SLAB.get().asItem(),
                ModBlocks.RETROWAVE_PALM_SLAB.get().asItem(),ModBlocks.NULL_SLAB.get().asItem());
        tag(ItemTags.WOODEN_STAIRS).add(ModBlocks.DUSKWILLOW_STAIRS.get().asItem(),
                ModBlocks.RETROWAVE_PALM_STAIRS.get().asItem(),ModBlocks.NULL_STAIRS.get().asItem());
        tag(ItemTags.LEAVES).add(ModBlocks.DUSKWILLOW_LEAVES.get().asItem(),
                ModBlocks.RETROWAVE_PALM_LEAVES.get().asItem());
        tag(ItemTags.SAPLINGS).add(ModBlocks.DUSKWILLOW_SAPLING.get().asItem(),
                ModBlocks.RETROWAVE_PALM_SAPLING.get().asItem());
        tag(ItemTags.FLOWERS).add(ModBlocks.NULL_BLOSSOM.get().asItem());




        tag(ItemTags.STONE_CRAFTING_MATERIALS).add(ModBlocks.SURREAL_BLUE_ROCK.get().asItem(),
                ModBlocks.SURREAL_RED_ROCK.get().asItem(),
                ModBlocks.SURREAL_PURPLE_ROCK.get().asItem(),
                ModBlocks.SURREAL_LIGHTBLUE_ROCK.get().asItem(),
                ModBlocks.SURREAL_GREEN_ROCK.get().asItem(),
                ModBlocks.SURREAL_YELLOW_ROCK.get().asItem(),
                ModBlocks.CHESS_GRAY_PART.get().asItem(),
                ModBlocks.CHESS_LIGHTGRAY_PART.get().asItem(),
                ModBlocks.CHESS_WHITE_PART.get().asItem(),
                ModBlocks.CHESS_BLACK_PART.get().asItem(),
                ModBlocks.NULL_STONE.get().asItem());
        tag(ItemTags.STONE_TOOL_MATERIALS).add(ModBlocks.SURREAL_BLUE_ROCK.get().asItem(),
                ModBlocks.SURREAL_RED_ROCK.get().asItem(),
                ModBlocks.SURREAL_PURPLE_ROCK.get().asItem(),
                ModBlocks.SURREAL_LIGHTBLUE_ROCK.get().asItem(),
                ModBlocks.SURREAL_GREEN_ROCK.get().asItem(),
                ModBlocks.SURREAL_YELLOW_ROCK.get().asItem(),
                ModBlocks.CHESS_GRAY_PART.get().asItem(),
                ModBlocks.CHESS_LIGHTGRAY_PART.get().asItem(),
                ModBlocks.CHESS_WHITE_PART.get().asItem(),
                ModBlocks.CHESS_BLACK_PART.get().asItem(),
                ModBlocks.NULL_STONE.get().asItem());

        tag(ModTags.Items.ASTEROID_BLOCKS).add(ModBlocks.SURREAL_BLUE_ROCK.get().asItem(),
                ModBlocks.SURREAL_RED_ROCK.get().asItem(),
                ModBlocks.SURREAL_LIGHTBLUE_ROCK.get().asItem(),
                ModBlocks.SURREAL_PURPLE_ROCK.get().asItem(),
                ModBlocks.SURREAL_GREEN_ROCK.get().asItem(),
                ModBlocks.SURREAL_YELLOW_ROCK.get().asItem());

    }
}
