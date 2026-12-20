package net.fantik.lostdreams.world.feature;

import net.fantik.lostdreams.LostDreams;
import net.fantik.lostdreams.util.IslandShapeUtil;
import net.fantik.lostdreams.world.dimension.SkyBlockDimension;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.BitSet;
import java.util.HashSet;

@GameTestHolder(LostDreams.MOD_ID)
@PrefixGameTestTemplate(false)
public class IslandTests {
    // The test server keeps dimension files across runs. Use the current batch's coordinates
    // above the natural islands, with room between tests for the full island radius.
    private static BlockPos site(GameTestHelper helper, int y) {
        return helper.absolutePos(BlockPos.ZERO).atY(y);
    }

    @GameTest(template = "empty")
    public static void flatAndVariedIslands(GameTestHelper helper) {
        var level = helper.getLevel().getServer().getLevel(SkyBlockDimension.SKYBLOCK_KEY);
        var shapes = new HashSet<BitSet>();
        var bricks = Blocks.BRICKS.defaultBlockState();
        for (int seed = 0; seed < 4; seed++) {
            BlockPos base = site(helper, 155 + seed * 16);
            int y = IslandShapeUtil.buildIsland(level, base, 7, 7, RandomSource.create(seed), bricks, bricks, bricks);
            BitSet shape = new BitSet();
            for (int x = -7; x <= 7; x++) {
                for (int z = -7; z <= 7; z++) {
                    BlockPos top = base.offset(x, y, z);
                    boolean present = level.getBlockState(top).is(Blocks.BRICKS);
                    helper.assertTrue(level.isEmptyBlock(top.above()), "Raised block at " + top);
                    helper.assertTrue(present || level.isEmptyBlock(top.below()), "Uneven surface at " + top);
                    if (Math.abs(x) <= 2 && Math.abs(z) <= 2) helper.assertTrue(present, "Hole at " + top);
                    if (present) shape.set((x + 7) * 15 + z + 7);
                }
            }
            shapes.add(shape);
        }
        helper.assertTrue(shapes.size() > 1, "Same outline for all seeds");
        helper.succeed();
    }

    private static BlockPos generate(GameTestHelper helper, ServerLevel level, BlockPos base, int seed, Block top) {
        boolean placed = ModFeatures.SKYBLOCK_FLOATING_ISLANDS.get().place(NoneFeatureConfiguration.INSTANCE,
                level, level.getChunkSource().getGenerator(), RandomSource.create(seed), base);
        helper.assertTrue(placed, "Failed to generate island");
        for (int dy = 3; dy >= 0; dy--) {
            if (level.getBlockState(base.above(dy)).is(top)) return base.above(dy);
        }
        helper.fail("Missing " + top + " for seed " + seed);
        return base;
    }

    @GameTest(template = "empty")
    public static void islandLakeHasSolidBasin(GameTestHelper helper) {
        var level = helper.getLevel().getServer().getLevel(SkyBlockDimension.SKYBLOCK_KEY);
        // A shallow, rounded island and a tapered island.
        for (int seed : new int[]{119, 168}) {
            BlockPos base = site(helper, seed == 119 ? 175 : 205).north(64);
            BlockPos center = generate(helper, level, base, seed, Blocks.WATER);
            for (BlockPos pos : BlockPos.betweenClosed(center.offset(-8, -8, -6), center.offset(8, 0, 6))) {
                if (!level.getFluidState(pos).is(Fluids.WATER)) continue;
                helper.assertTrue(!level.isEmptyBlock(pos.below()), "Hole under water at " + pos);
                for (Direction side : Direction.Plane.HORIZONTAL) {
                    helper.assertTrue(!level.isEmptyBlock(pos.relative(side)), "Open lake edge at " + pos);
                }
            }
        }
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void supportedHouseAndDeserts(GameTestHelper helper) {
        var level = helper.getLevel().getServer().getLevel(SkyBlockDimension.SKYBLOCK_KEY);
        // These feature seeds select the brick, sand and red sand variants.
        BlockPos foundation = generate(helper, level, site(helper, 160).south(64), 18, Blocks.BRICKS);
        for (int x = -2; x <= 2; x++) {
            for (int z = -2; z <= 2; z++) {
                BlockPos pos = foundation.offset(x, 0, z);
                helper.assertTrue(level.getBlockState(pos.above()).is(Blocks.MUD), "No floor above " + pos);
                helper.assertTrue(level.getBlockState(pos).is(Blocks.BRICKS), "Missing foundation at " + pos);
            }
        }
        for (int seed : new int[]{1, 7}) {
            var sand = seed == 1 ? Blocks.SAND : Blocks.RED_SAND;
            BlockPos base = site(helper, seed == 1 ? 185 : 215).south(64);
            BlockPos center = generate(helper, level, base, seed, sand);
            for (BlockPos pos : BlockPos.betweenClosed(center.offset(-2, 0, -2), center.offset(2, 0, 2))) {
                helper.assertTrue(level.getBlockState(pos).is(sand), "Uneven desert at " + pos);
                helper.assertTrue(!level.isEmptyBlock(pos.below()), "Unsupported sand at " + pos);
                helper.assertTrue(!level.getBlockState(pos.above()).is(sand), "Extra sand above " + pos);
            }
        }
        helper.succeed();
    }
}
