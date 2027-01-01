package net.fantik.lostdreams.util;

import net.fantik.lostdreams.world.ApartmentDistrict;
import net.fantik.lostdreams.world.dimension.ApartmentsDimension;
import net.fantik.lostdreams.world.dimension.RetrowaveDimension;
import net.fantik.lostdreams.world.dimension.ChessDimension;
import net.fantik.lostdreams.world.dimension.SkyBlockDimension;
import net.fantik.lostdreams.world.dimension.SkyBlockIslandGenerator;
import net.fantik.lostdreams.world.dimension.SurrealAsteroidsDimension;
import net.fantik.lostdreams.block.PortalBlock;
import net.minecraft.BlockUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.portal.DimensionTransition;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;

public class PortalTeleporter {

    private static final int SEARCH_RADIUS = 32;
    private static final DimensionTransition.PostDimensionTransition ON_ARRIVAL =
            DimensionTransition.PLAY_PORTAL_SOUND.then(DimensionTransition.PLACE_PORTAL_TICKET)
                    .then(Entity::resetFallDistance);

    @Nullable
    public static DimensionTransition destination(ServerLevel source, Entity entity, BlockPos entry, PortalDefinition def) {
        var key = source.dimension().equals(def.getDestination()) ? Level.OVERWORLD : def.getDestination();
        ServerLevel target = source.getServer().getLevel(key);
        if (target == null || target == source) return null;

        BlockPos near = target.getWorldBorder().clampToBounds(entry);
        BlockPos exit = findExistingPortal(target, near, def);
        if (exit == null) exit = createPortal(target, near, def);
        if (exit == null) {
            if (entity instanceof ServerPlayer player) {
                player.displayClientMessage(Component.translatable("message.lostdreams.no_safe_landing"), true);
            }
            return null;
        }

        // Respect the usable width of the opening, also for boats, horses and other wide entities.
        Direction.Axis fromAxis = source.getBlockState(entry).getValue(PortalBlock.AXIS);
        Direction.Axis toAxis = target.getBlockState(exit).getValue(PortalBlock.AXIS);
        Vec3 offset = entity.getRelativePortalPosition(fromAxis, opening(source, entry, fromAxis, def));
        var opening = opening(target, exit, toAxis, def);
        var size = entity.getDimensions(entity.getPose());
        double along = opening.axis1Size * 0.5 + (offset.x - 0.5) * Math.max(0, opening.axis1Size - size.width());
        double up = offset.y * Math.max(0, opening.axis2Size - size.height());
        Vec3 pos = Vec3.atBottomCenterOf(opening.minCorner).add(
                toAxis == Direction.Axis.X ? along - 0.5 : 0, up, toAxis == Direction.Axis.Z ? along - 0.5 : 0);
        pos = net.minecraft.world.level.portal.PortalShape.findCollisionFreePosition(pos, target, entity, size);
        Vec3 motion = entity.getDeltaMovement();
        float yaw = entity.getYRot();
        if (fromAxis != toAxis) {
            motion = new Vec3(motion.z, motion.y, -motion.x);
            yaw += 90;
        }
        return new DimensionTransition(target, pos, motion, yaw, entity.getXRot(), ON_ARRIVAL);
    }

    private static BlockUtil.FoundRectangle opening(ServerLevel level, BlockPos pos, Direction.Axis axis, PortalDefinition def) {
        BlockState portal = level.getBlockState(pos);
        return BlockUtil.getLargestRectangleAround(pos, axis, def.getMaxWidth(), Direction.Axis.Y, def.getMaxHeight(),
                candidate -> level.getBlockState(candidate) == portal);
    }

