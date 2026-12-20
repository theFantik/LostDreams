package net.fantik.lostdreams.world.feature;

import com.mojang.serialization.Codec;
import net.fantik.lostdreams.LostDreams;
import net.fantik.lostdreams.block.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockIgnoreProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

public class NullCaveSpawnerFeature extends Feature<NoneFeatureConfiguration> {
    private static final ResourceLocation TEMPLATE = ResourceLocation.fromNamespaceAndPath(
            LostDreams.MOD_ID, "underground/null_bug_spawner");
    private static final int MAX_SUPPORT = 3;

    public NullCaveSpawnerFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        var template = level.getLevel().getStructureManager().get(TEMPLATE);
        if (template.isEmpty()) return false;
        var origin = context.origin();
        RandomSource random = context.random();
        Rotation rotation = Rotation.getRandom(random);
        var size = template.get().getSize(rotation);
        var cursor = new BlockPos.MutableBlockPos();
        // Keep the entire search in the 3 x 3 writable chunk region.
        for (int attempt = 0; attempt < 9; attempt++) {
            int x = origin.getX() + (attempt == 0 ? 0 : random.nextInt(17) - 8);
            int z = origin.getZ() + (attempt == 0 ? 0 : random.nextInt(17) - 8);
            for (int dy = 0; dy <= 36; dy++) {
                int y = origin.getY() + (dy % 2 == 0 ? dy / 2 : -(dy + 1) / 2);
                if (y < level.getMinBuildHeight() + 5 || y + size.getY() > 60) continue;
                cursor.set(x, y, z);
                if (!level.isEmptyBlock(cursor) || !level.getBlockState(cursor.below()).isSolidRender(level, cursor.below())) continue;
                var base = fit(level, cursor.immutable(), size);
                if (base == null || nearbySpawner(level, origin, base)) continue;
                return build(level, template.get(), base, size, rotation, random);
            }
        }
        return false;
    }

    // The floor rests on the highest point. Reject deep holes, liquids and low ceilings
    // before writing anything, including the space above both chest lids.
    private static BlockPos fit(WorldGenLevel level, BlockPos center, Vec3i size) {
        var start = center.offset(-size.getX() / 2, 0, -size.getZ() / 2);
        int highest = 0;
        int lowest = 0;
        var pos = new BlockPos.MutableBlockPos();
        for (int x = 0; x < size.getX(); x++) {
            for (int z = 0; z < size.getZ(); z++) {
                int dy = MAX_SUPPORT;
                while (dy >= -MAX_SUPPORT - 1 && level.isEmptyBlock(pos.setWithOffset(start, x, dy, z))) dy--;
                if (dy < -MAX_SUPPORT - 1 || dy == MAX_SUPPORT) return null;
                var ground = level.getBlockState(pos);
                if (!ground.isSolidRender(level, pos) || ground.hasBlockEntity() || !ground.getFluidState().isEmpty()) return null;
                highest = Math.max(highest, dy + 1);
                lowest = Math.min(lowest, dy + 1);
                if (highest - lowest > MAX_SUPPORT) return null;
            }
        }
        var base = start.above(highest);
        if (base.getY() + size.getY() > 60) return null;
        for (int x = 0; x < size.getX(); x++) {
            for (int z = 0; z < size.getZ(); z++) {
                for (int y = 0; y < size.getY(); y++) {
                    if (!level.isEmptyBlock(pos.setWithOffset(base, x, y, z))) return null;
                }
            }
        }
        // No exposed ledges or open plains.
        for (int h = size.getY(); h <= 36; h++) {
            pos.setWithOffset(base, size.getX() / 2, h, size.getZ() / 2);
            if (level.getBlockState(pos).isSolidRender(level, pos)) return base;
        }
        return null;
    }

    private static boolean nearbySpawner(WorldGenLevel level, BlockPos origin, BlockPos base) {
        int cx = origin.getX() >> 4;
        int cz = origin.getZ() >> 4;
        for (int x = cx - 1; x <= cx + 1; x++) {
            for (int z = cz - 1; z <= cz + 1; z++) {
                if (!level.hasChunk(x, z)) continue;
                for (BlockPos pos : level.getChunk(x, z).getBlockEntitiesPos()) {
                    if (pos.distSqr(base) <= 20 * 20 && level.getBlockState(pos).is(Blocks.SPAWNER)) return true;
                }
            }
        }
        return false;
    }

    private static boolean build(WorldGenLevel level, StructureTemplate template, BlockPos base,
                                 Vec3i size, Rotation rotation, RandomSource random) {
        var pivot = new BlockPos(template.getSize().getX() / 2, 0, template.getSize().getZ() / 2);
        var settings = new StructurePlaceSettings().setRotation(rotation).setRotationPivot(pivot)
                .addProcessor(BlockIgnoreProcessor.STRUCTURE_AND_AIR);
        if (!template.placeInWorld(level, base, base, settings, random, 2)) return false;
        for (int x = 0; x < size.getX(); x++) {
            for (int z = 0; z < size.getZ(); z++) {
                var pos = base.offset(x, 0, z);
                if (level.isEmptyBlock(pos)) continue;
                for (int d = 1; d <= MAX_SUPPORT && level.isEmptyBlock(pos.below(d)); d++) {
                    level.setBlock(pos.below(d), ModBlocks.NULL_CRACKED_BRICKS.get().defaultBlockState(), 2);
                }
            }
        }
        return true;
    }
}
