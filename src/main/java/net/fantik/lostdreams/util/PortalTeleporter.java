package net.fantik.lostdreams.util;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.status.ChunkStatus;

public class PortalTeleporter {

    public static final String COOLDOWN_KEY = "portal_cooldown";
    private static final int COOLDOWN_TICKS = 80;

    private static final int SEARCH_RADIUS = 32;

    public static void teleport(ServerPlayer player, ServerLevel fromLevel, PortalDefinition def) {
        int cooldown = player.getPersistentData().getInt(COOLDOWN_KEY);
        if (cooldown > 0) return;

        // Определяем куда телепортировать
        ResourceKey<Level> targetKey;
        if (fromLevel.dimension().equals(def.getDestination())) {
            targetKey = Level.OVERWORLD;
        } else {
            targetKey = def.getDestination();
        }

        ServerLevel toLevel = fromLevel.getServer().getLevel(targetKey);
        if (toLevel == null || fromLevel == toLevel) return;

        BlockPos playerPos = player.blockPosition();

        // 1. Ищем существующий портал
        BlockPos destination = findExistingPortal(toLevel, playerPos, def);

        // 2. Если не нашли - создаем новый
        if (destination == null) {
            destination = createPortal(toLevel, playerPos, def);
        }

        if (destination == null) {
            // entityInside may fire for several blocks each tick.
            player.getPersistentData().putInt(COOLDOWN_KEY, COOLDOWN_TICKS);
            return;
        }

        // Телепортируем прямо в блок портала
        player.teleportTo(toLevel,
                destination.getX() + 0.5,
                destination.getY(), // Убрал +1, чтобы не кидало на верхнюю рамку
                destination.getZ() + 0.5,
                player.getYRot(),
                player.getXRot());

        player.getPersistentData().putInt(COOLDOWN_KEY, COOLDOWN_TICKS);
        player.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 30, 0, false, false));
    }

    public static void tickCooldown(ServerPlayer player) {
        int cooldown = player.getPersistentData().getInt(COOLDOWN_KEY);
        if (cooldown > 0) {
            player.getPersistentData().putInt(COOLDOWN_KEY, cooldown - 1);
        }
    }

    static BlockPos findExistingPortal(ServerLevel level, BlockPos near, PortalDefinition def) {
        // Read existing sections, including old saves, without generating full terrain for the entire search.
        int minY = Math.max(level.getMinBuildHeight(), near.getY() - SEARCH_RADIUS);
        int maxY = Math.min(level.getMaxBuildHeight() - 1, near.getY() + SEARCH_RADIUS);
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
                                if (chunk.getBlockState(cursor.below()).is(def.getFrameBlock())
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

    private static BlockPos createPortal(ServerLevel level, BlockPos near, PortalDefinition def) {
        BlockPos target = findSafeSpot(level, near, def);

        if (target == null) return null;

        int w = def.getMinWidth();
        int h = def.getMinHeight();
        BlockState frame = def.getFrameBlock().defaultBlockState();
        BlockState portalState = def.getPortalBlock().defaultBlockState();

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

    private static BlockPos findSafeSpot(ServerLevel level, BlockPos near, PortalDefinition def) {
        int w = def.getMinWidth();
        int h = def.getMinHeight();

        for (BlockPos pos : BlockPos.withinManhattan(near, 16, 16, 16)) {
            if (isAreaClearForPortal(level, pos, w, h)) return pos.immutable();
        }
        return null;
    }

    // Проверяем, влезет ли портал ЦЕЛИКОМ в эту точку
    static boolean isAreaClearForPortal(ServerLevel level, BlockPos pos, int width, int height) {
        if (pos.getY() - 2 < level.getMinBuildHeight() || pos.getY() + height >= level.getMaxBuildHeight()
                || !level.getWorldBorder().isWithinBounds(pos.west())
                || !level.getWorldBorder().isWithinBounds(pos.east(width))) return false;
        for (int x = -1; x <= width; x++) {
            BlockPos ground = pos.offset(x, -2, 0);
            if (!level.getBlockState(ground).isFaceSturdy(level, ground, Direction.UP)) return false;
            for (int y = -1; y <= height; y++) {
                BlockPos current = pos.offset(x, y, 0);
                BlockState state = level.getBlockState(current);
                if (state.hasBlockEntity() || !state.getFluidState().isEmpty()
                        || (!state.isAir() && !state.canBeReplaced())) return false;
            }
        }
        return true;
    }
}
