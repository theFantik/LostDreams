package net.fantik.lostdreams.entity;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.fantik.lostdreams.sound.ModSounds;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

public class LucidStalkerEntity extends Monster implements GeoEntity {
    private static final RawAnimation HOVER = RawAnimation.begin().thenLoop("animation.lucid_stalker.hover");
    private static final RawAnimation SPIKES = RawAnimation.begin().thenPlay("animation.lucid_stalker.spikes");
    private static final RawAnimation WAVE = RawAnimation.begin().thenPlay("animation.lucid_stalker.wave");
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private final ServerBossEvent bar = new ServerBossEvent(getDisplayName(), BossEvent.BossBarColor.RED,
            BossEvent.BossBarOverlay.NOTCHED_10);
    private int cooldown = 36;
    private int casting;
    private boolean waveNext;

    public LucidStalkerEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        setNoGravity(true);
        setPersistenceRequired();
        xpReward = 100;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 240)
                .add(Attributes.ARMOR, 8)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.85)
                .add(Attributes.MOVEMENT_SPEED, 0.25)
                .add(Attributes.FOLLOW_RANGE, 36);
    }

    @Override
    protected void registerGoals() {
        targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "hover", 0, state -> state.setAndContinue(HOVER)));
        controllers.add(new AnimationController<>(this, "cast", 1, state -> PlayState.STOP)
                .triggerableAnim("spikes", SPIKES).triggerableAnim("wave", WAVE));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (cooldown > 0) cooldown--;
        if (casting > 0) casting--;
        if (!(getTarget() instanceof Player player) || !canAttack(player) || !hasLineOfSight(player)) {
            setDeltaMovement(getDeltaMovement().scale(0.82));
            return;
        }

        Vec3 delta = player.position().subtract(position());
        double distance = delta.horizontalDistance();
        if (distance > 0.1) {
            float yaw = (float) Math.toDegrees(Math.atan2(-delta.x, delta.z));
            setYRot(Mth.approachDegrees(getYRot(), yaw, 9));
            setYHeadRot(getYRot());
        }
        // Brake during a cast so the origin stays readable while the attack charges.
        if (casting > 0) {
            setDeltaMovement(getDeltaMovement().scale(0.62));
            return;
        }
        Vec3 forward = new Vec3(delta.x, 0, delta.z).normalize();
        double speed = Mth.clamp((distance - 6.5) * 0.065, -0.13, 0.25);
        double side = Math.sin(tickCount * 0.041) * 0.095;
        double lift = Mth.clamp((delta.y + 0.75) * 0.13, -0.16, 0.16);
        Vec3 desired = forward.scale(speed).add(-forward.z * side, lift, forward.x * side);
        setDeltaMovement(getDeltaMovement().lerp(desired, 0.25));

        if (cooldown == 0 && distance <= 24 && Math.abs(delta.y) < 10) {
            boolean wave = waveNext && distance < StalkerSpellEntity.WAVE_RANGE - 1
                    && StalkerSpellEntity.wave((ServerLevel) level(), this, player);
            if (!wave && !StalkerSpellEntity.rain((ServerLevel) level(), this, player)) {
                cooldown = 15;
                return;
            }
            waveNext = !wave;
            casting = wave ? StalkerSpellEntity.CHARGE : StalkerSpellEntity.IMPACT;
            cooldown = 83;
            triggerAnim("cast", wave ? "wave" : "spikes");
            playSound(wave ? ModSounds.STALKER_WAVE.get() : ModSounds.STALKER_SPIKES.get(), 1.2F, 1.0F);
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide) bar.setProgress(getHealth() / getMaxHealth());
    }

    @Override
    public void setCustomName(Component name) {
        super.setCustomName(name);
        bar.setName(getDisplayName());
    }

    @Override
    public void startSeenByPlayer(ServerPlayer player) {
        super.startSeenByPlayer(player);
        bar.setName(getDisplayName());
        bar.addPlayer(player);
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        bar.removePlayer(player);
    }

    @Override
    public boolean causeFallDamage(float distance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.STALKER_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.STALKER_DEATH.get();
    }
}
