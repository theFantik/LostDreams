package net.fantik.lostdreams.datagen.providers;

import net.fantik.lostdreams.LostDreams;
import net.fantik.lostdreams.block.ModBlocks;
import net.fantik.lostdreams.item.ModItems;
import net.fantik.lostdreams.util.ModTags;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.conditions.IConditionBuilder;

import java.util.concurrent.CompletableFuture;

public class ModRecipeProvider extends RecipeProvider implements IConditionBuilder {

    public ModRecipeProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(output, lookupProvider);
    }

    @Override
    protected void buildRecipes(RecipeOutput output) {
        for (var family : ModBlocks.STONE_FAMILIES) {
            var stone = family.stone().get();
            var bricks = family.bricks().get();
            ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, bricks, 4)
                    .pattern("##").pattern("##").define('#', stone)
                    .unlockedBy(getHasName(stone), has(stone)).save(output);
            stoneShapes(output, stone, family.slab().get(), family.stairs().get());
            stoneShapes(output, bricks, family.brickSlab().get(), family.brickStairs().get());
            cutStone(output, stone, bricks, 1);
            cutStone(output, stone, family.brickSlab().get(), 2);
            cutStone(output, stone, family.brickStairs().get(), 1);
        }

        woodenBoat(output, ModItems.NULL_BOAT.get(), ModBlocks.NULL_PLANKS.get());
        chestBoat(output, ModItems.NULL_CHEST_BOAT.get(), ModItems.NULL_BOAT.get());
        woodenBoat(output, ModItems.RETROWAVE_PALM_BOAT.get(), ModBlocks.RETROWAVE_PALM_PLANKS.get());

        chestBoat(output, ModItems.RETROWAVE_PALM_CHEST_BOAT.get(), ModItems.RETROWAVE_PALM_BOAT.get());

        ShapelessRecipeBuilder.shapeless(RecipeCategory.BUILDING_BLOCKS, ModBlocks.RETROWAVE_PALM_PLANKS.get(), 4)
                .requires(ModBlocks.RETROWAVE_PALM_LOG.get())
                .unlockedBy("has_log", has(ModBlocks.RETROWAVE_PALM_LOG.get()))
                .save(output);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.BUILDING_BLOCKS, ModBlocks.RETROWAVE_PALM_PLANKS.get(), 4)
                .requires(ModBlocks.RETROWAVE_PALM_WOOD.get())
                .unlockedBy("has_wood", has(ModBlocks.RETROWAVE_PALM_WOOD.get()))
                .save(output, ResourceLocation.fromNamespaceAndPath(LostDreams.MOD_ID, "retrowave_palm_planks_from_wood"));

        ShapelessRecipeBuilder.shapeless(RecipeCategory.BUILDING_BLOCKS, ModBlocks.RETROWAVE_PALM_PLANKS.get(), 4)
                .requires(ModBlocks.STRIPPED_RETROWAVE_PALM_LOG.get())
                .unlockedBy("has_stripped_log", has(ModBlocks.STRIPPED_RETROWAVE_PALM_LOG.get()))
                .save(output, ResourceLocation.fromNamespaceAndPath(LostDreams.MOD_ID, "retrowave_palm_planks_from_stripped_log"));

        ShapelessRecipeBuilder.shapeless(RecipeCategory.BUILDING_BLOCKS, ModBlocks.RETROWAVE_PALM_PLANKS.get(), 4)
                .requires(ModBlocks.STRIPPED_RETROWAVE_PALM_WOOD.get())
                .unlockedBy("has_stripped_wood", has(ModBlocks.STRIPPED_RETROWAVE_PALM_WOOD.get()))
                .save(output, ResourceLocation.fromNamespaceAndPath(LostDreams.MOD_ID, "retrowave_palm_planks_from_stripped_wood"));

        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.RETROWAVE_PALM_WOOD.get(), 3)
                .pattern("##")
                .pattern("##")
                .define('#', ModBlocks.RETROWAVE_PALM_LOG.get())
                .unlockedBy("has_log", has(ModBlocks.RETROWAVE_PALM_LOG.get()))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.STRIPPED_RETROWAVE_PALM_WOOD.get(), 3)
                .pattern("##")
                .pattern("##")
                .define('#', ModBlocks.STRIPPED_RETROWAVE_PALM_LOG.get())
                .unlockedBy("has_stripped_log", has(ModBlocks.STRIPPED_RETROWAVE_PALM_LOG.get()))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.RETROWAVE_PALM_STAIRS.get(), 4)
                .pattern("#  ")
                .pattern("## ")
                .pattern("###")
                .define('#', ModBlocks.RETROWAVE_PALM_PLANKS.get())
                .unlockedBy("has_planks", has(ModBlocks.RETROWAVE_PALM_PLANKS.get()))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.RETROWAVE_PALM_SLAB.get(), 6)
                .pattern("###")
                .define('#', ModBlocks.RETROWAVE_PALM_PLANKS.get())
                .unlockedBy("has_planks", has(ModBlocks.RETROWAVE_PALM_PLANKS.get()))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModBlocks.RETROWAVE_PALM_FENCE.get(), 3)
                .pattern("#S#")
                .pattern("#S#")
                .define('#', ModBlocks.RETROWAVE_PALM_PLANKS.get())
                .define('S', net.minecraft.world.item.Items.STICK)
                .unlockedBy("has_planks", has(ModBlocks.RETROWAVE_PALM_PLANKS.get()))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModBlocks.RETROWAVE_PALM_FENCE_GATE.get(), 1)
                .pattern("S#S")
                .pattern("S#S")
                .define('#', ModBlocks.RETROWAVE_PALM_PLANKS.get())
                .define('S', net.minecraft.world.item.Items.STICK)
                .unlockedBy("has_planks", has(ModBlocks.RETROWAVE_PALM_PLANKS.get()))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModBlocks.RETROWAVE_PALM_DOOR.get(), 3)
                .pattern("##")
                .pattern("##")
                .pattern("##")
                .define('#', ModBlocks.RETROWAVE_PALM_PLANKS.get())
                .unlockedBy("has_planks", has(ModBlocks.RETROWAVE_PALM_PLANKS.get()))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModBlocks.RETROWAVE_PALM_TRAPDOOR.get(), 2)
                .pattern("###")
                .pattern("###")
                .define('#', ModBlocks.RETROWAVE_PALM_PLANKS.get())
                .unlockedBy("has_planks", has(ModBlocks.RETROWAVE_PALM_PLANKS.get()))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModBlocks.RETROWAVE_PALM_SIGN.get(), 3)
                .pattern("###")
                .pattern("###")
                .pattern(" L ")
                .define('#', ModBlocks.RETROWAVE_PALM_PLANKS.get())
                .define('L', Items.STICK)
                .unlockedBy("has_planks", has(ModBlocks.RETROWAVE_PALM_PLANKS.get()))
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModBlocks.DUSKWILLOW_SIGN.get(), 3)
                .pattern("###")
                .pattern("###")
                .pattern(" L ")
                .define('#', ModBlocks.DUSKWILLOW_PLANKS.get())
                .define('L', Items.STICK)
                .unlockedBy("has_planks", has(ModBlocks.DUSKWILLOW_PLANKS.get()))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModBlocks.RETROWAVE_PALM_HANGING_SIGN.get(), 6)
                .pattern("# #")
                .pattern("LLL")
                .pattern("LLL")
                .define('L', ModBlocks.STRIPPED_RETROWAVE_PALM_LOG.get())
                .define('#', Items.CHAIN)
                .unlockedBy("has_stripped_log", has(ModBlocks.STRIPPED_RETROWAVE_PALM_LOG.get()))
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModBlocks.DUSKWILLOW_HANGING_SIGN.get(), 6)
                .pattern("# #")
                .pattern("LLL")
                .pattern("LLL")
                .define('L', ModBlocks.STRIPPED_DUSKWILLOW_LOG.get())
                .define('#', Items.CHAIN)
                .unlockedBy("has_stripped_log", has(ModBlocks.STRIPPED_DUSKWILLOW_LOG.get()))
                .save(output);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.REDSTONE, ModBlocks.RETROWAVE_PALM_BUTTON.get(), 1)
                .requires(ModBlocks.RETROWAVE_PALM_PLANKS.get())
                .unlockedBy("has_planks", has(ModBlocks.RETROWAVE_PALM_PLANKS.get()))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModBlocks.RETROWAVE_PALM_PRESSURE_PLATE.get(), 1)
                .pattern("##")
                .define('#', ModBlocks.RETROWAVE_PALM_PLANKS.get())
                .unlockedBy("has_planks", has(ModBlocks.RETROWAVE_PALM_PLANKS.get()))
                .save(output);

        woodenBoat(output, ModItems.DUSKWILLOW_BOAT.get(), ModBlocks.DUSKWILLOW_PLANKS.get());
        chestBoat(output, ModItems.DUSKWILLOW_CHEST_BOAT.get(), ModItems.DUSKWILLOW_BOAT.get());

        ShapelessRecipeBuilder.shapeless(RecipeCategory.DECORATIONS, ModBlocks.DUSTY_WINDOW.get())
                .requires(Items.GLASS_PANE)
                .requires(ModBlocks.DUST.get())
                .unlockedBy("has_dust", has(ModBlocks.DUST.get()))
                .save(output);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.DREAM_MYTHOLOGY.get())
                .requires(Items.BOOK)
                .requires(Items.FEATHER)
                .unlockedBy("has_book", has(Items.BOOK))
                .save(output);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.BUILDING_BLOCKS, ModBlocks.DUSTY_STONE.get())
                .requires(Items.STONE)
                .requires(ModBlocks.DUST.get())
                .unlockedBy("has_dust", has(ModBlocks.DUST.get()))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.DUSTY_STONE_BRICKS.get(), 4)
                .pattern("##").pattern("##")
                .define('#', ModBlocks.DUSTY_STONE.get())
                .unlockedBy("has_dusty_stone", has(ModBlocks.DUSTY_STONE.get()))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModBlocks.CHESS_GRAY_FENCE.get(), 3)
                .pattern("#I#").pattern("#I#")
                .define('#', ModBlocks.CHESS_GRAY_PART)
                .define('I', Items.IRON_NUGGET)
                .unlockedBy("has_gray_part", has(ModBlocks.CHESS_GRAY_PART))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModItems.STURDY_TORCH_ITEM.get(), 4)
                .pattern(" T ").pattern("ISI")
                .define('T', Items.TORCH)
                .define('S', ModBlocks.CHESS_GRAY_PART)
                .define('I', Items.IRON_NUGGET)
                .unlockedBy("has_gray_part", has(ModBlocks.CHESS_GRAY_PART))
                .save(output);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.BOUND_THREAD.get())
                .requires(ModItems.SLEEP_PARALYSIS_BLOOD.get())
                .requires(Items.STRING, 3)
                .unlockedBy("has_sleep_paralysis_blood", has(ModItems.SLEEP_PARALYSIS_BLOOD))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.STRANGE_PILLOW.get())
                .pattern(" S ").pattern("KPK").pattern(" S ")
                .define('S', ModItems.STRANGE_ESSENCE)
                .define('K', ModTags.Items.KNOWLEDGE_BLOCKS)
                .define('P', ModItems.NULL_PILLOW)
                .unlockedBy("has_null_pillow", has(ModItems.NULL_PILLOW))
                .save(output);

        // Планки из бревна
        ShapelessRecipeBuilder.shapeless(RecipeCategory.BUILDING_BLOCKS, ModBlocks.DUSKWILLOW_PLANKS.get(), 4)
                .requires(ModBlocks.DUSKWILLOW_LOG.get())
                .unlockedBy("has_log", has(ModBlocks.DUSKWILLOW_LOG.get()))
                .save(output);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.BUILDING_BLOCKS, ModBlocks.DUSKWILLOW_PLANKS.get(), 4)
                .requires(ModBlocks.DUSKWILLOW_WOOD.get())
                .unlockedBy("has_wood", has(ModBlocks.DUSKWILLOW_WOOD.get()))
                .save(output, ResourceLocation.fromNamespaceAndPath(LostDreams.MOD_ID, "duskwillow_planks_from_wood"));

        ShapelessRecipeBuilder.shapeless(RecipeCategory.BUILDING_BLOCKS, ModBlocks.DUSKWILLOW_PLANKS.get(), 4)
                .requires(ModBlocks.STRIPPED_DUSKWILLOW_LOG.get())
                .unlockedBy("has_stripped_log", has(ModBlocks.STRIPPED_DUSKWILLOW_LOG.get()))
                .save(output, ResourceLocation.fromNamespaceAndPath(LostDreams.MOD_ID, "duskwillow_planks_from_stripped_log"));

        ShapelessRecipeBuilder.shapeless(RecipeCategory.BUILDING_BLOCKS, ModBlocks.DUSKWILLOW_PLANKS.get(), 4)
                .requires(ModBlocks.STRIPPED_DUSKWILLOW_WOOD.get())
                .unlockedBy("has_stripped_wood", has(ModBlocks.STRIPPED_DUSKWILLOW_WOOD.get()))
                .save(output, ResourceLocation.fromNamespaceAndPath(LostDreams.MOD_ID, "duskwillow_planks_from_stripped_wood"));

        ShapelessRecipeBuilder.shapeless(RecipeCategory.BUILDING_BLOCKS, ModBlocks.NULL_PLANKS.get(), 4)
                .requires(ModBlocks.NULL_LOG.get())
                .unlockedBy("has_log", has(ModBlocks.NULL_LOG.get()))
                .save(output);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.BUILDING_BLOCKS, ModBlocks.NULL_PLANKS.get(), 4)
                .requires(ModBlocks.NULL_WOOD.get())
                .unlockedBy("has_wood", has(ModBlocks.NULL_WOOD.get()))
                .save(output, ResourceLocation.fromNamespaceAndPath(LostDreams.MOD_ID, "null_planks_from_wood"));

        ShapelessRecipeBuilder.shapeless(RecipeCategory.BUILDING_BLOCKS, ModBlocks.NULL_PLANKS.get(), 4)
                .requires(ModBlocks.STRIPPED_NULL_LOG.get())
                .unlockedBy("has_stripped_log", has(ModBlocks.STRIPPED_NULL_LOG.get()))
                .save(output, ResourceLocation.fromNamespaceAndPath(LostDreams.MOD_ID, "null_planks_from_stripped_log"));

        ShapelessRecipeBuilder.shapeless(RecipeCategory.BUILDING_BLOCKS, ModBlocks.NULL_PLANKS.get(), 4)
                .requires(ModBlocks.STRIPPED_NULL_WOOD.get())
                .unlockedBy("has_stripped_wood", has(ModBlocks.STRIPPED_NULL_WOOD.get()))
                .save(output, ResourceLocation.fromNamespaceAndPath(LostDreams.MOD_ID, "null_planks_from_stripped_wood"));

        // CVETOK

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, Items.ORANGE_DYE.asItem(),1)
                .requires(ModBlocks.NULL_BLOSSOM.get())
                .unlockedBy("has_null_blossom",has(ModBlocks.NULL_BLOSSOM))
                .save(output,ResourceLocation.fromNamespaceAndPath(LostDreams.MOD_ID,"orange_dye_from_null_blossom"));

        // Древесина
        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.DUSKWILLOW_WOOD.get(), 3)
                .pattern("##")
                .pattern("##")
                .define('#', ModBlocks.DUSKWILLOW_LOG.get())
                .unlockedBy("has_log", has(ModBlocks.DUSKWILLOW_LOG.get()))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.STRIPPED_DUSKWILLOW_WOOD.get(), 3)
                .pattern("##")
                .pattern("##")
                .define('#', ModBlocks.STRIPPED_DUSKWILLOW_LOG.get())
                .unlockedBy("has_stripped_log", has(ModBlocks.STRIPPED_DUSKWILLOW_LOG.get()))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.NULL_WOOD.get(), 3)
                .pattern("##")
                .pattern("##")
                .define('#', ModBlocks.NULL_LOG.get())
                .unlockedBy("has_log", has(ModBlocks.NULL_LOG.get()))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.STRIPPED_NULL_WOOD.get(), 3)
                .pattern("##")
                .pattern("##")
                .define('#', ModBlocks.STRIPPED_NULL_LOG.get())
                .unlockedBy("has_stripped_log", has(ModBlocks.STRIPPED_NULL_LOG.get()))
                .save(output);

        // Ступеньки
        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.DUSKWILLOW_STAIRS.get(), 4)
                .pattern("#  ")
                .pattern("## ")
                .pattern("###")
                .define('#', ModBlocks.DUSKWILLOW_PLANKS.get())
                .unlockedBy("has_planks", has(ModBlocks.DUSKWILLOW_PLANKS.get()))
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.NULL_STAIRS.get(), 4)
                .pattern("#  ")
                .pattern("## ")
                .pattern("###")
                .define('#', ModBlocks.NULL_PLANKS.get())
                .unlockedBy("has_planks", has(ModBlocks.NULL_PLANKS.get()))
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.NULL_STONE_STAIRS.get(), 4)
                .pattern("#  ")
                .pattern("## ")
                .pattern("###")
                .define('#', ModBlocks.NULL_STONE.get())
                .unlockedBy("has_stone", has(ModBlocks.NULL_STONE.get()))
                .save(output);

        // Плита
        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.DUSKWILLOW_SLAB.get(), 6)
                .pattern("###")
                .define('#', ModBlocks.DUSKWILLOW_PLANKS.get())
                .unlockedBy("has_planks", has(ModBlocks.DUSKWILLOW_PLANKS.get()))
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.NULL_SLAB.get(), 6)
                .pattern("###")
                .define('#', ModBlocks.NULL_PLANKS.get())
                .unlockedBy("has_planks", has(ModBlocks.NULL_PLANKS.get()))
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.NULL_STONE_SLAB.get(), 6)
                .pattern("###")
                .define('#', ModBlocks.NULL_STONE.get())
                .unlockedBy("has_stone", has(ModBlocks.NULL_STONE.get()))
                .save(output);

        // Забор
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModBlocks.DUSKWILLOW_FENCE.get(), 3)
                .pattern("#S#")
                .pattern("#S#")
                .define('#', ModBlocks.DUSKWILLOW_PLANKS.get())
                .define('S', net.minecraft.world.item.Items.STICK)
                .unlockedBy("has_planks", has(ModBlocks.DUSKWILLOW_PLANKS.get()))
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModBlocks.NULL_FENCE.get(), 3)
                .pattern("#S#")
                .pattern("#S#")
                .define('#', ModBlocks.NULL_PLANKS.get())
                .define('S', net.minecraft.world.item.Items.STICK)
                .unlockedBy("has_planks", has(ModBlocks.NULL_PLANKS.get()))
                .save(output);

        // Калитка
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModBlocks.DUSKWILLOW_FENCE_GATE.get(), 1)
                .pattern("S#S")
                .pattern("S#S")
                .define('#', ModBlocks.DUSKWILLOW_PLANKS.get())
                .define('S', net.minecraft.world.item.Items.STICK)
                .unlockedBy("has_planks", has(ModBlocks.DUSKWILLOW_PLANKS.get()))
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModBlocks.NULL_FENCE_GATE.get(), 1)
                .pattern("S#S")
                .pattern("S#S")
                .define('#', ModBlocks.NULL_PLANKS.get())
                .define('S', net.minecraft.world.item.Items.STICK)
                .unlockedBy("has_planks", has(ModBlocks.NULL_PLANKS.get()))
                .save(output);

        //Zircon

        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModItems.ZIRCON_TORCH_ITEM.get(), 4)
                .pattern("#")
                .pattern("S")
                .define('#', ModItems.ZIRCON.get())
                .define('S', net.minecraft.world.item.Items.STICK)
                .unlockedBy("has_zircon", has(ModItems.ZIRCON.get()))

                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.ZIRCON_FERTILIZER.get(), 3)
                .pattern("S#")
                .pattern("# ")
                .define('#', ModItems.ZIRCON.get())
                .define('S', Items.BONE_MEAL)
                .unlockedBy("has_zircon", has(ModItems.ZIRCON.get()))

                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.ZIRCON_CAMPFIRE.get(), 1)
                .pattern(" H ")
                .pattern("HSH")
                .pattern("###")
                .define('S', ModItems.ZIRCON.get())
                .define('H', Items.STICK)
                .define('#', ModBlocks.NULL_LOG.get())
                .unlockedBy("has_zircon", has(ModItems.ZIRCON.get()))

                .save(output);

        // Дверь
        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModBlocks.DUSKWILLOW_DOOR.get(), 3)
                .pattern("##")
                .pattern("##")
                .pattern("##")
                .define('#', ModBlocks.DUSKWILLOW_PLANKS.get())
                .unlockedBy("has_planks", has(ModBlocks.DUSKWILLOW_PLANKS.get()))
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModBlocks.NULL_DOOR.get(), 3)
                .pattern("##")
                .pattern("##")
                .pattern("##")
                .define('#', ModBlocks.NULL_PLANKS.get())
                .unlockedBy("has_planks", has(ModBlocks.NULL_PLANKS.get()))
                .save(output);

        // Люк
        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModBlocks.DUSKWILLOW_TRAPDOOR.get(), 2)
                .pattern("###")
                .pattern("###")
                .define('#', ModBlocks.DUSKWILLOW_PLANKS.get())
                .unlockedBy("has_planks", has(ModBlocks.DUSKWILLOW_PLANKS.get()))
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModBlocks.NULL_TRAPDOOR.get(), 2)
                .pattern("###")
                .pattern("###")
                .define('#', ModBlocks.NULL_PLANKS.get())
                .unlockedBy("has_planks", has(ModBlocks.NULL_PLANKS.get()))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModBlocks.NULL_SIGN.get(), 3)
                .pattern("###")
                .pattern("###")
                .pattern(" L ")
                .define('#', ModBlocks.NULL_PLANKS.get())
                .define('L', Items.STICK)
                .unlockedBy("has_planks", has(ModBlocks.NULL_PLANKS.get()))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModBlocks.NULL_HANGING_SIGN.get(), 6)
                .pattern("# #")
                .pattern("LLL")
                .pattern("LLL")
                .define('L', ModBlocks.STRIPPED_NULL_LOG.get())
                .define('#', Items.CHAIN)
                .unlockedBy("has_planks", has(ModBlocks.NULL_PLANKS.get()))
                .save(output);



        // Кнопка
        ShapelessRecipeBuilder.shapeless(RecipeCategory.REDSTONE, ModBlocks.DUSKWILLOW_BUTTON.get(), 1)
                .requires(ModBlocks.DUSKWILLOW_PLANKS.get())
                .unlockedBy("has_planks", has(ModBlocks.DUSKWILLOW_PLANKS.get()))
                .save(output);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.REDSTONE, ModBlocks.NULL_BUTTON.get(), 1)
                .requires(ModBlocks.NULL_PLANKS.get())
                .unlockedBy("has_planks", has(ModBlocks.NULL_PLANKS.get()))
                .save(output);

        // Плита давления
        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModBlocks.DUSKWILLOW_PRESSURE_PLATE.get(), 1)
                .pattern("##")
                .define('#', ModBlocks.DUSKWILLOW_PLANKS.get())
                .unlockedBy("has_planks", has(ModBlocks.DUSKWILLOW_PLANKS.get()))
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModBlocks.NULL_PRESSURE_PLATE.get(), 1)
                .pattern("##")
                .define('#', ModBlocks.NULL_PLANKS.get())
                .unlockedBy("has_planks", has(ModBlocks.NULL_PLANKS.get()))
                .save(output);

        // generators

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.DREAM_GENERATOR.get())
                .pattern("ISI")
                .pattern("SBS")
                .pattern("ISI")
                .define('I', Items.IRON_INGOT)
                .define('S', Items.SMOOTH_STONE)
                .define('B', Items.STRING)
                .unlockedBy("has_iron", has(Items.IRON_INGOT))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.DREAM_ADVANCED_GENERATOR.get())
                .pattern("ISI")
                .pattern("SBS")
                .pattern("ISI")
                .define('I', Items.GOLD_INGOT)
                .define('S', ModItems.LUCID_ESSENCE)
                .define('B', ModBlocks.DREAM_GENERATOR)
                .unlockedBy("has_lucid_essence", has(ModItems.LUCID_ESSENCE))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.DREAM_ELITE_GENERATOR.get())
                .pattern("ITI")
                .pattern("SBS")
                .pattern("ITI")
                .define('I', Items.DIAMOND)
                .define('T', ModTags.Items.KNOWLEDGE_BLOCKS)
                .define('S', ModBlocks.SURREAL_GLOWCRYSTAL)
                .define('B', ModBlocks.DREAM_ADVANCED_GENERATOR)
                .unlockedBy("has_adv_generator", has(ModBlocks.DREAM_ADVANCED_GENERATOR))
                .save(output);


        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.LUCID_CATCHER.get())
                .pattern("  I")
                .pattern("SBD")
                .pattern("I  ")
                .define('I', ModItems.STRANGE_ESSENCE)
                .define('S', ModTags.Items.KNOWLEDGE_BLOCKS)
                .define('D', ModBlocks.SURREAL_GLOWCRYSTAL)
                .define('B', ModItems.DREAM_CATCHER)
                .unlockedBy("has_dream_catcher", has(ModItems.DREAM_CATCHER))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.METEOR_MOUNT_ITEM.get())
                .pattern("ISI")
                .pattern("DBD")
                .pattern("ISI")
                .define('S', ModItems.STRANGE_ESSENCE)
                .define('I', ModTags.Items.ASTEROID_BLOCKS)
                .define('D', Items.MAGMA_CREAM)
                .define('B', ModItems.METEOR_CORE)
                .unlockedBy("has_meteor_core", has(ModItems.METEOR_CORE))
                .save(output);

    }

    private static void stoneShapes(RecipeOutput output, Block base, Block slab, Block stairs) {
        slabBuilder(RecipeCategory.BUILDING_BLOCKS, slab, Ingredient.of(base))
                .unlockedBy(getHasName(base), has(base)).save(output);
        stairBuilder(stairs, Ingredient.of(base))
                .unlockedBy(getHasName(base), has(base)).save(output);
        cutStone(output, base, slab, 2);
        cutStone(output, base, stairs, 1);
    }

    private static void cutStone(RecipeOutput output, Block base, Block result, int count) {
        var id = ResourceLocation.fromNamespaceAndPath(LostDreams.MOD_ID,
                getConversionRecipeName(result, base) + "_stonecutting");
        SingleItemRecipeBuilder.stonecutting(Ingredient.of(base), RecipeCategory.BUILDING_BLOCKS, result, count)
                .unlockedBy(getHasName(base), has(base)).save(output, id);
    }
}
