package net.fantik.lostdreams.world;

import net.fantik.lostdreams.LostDreams;
import net.fantik.lostdreams.block.ModBlocks;
import net.fantik.lostdreams.world.dimension.ChessDimension;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.Arrays;
import java.util.Set;

@GameTestHolder(LostDreams.MOD_ID)
@PrefixGameTestTemplate(false)
public class ChessTests {
    @GameTest(template = "empty", timeoutTicks = 300)
    public static void chessColumnsMatchChunks(GameTestHelper helper) {
        var level = helper.getLevel().getServer().getLevel(ChessDimension.CHESS_KEY);
        var generator = level.getChunkSource().getGenerator();
        var random = level.getChunkSource().randomState();
        // Borders on both sides of zero, roofs, the suspended board, king, knight, stairs and torch.
        int[][] points = {{-33, -27}, {-32, -27}, {-1, -17}, {0, -17}, {4, 31}, {-14, 4},
                {13, 15}, {13, 16}, {-2, 32}, {26, 26}, {27, 27}, {144, -166}, {-145, 166}};
        for (int[] p : points) {
            int x = p[0], z = p[1];
            var column = generator.getBaseColumn(x, z, level, random);
            var chunk = level.getChunkAt(new BlockPos(x, 64, z));
            var pos = new BlockPos.MutableBlockPos();
            for (int y = level.getMinBuildHeight(); y < level.getMaxBuildHeight(); y++) {
                var actual = chunk.getBlockState(pos.set(x, y, z));
                helper.assertTrue(actual.equals(column.getBlock(y)), "Inconsistent chess column at " + pos);
            }
            for (var type : new Heightmap.Types[]{Heightmap.Types.WORLD_SURFACE, Heightmap.Types.OCEAN_FLOOR}) {
                int expected = generator.getBaseHeight(x, z, type, level, random);
                helper.assertTrue(expected == level.getHeight(type, x, z), "Height mismatch at " + x + ", " + z);
            }
        }
        helper.assertTrue(level.getBlockState(new BlockPos(-2, 67, 32)).is(ModBlocks.STURDY_TORCH.get()), "Missing lamp");
        helper.assertTrue(level.getBlockState(new BlockPos(4, 89, 31)).is(ModBlocks.CHESS_BLACK_PART.get()), "Missing king");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void chessBoardParityAndPalette(GameTestHelper helper) {
        var allowed = Set.of(ModBlocks.CHESS_BLACK_PART.get(), ModBlocks.CHESS_WHITE_PART.get(),
                ModBlocks.CHESS_GRAY_PART.get(), ModBlocks.CHESS_LIGHTGRAY_PART.get(),
                ModBlocks.CHESS_GRAY_FENCE.get(), ModBlocks.STURDY_TORCH.get(), Blocks.AIR);
        var landscape = new ChessLandscape(12345L);
        var states = new BlockState[384];
        for (int u = -16; u < 16; u++) {
            for (int v = -16; v < 16; v++) {
                var tile = landscape.new Tile(u, v);
                for (int dx = 0; dx < 9; dx++) {
                    for (int dz = 0; dz < 9; dz++) {
                        int x = u * 9 + dx, z = v * 9 + dz;
                        int ground = tile.height(x, z);
                        Arrays.fill(states, Blocks.AIR.defaultBlockState());
                        tile.decorate(states, -64, x, z, ground);
                        BlockState floor = states[ground + 64];
                        boolean light = floor.is(ModBlocks.CHESS_WHITE_PART.get()) || floor.is(ModBlocks.CHESS_LIGHTGRAY_PART.get());
                        if (light != (((u + v) & 1) == 0)) helper.fail("Broken checkerboard at " + x + ", " + z);
                        for (int i = ground + 64; i < 210; i++) {
                            if (!allowed.contains(states[i].getBlock())) helper.fail("Unexpected material " + states[i]);
                        }
                        if (x >= -3 && x < 15 && z >= -21 && z < -3) {
                            boolean white = (((x + 3) / 2 + (z + 21) / 2) & 1) == 0;
                            var block = white ? ModBlocks.CHESS_WHITE_PART : ModBlocks.CHESS_BLACK_PART;
                            if (!states[181].is(block.get()) || !states[180].isAir()) helper.fail("Broken floating board");
                        }
                    }
                }
            }
        }
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void rareOpenPlainsAndCaves(GameTestHelper helper) {
        var level = helper.getLevel().getServer().getLevel(ChessDimension.CHESS_KEY);
        var generator = level.getChunkSource().getGenerator();
        var random = level.getChunkSource().randomState();
        var factory = random.getOrCreateRandomFactory(net.minecraft.resources.ResourceLocation
                .fromNamespaceAndPath(LostDreams.MOD_ID, "chess_world"));
        var landscape = new ChessLandscape(factory.fromHashOf("chess_courts").nextLong());
        int plains = 0;
        boolean chamber = false, entrance = false;
        for (int tx = -128; tx < 128; tx++) {
            for (int tz = -128; tz < 128; tz++) {
                var tile = landscape.new Tile(tx, tz);
                int x = tx * 9 + 4, z = tz * 9 + 4;
                int ground = tile.height(x, z);
                if (tile.isPlain()) {
                    plains++;
                    if ((plains & 7) == 0) {
                        var plain = generator.getBaseColumn(x, z, level, random);
                        for (int y = ground + 1; y < 145; y++) {
                            if (!plain.getBlock(y).isAir()) helper.fail("Structure inside plain at " + x + ", " + z);
                        }
                    }
                }
                if (chamber && entrance || tx % 3 != 0 || tz % 3 != 0) continue;
                var column = generator.getBaseColumn(x, z, level, random);
                if (column.getBlock(ground).isAir() && column.getBlock(ground - 1).isAir()) entrance = true;
                for (int y = -55; y < ground - 12; y++) {
                    if (column.getBlock(y).isAir() && column.getBlock(y + 1).isAir()
                            && !column.getBlock(y - 1).isAir()) chamber = true;
                }
                helper.assertTrue(!column.getBlock(-57).isAir(), "Broken world floor");
            }
        }
        helper.assertTrue(plains > 250 && plains < 10000, "Unexpected number of plain cells " + plains);
        helper.assertTrue(chamber && entrance, "Missing caves or surface entrances");
        helper.succeed();
    }
}
