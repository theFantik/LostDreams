package net.fantik.lostdreams.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;

import javax.annotation.Nullable;

public final class ChessDeployment {
    private ChessDeployment() {}

    // Search only already loaded terrain. Check the full footprint, including tall crowns.
    @Nullable
    static BlockPos floor(ServerLevel level, BlockPos center, int range) {
        if (!level.hasChunkAt(center) || !level.getWorldBorder().isWithinBounds(center)) return null;
        for (int i = 0; i <= range * 2; i++) {
            var pos = center.above(i % 2 == 0 ? i / 2 : -(i + 1) / 2);
            var below = pos.below();
            if (level.getBlockState(below).isFaceSturdy(level, below, Direction.UP)
                    && level.getBlockState(pos).getCollisionShape(level, pos).isEmpty()
                    && level.getFluidState(pos).isEmpty()) return pos;
        }
        return null;
    }

    public static boolean place(ServerLevel level, Mob mob, Vec3 center, int radius) {
        double offset = level.random.nextDouble() * Math.PI * 2;
        for (int i = 0; i < 16; i++) {
            double angle = offset + i * 2.4;
            int r = radius + i % 3;
            BlockPos base = BlockPos.containing(center.add(Math.cos(angle) * r, 0, Math.sin(angle) * r));
            BlockPos pos = floor(level, base, 3);
            if (pos == null || !level.hasChunksAt(pos.offset(-1, 0, -1), pos.offset(1, 0, 1))) continue;
            var feet = Vec3.atBottomCenterOf(pos);
            var box = mob.getDimensions(mob.getPose()).makeBoundingBox(feet);
            if (level.noCollision(mob, box) && level.isUnobstructed(mob, Shapes.create(box))
                    && !level.containsAnyLiquid(box) && level.getWorldBorder().isWithinBounds(box)) {
                mob.moveTo(feet.x, feet.y, feet.z, mob.getYRot(), 0);
                return true;
            }
        }
        return false;
    }
}
