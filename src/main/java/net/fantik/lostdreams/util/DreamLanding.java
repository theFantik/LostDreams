package net.fantik.lostdreams.util;

import net.fantik.lostdreams.world.dimension.ChessDimension;
import net.fantik.lostdreams.world.dimension.NullZoneDimension;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

import java.util.Optional;

/** Positions here always refer to the player's feet, not the supporting block. */
public final class DreamLanding {
    private DreamLanding() {}

    static boolean safeFloor(ServerLevel level, BlockPos floor) {
        var state = level.getBlockState(floor);
        return state.getFluidState().isEmpty() && !EntityType.PLAYER.isBlockDangerous(state)
                && !state.is(Blocks.MAGMA_BLOCK) && !state.is(Blocks.CAMPFIRE) && !state.is(Blocks.SOUL_CAMPFIRE)
                && (state.isFaceSturdy(level, floor, Direction.UP) || state.is(Blocks.FARMLAND));
    }

    private static boolean clear(ServerLevel level, BlockPos pos) {
        var state = level.getBlockState(pos);
        return state.isAir() || state.is(Blocks.POTATOES) || state.is(Blocks.LIGHT);
    }

    public static boolean safe(ServerLevel level, BlockPos feet) {
        return feet.getY() > level.getMinBuildHeight() && feet.getY() + 1 < level.getMaxBuildHeight()
                && level.getWorldBorder().isWithinBounds(feet) && clear(level, feet) && clear(level, feet.above())
                && safeFloor(level, feet.below());
    }

    public static Optional<Vec3> besideBed(ServerLevel level, BlockPos head, ServerPlayer player, float angle) {
        var facing = level.getBlockState(head).getValue(BedBlock.FACING);
        var vanilla = BedBlock.findStandUpPosition(player.getType(), level, head, facing, angle)
                .filter(pos -> {
                    var box = player.getType().getDimensions().makeBoundingBox(pos);
                    return level.getWorldBorder().isWithinBounds(box) && level.noCollision(player, box)
                            && !level.containsAnyLiquid(box) && !EntityType.PLAYER.isBlockDangerous(
                                    level.getBlockState(BlockPos.containing(pos.add(0, -0.01, 0))));
                });
        if (vanilla.isPresent()) return vanilla;
        // Keep bound threads local. A sealed bedroom must not become a trip to the roof.
        for (BlockPos feet : BlockPos.withinManhattan(head, 2, 0, 2)) {
            if (safe(level, feet)) return Optional.of(Vec3.atBottomCenterOf(feet));
        }
        return Optional.empty();
    }

    public static Optional<BlockPos> find(ServerLevel level, BlockPos near) {
        var center = level.getWorldBorder().clampToBounds(near);
        int ceiling = ChessDimension.isChessDim(level) ? ChessDimension.MAX_TERRACE_Y
                : NullZoneDimension.isNullZone(level) ? 109 : level.getMaxBuildHeight() - 3;
        for (BlockPos pos : BlockPos.spiralAround(center, 24, Direction.EAST, Direction.SOUTH)) {
            if (!level.getWorldBorder().isWithinBounds(pos)) continue;
            // Level.getHeight may report minY before the destination chunk is loaded.
            int top = level.getChunkAt(pos).getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                    pos.getX() & 15, pos.getZ() & 15);
            if (top < level.getMinBuildHeight()) continue;
            // Look underneath floating chessboards and clouds before considering a platform.
            int y = Math.min(top, ceiling);
            int bottom = top > ceiling ? Math.max(level.getMinBuildHeight(), ceiling - 64) : y;
            for (; y >= bottom; y--) {
                BlockPos feet = pos.atY(y + 1);
                if (safe(level, feet)) return Optional.of(feet);
            }
        }
        return platform(level, center);
    }

    private static Optional<BlockPos> platform(ServerLevel level, BlockPos near) {
        // Only add support in empty space. Never excavate a player's build or replace water.
        for (BlockPos pos : BlockPos.withinManhattan(near, 8, 0, 8)) {
            if (!level.getWorldBorder().isWithinBounds(pos.north().west())
                    || !level.getWorldBorder().isWithinBounds(pos.south().east())) continue;
            int top = level.getMinBuildHeight() - 1;
            for (var column : BlockPos.betweenClosed(pos.north().west(), pos.south().east())) {
                top = Math.max(top, level.getChunkAt(column).getHeight(Heightmap.Types.WORLD_SURFACE,
                        column.getX() & 15, column.getZ() & 15));
            }
            BlockPos floor = pos.atY(top < level.getMinBuildHeight() ? 80 : top + 1);
            if (level.isOutsideBuildHeight(floor.above(2))) {
                floor = pos.atY(level.getMaxBuildHeight() - 5);
            }
            if (!BlockPos.betweenClosedStream(floor.north().west(), floor.south().east().above(2))
                    .allMatch(level::isEmptyBlock)) continue;
            for (var block : BlockPos.betweenClosed(floor.north().west(), floor.south().east())) {
                level.setBlockAndUpdate(block, Blocks.COBBLESTONE.defaultBlockState());
            }
            if (safe(level, floor.above())) return Optional.of(floor.above());
        }
        return Optional.empty();
    }
}
