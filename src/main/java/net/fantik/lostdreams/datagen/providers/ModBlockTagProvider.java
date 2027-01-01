package net.fantik.lostdreams.datagen.providers;

import net.fantik.lostdreams.LostDreams;
import net.fantik.lostdreams.block.ModBlocks;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.tags.BlockTags;
import net.neoforged.neoforge.common.data.BlockTagsProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

import java.util.concurrent.CompletableFuture;

public class ModBlockTagProvider extends BlockTagsProvider {

    public ModBlockTagProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider,
                               ExistingFileHelper existingFileHelper) {
        super(output, lookupProvider, LostDreams.MOD_ID, existingFileHelper);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        for (var family : ModBlocks.STONE_FAMILIES) {
            tag(BlockTags.SLABS).add(family.slab().get(), family.brickSlab().get());
            tag(BlockTags.STAIRS).add(family.stairs().get(), family.brickStairs().get());
            tag(BlockTags.STONE_BRICKS).add(family.bricks().get());
            tag(BlockTags.MINEABLE_WITH_PICKAXE).add(family.slab().get(), family.stairs().get(),
                    family.bricks().get(), family.brickSlab().get(), family.brickStairs().get());
        }

        tag(BlockTags.FENCE_GATES).add(ModBlocks.DUSKWILLOW_FENCE_GATE.get());
        tag(BlockTags.FENCE_GATES).add(ModBlocks.RETROWAVE_PALM_FENCE_GATE.get());
        tag(BlockTags.SAPLINGS).add(ModBlocks.DUSKWILLOW_SAPLING.get(), ModBlocks.RETROWAVE_PALM_SAPLING.get());
        tag(BlockTags.PORTALS).add(ModBlocks.NULL_ZONE_PORTAL.get(), ModBlocks.ASTEROID_PORTAL.get(),
                ModBlocks.SKYBLOCK_PORTAL.get(), ModBlocks.GIGA_APARTMENTS_PORTAL.get(), ModBlocks.CHESS_PORTAL.get(), ModBlocks.RETROWAVE_PORTAL.get());

        // Брёвна
        tag(BlockTags.LOGS)
                .add(ModBlocks.DUSKWILLOW_LOG.get())
                .add(ModBlocks.RETROWAVE_PALM_LOG.get())
                .add(ModBlocks.DUSKWILLOW_WOOD.get())
                .add(ModBlocks.RETROWAVE_PALM_WOOD.get())
                .add(ModBlocks.STRIPPED_DUSKWILLOW_LOG.get())
                .add(ModBlocks.STRIPPED_RETROWAVE_PALM_LOG.get())
                .add(ModBlocks.STRIPPED_DUSKWILLOW_WOOD.get())
                .add(ModBlocks.STRIPPED_RETROWAVE_PALM_WOOD.get())
                .add(ModBlocks.NULL_LOG.get())
                .add(ModBlocks.NULL_WOOD.get())
                .add(ModBlocks.STRIPPED_NULL_LOG.get())
                .add(ModBlocks.STRIPPED_NULL_WOOD.get())

        ;

        tag(BlockTags.LOGS_THAT_BURN)
                .add(ModBlocks.DUSKWILLOW_LOG.get())
                .add(ModBlocks.RETROWAVE_PALM_LOG.get())
                .add(ModBlocks.DUSKWILLOW_WOOD.get())
                .add(ModBlocks.RETROWAVE_PALM_WOOD.get())
                .add(ModBlocks.STRIPPED_DUSKWILLOW_LOG.get())
                .add(ModBlocks.STRIPPED_RETROWAVE_PALM_LOG.get())
                .add(ModBlocks.STRIPPED_DUSKWILLOW_WOOD.get())
                .add(ModBlocks.STRIPPED_RETROWAVE_PALM_WOOD.get())
                .add(ModBlocks.NULL_LOG.get())
                .add(ModBlocks.NULL_WOOD.get())
                .add(ModBlocks.STRIPPED_NULL_LOG.get())
                .add(ModBlocks.STRIPPED_NULL_WOOD.get())

        ;

        tag(BlockTags.CEILING_HANGING_SIGNS).add(ModBlocks.NULL_HANGING_SIGN.get())
                .add(ModBlocks.RETROWAVE_PALM_HANGING_SIGN.get())
                .add(ModBlocks.DUSKWILLOW_HANGING_SIGN.get());
        tag(BlockTags.WALL_HANGING_SIGNS).add(ModBlocks.NULL_WALL_HANGING_SIGN.get())
                .add(ModBlocks.RETROWAVE_PALM_WALL_HANGING_SIGN.get())
                .add(ModBlocks.DUSKWILLOW_WALL_HANGING_SIGN.get());
        tag(BlockTags.STANDING_SIGNS).add(ModBlocks.NULL_SIGN.get())
                .add(ModBlocks.RETROWAVE_PALM_SIGN.get())
                .add(ModBlocks.DUSKWILLOW_SIGN.get());
        tag(BlockTags.WALL_SIGNS).add(ModBlocks.NULL_WALL_SIGN.get())
                .add(ModBlocks.RETROWAVE_PALM_WALL_SIGN.get())
                .add(ModBlocks.DUSKWILLOW_WALL_SIGN.get());


        // Планки
        tag(BlockTags.PLANKS).add(ModBlocks.DUSKWILLOW_PLANKS.get())
                .add(ModBlocks.RETROWAVE_PALM_PLANKS.get()).add(ModBlocks.NULL_PLANKS.get());

        // Листья
        tag(BlockTags.LEAVES).add(ModBlocks.DUSKWILLOW_LEAVES.get())
                .add(ModBlocks.RETROWAVE_PALM_LEAVES.get());

        // Заборы
        tag(BlockTags.FENCES).add(ModBlocks.CHESS_GRAY_FENCE.get());
        tag(BlockTags.FENCES).add(ModBlocks.DUSKWILLOW_FENCE.get())
                .add(ModBlocks.RETROWAVE_PALM_FENCE.get()).add(ModBlocks.NULL_FENCE.get());
        tag(BlockTags.WOODEN_FENCES).add(ModBlocks.DUSKWILLOW_FENCE.get())
                .add(ModBlocks.RETROWAVE_PALM_FENCE.get()).add(ModBlocks.NULL_FENCE.get());

        // Двери и люки
        tag(BlockTags.WOODEN_DOORS).add(ModBlocks.DUSKWILLOW_DOOR.get())
                .add(ModBlocks.RETROWAVE_PALM_DOOR.get()).add(ModBlocks.NULL_DOOR.get());
        tag(BlockTags.WOODEN_TRAPDOORS).add(ModBlocks.DUSKWILLOW_TRAPDOOR.get())
                .add(ModBlocks.RETROWAVE_PALM_TRAPDOOR.get()).add(ModBlocks.NULL_TRAPDOOR.get());
        tag(BlockTags.WOODEN_BUTTONS).add(ModBlocks.DUSKWILLOW_BUTTON.get())
                .add(ModBlocks.RETROWAVE_PALM_BUTTON.get()).add(ModBlocks.NULL_BUTTON.get());
        tag(BlockTags.WOODEN_PRESSURE_PLATES).add(ModBlocks.DUSKWILLOW_PRESSURE_PLATE.get())
                .add(ModBlocks.RETROWAVE_PALM_PRESSURE_PLATE.get()).add(ModBlocks.NULL_PRESSURE_PLATE.get());
        tag(BlockTags.WOODEN_SLABS).add(ModBlocks.DUSKWILLOW_SLAB.get())
                .add(ModBlocks.RETROWAVE_PALM_SLAB.get()).add(ModBlocks.NULL_SLAB.get());
        tag(BlockTags.WOODEN_STAIRS).add(ModBlocks.DUSKWILLOW_STAIRS.get())
                .add(ModBlocks.RETROWAVE_PALM_STAIRS.get()).add(ModBlocks.NULL_TRAPDOOR.get());

        // Mineable
        tag(BlockTags.MINEABLE_WITH_AXE)
                .add(ModBlocks.DUSKWILLOW_LOG.get())
                .add(ModBlocks.RETROWAVE_PALM_LOG.get())
                .add(ModBlocks.DUSKWILLOW_WOOD.get())
                .add(ModBlocks.RETROWAVE_PALM_WOOD.get())
                .add(ModBlocks.STRIPPED_DUSKWILLOW_LOG.get())
                .add(ModBlocks.STRIPPED_RETROWAVE_PALM_LOG.get())
                .add(ModBlocks.STRIPPED_DUSKWILLOW_WOOD.get())
                .add(ModBlocks.STRIPPED_RETROWAVE_PALM_WOOD.get())
                .add(ModBlocks.DUSKWILLOW_PLANKS.get())
                .add(ModBlocks.RETROWAVE_PALM_PLANKS.get())
                .add(ModBlocks.DUSKWILLOW_STAIRS.get())
                .add(ModBlocks.RETROWAVE_PALM_STAIRS.get())
                .add(ModBlocks.DUSKWILLOW_SLAB.get())
                .add(ModBlocks.RETROWAVE_PALM_SLAB.get())
                .add(ModBlocks.DUSKWILLOW_FENCE.get())
                .add(ModBlocks.RETROWAVE_PALM_FENCE.get())
                .add(ModBlocks.DUSKWILLOW_FENCE_GATE.get())
                .add(ModBlocks.RETROWAVE_PALM_FENCE_GATE.get())
                .add(ModBlocks.DUSKWILLOW_DOOR.get())
                .add(ModBlocks.RETROWAVE_PALM_DOOR.get())
                .add(ModBlocks.DUSKWILLOW_TRAPDOOR.get())
                .add(ModBlocks.RETROWAVE_PALM_TRAPDOOR.get())
                .add(ModBlocks.DUSKWILLOW_BUTTON.get())
                .add(ModBlocks.RETROWAVE_PALM_BUTTON.get())
                .add(ModBlocks.DUSKWILLOW_PRESSURE_PLATE.get())
                .add(ModBlocks.RETROWAVE_PALM_PRESSURE_PLATE.get())
                .add(ModBlocks.NULL_LOG.get())
                .add(ModBlocks.NULL_WOOD.get())
                .add(ModBlocks.STRIPPED_NULL_LOG.get())
                .add(ModBlocks.STRIPPED_NULL_WOOD.get())
                .add(ModBlocks.NULL_PLANKS.get())
                .add(ModBlocks.NULL_STAIRS.get())
                .add(ModBlocks.NULL_SLAB.get())
                .add(ModBlocks.NULL_FENCE.get())
                .add(ModBlocks.NULL_FENCE_GATE.get())
                .add(ModBlocks.NULL_DOOR.get())
                .add(ModBlocks.NULL_TRAPDOOR.get())
                .add(ModBlocks.NULL_BUTTON.get())
                .add(ModBlocks.NULL_PRESSURE_PLATE.get())
                .add(ModBlocks.NULL_SIGN.get())
                .add(ModBlocks.RETROWAVE_PALM_SIGN.get())
                .add(ModBlocks.DUSKWILLOW_SIGN.get())
                .add(ModBlocks.NULL_WALL_SIGN.get())
                .add(ModBlocks.RETROWAVE_PALM_WALL_SIGN.get())
                .add(ModBlocks.DUSKWILLOW_WALL_SIGN.get())
                .add(ModBlocks.NULL_HANGING_SIGN.get())
                .add(ModBlocks.RETROWAVE_PALM_HANGING_SIGN.get())
                .add(ModBlocks.DUSKWILLOW_HANGING_SIGN.get())
                .add(ModBlocks.NULL_WALL_HANGING_SIGN.get())
                .add(ModBlocks.RETROWAVE_PALM_WALL_HANGING_SIGN.get())
                .add(ModBlocks.DUSKWILLOW_WALL_HANGING_SIGN.get())
        ;



        tag(BlockTags.MUSHROOM_GROW_BLOCK)
                .add(ModBlocks.NULL_GROUND.get());

        tag(BlockTags.BEE_GROWABLES)
                .add(ModBlocks.NULL_BERRY_BUSH.get());

        tag(BlockTags.MINEABLE_WITH_PICKAXE)
                .add(ModBlocks.NULL_STONE.get())
                .add(ModBlocks.RETROWAVE_STONE.get())
                .add(ModBlocks.RETROWAVE_GROUND.get())
                .add(ModBlocks.RETROWAVE_NODE.get())
                .add(ModBlocks.DUSTY_STONE.get())
                .add(ModBlocks.DUSTY_STONE_BRICKS.get())
                .add(ModBlocks.ZIRCON_ORE.get())
                .add(ModBlocks.NULL_BRICKS.get())
                .add(ModBlocks.NULL_CRACKED_BRICKS.get())
                .add(ModBlocks.SURREAL_RED_ROCK.get())
                .add(ModBlocks.SURREAL_LIGHTBLUE_ROCK.get())
                .add(ModBlocks.SURREAL_GREEN_ROCK.get())
                .add(ModBlocks.SURREAL_PURPLE_ROCK.get())
                .add(ModBlocks.SURREAL_BLUE_ROCK.get())
                .add(ModBlocks.SURREAL_YELLOW_ROCK.get())
                .add(ModBlocks.SURREAL_GLOWCRYSTAL.get())
                .add(ModBlocks.SURREAL_BLUE_RANDOMITE_ORE.get())
                .add(ModBlocks.SURREAL_LIGHTBLUE_RANDOMITE_ORE.get())
                .add(ModBlocks.SURREAL_GREEN_RANDOMITE_ORE.get())
                .add(ModBlocks.SURREAL_PURPLE_RANDOMITE_ORE.get())
                .add(ModBlocks.SURREAL_RED_RANDOMITE_ORE.get())
                .add(ModBlocks.SURREAL_YELLOW_RANDOMITE_ORE.get())
                .add(ModBlocks.CHESS_GRAY_FENCE.get())
                .add(ModBlocks.CHESS_WHITE_PART.get())
                .add(ModBlocks.CHESS_BLACK_PART.get())
                .add(ModBlocks.CHESS_GRAY_PART.get())
                .add(ModBlocks.CHESS_LIGHTGRAY_PART.get());

        tag(BlockTags.NEEDS_IRON_TOOL)
                .add(ModBlocks.SURREAL_BLUE_RANDOMITE_ORE.get())
                .add(ModBlocks.SURREAL_LIGHTBLUE_RANDOMITE_ORE.get())
                .add(ModBlocks.SURREAL_GREEN_RANDOMITE_ORE.get())
                .add(ModBlocks.SURREAL_PURPLE_RANDOMITE_ORE.get())
                .add(ModBlocks.SURREAL_RED_RANDOMITE_ORE.get())
                .add(ModBlocks.SURREAL_YELLOW_RANDOMITE_ORE.get());

        tag(BlockTags.MINEABLE_WITH_SHOVEL)
                .add(ModBlocks.DUST.get())
                .add(ModBlocks.NULL_GROUND.get())
                .add(ModBlocks.PINK_KNOWLEDGE_BLOCK.get())
                .add(ModBlocks.GREEN_KNOWLEDGE_BLOCK.get())
                .add(ModBlocks.BLUE_KNOWLEDGE_BLOCK.get());

        // Dirt для саженцев
        tag(BlockTags.DIRT)
                .add(ModBlocks.PINK_KNOWLEDGE_BLOCK.get())
                .add(ModBlocks.BLUE_KNOWLEDGE_BLOCK.get())
                .add(ModBlocks.GREEN_KNOWLEDGE_BLOCK.get())
                .add(ModBlocks.NULL_GROUND.get());
    }
}
