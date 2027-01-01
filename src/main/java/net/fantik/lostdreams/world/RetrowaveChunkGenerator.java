package net.fantik.lostdreams.world;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.fantik.lostdreams.LostDreams;
import net.fantik.lostdreams.block.ModBlocks;
import net.fantik.lostdreams.block.custom.RetrowaveGroundBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.WorldGenRegion;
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
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.blending.Blender;
import net.minecraft.world.level.levelgen.synth.SimplexNoise;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public final class RetrowaveChunkGenerator extends ChunkGenerator {

    public static final MapCodec<RetrowaveChunkGenerator> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(BiomeSource.CODEC.fieldOf("biome_source").forGetter(g -> g.biomeSource))
                    .apply(instance, RetrowaveChunkGenerator::new));
    private static final int MIN_Y = -64;
    private static final int GEN_DEPTH = 384;
    private static final int SPACING = 3;
    private static final ResourceLocation HILLS = ResourceLocation.fromNamespaceAndPath(LostDreams.MOD_ID, "retrowave_hills");
    private final BlockState[] panels = new BlockState[4];
    private final BlockState stone = ModBlocks.RETROWAVE_STONE.get().defaultBlockState();
    private final BlockState node = ModBlocks.RETROWAVE_NODE.get().defaultBlockState();

    public RetrowaveChunkGenerator(BiomeSource biomes) {
        super(biomes);
        for (int i = 0; i < panels.length; i++) {
            panels[i] = ModBlocks.RETROWAVE_GROUND.get().defaultBlockState().setValue(RetrowaveGroundBlock.PANEL, i);
        }
    }

    @Override
    protected MapCodec<? extends ChunkGenerator> codec() {
        return CODEC;
    }

    private static SimplexNoise noise(RandomState random) {
        return new SimplexNoise(random.getOrCreateRandomFactory(HILLS).fromHashOf("hills"));
    }

    private static int height(SimplexNoise n, int x, int z) {
        double ridges = n.getValue(x / 61.0, z / 61.0);
        double waves = n.getValue(x / 26.0 + 153, z / 26.0 - 41);
        double detail = n.getValue(x / 11.0 - 51, z / 11.0 + 79);
        return 65 + (int) Math.round(7.4 * ridges + 4.0 * waves + 0.58 * detail);
    }

    // Broad caverns joined by narrower winding passages. Keep the surface grid and bottom intact.
    private static boolean cave(SimplexNoise noise, int x, int y, int z, int surface) {
        int cover = Math.min(surface - y, y - MIN_Y);
        if (cover < 5) return false;
        double taper = Math.min(1, (cover - 4) / 9.0);
        double gallery = noise.getValue(x / 37.0, y / 20.0, z / 37.0);
        if (gallery > 1 - 0.47 * taper) return true;
        return Math.abs(gallery) < 0.24 * taper
                && Math.abs(noise.getValue(x / 29.0 + 82, y / 19.0, z / 29.0 - 116)) < 0.21 * taper;
    }

    private BlockState underground(SimplexNoise noise, int x, int y, int z, int surface, int grid) {
        if (!cave(noise, x, y, z, surface)) return stone;
        // Echo occasional grid crossings on cave floors, leaving low passages clear.
        if (grid == 3 && (x + 2 * z) % (5 * SPACING) == 0
                && !cave(noise, x, y - 1, z, surface) && cave(noise, x, y + 1, z, surface)) return node;
        return Blocks.AIR.defaultBlockState();
    }

    private static int panel(int x, int z) {
        return (x % SPACING == 0 ? 1 : 0) | (z % SPACING == 0 ? 2 : 0);
    }

    @Override
    public CompletableFuture<ChunkAccess> fillFromNoise(Blender blender, RandomState random,
                                                        StructureManager structures, ChunkAccess chunk) {
        var n = noise(random);
        var pos = new BlockPos.MutableBlockPos();
        int x0 = chunk.getPos().getMinBlockX(), z0 = chunk.getPos().getMinBlockZ();
        for (int x = x0; x < x0 + 16; x++) {
            for (int z = z0; z < z0 + 16; z++) {
                int y = height(n, x, z);
                int grid = panel(x, z);
                for (int h = MIN_Y; h < y; h++) {
                    BlockState state = underground(n, x, h, z, y, grid);
                    if (!state.isAir()) chunk.setBlockState(pos.set(x, h, z), state, false);
                }
                chunk.setBlockState(pos.set(x, y, z), panels[grid], false);
                if (grid == 3) chunk.setBlockState(pos.set(x, y + 1, z), node, false);
            }
        }
        return CompletableFuture.completedFuture(chunk);
    }

    @Override
    public int getBaseHeight(int x, int z, Heightmap.Types type, LevelHeightAccessor level, RandomState random) {
        int y = height(noise(random), x, z);
        return y + (panel(x, z) == 3 && type.isOpaque().test(node) ? 2 : 1);
    }

    @Override
    public NoiseColumn getBaseColumn(int x, int z, LevelHeightAccessor level, RandomState random) {
        BlockState[] blocks = new BlockState[GEN_DEPTH];
        var n = noise(random);
        int top = height(n, x, z) - MIN_Y;
        int grid = panel(x, z);
        for (int i = 0; i < top; i++) {
            blocks[i] = underground(n, x, MIN_Y + i, z, MIN_Y + top, grid);
        }
        blocks[top] = panels[grid];
        Arrays.fill(blocks, top + 1, GEN_DEPTH, Blocks.AIR.defaultBlockState());
        if (grid == 3) blocks[top + 1] = node;
        return new NoiseColumn(MIN_Y, blocks);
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
        info.add("Retrowave");
    }
}
