package net.fantik.lostdreams.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public final class ChessSpike extends Entity {
    private static final EntityDataAccessor<Boolean> RAISED = SynchedEntityData.defineId(
            ChessSpike.class, EntityDataSerializers.BOOLEAN);
    private long impactAt;
    private int clientImpactTick;
    private FusedKingEntity owner;

    public ChessSpike(EntityType<? extends ChessSpike> type, Level level) {
        super(type, level);
        noPhysics = true;
    }

    static int delay(boolean empowered) { return empowered ? 13 : 25; }

    static void pattern(ServerLevel level, FusedKingEntity owner, BlockPos center, boolean empowered) {
        for (int x = -3; x <= 3; x++) {
            for (int z = -3; z <= 3; z++) {
                if (((x + z) & 1) != 0) continue;
                BlockPos floor = ChessDeployment.floor(level, center.offset(x, 0, z), 2);
                if (floor == null || !level.getBlockState(floor.above()).getCollisionShape(level, floor.above()).isEmpty()) continue;
                var spike = ModEntities.CHESS_SPIKE.get().create(level);
                if (spike == null) continue;
                spike.setPos(Vec3.atBottomCenterOf(floor));
                spike.owner = owner;
                spike.impactAt = level.getGameTime() + delay(empowered);
                level.addFreshEntity(spike);
            }
        }
    }

    // The client can be several ticks behind the dimension clock during a fight.
    // Anchor the rise to the server transition instead of estimating the impact locally.
    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (RAISED.equals(key)) clientImpactTick = tickCount;
    }

    public float time(float partial) {
        if (!level().isClientSide) return level().getGameTime() - impactAt + partial;
        return entityData.get(RAISED) ? tickCount - clientImpactTick + partial : -1 - tickCount - partial;
    }

    @Override public void tick() {
        super.tick();
        if (!(level() instanceof ServerLevel level)) return;
        if (owner == null || !owner.isAlive() || time(0) >= 12) {
            discard();
            return;
        }
        if (!entityData.get(RAISED) && time(0) >= 0) {
            entityData.set(RAISED, true);
            for (Player player : level.getEntitiesOfClass(Player.class, getBoundingBox())) {
                // Use the player's centre so the hitbox can overlap a safe square's edge.
                if (player.getBlockX() != getBlockX() || player.getBlockZ() != getBlockZ()
                        || !owner.canAttack(player)) continue;
                if (player.hurt(damageSources().mobAttack(owner), 12)) player.push(0, .44, 0);
            }
        }
    }

    @Override protected void defineSynchedData(SynchedEntityData.Builder builder) { builder.define(RAISED, false); }
    @Override protected void readAdditionalSaveData(CompoundTag tag) {}
    @Override protected void addAdditionalSaveData(CompoundTag tag) {}
}
