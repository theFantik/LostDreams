package net.fantik.lostdreams.world;

import net.fantik.lostdreams.LostDreams;
import net.fantik.lostdreams.block.ModBlocks;
import net.fantik.lostdreams.world.dimension.RetrowaveDimension;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.chunk.ProtoChunk;
import net.minecraft.world.level.chunk.UpgradeData;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.blending.Blender;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.HashMap;

@GameTestHolder(LostDreams.MOD_ID)
@PrefixGameTestTemplate(false)
public final class RetrowaveTests {
    @GameTest(template = "empty", batch = "neon", timeoutTicks = 300)
    public static void retrowaveGrid(GameTestHelper helper) {
        var level = helper.getLevel().getServer().getLevel(RetrowaveDimension.KEY);
        var gen = level.getChunkSource().getGenerator();
        var random = level.getChunkSource().randomState();
        // A previous GameTest run may already have saved chunks with a different generator.
        var fresh = new HashMap<ChunkPos, ProtoChunk>();
        int caveBlocks = 0;
        helper.assertTrue(!level.dimensionType().hasFixedTime() && level.dimensionType().ambientLight() == 0,
                "Retrowave should use the regular day/night light cycle");
        for (int x : new int[]{-145, -144, -143, 141, 143, 144}) {
            for (int z = -147; z < -141; z++) {
                int top = gen.getBaseHeight(x, z, Heightmap.Types.OCEAN_FLOOR, level, random) - 1;
                var pos = new BlockPos(x, top, z);
                var chunk = fresh.computeIfAbsent(new ChunkPos(pos), key -> {
                    var raw = new ProtoChunk(key, UpgradeData.EMPTY, level,
                            level.registryAccess().registryOrThrow(Registries.BIOME), null);
                    gen.fillFromNoise(Blender.empty(), random, level.structureManager(), raw).join();
                    return raw;
                });
                var column = gen.getBaseColumn(x, z, level, random);
                helper.assertTrue(chunk.getBlockState(pos).is(ModBlocks.RETROWAVE_GROUND.get())
                        && chunk.getBlockState(pos.below()).is(ModBlocks.RETROWAVE_STONE.get()), "Missing ground " + pos);
                helper.assertTrue(chunk.getBlockState(pos.above()).is(ModBlocks.RETROWAVE_NODE.get())
                        == (x % 3 == 0 && z % 3 == 0), "Broken grid " + pos);
                for (int y = level.getMinBuildHeight(); y <= top + 2; y++) {
                    var expected = column.getBlock(y);
                    helper.assertTrue(expected.equals(chunk.getBlockState(pos.atY(y))), "Column mismatch at " + pos.atY(y));
                    if (y < top && expected.is(ModBlocks.RETROWAVE_NODE.get())) {
                        helper.assertTrue(column.getBlock(y - 1).is(ModBlocks.RETROWAVE_STONE.get())
                                && column.getBlock(y + 1).isAir(), "Unsupported cave node");
                    }
                    if (y < top && expected.isAir()) {
                        helper.assertTrue(y >= level.getMinBuildHeight() + 5 && y <= top - 5, "Open surface or bottom");
                        caveBlocks++;
                    }
                }
                for (var type : new Heightmap.Types[]{Heightmap.Types.WORLD_SURFACE, Heightmap.Types.OCEAN_FLOOR}) {
                    int expected = top + (type.isOpaque().test(column.getBlock(top + 1)) ? 2 : 1);
                    helper.assertTrue(gen.getBaseHeight(x, z, type, level, random) == expected, "Base height mismatch");
                }
            }
        }
        helper.assertTrue(caveBlocks > 0, "Missing caves");
        helper.succeed();
    }

    @GameTest(template = "empty", batch = "neon", timeoutTicks = 300)
    public static void palmSapling(GameTestHelper helper) {
        var level = helper.getLevel().getServer().getLevel(RetrowaveDimension.KEY);
        var base = new BlockPos(175, 130, -112);
        var sapling = ModBlocks.RETROWAVE_PALM_SAPLING.get();
        var ready = sapling.defaultBlockState().setValue(SaplingBlock.STAGE, 1);
        level.setBlock(base.below(), ModBlocks.RETROWAVE_GROUND.get().defaultBlockState(), 2);
        helper.assertTrue(ready.canSurvive(level, base), "Palm sapling must grow on grid ground");
        level.setBlock(base, ready, 2);
        level.setBlock(base.above(2), ModBlocks.RETROWAVE_STONE.get().defaultBlockState(), 2);
        sapling.advanceTree(level, base, ready, level.random);
        helper.assertTrue(level.getBlockState(base).is(sapling) && level.isEmptyBlock(base.above()),
                "A blocked palm must not grow partially");
        level.removeBlock(base.above(2), false);
        sapling.advanceTree(level, base, ready, level.random);
        helper.assertTrue(level.getBlockState(base).is(ModBlocks.RETROWAVE_PALM_LOG.get()), "Palm did not grow");
        int leaves = 0;
        for (var pos : BlockPos.betweenClosed(base.offset(-7, 0, -7), base.offset(7, 13, 7))) {
            var state = level.getBlockState(pos);
            if (state.is(ModBlocks.RETROWAVE_PALM_LEAVES.get())) {
                leaves++;
                helper.assertTrue(state.getValue(LeavesBlock.DISTANCE) < 7, "Orphan leaf");
            }
        }
        for (var pos : BlockPos.betweenClosed(base.offset(-7, -1, -7), base.offset(7, 13, 7))) {
            var state = level.getBlockState(pos);
            if (pos.equals(base.below()) || state.is(ModBlocks.RETROWAVE_PALM_LOG.get())
                    || state.is(ModBlocks.RETROWAVE_PALM_LEAVES.get())) level.removeBlock(pos, false);
        }
        helper.assertTrue(leaves >= 40, "Missing fronds");
        helper.succeed();
    }
}
