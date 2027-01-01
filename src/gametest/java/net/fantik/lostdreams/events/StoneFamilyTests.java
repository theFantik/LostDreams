package net.fantik.lostdreams.events;

import net.fantik.lostdreams.LostDreams;
import net.fantik.lostdreams.block.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.List;

@GameTestHolder(LostDreams.MOD_ID)
@PrefixGameTestTemplate(false)
public class StoneFamilyTests {
    @GameTest(template = "empty", batch = "stone_families")
    public static void craftingAndStonecutting(GameTestHelper helper) {
        for (var family : ModBlocks.STONE_FAMILIES) {
            var stone = family.stone().get();
            var bricks = family.bricks().get();
            var block = new ItemStack(stone);
            craft(helper, bricks, 4, 2, block, block, block, block);
            checkShapes(helper, stone, family.slab().get(), family.stairs().get());
            checkShapes(helper, bricks, family.brickSlab().get(), family.brickStairs().get());
            cut(helper, stone, bricks, 1);
            cut(helper, stone, family.brickSlab().get(), 2);
            cut(helper, stone, family.brickStairs().get(), 1);
        }
        helper.succeed();
    }

    private static void checkShapes(GameTestHelper helper, Block base, Block slab, Block stairs) {
        var b = new ItemStack(base);
        var air = ItemStack.EMPTY;
        craft(helper, slab, 6, 3, b, b, b);
        craft(helper, stairs, 4, 3, b, air, air, b, b, air, b, b, b);
        cut(helper, base, slab, 2);
        cut(helper, base, stairs, 1);
    }

    private static void craft(GameTestHelper helper, Block expected, int count, int width, ItemStack... parts) {
        var level = helper.getLevel();
        var input = CraftingInput.of(width, parts.length / width, List.of(parts));
        var output = level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, input, level)
                .orElseThrow().value().assemble(input, level.registryAccess());
        helper.assertTrue(output.is(expected.asItem()) && output.getCount() == count, "Bad craft for " + expected);
    }

    private static void cut(GameTestHelper helper, Block base, Block expected, int count) {
        var level = helper.getLevel();
        var input = new SingleRecipeInput(new ItemStack(base));
        var matches = level.getRecipeManager().getRecipesFor(RecipeType.STONECUTTING, input, level).stream()
                .map(recipe -> recipe.value().assemble(input, level.registryAccess()))
                .filter(stack -> stack.is(expected.asItem()) && stack.getCount() == count).count();
        helper.assertTrue(matches == 1, "Bad stonecutting recipe for " + base + " -> " + expected);
    }

    @GameTest(template = "empty", batch = "stone_families")
    public static void tagsAndDrops(GameTestHelper helper) {
        for (var family : ModBlocks.STONE_FAMILIES) {
            var bricks = family.bricks().get();
            helper.assertTrue(bricks.defaultBlockState().is(BlockTags.STONE_BRICKS)
                    && new ItemStack(bricks).is(ItemTags.STONE_BRICKS), "Missing brick tag for " + bricks);
            checkDrops(helper, bricks.defaultBlockState(), 1);
            for (var stairs : List.of(family.stairs().get(), family.brickStairs().get())) {
                helper.assertTrue(stairs.defaultBlockState().is(BlockTags.STAIRS)
                        && new ItemStack(stairs).is(ItemTags.STAIRS), "Missing stairs tag for " + stairs);
                checkDrops(helper, stairs.defaultBlockState(), 1);
            }
            for (var slab : List.of(family.slab().get(), family.brickSlab().get())) {
                var state = slab.defaultBlockState();
                helper.assertTrue(state.is(BlockTags.SLABS) && new ItemStack(slab).is(ItemTags.SLABS),
                        "Missing slab tag for " + slab);
                checkDrops(helper, state, 1);
                checkDrops(helper, state.setValue(SlabBlock.TYPE, SlabType.DOUBLE), 2);
            }
        }
        helper.succeed();
    }

    private static void checkDrops(GameTestHelper helper, BlockState state, int count) {
        helper.assertTrue(new ItemStack(Items.WOODEN_PICKAXE).isCorrectToolForDrops(state),
                "Pickaxe cannot mine " + state);
        var drops = Block.getDrops(state, helper.getLevel(), helper.absolutePos(new BlockPos(1, 1, 1)), null);
        helper.assertTrue(drops.stream().allMatch(stack -> stack.is(state.getBlock().asItem()))
                && drops.stream().mapToInt(ItemStack::getCount).sum() == count, "Wrong drop for " + state);
    }
}
