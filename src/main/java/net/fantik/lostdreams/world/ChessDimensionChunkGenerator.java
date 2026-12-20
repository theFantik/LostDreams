package net.fantik.lostdreams.world;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.fantik.lostdreams.LostDreams;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.util.Mth;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.PositionalRandomFactory;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.blending.Blender;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class ChessDimensionChunkGenerator extends ChunkGenerator {

    // ── Codec ─────────────────────────────────────────────────────────────────
    public static final MapCodec<ChessDimensionChunkGenerator> CODEC =
            RecordCodecBuilder.mapCodec(instance -> instance.group(
                    BiomeSource.CODEC.fieldOf("biome_source")
                            .forGetter(generator -> generator.biomeSource)
            ).apply(instance, ChessDimensionChunkGenerator::new));

    public ChessDimensionChunkGenerator(BiomeSource biomeSource) {
        super(biomeSource);
    }

    private static final int MIN_Y = -64;
    private static final int GEN_DEPTH = 384;
    private static final BlockState AIR = Blocks.AIR.defaultBlockState();
    private static final ResourceLocation WORLD = ResourceLocation.fromNamespaceAndPath(LostDreams.MOD_ID, "chess_world");

    @Override
    protected MapCodec<? extends ChunkGenerator> codec() {
        return CODEC;
    }

    @Override
    public CompletableFuture<ChunkAccess> fillFromNoise(Blender blender, RandomState random,
                                                         StructureManager structures, ChunkAccess chunk) {
        var factory = random.getOrCreateRandomFactory(WORLD);
        var landscape = landscape(factory);
        int x0 = chunk.getPos().getMinBlockX();
        int z0 = chunk.getPos().getMinBlockZ();
        int size = ChessLandscape.CELL;
        var pos = new BlockPos.MutableBlockPos();
        BlockState[] column = new BlockState[GEN_DEPTH];
        for (int tx = Math.floorDiv(x0, size); tx <= Math.floorDiv(x0 + 15, size); tx++) {
            for (int tz = Math.floorDiv(z0, size); tz <= Math.floorDiv(z0 + 15, size); tz++) {
                var tile = landscape.new Tile(tx, tz);
                int endX = Math.min(x0 + 16, (tx + 1) * size);
                int endZ = Math.min(z0 + 16, (tz + 1) * size);
                for (int x = Math.max(x0, tx * size); x < endX; x++) {
                    for (int z = Math.max(z0, tz * size); z < endZ; z++) {
                        buildColumn(column, tile, x, z, factory);
                        for (int i = 0; i < column.length; i++) {
                            if (column[i] != AIR) chunk.setBlockState(pos.set(x, MIN_Y + i, z), column[i], false);
                        }
                    }
                }
            }
        }
        return CompletableFuture.completedFuture(chunk);
    }

    private static ChessLandscape landscape(PositionalRandomFactory factory) {
        return new ChessLandscape(factory.fromHashOf("chess_courts").nextLong());
    }

    private void buildColumn(BlockState[] states, ChessLandscape.Tile tile, int x, int z,
                             PositionalRandomFactory factory) {
        int ground = tile.height(x, z);
        Arrays.fill(states, 0, ground - MIN_Y + 1, tile.underground());
        Arrays.fill(states, ground - MIN_Y + 1, states.length, AIR);
        tile.decorate(states, MIN_Y, x, z, ground);
        // Старые камеры и две сети тоннелей. На равнинах входы встречаются чаще.
        double threshold = tile.isPlain() ? 0.50 : 0.75;
        if (noise2D(x * 0.006, z * 0.006, factory) >= threshold) {
            double exit = caveExitNoise(x, z, factory);
            int ceiling = tile.allowsCaveEntrance(x, z) ? ground : ground - 8;
            for (int y = MIN_Y + 8; y <= ceiling; y++) {
                if (isCave(x, y, z, factory, ground, exit)) states[y - MIN_Y] = AIR;
            }
        }
    }

    private BlockState[] sample(int x, int z, RandomState random) {
        var factory = random.getOrCreateRandomFactory(WORLD);
        var tile = landscape(factory).new Tile(Math.floorDiv(x, ChessLandscape.CELL),
                Math.floorDiv(z, ChessLandscape.CELL));
        BlockState[] column = new BlockState[GEN_DEPTH];
        buildColumn(column, tile, x, z, factory);
        return column;
    }

    @Override
    public int getBaseHeight(int x, int z, Heightmap.Types type, LevelHeightAccessor level, RandomState random) {
        BlockState[] column = sample(x, z, random);
        int bottom = Math.max(level.getMinBuildHeight(), MIN_Y);
        for (int y = Math.min(level.getMaxBuildHeight(), MIN_Y + GEN_DEPTH) - 1; y >= bottom; y--) {
            if (type.isOpaque().test(column[y - MIN_Y])) return y + 1;
        }
        return level.getMinBuildHeight();
    }

    @Override
    public NoiseColumn getBaseColumn(int x, int z, LevelHeightAccessor level, RandomState random) {
        return new NoiseColumn(MIN_Y, sample(x, z, random));
    }

    private double caveExitNoise(int x, int z, PositionalRandomFactory random) {
        double a = noise2D(x * 0.018 + z * 0.011, z * 0.018 - x * 0.009, random);
        if (Math.abs(a) <= 0.82) return 0;
        double b = noise2D(x * 0.031 - 42.0, z * 0.031 + 91.0, random);
        return Math.abs(b) > 0.55 ? Math.abs(noise2D(x * 0.055, z * 0.055, random)) : 0;
    }

    private boolean insideTunnel(int x, int y, int z, PositionalRandomFactory random, double width) {
        return Math.abs(noise3D(x * 0.035, y * 0.022, z * 0.035, random)) < width
                || Math.abs(noise3D(x * 0.041 + 137.0, y * 0.025 + 73.0, z * 0.041 + 251.0, random)) < width;
    }

    private boolean isCave(int x, int y, int z, PositionalRandomFactory random, int surfaceY, double exit) {
        if (y < MIN_Y + 8) return false;
        if (Math.abs(noise3D(x * 0.012, y * 0.010, z * 0.012, random)) > 0.84) return true;
        if (insideTunnel(x, y, z, random, 0.085)) return true;

        int depthFromSurface = surfaceY - y;
        if (depthFromSurface > 14) return false;
        double depthFactor = (14.0 - depthFromSurface) / 14.0;
        if (exit <= 0.92 - depthFactor * 0.12) return false;
        for (int depth = 2; depth <= 10 && y - depth > MIN_Y + 8; depth += 2) {
            if (insideTunnel(x, y - depth, z, random, 0.105)) return true;
        }
        return false;
    }


    private double noise2D(double x, double z, PositionalRandomFactory factory) {
        int a = Mth.floor(x), b = Mth.floor(z);
        return Mth.lerp2(fade(x - a), fade(z - b),
                randomValue(a, 0, b, factory), randomValue(a + 1, 0, b, factory),
                randomValue(a, 0, b + 1, factory), randomValue(a + 1, 0, b + 1, factory));
    }

    private double noise3D(double x, double y, double z, PositionalRandomFactory factory) {
        int a = Mth.floor(x), b = Mth.floor(y), c = Mth.floor(z);
        return Mth.lerp3(fade(x - a), fade(y - b), fade(z - c),
                randomValue(a, b, c, factory), randomValue(a + 1, b, c, factory),
                randomValue(a, b + 1, c, factory), randomValue(a + 1, b + 1, c, factory),
                randomValue(a, b, c + 1, factory), randomValue(a + 1, b, c + 1, factory),
                randomValue(a, b + 1, c + 1, factory), randomValue(a + 1, b + 1, c + 1, factory));
    }

    private double fade(double t) {
        return t * t * (3 - 2 * t);
    }

    private double randomValue(int x, int y, int z, PositionalRandomFactory factory) {
        return factory.at(x, y, z).nextDouble() * 2 - 1;
    }

    @Override
    public void applyCarvers(WorldGenRegion level, long seed, RandomState random, BiomeManager biomeManager,
                             StructureManager structures, ChunkAccess chunk, GenerationStep.Carving step) {}

    @Override
    public void buildSurface(WorldGenRegion level, StructureManager structures, RandomState random, ChunkAccess chunk) {}

    @Override
    public void spawnOriginalMobs(WorldGenRegion level) {}

    @Override
    public int getGenDepth() {
        return GEN_DEPTH;
    }

    @Override
    public int getSeaLevel() {
        return MIN_Y + 1;
    }

    @Override
    public int getMinY() {
        return MIN_Y;
    }

    @Override
    public void addDebugScreenInfo(List<String> info, RandomState random, BlockPos pos) {
        info.add("Chess World");
    }
}
