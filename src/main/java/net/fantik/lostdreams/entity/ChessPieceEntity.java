package net.fantik.lostdreams.entity;

import net.fantik.lostdreams.LostDreams;
import net.fantik.lostdreams.block.ModBlocks;
import net.fantik.lostdreams.item.ModItems;
import net.fantik.lostdreams.item.custom.ChessFusionEyeItem;
import net.fantik.lostdreams.item.custom.SummoningGrimoireItem;
import net.fantik.lostdreams.util.ChessPieces.PieceType;
import net.fantik.lostdreams.world.dimension.ChessDimension;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.PlayerRideableJumping;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.vehicle.DismountHelper;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static net.fantik.lostdreams.util.ChessPieces.PieceType.*;

public final class ChessPieceEntity extends Monster implements GeoEntity, PlayerRideableJumping {
    private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("idle");
    private static final RawAnimation WALK = RawAnimation.begin().thenLoop("walk");
    private static final RawAnimation ATTACK = RawAnimation.begin().thenPlay("attack");
    private static final DustParticleOptions GREEN = new DustParticleOptions(Vec3.fromRGB24(0x51fa37).toVector3f(), 1.15F);
    private static final DustParticleOptions RED = new DustParticleOptions(Vec3.fromRGB24(0xff2b31).toVector3f(), 1.15F);
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private final PieceType rank;
    private final boolean white;

    ChessPieceEntity(EntityType<? extends ChessPieceEntity> type, Level level, PieceType rank, boolean white) {
        super(type, level);
        this.rank = rank;
        this.white = white;
        xpReward = rank == KING ? 25 : rank == QUEEN ? 12 : 5;
    }

    public PieceType rank() { return rank; }
    public boolean white() { return white; }

    public static AttributeSupplier.Builder attributes(PieceType rank) {
        return switch (rank) {
            case PAWN -> stats(18, 4, 0.26, 2);
            case ROOK -> stats(46, 8, 0.19, 9).add(Attributes.KNOCKBACK_RESISTANCE, 0.7);
            case KNIGHT -> stats(32, 6, 0.32, 4).add(Attributes.STEP_HEIGHT, 1.5).add(Attributes.JUMP_STRENGTH, 0.68);
            case BISHOP -> stats(26, 5, 0.24, 3);
            case QUEEN -> stats(50, 7, 0.27, 5);
            case KING -> stats(80, 9, 0.21, 10).add(Attributes.KNOCKBACK_RESISTANCE, 0.5);
        };
    }

