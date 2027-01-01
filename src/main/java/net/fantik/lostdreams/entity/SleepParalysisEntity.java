package net.fantik.lostdreams.entity;

import net.fantik.lostdreams.sound.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

public final class SleepParalysisEntity extends Monster implements GeoEntity {
    private record Variant(RawAnimation idle, RawAnimation walk, RawAnimation slash, ModSounds.ParalysisSounds sounds) {
        Variant(String prefix, ModSounds.ParalysisSounds sounds) {
            this(RawAnimation.begin().thenLoop(prefix + ".idle"), RawAnimation.begin().thenLoop(prefix + ".walk"),
                    RawAnimation.begin().thenPlay(prefix + ".slash"), sounds);
        }
    }

    private static final Variant NORMAL = new Variant("animation.sleep_paralysis", ModSounds.PARALYSIS);
    private static final Variant NULL = new Variant("animation.null_sleep_paralysis", ModSounds.NULL_PARALYSIS);
    private static final Variant STRANGE = new Variant("animation.strange_sleep_paralysis", ModSounds.STRANGE_PARALYSIS);
    private final Variant variant;
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    public SleepParalysisEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        variant = type == ModEntities.STRANGE_SLEEP_PARALYSIS.get() ? STRANGE
                : type == ModEntities.NULL_SLEEP_PARALYSIS.get() ? NULL : NORMAL;
        xpReward = 6;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 26)
                .add(Attributes.MOVEMENT_SPEED, 0.25).add(Attributes.ATTACK_DAMAGE, 5)
                .add(Attributes.FOLLOW_RANGE, 24);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.05, false));
        goalSelector.addGoal(3, new WaterAvoidingRandomStrollGoal(this, 0.75));
        goalSelector.addGoal(4, new LookAtPlayerGoal(this, Player.class, 12));
        goalSelector.addGoal(5, new RandomLookAroundGoal(this));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    public static void appearByBed(ServerPlayer player, BlockPos bed) {
        appear(player, bed, ModEntities.SLEEP_PARALYSIS.get());
    }

    public static void appearOnNullBed(ServerPlayer player, BlockPos bed) {
        appear(player, bed, ModEntities.NULL_SLEEP_PARALYSIS.get());
    }

    public static void appearOnStrangeBed(ServerPlayer player, BlockPos bed) {
        appear(player, bed, ModEntities.STRANGE_SLEEP_PARALYSIS.get());
    }

    private static void appear(ServerPlayer player, BlockPos bed, EntityType<SleepParalysisEntity> type) {
        ServerLevel level = player.serverLevel();
        if (level.getDifficulty() == Difficulty.PEACEFUL || player.isSpectator()) return;
        var mob = type.create(level);
        if (mob == null) return;
        if (mob.variant != NORMAL) {
            var state = level.getBlockState(bed);
            if (!(state.getBlock() instanceof BedBlock)) return;
            Direction facing = state.getValue(BedBlock.FACING);
            BlockPos head = state.getValue(BedBlock.PART) == BedPart.HEAD ? bed : bed.relative(facing);
            BlockPos foot = head.relative(facing.getOpposite());
            for (BlockPos half : new BlockPos[]{head, foot}) {
                var surface = level.getBlockState(half);
                if (!surface.is(state.getBlock())) continue;
                double height = surface.getCollisionShape(level, half).max(Direction.Axis.Y);
                if (mob.tryAppear(level, player, Vec3.atBottomCenterOf(half).add(0, height, 0))) return;
            }
            // A low ceiling or another occupant can leave no room on the mattress.
        }
        Direction start = Direction.Plane.HORIZONTAL.getRandomDirection(level.random);
        for (int dy : new int[]{0, 1, -1}) {
            for (BlockPos pos : BlockPos.spiralAround(bed.offset(0, dy, 0), 5, start, start.getClockWise())) {
                if (!level.getWorldBorder().isWithinBounds(pos) || level.isOutsideBuildHeight(pos.above())
                        || !level.getBlockState(pos.below()).isFaceSturdy(level, pos.below(), Direction.UP)) continue;
                Vec3 feet = Vec3.atBottomCenterOf(pos);
                if (player.distanceToSqr(feet) < 2.25) continue;
                if (mob.tryAppear(level, player, feet)) return;
            }
        }
    }

    private boolean tryAppear(ServerLevel level, ServerPlayer player, Vec3 feet) {
        float yaw = (float) Math.toDegrees(Math.atan2(feet.x - player.getX(), player.getZ() - feet.z));
        moveTo(feet.x, feet.y, feet.z, yaw, 0);
        var box = getBoundingBox();
        if (!level.getWorldBorder().isWithinBounds(box) || !level.noCollision(this, box)
                || level.containsAnyLiquid(box) || !level.getEntitiesOfClass(LivingEntity.class, box).isEmpty()
                || !hasLineOfSight(player)) return false;
        setYHeadRot(yaw);
        setYBodyRot(yaw);
        if (canAttack(player)) setTarget(player);
        if (!level.addFreshEntity(this)) return false;
        level.sendParticles(ParticleTypes.LARGE_SMOKE, feet.x, feet.y + 1, feet.z, 20, 0.28, 0.65, 0.28, 0.01);
        if (variant != NORMAL) level.sendParticles(variant == STRANGE ? ParticleTypes.SOUL_FIRE_FLAME : ParticleTypes.SMALL_FLAME,
                feet.x, feet.y + 1, feet.z, 14, 0.3, 0.6, 0.3, 0.02);
        playSound(variant.sounds().appear().get(), 0.85f, 1.0f);
        return true;
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "body", 4, state ->
                state.setAndContinue(state.getLimbSwingAmount() > 0.04f ? variant.walk() : variant.idle())));
        controllers.add(new AnimationController<>(this, "attack", 0, state -> PlayState.STOP)
                .triggerableAnim("slash", variant.slash()));
    }

    @Override public AnimatableInstanceCache getAnimatableInstanceCache() { return cache; }

    @Override
    public boolean doHurtTarget(Entity target) {
        if (!level().isClientSide) {
            triggerAnim("attack", "slash");
            playSound(variant.sounds().attack().get(), 0.8f, getVoicePitch());
        }
        return super.doHurtTarget(target);
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        playSound(variant.sounds().step().get(), 0.27f, getVoicePitch());
    }

    @Override protected SoundEvent getAmbientSound() { return variant.sounds().ambient().get(); }
    @Override protected SoundEvent getHurtSound(DamageSource damage) { return variant.sounds().hurt().get(); }
    @Override protected SoundEvent getDeathSound() { return variant.sounds().death().get(); }
    @Override public int getAmbientSoundInterval() { return 170; }
}