    static BlockPos findExistingPortal(ServerLevel level, BlockPos near, PortalDefinition def) {
        // Read existing sections, including old saves, without generating full terrain for the entire search.
        // The apartment fields are at Y=0, while the original frame may be hundreds of blocks higher.
        int minY = level.getMinBuildHeight();
        int maxY = level.getMaxBuildHeight() - 1;
        int minX = near.getX() - SEARCH_RADIUS, maxX = near.getX() + SEARCH_RADIUS;
        int minZ = near.getZ() - SEARCH_RADIUS, maxZ = near.getZ() + SEARCH_RADIUS;
        int closest = Integer.MAX_VALUE;
        BlockPos result = null;
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int cx = minX >> 4; cx <= (maxX >> 4); cx++) {
            for (int cz = minZ >> 4; cz <= (maxZ >> 4); cz++) {
                var chunk = level.getChunk(cx, cz, ChunkStatus.EMPTY);
                int x0 = cx << 4, z0 = cz << 4;
                for (int sy = minY >> 4; sy <= (maxY >> 4); sy++) {
                    int y0 = sy << 4;
                    var section = chunk.getSection(chunk.getSectionIndex(y0));
                    if (section.hasOnlyAir() || !section.maybeHas(state -> state.is(def.getPortalBlock()))) continue;
                    for (int y = Math.max(minY, y0); y <= Math.min(maxY, y0 + 15); y++) {
                        for (int x = Math.max(minX, x0); x <= Math.min(maxX, x0 + 15); x++) {
                            for (int z = Math.max(minZ, z0); z <= Math.min(maxZ, z0 + 15); z++) {
                                if (!section.getBlockState(x & 15, y & 15, z & 15).is(def.getPortalBlock())) continue;
                                cursor.set(x, y, z);
                                int distance = near.distManhattan(cursor);
                                if (distance >= closest || !level.getWorldBorder().isWithinBounds(cursor)) continue;
                                if (def.isFrame(chunk.getBlockState(cursor.below()).getBlock())
                                        && chunk.getBlockState(cursor.above()).is(def.getPortalBlock())) {
                                    closest = distance;
                                    result = cursor.immutable();
                                }
                            }
                        }
                    }
                }
            }
        }
        return result;
    }

    static BlockPos createPortal(ServerLevel level, BlockPos near, PortalDefinition def) {
        boolean needsPad = SurrealAsteroidsDimension.isSurrealAsteroids(level) || SkyBlockDimension.isSkyBlock(level);
        int w = def.getMinWidth();
        int h = def.getMinHeight();
        near = level.getWorldBorder().clampToBounds(near);
        BlockPos target = def.getDestination().equals(RetrowaveDimension.KEY)
                ? null : findSafeSpot(level, near, def, needsPad);
        if (target == null && !needsPad) target = surfaceExit(level, near, w, h);
        if (target == null) target = raisedExit(level, near, w, h);
        if (target == null) return null;
        needsPad = needsPad || !hasWalkableExits(level, target, w);

        BlockState frame = def.getFrameBlock().defaultBlockState();
        BlockState portalState = def.getPortalBlock().defaultBlockState();

        // Keep two walkable rows on both sides of a floating exit.
        if (needsPad) {
            for (BlockPos floor : BlockPos.betweenClosed(target.offset(-1, -1, -2), target.offset(w, -1, 2))) {
                if (floor.getZ() != target.getZ() && level.isEmptyBlock(floor)) {
                    level.setBlockAndUpdate(floor, frame);
                }
            }
        }

        // Пол и потолок
        for (int x = -1; x <= w; x++) {
            level.setBlockAndUpdate(target.offset(x, -1, 0), frame);
            level.setBlockAndUpdate(target.offset(x, h, 0), frame);
        }
        // Боковые стенки
        for (int y = 0; y < h; y++) {
            level.setBlockAndUpdate(target.offset(-1, y, 0), frame);
            level.setBlockAndUpdate(target.offset(w, y, 0), frame);
        }


        // Заполняем внутренность
        for (int x = 0; x < w; x++) {
            for (int y = 0; y < h; y++) {
                // ИЗМЕНЕНО: Вместо setBlockAndUpdate используем setBlock с флагом 18
                level.setBlock(target.offset(x, y, 0), portalState, 18);
            }
        }

        return target;
    }

    @Nullable
    private static BlockPos surfaceExit(ServerLevel level, BlockPos near, int width, int height) {
        // Resolve the actual destination surface, even when those chunks haven't been loaded yet.
        for (BlockPos pos : BlockPos.withinManhattan(near, 12, 0, 12)) {
            if (!level.getWorldBorder().isWithinBounds(pos)) continue;
            int ground = level.getChunkAt(pos).getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                    pos.getX() & 15, pos.getZ() & 15);
            BlockPos exit = pos.atY(ground + 2);
            if (isAreaClearForPortal(level, exit, width, height) && hasWalkableExits(level, exit, width)) return exit;
        }
        return null;
    }

    @Nullable
    private static BlockPos raisedExit(ServerLevel level, BlockPos near, int width, int height) {
        // Over water, steep slopes and forests, build above the full footprint without clearing it.
        for (BlockPos pos : BlockPos.withinManhattan(near, 16, 0, 16)) {
            if (!level.getWorldBorder().isWithinBounds(pos.offset(-1, 0, -2))
                    || !level.getWorldBorder().isWithinBounds(pos.offset(width, 0, 2))) continue;
            int top = level.getMinBuildHeight() - 1;
            for (BlockPos floor : BlockPos.betweenClosed(pos.offset(-1, 0, -2), pos.offset(width, 0, 2))) {
                top = Math.max(top, level.getChunkAt(floor).getHeight(Heightmap.Types.WORLD_SURFACE,
                        floor.getX() & 15, floor.getZ() & 15));
            }
            BlockPos exit = pos.atY(top < level.getMinBuildHeight() ? 96 : top + 2);
            if (canPlaceLanding(level, exit, width, height)) return exit;
            if (exit.getY() + height >= level.getMaxBuildHeight()) {
                // A roof at the build limit must not hide empty space underneath it.
                int highest = level.getMaxBuildHeight() - height - 1;
                for (int y = highest; y > highest - 32; y -= height + 2) {
                    BlockPos below = pos.atY(y);
                    if (canPlaceLanding(level, below, width, height)) return below;
                }
            }
        }
        return null;
    }

    @Nullable
    private static BlockPos findSafeSpot(ServerLevel level, BlockPos near, PortalDefinition def, boolean needsPad) {
        int w = def.getMinWidth();
        int h = def.getMinHeight();
        boolean apartments = ApartmentsDimension.isApartments(level);
        boolean chess = ChessDimension.isChessDim(level);
        if (apartments) {
            // Reserve the first choice for the street. Keep the old field entrance for existing chunks.
            for (BlockPos pos : BlockPos.withinManhattan(near.atY(ApartmentDistrict.STREET + 2), 16, 0, 16)) {
                if (isAreaClearForPortal(level, pos, w, h) && hasWalkableExits(level, pos, w)) return pos.immutable();
            }
            near = near.atY(2);
        }
        if (chess) near = near.atY(ChessDimension.BOARD_Y + 2);
        if (needsPad && (near.getY() < level.getMinBuildHeight() + 2 || near.getY() + h >= level.getMaxBuildHeight())) {
            near = near.atY(80);
        }
        // Do not reserve the volume needed to generate a future Skyblock starter island.
        if (SkyBlockDimension.isSkyBlock(level) && SkyBlockIslandGenerator.nearStarterSite(near)) near = near.atY(96);

        for (BlockPos pos : BlockPos.withinManhattan(near, 12, apartments ? 0 : 6, 12)) {
            if (needsPad ? canPlaceLanding(level, pos, w, h)
                    : isAreaClearForPortal(level, pos, w, h)
                    && (hasWalkableExits(level, pos, w) || canPlaceLanding(level, pos, w, h))) {
                return pos.immutable();
            }
        }
        return null;
    }

    private static boolean hasWalkableExits(ServerLevel level, BlockPos pos, int width) {
        for (int x = 0; x < width; x++) {
            for (int z = -1; z <= 1; z += 2) {
                BlockPos floor = pos.offset(x, -2, z);
                if (!level.getWorldBorder().isWithinBounds(floor)
                        || !DreamLanding.safeFloor(level, floor)
                        || !level.isEmptyBlock(floor.above()) || !level.isEmptyBlock(floor.above(2))
                        || !level.isEmptyBlock(floor.above(3))) return false;
            }
        }
        return true;
    }

    // Validate the entire pad before writing. Never clear blocks for the frame or the exits.
    private static boolean canPlaceLanding(ServerLevel level, BlockPos pos, int width, int height) {
        if (pos.getY() - 1 < level.getMinBuildHeight() || pos.getY() + height >= level.getMaxBuildHeight()
                || !level.getWorldBorder().isWithinBounds(pos.offset(-1, 0, -2))
                || !level.getWorldBorder().isWithinBounds(pos.offset(width, 0, 2))) return false;
        if (!level.isEmptyBlock(pos)) return false;
        if (SkyBlockDimension.isSkyBlock(level) && pos.getY() >= 67 && pos.getY() <= 91
                && SkyBlockIslandGenerator.nearStarterSite(pos)) return false;
        for (BlockPos floor : BlockPos.betweenClosed(pos.offset(-1, -1, -2), pos.offset(width, -1, 2))) {
            boolean frame = floor.getZ() == pos.getZ();
            BlockState state = level.getBlockState(floor);
            if (!state.isAir() && (frame || state.hasBlockEntity() || !state.getFluidState().isEmpty()
                    || !DreamLanding.safeFloor(level, floor))) return false;
            int clearance = frame ? height + 1 : 2;
            for (int y = 1; y <= clearance; y++) {
                if (!level.isEmptyBlock(floor.above(y))) return false;
            }
        }
        return true;
    }

    // Проверяем, влезет ли портал ЦЕЛИКОМ в эту точку
    static boolean isAreaClearForPortal(ServerLevel level, BlockPos pos, int width, int height) {
        if (pos.getY() - 2 < level.getMinBuildHeight() || pos.getY() + height >= level.getMaxBuildHeight()
                || !level.getWorldBorder().isWithinBounds(pos.west())
                || !level.getWorldBorder().isWithinBounds(pos.east(width))) return false;
        for (int x = -1; x <= width; x++) {
            BlockPos ground = pos.offset(x, -2, 0);
            BlockState floor = level.getBlockState(ground);
            // Generated Giga Apartments fields have crops at Y=1 and invisible light at Y=2.
            boolean field = ground.getY() == 0 && ApartmentsDimension.isApartments(level) && floor.is(Blocks.FARMLAND);
            if (!field && !floor.isFaceSturdy(level, ground, Direction.UP)) return false;
            for (int y = -1; y <= height; y++) {
                BlockPos current = pos.offset(x, y, 0);
                BlockState state = level.getBlockState(current);
                if (field && ((y == -1 && state.is(Blocks.POTATOES)) || (y == 0 && state.is(Blocks.LIGHT)))) continue;
                if (state.hasBlockEntity() || !state.getFluidState().isEmpty()
                        || (!state.isAir() && !state.canBeReplaced())) return false;
            }
        }
        return true;
    }
}
