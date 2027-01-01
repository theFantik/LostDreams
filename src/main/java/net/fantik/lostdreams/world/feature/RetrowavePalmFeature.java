package net.fantik.lostdreams.world.feature;

import com.mojang.serialization.Codec;
import net.fantik.lostdreams.LostDreams;
import net.fantik.lostdreams.block.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public final class RetrowavePalmFeature extends Feature<NoneFeatureConfiguration> {
    public static final TreeGrower GROWER = new TreeGrower("lostdreams:retrowave_palm", Optional.empty(),
            Optional.of(ResourceKey.create(Registries.CONFIGURED_FEATURE,
                    ResourceLocation.fromNamespaceAndPath(LostDreams.MOD_ID, "retrowave_palm"))), Optional.empty());

    public RetrowavePalmFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        var level = context.level();
        var base = context.origin();
        var soil = level.getBlockState(base.below());
        if (!soil.is(ModBlocks.RETROWAVE_GROUND.get()) && !soil.is(BlockTags.DIRT)) return false;
        var random = context.random();
        int height = 7 + random.nextInt(5);
        Direction lean = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        Set<BlockPos> trunk = new HashSet<>();
        Set<BlockPos> leaves = new HashSet<>();
        BlockPos crown = base;
        for (int y = 0; y < height; y++) {
            if (y > 0) crown = crown.above();
            trunk.add(crown);
            if (y == 3 || (height >= 9 && y == 6)) {
                crown = crown.relative(lean);
                trunk.add(crown);
            }
        }
        leaves.add(crown.above());
        leaves.add(crown.above(2));
        for (Direction arm : Direction.Plane.HORIZONTAL) {
            // Arch over the crown and droop at the ends. All fronds are face-connected.
            int length = random.nextBoolean() ? 4 : 5;
            leaves.add(crown.above().relative(arm));
            leaves.add(crown.above().relative(arm, 2));
            for (int i = 1; i <= length; i++) leaves.add(crown.relative(arm, i));
            leaves.add(crown.relative(arm, length).below());
            Direction side = arm.getClockWise();
            leaves.add(crown.relative(arm).relative(side).above());
            leaves.add(crown.relative(arm, 2).relative(side));
            leaves.add(crown.relative(arm, 2).relative(side, 2));
            leaves.add(crown.relative(arm, 2).relative(side, 2).below());
            leaves.add(crown.relative(arm, 2).relative(side, 3).below());
        }

        // Check the entire footprint before changing anything, including across chunk boundaries.
        for (var section : List.of(trunk, leaves)) {
            for (BlockPos pos : section) {
                if (level.isOutsideBuildHeight(pos) || !level.ensureCanWrite(pos)) return false;
                var state = level.getBlockState(pos);
                if (!state.isAir() && !(pos.equals(base) && state.is(ModBlocks.RETROWAVE_PALM_SAPLING.get()))) return false;
            }
        }
        var log = ModBlocks.RETROWAVE_PALM_LOG.get().defaultBlockState();
        var leaf = ModBlocks.RETROWAVE_PALM_LEAVES.get().defaultBlockState();
        for (BlockPos pos : trunk) level.setBlock(pos, log, 2);
        for (BlockPos pos : leaves) {
            level.setBlock(pos, leaf.setValue(LeavesBlock.DISTANCE, pos.distManhattan(crown)), 2);
        }
        return true;
    }
}
