package net.fantik.lostdreams.entity;

import net.fantik.lostdreams.particle.ModParticles;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;

public class MeteorEntity extends Monster {
    private Path detour;
    private int nextPathTick;

    public MeteorEntity(EntityType<? extends MeteorEntity> type, Level level) {
        super(type, level);
        setNoGravity(true);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 1)
                .add(Attributes.MOVEMENT_SPEED, 0)
                .add(Attributes.FLYING_SPEED, 0.14)
                .add(Attributes.FOLLOW_RANGE, 24)
                .add(Attributes.ATTACK_DAMAGE, 6);
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        return new FlyingPathNavigation(this, level);
    }

    @Override
    protected void registerGoals() {
        targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Player.class, 3, true, false, null));
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (!(getTarget() instanceof Player player) || !player.isAlive() || !canAttack(player)) {
            detour = null;
            setDeltaMovement(getDeltaMovement().scale(0.65));
            return;
        }

        Vec3 aim = player.getBoundingBox().getCenter();
        if (hasLineOfSight(player) && !horizontalCollision && !verticalCollision) {
            detour = null;
        } else {
            if (tickCount >= nextPathTick) {
                detour = getNavigation().createPath(player, 0);
                nextPathTick = tickCount + 12;
            }
            if (detour != null) {
                while (!detour.isDone() && detour.getNextEntityPos(this).distanceToSqr(position()) < 0.35) {
                    detour.advance();
                }
                if (!detour.isDone()) aim = detour.getNextEntityPos(this).add(0, getBbHeight() / 2, 0);
            }
        }
        Vec3 direction = aim.subtract(getBoundingBox().getCenter()).normalize();
        Vec3 velocity = getDeltaMovement().lerp(direction.scale(getAttributeValue(Attributes.FLYING_SPEED)), 0.52);
        // LivingEntity.travel moves the meteor once, including block collisions.
        setDeltaMovement(velocity);
        if (velocity.horizontalDistanceSqr() > 1.0E-6) {
            setYRot((float) (Mth.atan2(-velocity.x, velocity.z) * Mth.RAD_TO_DEG));
            yBodyRot = yHeadRot = getYRot();
        }
        setXRot((float) (-Mth.atan2(velocity.y, velocity.horizontalDistance()) * Mth.RAD_TO_DEG));
    }

    @Override
    public void tick() {
        super.tick();
        if (!isAlive() || isNoAi()) return;
        if (level() instanceof ServerLevel server) {
            for (Player player : server.getEntitiesOfClass(Player.class, getBoundingBox())) {
                if (player.isSpectator() || player.isCreative() || !canAttack(player)) continue;
                player.hurt(damageSources().mobAttack(this), (float) getAttributeValue(Attributes.ATTACK_DAMAGE));
                server.sendParticles(ParticleTypes.EXPLOSION, getX(), getY(0.5), getZ(), 1, 0, 0, 0, 0);
                server.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, getX(), getY(0.5), getZ(), 30, 0.5, 0.5, 0.5, 0.3);
                server.playSound(null, blockPosition(), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.HOSTILE, 2, 0.8F);
                discard();
                break;
            }
        } else if (getDeltaMovement().lengthSqr() > 0.001) {
            Vec3 trail = getDeltaMovement().scale(-0.5);
            level().addParticle(ModParticles.NULL_PARTICLE.get(), getX(), getY(0.5), getZ(), trail.x, trail.y, trail.z);
        }
    }

    @Override public int getMaxSpawnClusterSize() { return 1; }
    @Override public boolean isOnFire() { return false; }
    @Override public boolean fireImmune() { return true; }
    @Override public MovementEmission getMovementEmission() { return MovementEmission.NONE; }
}