    private static AttributeSupplier.Builder stats(double hp, double damage, double speed, double armor) {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, hp).add(Attributes.ATTACK_DAMAGE, damage)
                .add(Attributes.MOVEMENT_SPEED, speed).add(Attributes.ARMOR, armor).add(Attributes.FOLLOW_RANGE, 32);
    }

    public static boolean checkSpawn(EntityType<ChessPieceEntity> type, ServerLevelAccessor level,
                                     MobSpawnType reason, BlockPos pos, RandomSource random) {
        if (!ChessDimension.isChessDim(level.getLevel()) || level.getDifficulty() == Difficulty.PEACEFUL
                || pos.getY() < ChessDimension.BOARD_Y - 21 || pos.getY() > ChessDimension.MAX_TERRACE_Y + 1) return false;
        var floor = level.getBlockState(pos.below());
        if (!(floor.is(ModBlocks.CHESS_WHITE_PART.get()) || floor.is(ModBlocks.CHESS_BLACK_PART.get())
                || floor.is(ModBlocks.CHESS_GRAY_PART.get()) || floor.is(ModBlocks.CHESS_LIGHTGRAY_PART.get()))) return false;
        return level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, pos.getX(), pos.getZ()) == pos.getY()
                && checkMobSpawnRules(type, level, reason, pos, random);
    }

    // Both armies patrol the board in daylight as well as at night.
    @Override public float getWalkTargetValue(BlockPos pos, LevelReader level) { return 0; }
    @Override public int getMaxSpawnClusterSize() { return 1; }

    private static final EntityDataAccessor<Boolean> FUSED = SynchedEntityData.defineId(
            ChessPieceEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Optional<UUID>> RIDER = SynchedEntityData.defineId(
            ChessPieceEntity.class, EntityDataSerializers.OPTIONAL_UUID);
    private float jumpPower;
    private LivingEntity orderedTarget;
    private int orderExpires;
    private UUID commander;
    private boolean legion;

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(FUSED, false);
        builder.define(RIDER, Optional.empty());
    }

    public boolean fused() { return entityData.get(FUSED); }
    boolean regular() { return commander == null && !fused(); }
    boolean serves(UUID id) { return legion && id.equals(commander); }
    public boolean belongsTo(Player player) { return !legion && player.getUUID().equals(commander); }

    public boolean canFuse(Player player) {
        return isAlive() && !isRemoved() && level() == player.level() && !fused()
                && (regular() || (belongsTo(player) && SummoningGrimoireItem.isActive(player, getUUID())));
    }

    public void bindTo(Player player) {
        commander = player.getUUID();
        if (rank == KNIGHT) entityData.set(RIDER, Optional.of(commander));
        setPersistenceRequired();
    }

    void enlist(FusedKingEntity king, boolean empowered) {
        commander = king.getUUID();
        legion = true;
        setPersistenceRequired();
        if (empowered) strengthenGuard();
    }

    void strengthenGuard() {
        if (legion) empower(0.55, 0.45, 0.13);
    }

    private void empower(double health, double damage, double speed) {
        var key = ResourceLocation.fromNamespaceAndPath(LostDreams.MOD_ID, "chess_reinforcement");
        var op = AttributeModifier.Operation.ADD_MULTIPLIED_BASE;
        getAttribute(Attributes.MAX_HEALTH).addOrReplacePermanentModifier(new AttributeModifier(key, health, op));
        getAttribute(Attributes.ATTACK_DAMAGE).addOrReplacePermanentModifier(new AttributeModifier(key, damage, op));
        getAttribute(Attributes.MOVEMENT_SPEED).addOrReplacePermanentModifier(new AttributeModifier(key, speed, op));
        setHealth(getMaxHealth());
    }

    public void fuseWith(ChessPieceEntity partner, Player player) {
        if (!canFuse(player) || !partner.canFuse(player) || white == partner.white
                || belongsTo(player) != partner.belongsTo(player)) return;
        if (belongsTo(player)) SummoningGrimoireItem.merge(player, getUUID(), partner.getUUID());
        partner.ejectPassengers();
        partner.discard();
        entityData.set(FUSED, true);
        setPersistenceRequired();
        empower(1.0, 0.75, 0.18);
        setTarget(commander == null && canAttack(player) ? player : null);
        getNavigation().stop();
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (commander != null) tag.putUUID("ChessCommander", commander);
        tag.putBoolean("RoyalLegion", legion);
        tag.putBoolean("ChessFusion", fused());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        commander = tag.hasUUID("ChessCommander") ? tag.getUUID("ChessCommander") : null;
        legion = commander != null && tag.getBoolean("RoyalLegion");
        entityData.set(FUSED, tag.getBoolean("ChessFusion"));
        if (rank == KNIGHT) entityData.set(RIDER, legion ? Optional.empty() : Optional.ofNullable(commander));
    }

    @Override
    public boolean isAlliedTo(Entity other) {
        if (other == this) return true;
        if (other instanceof ChessPieceEntity piece) {
            if (commander != null) return commander.equals(piece.commander);
            return regular() && piece.regular() && piece.white == white;
        }
        return (commander != null && commander.equals(other.getUUID())) || super.isAlliedTo(other);
    }

    private boolean enemyOfOwner(LivingEntity entity) {
        if (entity instanceof ChessPieceEntity piece) return piece.legion || piece.fused() && piece.commander == null;
        if (!(entity instanceof Mob mob) || !(mob instanceof Enemy)) return false;
        var owner = level().getPlayerByUUID(commander);
        return owner != null && !owner.isAlliedTo(mob) && !mob.isAlliedTo(owner);
    }

    @Override
    public boolean canAttack(LivingEntity target) {
        if (regular()) return super.canAttack(target) && (!(target instanceof ChessPieceEntity piece) || piece.regular());
        if (legion || commander == null) return target instanceof Player && super.canAttack(target);
        return !isVehicle() && super.canAttack(target) && !isAlliedTo(target)
                && (target == orderedTarget && validOrder() || enemyOfOwner(target));
    }

    void assist(Player owner, LivingEntity opponent) {
        if (!belongsTo(owner) || !mayAssist(owner, opponent)) return;
        orderedTarget = opponent;
        orderExpires = tickCount + 200;
    }

    private boolean mayAssist(Player owner, LivingEntity opponent) {
        if (opponent == owner || opponent == this || !opponent.isAlive() || !opponent.isAttackable()
                || opponent.level() != level() || opponent.isInvulnerable() || isAlliedTo(opponent)
                || owner.isAlliedTo(opponent) || opponent.isAlliedTo(owner)) return false;
        if (opponent instanceof OwnableEntity pet && commander.equals(pet.getOwnerUUID())) return false;
        if (opponent instanceof ChessPieceEntity piece && piece.commander != null && !piece.legion) return false;
        return !(opponent instanceof Player player) || (!player.isCreative() && !player.isSpectator()
                && owner.canHarmPlayer(player));
    }

    private boolean validOrder() {
        if (orderedTarget == null || tickCount >= orderExpires || isVehicle() || commander == null) return false;
        Player owner = level().getPlayerByUUID(commander);
        return owner != null && owner.isAlive() && owner.distanceToSqr(orderedTarget) <= 32 * 32
                && mayAssist(owner, orderedTarget);
    }

    private boolean rider(Player player) {
        return rank == KNIGHT && player.getUUID().equals(entityData.get(RIDER).orElse(null));
    }

    @Override protected boolean canAddPassenger(Entity passenger) {
        return rank == KNIGHT && entityData.get(RIDER).isPresent()
                ? !isVehicle() && passenger instanceof Player player && rider(player)
                : super.canAddPassenger(passenger);
    }

    @Override public LivingEntity getControllingPassenger() {
        return getFirstPassenger() instanceof Player player && rider(player) ? player : super.getControllingPassenger();
    }

    @Override protected Vec3 getPassengerAttachmentPoint(Entity passenger, EntityDimensions dimensions, float partialTick) {
        if (rank != KNIGHT) return super.getPassengerAttachmentPoint(passenger, dimensions, partialTick);
        return new Vec3(0, 1.42, -0.2).yRot(-yBodyRot * Mth.DEG_TO_RAD);
    }

    @Override public Vec3 getDismountLocationForPassenger(LivingEntity passenger) {
        if (rank != KNIGHT) return super.getDismountLocationForPassenger(passenger);
        for (var side : List.of(getDirection().getClockWise(), getDirection().getCounterClockWise())) {
            BlockPos base = blockPosition().relative(side, 2);
            for (int dy : new int[]{0, 1, -1}) {
                Vec3 point = DismountHelper.findSafeDismountLocation(passenger.getType(), level(), base.above(dy), true);
                if (point != null && level().getWorldBorder().isWithinBounds(BlockPos.containing(point))
                        && !level().containsAnyLiquid(passenger.getDimensions(passenger.getPose()).makeBoundingBox(point))) {
                    return point;
                }
            }
        }
        return super.getDismountLocationForPassenger(passenger);
    }

    @Override protected void removePassenger(Entity passenger) {
        jumpPower = 0;
        super.removePassenger(passenger);
    }

    @Override protected Vec3 getRiddenInput(Player player, Vec3 input) {
        return new Vec3(player.xxa * 0.5F, 0, player.zza < 0 ? player.zza * 0.25F : player.zza);
    }

    @Override protected float getRiddenSpeed(Player player) {
        return (float) getAttributeValue(Attributes.MOVEMENT_SPEED);
    }

    @Override protected void tickRidden(Player player, Vec3 input) {
        setRot(player.getYRot(), player.getXRot() * 0.5F);
        yRotO = yBodyRot = yHeadRot = getYRot();
        if (isControlledByLocalInstance() && onGround() && jumpPower > 0) {
            setDeltaMovement(getDeltaMovement().x, getJumpPower(jumpPower), getDeltaMovement().z);
            hasImpulse = true;
            jumpPower = 0;
            net.neoforged.neoforge.common.CommonHooks.onLivingJump(this);
        }
    }

    @Override public boolean canJump() { return rank == KNIGHT && getControllingPassenger() instanceof Player; }
    @Override public void onPlayerJump(int power) {
        if (canJump()) jumpPower = power < 0 ? 0 : 0.4F + Math.min(power, 90) / 150F;
    }
    @Override public void handleStartJump(int power) { playSound(SoundEvents.HORSE_JUMP, 0.5F, 1); }
    @Override public void handleStopJump() {}

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (rider(player) && !isVehicle() && !player.isShiftKeyDown() && player.getItemInHand(hand).isEmpty()) {
            if (!level().isClientSide) {
                if (!player.startRiding(this)) return InteractionResult.FAIL;
                getNavigation().stop();
                setTarget(null);
            }
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        if (rank == KING && regular() && player.isShiftKeyDown() && ChessDimension.isChessDim(level())
                && player.getItemInHand(hand).is(ModItems.KINGS_HEART.get())) {
            if (!level().isClientSide && FusedKingEntity.awaken(this, player)) {
                player.getItemInHand(hand).consume(1, player);
            }
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        return super.mobInteract(player, hand);
    }

    @Override
    public void tick() {
        if (level() instanceof ServerLevel server && commander != null && isAlive()
                && (tickCount == 0 || tickCount % 10 == 0)) {
            if (legion) {
                if (!(server.getEntity(commander) instanceof FusedKingEntity king) || !king.isAlive()) {
                    discard();
                    return;
                }
            } else {
                Player owner = server.getServer().getPlayerList().getPlayer(commander);
                if (owner == null || !SummoningGrimoireItem.isActive(owner, getUUID())) {
                    discard();
                    return;
                }
                if (owner.level() == level() && owner.isAlive()) {
                    double distance = distanceToSqr(owner);
                    if (distance > 26 * 26 && ChessDeployment.place(server, this, owner.position(), 2)) {
                        setTarget(null);
                        getNavigation().stop();
                        fallDistance = 0;
                    } else if (distance > 7 * 7 && getTarget() == null) getNavigation().moveTo(owner, 1.15);
                }
            }
        }
        if (orderedTarget != null && (tickCount >= orderExpires || !orderedTarget.isAlive())) orderedTarget = null;
        super.tick();
    }

    @Override protected boolean shouldDropLoot() { return commander == null && super.shouldDropLoot(); }
    @Override public boolean shouldDropExperience() { return commander == null && super.shouldDropExperience(); }

    @Override
    public void die(DamageSource source) {
        super.die(source);
        if (!isDeadOrDying() || !(level() instanceof ServerLevel server) || commander == null || legion) return;
        var player = server.getServer().getPlayerList().getPlayer(commander);
        if (player != null) SummoningGrimoireItem.fallen(player, getUUID());
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean recentlyHit) {
        super.dropCustomDeathLoot(level, source, recentlyHit);
        if (!fused() || commander != null) return;
        int roll = random.nextInt(100);
        if (roll < 15) spawnAtLocation(Items.NETHERITE_INGOT);
        else if (roll < 45) spawnAtLocation(Items.ENCHANTED_GOLDEN_APPLE);
        else spawnAtLocation(new ItemStack(Items.DIAMOND, 1 + random.nextInt(3)));
        if (getKillCredit() instanceof Player player) ChessFusionEyeItem.restore(player);
        else if (source.getEntity() instanceof ChessPieceEntity ally && !ally.legion && ally.commander != null) {
            var player = level.getServer().getPlayerList().getPlayer(ally.commander);
            if (player != null) ChessFusionEyeItem.restore(player);
        }
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new Goal() {
            { setFlags(EnumSet.of(Flag.MOVE, Flag.JUMP, Flag.LOOK)); }
            @Override public boolean canUse() { return isVehicle(); }
            @Override public void start() { getNavigation().stop(); }
        });
        targetSelector.addGoal(0, new Goal() {
            { setFlags(EnumSet.of(Flag.TARGET)); }
            @Override public boolean canUse() { return validOrder() && canAttack(orderedTarget); }
            @Override public boolean canContinueToUse() { return getTarget() == orderedTarget && canUse(); }
            @Override public void start() { setTarget(orderedTarget); }
            @Override public void stop() { setTarget(null); }
        });
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.05, false) {
            @Override public boolean canUse() {
                return (!regular() || !(getTarget() instanceof ChessPieceEntity)) && super.canUse();
            }
            @Override public boolean canContinueToUse() {
                return (!regular() || !(getTarget() instanceof ChessPieceEntity)) && super.canContinueToUse();
            }
        });
        goalSelector.addGoal(2, new ChessAttackGoal(this));
        var patrol = new WaterAvoidingRandomStrollGoal(this, 0.83);
        patrol.setInterval(55);
        goalSelector.addGoal(4, patrol);
        goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 8));
        goalSelector.addGoal(6, new RandomLookAroundGoal(this));
        // Revenge must never let a piece bypass its legal capture pattern.
        targetSelector.addGoal(1, new HurtByTargetGoal(this, ChessPieceEntity.class) {
            @Override public boolean canUse() { return regular() && super.canUse(); }
            @Override public boolean canContinueToUse() { return regular() && super.canContinueToUse(); }
        });
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true) {
            @Override public boolean canUse() { return (legion || (fused() && commander == null)) && super.canUse(); }
        });
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Mob.class, true, this::enemyOfOwner) {
            @Override public boolean canUse() { return commander != null && !legion && super.canUse(); }
        });
    }

    int attackInterval() {
        return switch (rank) {
            case PAWN -> 25;
            case KNIGHT -> 29;
            case BISHOP, KING -> 35;
            case QUEEN -> 39;
            case ROOK -> 43;
        };
    }

    void windUp() {
        triggerAnim("combat", "attack");
        playSound(SoundEvents.AMETHYST_BLOCK_HIT, 0.65F, white ? 1.4F : 0.85F);
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        if (!(target instanceof LivingEntity victim) || (regular() && target instanceof ChessPieceEntity)
                || !canAttack(victim)) return false;
        windUp();
        return strike(victim);
    }

    boolean strike(LivingEntity target) {
        if (!(level() instanceof ServerLevel level) || !target.isAlive() || isAlliedTo(target)) return false;
        if (!super.doHurtTarget(target)) return false;
        switch (rank) {
            case PAWN -> {
                if (allies(9).stream().anyMatch(ally -> ally.rank == PAWN)) {
                    addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 60, 0));
                }
            }
            case ROOK -> target.knockback(1.5, getX() - target.getX(), getZ() - target.getZ());
            case KNIGHT -> target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 1));
            case BISHOP -> allies(14).stream().filter(ally -> ally.getHealth() < ally.getMaxHealth())
                    .min(Comparator.comparingDouble(ally -> ally.getHealth() / ally.getMaxHealth())).ifPresent(ally -> {
                        ally.heal(4);
                        level.sendParticles(ParticleTypes.HEART, ally.getX(), ally.getEyeY(), ally.getZ(), 3, 0.25, 0.2, 0.25, 0);
                    });
            case KING -> {
                for (var ally : allies(14)) ally.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 80, 0));
            }
            case QUEEN -> { } // The second legal target is selected before the first hit.
        }
        playSound(SoundEvents.IRON_GOLEM_ATTACK, 0.55F, rank == ROOK ? 0.7F : 1.25F);
        return true;
    }

    private List<ChessPieceEntity> allies(int range) {
        return level().getEntitiesOfClass(ChessPieceEntity.class, getBoundingBox().inflate(range, 4, range),
                other -> other != this && isAlliedTo(other) && other.isAlive()
                        && distanceToSqr(other) <= range * range && hasLineOfSight(other));
    }

    // The vanilla damage packet already identifies the attacker. Draw the trail locally.
    @Override
    public void handleDamageEvent(DamageSource source) {
        super.handleDamageEvent(source);
        if (!(source.getDirectEntity() instanceof ChessPieceEntity attacker)) return;
        Vec3 start = attacker.getEyePosition(), end = getBoundingBox().getCenter();
        int steps = Math.clamp((int) start.distanceTo(end), 4, 24);
        for (int i = 1; i <= steps; i++) {
            double t = (double) i / steps;
            Vec3 at = start.lerp(end, t);
            double arc = attacker.rank == KNIGHT ? 12 * t * (1 - t) : 0;
            level().addParticle(attacker.white ? GREEN : RED, at.x, at.y + arc, at.z, 0, 0, 0);
        }
    }

    @Override protected SoundEvent getHurtSound(DamageSource source) { return SoundEvents.STONE_HIT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.DEEPSLATE_BREAK; }
    @Override protected void playStepSound(BlockPos pos, BlockState state) {
        playSound(SoundEvents.STONE_STEP, 0.22F, rank == PAWN ? 1.5F : 0.85F);
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "body", 3,
                state -> state.setAndContinue(state.getLimbSwingAmount() > 0.035F ? WALK : IDLE)));
        controllers.add(new AnimationController<>(this, "combat", 0, state -> PlayState.STOP)
                .triggerableAnim("attack", ATTACK));
    }

    @Override public AnimatableInstanceCache getAnimatableInstanceCache() { return cache; }
}
