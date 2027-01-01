package net.fantik.lostdreams.entity;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Fireball;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

public final class ChessFireball extends Fireball {
    public ChessFireball(EntityType<? extends ChessFireball> type, Level level) {
        super(type, level);
        accelerationPower = .048;
    }

    @Override protected boolean shouldBurn() { return false; }
    @Override protected ParticleOptions getTrailParticle() { return null; }
    @Override protected boolean canHitEntity(Entity target) {
        return target instanceof Player && super.canHitEntity(target);
    }

    @Override public void tick() {
        if (tickCount > 85 || (!level().isClientSide && (!(getOwner() instanceof FusedKingEntity king) || !king.isAlive()))) {
            discard();
            return;
        }
        super.tick();
        if (level().isClientSide) {
            level().addParticle(ParticleTypes.FLAME, getX(), getY(), getZ(), 0, .025, 0);
            level().addParticle(ParticleTypes.SOUL_FIRE_FLAME, getX(), getY(), getZ(), 0, -.02, 0);
        }
    }

    @Override protected void onHit(HitResult hit) {
        if (!(level() instanceof ServerLevel level)) return;
        if (hit instanceof EntityHitResult contact && contact.getEntity() instanceof Player target
                && getOwner() instanceof FusedKingEntity king && king.canAttack(target)
                && target.hurt(damageSources().fireball(this, king), 10)) target.igniteForSeconds(4);
        var at = hit.getLocation();
        level.sendParticles(ParticleTypes.FLAME, at.x, at.y, at.z, 18, .28, .28, .28, .065);
        level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, at.x, at.y, at.z, 14, .28, .28, .28, .06);
        playSound(SoundEvents.FIRECHARGE_USE, .9F, .8F);
        discard();
    }
}
