package net.fantik.lostdreams.entity;

import net.fantik.lostdreams.util.ChessPieces.PieceType;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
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

import static net.fantik.lostdreams.util.ChessPieces.PieceType.*;

public final class FusedKingEntity extends Monster implements GeoEntity {
    private enum Attack { ARMY, SPIKES, FIRE }
    private static final Attack[] ROTATION = {Attack.ARMY, Attack.FIRE, Attack.SPIKES, Attack.FIRE, Attack.SPIKES};
    private static final PieceType[] VANGUARD = {PAWN, KNIGHT};
    private static final PieceType[] GUARD = {ROOK, BISHOP, QUEEN};
    private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("idle");
    private static final RawAnimation WALK = RawAnimation.begin().thenLoop("walk");
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private final ServerBossEvent bar = new ServerBossEvent(getDisplayName(), BossEvent.BossBarColor.WHITE,
            BossEvent.BossBarOverlay.NOTCHED_10);
    private boolean enraged;
    private int index;
    private int cooldown = 25;
    private Attack casting;
    private int elapsed;

    public FusedKingEntity(EntityType<? extends FusedKingEntity> type, Level level) {
        super(type, level);
        setPersistenceRequired();
        xpReward = 180;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 720).add(Attributes.ARMOR, 10)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1).add(Attributes.MOVEMENT_SPEED, 0.23)
                .add(Attributes.FOLLOW_RANGE, 44).add(Attributes.STEP_HEIGHT, 1.5);
    }

    static boolean awaken(ChessPieceEntity king, Player player) {
        if (!(king.level() instanceof ServerLevel level) || !king.isAlive()) return false;
        if (!level.getEntitiesOfClass(FusedKingEntity.class, king.getBoundingBox().inflate(64), Entity::isAlive).isEmpty()) {
            player.displayClientMessage(Component.translatable("message.lostdreams.king_nearby"), true);
            return false;
        }
        var boss = ModEntities.FUSED_CHESS_KING.get().create(level);
        if (boss == null) return false;
        boss.moveTo(king.getX(), king.getY(), king.getZ(), king.getYRot(), 0);
        if (!level.noCollision(king, boss.getBoundingBox()) || !level.getEntities(king, boss.getBoundingBox(),
                e -> e instanceof LivingEntity && !e.isSpectator()).isEmpty()) {
            if (!ChessDeployment.place(level, boss, king.position(), 3)) {
                player.displayClientMessage(Component.translatable("message.lostdreams.king_space"), true);
                return false;
            }
        }
        if (!level.addFreshEntity(boss)) return false;
        king.discard();
        if (boss.canAttack(player)) boss.setTarget(player);
        boss.playSound(SoundEvents.WITHER_SPAWN, 0.8F, 1.3F);
        level.sendParticles(ParticleTypes.REVERSE_PORTAL, boss.getX(), boss.getY(.5), boss.getZ(), 60, 1, 2, 1, 0.02);
        return true;
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    public boolean isAlliedTo(Entity entity) {
        return entity instanceof ChessPieceEntity piece && piece.serves(getUUID()) || super.isAlliedTo(entity);
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        ServerLevel level = (ServerLevel) level();
        if (!enraged && getHealth() <= getMaxHealth() * .5F) {
            enraged = true;
            for (var guard : level.getEntitiesOfClass(ChessPieceEntity.class, getBoundingBox().inflate(80),
                    p -> p.isAlive() && p.serves(getUUID()))) guard.strengthenGuard();
            casting = null;
            getNavigation().stop();
            cooldown = 26;
            triggerAnim("cast", "rage");
            playSound(SoundEvents.WARDEN_ROAR, 1.2F, 1.3F);
            level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, getX(), getY(.5), getZ(), 64, 1, 1.5, 1, .07);
        }
        if (cooldown > 0) cooldown--;
        if (!(getTarget() instanceof Player target) || !canAttack(target) || !target.isAlive()) {
            casting = null;
            return;
        }
        var delta = target.position().subtract(position());
        float yaw = (float) Math.toDegrees(Math.atan2(-delta.x, delta.z));
        setYRot(Mth.approachDegrees(getYRot(), yaw, 18));
        setYHeadRot(getYRot());
        yBodyRot = getYRot();
        if (delta.lengthSqr() > 32 * 32 || !hasLineOfSight(target)) {
            casting = null;
            if (tickCount % 12 == 0) getNavigation().moveTo(target, 1);
            return;
        }
        if (casting == null && cooldown > 0) {
            if (delta.lengthSqr() > 10 * 10 && tickCount % 12 == 0) getNavigation().moveTo(target, 1);
            else if (delta.lengthSqr() <= 10 * 10) getNavigation().stop();
            return;
        }
        getNavigation().stop();
        if (casting == null) {
            casting = ROTATION[index];
            index = (index + 1) % ROTATION.length;
            elapsed = 0;
            cooldown = enraged ? 49 : 62;
            switch (casting) {
                case ARMY -> {
                    triggerAnim("cast", "army");
                    playSound(SoundEvents.EVOKER_PREPARE_SUMMON, 1.3F, .74F);
                }
                case SPIKES -> {
                    triggerAnim("cast", "spikes");
                    ChessSpike.pattern(level, this, target.blockPosition(), enraged);
                    playSound(SoundEvents.EVOKER_PREPARE_ATTACK, 1.3F, enraged ? 1.4F : .92F);
                }
                case FIRE -> triggerAnim("cast", enraged ? "double_fire" : "fire");
            }
        }
        elapsed++;
        switch (casting) {
            case ARMY -> {
                if (elapsed == 18) summonArmy(level, target);
            }
            case SPIKES -> {
                if (elapsed == ChessSpike.delay(enraged)) playSound(SoundEvents.EVOKER_FANGS_ATTACK, 1.5F, .78F);
            }
            case FIRE -> {
                if (elapsed == 11) shoot(level, target, 1);
                // Separate the impacts by more than a normal hurt cooldown.
                if (elapsed == 23 && enraged) shoot(level, target, -1);
            }
        }
        if (elapsed >= 32) casting = null;
    }

    void summonArmy(ServerLevel level, Player target) {
        int count = level.getEntitiesOfClass(ChessPieceEntity.class, getBoundingBox().inflate(80),
                p -> p.isAlive() && p.serves(getUUID())).size();
        var ranks = enraged ? GUARD : VANGUARD;
        for (PieceType rank : ranks) {
            for (var figure : ModEntities.CHESS_FIGURES) {
                if (count >= (enraged ? 12 : 8)) return;
                if (figure.rank() != rank) continue;
                var mob = figure.type().get().create(level);
                if (mob == null || !ChessDeployment.place(level, mob, target.position(), 4)) continue;
                mob.enlist(this, enraged);
                if (mob.canAttack(target)) mob.setTarget(target);
                if (level.addFreshEntity(mob)) {
                    count++;
                    level.sendParticles(ParticleTypes.POOF, mob.getX(), mob.getY(.4), mob.getZ(), 12, .38, .6, .38, .04);
                }
            }
        }
    }

    private void shoot(ServerLevel level, Player target, int side) {
        Vec3 forward = getForward().multiply(1, 0, 1).normalize();
        Vec3 hand = position().add(0, 2.6, 0).add(forward.scale(.92))
                .add(-forward.z * side * .94, 0, forward.x * side * .94);
        var shot = ModEntities.CHESS_FIREBALL.get().create(level);
        if (shot == null) return;
        shot.setOwner(this);
        shot.setPos(hand);
        shot.setDeltaMovement(target.getBoundingBox().getCenter().subtract(hand).normalize().scale(.8));
        level.addFreshEntity(shot);
        playSound(SoundEvents.BLAZE_SHOOT, 1, side > 0 ? .77F : 1.1F);
    }

    @Override public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("Enraged", enraged);
        tag.putInt("NextMove", index);
    }

    @Override public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        enraged = tag.getBoolean("Enraged");
        index = Math.floorMod(tag.getInt("NextMove"), ROTATION.length);
    }

    @Override public void tick() {
        super.tick();
        if (!level().isClientSide) {
            bar.setProgress(Mth.clamp(getHealth() / getMaxHealth(), 0, 1));
            bar.setColor(enraged ? BossEvent.BossBarColor.RED : BossEvent.BossBarColor.WHITE);
        }
    }

    @Override public void setCustomName(Component name) {
        super.setCustomName(name);
        bar.setName(getDisplayName());
    }

    @Override public void startSeenByPlayer(ServerPlayer player) {
        super.startSeenByPlayer(player);
        bar.addPlayer(player);
    }

    @Override public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        bar.removePlayer(player);
    }

    @Override public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "body", 3,
                state -> state.setAndContinue(state.getLimbSwingAmount() > .035F ? WALK : IDLE)));
        var actions = new AnimationController<FusedKingEntity>(this, "cast", 1, state -> PlayState.STOP);
        for (String name : new String[]{"army", "spikes", "fire", "double_fire", "rage"}) {
            actions.triggerableAnim(name, RawAnimation.begin().thenPlay(name));
        }
        controllers.add(actions);
    }

    @Override public AnimatableInstanceCache getAnimatableInstanceCache() { return cache; }
    @Override protected SoundEvent getHurtSound(DamageSource damage) { return SoundEvents.IRON_GOLEM_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.IRON_GOLEM_DEATH; }
}
