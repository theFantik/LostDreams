package net.fantik.lostdreams.world;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.fantik.lostdreams.LostDreams;

import net.fantik.lostdreams.events.ApartmentSpawns;
import net.minecraft.core.Holder;
import net.minecraft.util.random.WeightedRandomList;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.biome.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.*;
import net.minecraft.world.level.levelgen.*;
import net.minecraft.world.level.levelgen.blending.Blender;

import net.neoforged.neoforge.registries.RegisterEvent;

import java.util.List;
import java.util.concurrent.CompletableFuture;

public class GigachrushchevkaChunkGenerator extends ChunkGenerator {

    public static final MapCodec<GigachrushchevkaChunkGenerator> CODEC =
            RecordCodecBuilder.mapCodec(instance ->
                    instance.group(
                            BiomeSource.CODEC.fieldOf("biome_source").forGetter(g -> g.biomeSource),
                            Codec.LONG.fieldOf("seed").forGetter(g -> g.seed)
                    ).apply(instance, GigachrushchevkaChunkGenerator::new));

    private final BiomeSource biomeSource;
    private final long seed;

    public GigachrushchevkaChunkGenerator(BiomeSource biomeSource, long seed) {
        super(biomeSource);
        this.biomeSource = biomeSource;
        this.seed = seed;
    }

    public static void register(RegisterEvent event) {
        event.register(Registries.CHUNK_GENERATOR, helper -> {
            helper.register(
                    ResourceLocation.fromNamespaceAndPath(LostDreams.MOD_ID, "gigachrushchevka"),
                    CODEC
            );
        });
    }

    @Override
    protected MapCodec<? extends ChunkGenerator> codec() {
        return CODEC;
    }

    private static final ResourceLocation CITY =
            ResourceLocation.fromNamespaceAndPath(LostDreams.MOD_ID, "giga_apartments");

    private long citySeed(RandomState random) {
        return seed ^ random.getOrCreateRandomFactory(CITY).fromHashOf("districts").nextLong();
    }

    @Override
    public CompletableFuture<ChunkAccess> fillFromNoise(Blender blender, RandomState random,
                                                        StructureManager structures, ChunkAccess chunk) {
        ApartmentDistrict.generate(citySeed(random), chunk);
        return CompletableFuture.completedFuture(chunk);
    }

    @Override public void buildSurface(WorldGenRegion level, StructureManager sm, RandomState random, ChunkAccess chunk) {}
    @Override public void applyCarvers(WorldGenRegion level, long seed, RandomState random, BiomeManager bm, StructureManager sm, ChunkAccess chunk, GenerationStep.Carving step) {}
    @Override
    public WeightedRandomList<MobSpawnSettings.SpawnerData> getMobsAt(
            Holder<Biome> biome, StructureManager structures, MobCategory category, BlockPos pos) {
        // A Strange Staff can replace the biome, but the physical layers stay in place.
        return ApartmentSpawns.at(category, pos.getY());
    }

    @Override public void spawnOriginalMobs(WorldGenRegion level) {}

    @Override public int getBaseHeight(int x, int z, Heightmap.Types type, LevelHeightAccessor level, RandomState random) {
        BlockState[] column = ApartmentDistrict.column(citySeed(random), x, z);
        for (int y = Math.min(level.getMaxBuildHeight(), getMinY() + column.length) - 1;
             y >= Math.max(level.getMinBuildHeight(), getMinY()); y--) {
            if (type.isOpaque().test(column[y - getMinY()])) return y + 1;
        }
        return level.getMinBuildHeight();
    }

    @Override public NoiseColumn getBaseColumn(int x, int z, LevelHeightAccessor level, RandomState random) {
        return new NoiseColumn(getMinY(), ApartmentDistrict.column(citySeed(random), x, z));
    }

    @Override public void addDebugScreenInfo(List<String> list, RandomState randomState, BlockPos blockPos) {}
    @Override public int getGenDepth() { return ApartmentDistrict.HEIGHT; }
    @Override public int getSeaLevel() { return 0; }
    @Override public int getMinY() { return ApartmentDistrict.MIN_Y; }
}
