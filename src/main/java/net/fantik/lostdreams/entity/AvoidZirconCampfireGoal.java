package net.fantik.lostdreams.entity;

import net.fantik.lostdreams.block.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;
import java.util.HashSet;
import java.util.Set;

public final class AvoidZirconCampfireGoal extends Goal {
    private static final double RADIUS = 10;
    private static final int INTERVAL = 5;
    private final PathfinderMob mob;
    private BlockPos fire;
    private BlockPos fleeingFrom;
    private int retryTicks;

    AvoidZirconCampfireGoal(PathfinderMob mob) {
        this.mob = mob;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    public static void repelNearby(Level level, BlockPos pos) {
        if ((level.getGameTime() + pos.hashCode()) % INTERVAL != 0) return;
        for (var mob : level.getEntitiesOfClass(PathfinderMob.class, new AABB(pos).inflate(RADIUS),
                m -> m instanceof NullBugEntity || m instanceof LucidWasteEntity)) {
            var goal = mob instanceof NullBugEntity bug ? bug.avoidCampfire : ((LucidWasteEntity) mob).avoidCampfire;
            double distance = mob.distanceToSqr(Vec3.atCenterOf(pos));
            if (distance <= RADIUS * RADIUS && (goal.fire == null
                    || distance < mob.distanceToSqr(Vec3.atCenterOf(goal.fire)) || !goal.isLit())) {
                goal.fire = pos.immutable();
            }
        }
    }

    private boolean isLit() {
        if (!mob.level().hasChunkAt(fire)) return false;
        var state = mob.level().getBlockState(fire);
        return state.is(ModBlocks.ZIRCON_CAMPFIRE.get()) && state.getValue(CampfireBlock.LIT);
    }

    @Override
    public boolean canUse() {
        return fire != null && mob.distanceToSqr(Vec3.atCenterOf(fire)) <= RADIUS * RADIUS && isLit();
    }

    @Override
    public boolean canContinueToUse() {
        // Finish the escape a little outside the detection radius before resuming pursuit.
        return fire != null && isLit() && (fire.closerToCenterThan(mob.position(), RADIUS)
                || (!mob.getNavigation().isDone() && fire.closerToCenterThan(mob.position(), RADIUS + 3)));
    }

    @Override
    public void stop() {
        mob.getNavigation().stop();
        fleeingFrom = null;
        fire = null;
    }

    @Override
    public void start() {
        mob.setTarget(null);
        flee();
    }

    @Override
    public void tick() {
        if (!fire.equals(fleeingFrom) || (mob.getNavigation().isDone() && --retryTicks <= 0)) flee();
        mob.getNavigation().setSpeedModifier(escapeSpeed());
    }

    private double escapeSpeed() {
        return fire.closerToCenterThan(mob.position(), 6) ? 1.35 : 1.1;
    }

    private void flee() {
        fleeingFrom = fire;
        retryTicks = reducedTickDelay(10);
        var navigation = mob.getNavigation();
        navigation.stop();
        Vec3 center = Vec3.atCenterOf(fire);
        Vec3 away = mob.position().subtract(center);
        double heading = Math.atan2(away.z, away.x);
        int rise = mob instanceof LucidWasteEntity ? 1 : 0;

        // A single path search covers both flanks. Partial routes are useful in small caves,
        // provided they actually lead away from the fire.
        Set<BlockPos> options = new HashSet<>();
        for (int turn = -2; turn <= 2; turn++) {
            double angle = heading + turn * Math.PI / 5;
            options.add(BlockPos.containing(mob.getX() + 10 * Math.cos(angle), mob.getY() + rise,
                    mob.getZ() + 10 * Math.sin(angle)));
        }
        var path = navigation.createPath(options, 0);
        if (path == null || path.getEndNode() == null) return;
        Vec3 end = Vec3.atBottomCenterOf(path.getEndNode().asBlockPos());
        if (end.distanceToSqr(center) > away.lengthSqr()) navigation.moveTo(path, escapeSpeed());
    }
}
