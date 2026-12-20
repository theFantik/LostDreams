package net.fantik.lostdreams.entity;

import net.fantik.lostdreams.item.ModItems;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundTeleportEntityPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

public class MeteorMountEntity extends Entity {

    private static final EntityDataAccessor<Boolean> DATA_BOOSTED =
            SynchedEntityData.defineId(MeteorMountEntity.class, EntityDataSerializers.BOOLEAN);

    // Only the server needs the countdown. The client already receives DATA_BOOSTED.
    private int boostTicksRemaining;

    //  КОНСТАНТЫ
    private static final double FLY_SPEED         = 0.6;
    private static final double SPRINT_MULTIPLIER = 1.8;
    private static final double MAX_SPEED         = 1.5;
    private static final double FRICTION          = 0.85;

    /** Множитель скорости при активном бусте (+30%) */
    private static final double BOOST_MULTIPLIER  = 1.3;
    /** Множитель максимальной скорости при бусте */
    private static final double BOOST_MAX_SPEED   = MAX_SPEED * BOOST_MULTIPLIER;
    /** Длительность буста в тиках (15 секунд × 20 тиков) */
    private static final int    BOOST_DURATION_TICKS = 15 * 20; // 300

    @Nullable private UUID formerRider;
    private long dismountTime;
    private int handoffTicks;

    private int    lerpSteps;
    private double lerpX, lerpY, lerpZ;
    private double lerpYRot, lerpXRot;

    public MeteorMountEntity(EntityType<?> type, Level level) {
        super(type, level);
        this.noPhysics = false;
    }

    //  SYNCHED DATA
    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(DATA_BOOSTED,     false);
    }

    @Override public boolean isNoGravity() { return isVehicle(); }
    @Override public boolean canSprint() { return true; }

    /** Активен ли буст прямо сейчас (читается на клиенте и сервере) */
    public boolean isBoosted() {
        return this.entityData.get(DATA_BOOSTED);
    }

    /** Сколько тиков осталось до конца буста (0 = неактивен) */
    private int getBoostTicksRemaining() {
        return boostTicksRemaining;
    }

    // Вызывается ТОЛЬКО на сервере
    private void setBoosted(boolean value) {
        this.entityData.set(DATA_BOOSTED, value);
    }

    // Вызывается ТОЛЬКО на сервере
    private void setBoostTicksRemaining(int ticks) {
        boostTicksRemaining = ticks;
    }

    //  СОХРАНЕНИЕ (буст не сохраняем — он временный)
    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {}

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {}

    //  ФИЗИЧЕСКИЕ СВОЙСТВА
    @Override public boolean canBeCollidedWith()      { return true; }
    @Override public boolean isPushable()             { return true; }
    @Override public boolean isPickable()             { return true; }
    @Override public boolean isOnFire()               { return false; }
    @Override public boolean fireImmune()             { return true; }

    @Override
    public boolean causeFallDamage(float fallDistance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    protected MovementEmission getMovementEmission() { return MovementEmission.NONE; }

    @Override public boolean shouldRiderSit()          { return true; }
    @Override public boolean canAddPassenger(Entity p) { return this.getPassengers().isEmpty(); }

    //  УРОН / ВЗАИМОДЕЙСТВИЕ
    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (this.isInvulnerableTo(source)) return false;
        if (!this.level().isClientSide && !this.isRemoved()) {
            boolean creative = source.getEntity() instanceof Player p && p.isCreative();
            if (!creative) this.spawnAtLocation(ModItems.METEOR_MOUNT_ITEM.get());
            this.discard();
        }
        return true;
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        Level level = this.level();

        boolean core = player.getItemInHand(hand).is(ModItems.METEOR_CORE.get());
        if (!isVehicle() && !core) {
            if (level.isClientSide) return InteractionResult.SUCCESS;
            if (!player.startRiding(this)) return InteractionResult.PASS;
            level.playSound(null, blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.NEUTRAL, 1, 0.8F);
            return InteractionResult.CONSUME;
        }
        if (core && hasPassenger(player) && hand == InteractionHand.MAIN_HAND) {
            if (!level.isClientSide) activateBoost(player);
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        return InteractionResult.PASS;
    }

    /**
     * Активирует (или продлевает) буст на сервере.
     * Вызывается только на серверной стороне.
     */
    private void activateBoost(Player player) {
        int currentTicks = getBoostTicksRemaining();

        if (currentTicks > 0) {
            // Буст уже активен — сообщаем игроку, не тратим предмет повторно
            player.displayClientMessage(
                    Component.translatable("entity.lostdreams.meteor_mount.boost_already_active"),
                    true // actionbar
            );
            return;
        }

        // Запускаем буст
        setBoosted(true);
        setBoostTicksRemaining(BOOST_DURATION_TICKS);

        // Звук активации
        this.level().playSound(null, this.blockPosition(),
                SoundEvents.BEACON_ACTIVATE, SoundSource.NEUTRAL, 0.6f, 1.4f);

        // Сообщение игроку
        player.displayClientMessage(
                Component.translatable("entity.lostdreams.meteor_mount.boost_activated"),
                true
        );

        // Расход предмета (убираем 1 штуку из стака)
        // Если не хотите тратить предмет — удалите эти 3 строки
        if (!player.isCreative()) {
            player.getItemInHand(InteractionHand.MAIN_HAND).shrink(1);
        }
    }

    //  ПАССАЖИР
    @Nullable
    @Override
    public LivingEntity getControllingPassenger() { return getRider(); }

    @Nullable
    private Player getRider() {
        if (this.getPassengers().isEmpty()) return null;
        Entity first = this.getPassengers().get(0);
        return first instanceof Player p ? p : null;
    }

    @Override
    public void positionRider(Entity passenger, MoveFunction callback) {
        if (this.hasPassenger(passenger)) {
            double offsetY = this.getBbHeight() * 0.5;
            callback.accept(passenger, this.getX(), this.getY() + offsetY, this.getZ());
        }
    }

    // Vanilla sends vehicle moves for the controlling player. Only observers interpolate.
    @Override
    public void lerpTo(double x, double y, double z, float yaw, float pitch, int steps) {
        if (isControlledByLocalInstance()) return;
        lerpX = x;
        lerpY = y;
        lerpZ = z;
        lerpYRot = yaw;
        lerpXRot = pitch;
        lerpSteps = Math.max(1, steps);
    }

    @Override
    public void lerpMotion(double x, double y, double z) {
        if (!isControlledByLocalInstance()) setDeltaMovement(x, y, z);
    }

    @Override
    protected void removePassenger(Entity passenger) {
        Vec3 velocity = passenger.getKnownMovement();
        super.removePassenger(passenger);
        if (level().isClientSide && passenger instanceof Player player && player.isLocalPlayer()) {
            // The local rider ignored relative position packets while steering.
            lerpSteps = 0;
            handoffTicks = 3;
            syncPacketPositionCodec(getX(), getY(), getZ());
        } else if (!level().isClientSide) {
            if (passenger instanceof ServerPlayer player) {
                formerRider = player.getUUID();
                dismountTime = level().getGameTime();
            }
            setDeltaMovement(velocity.lengthSqr() > BOOST_MAX_SPEED * BOOST_MAX_SPEED
                    ? velocity.normalize().scale(BOOST_MAX_SPEED) : velocity);
            hasImpulse = true;
        }
    }

    // After the tracker has sent the dismount, anchor the former rider once to the
    // authoritative position. Other observers have already seen the full flight.
    private void syncDismount(ServerLevel server) {
        if (formerRider == null || server.getGameTime() == dismountTime) return;
        var player = server.getServer().getPlayerList().getPlayer(formerRider);
        formerRider = null;
        if (player != null && player.level() == server && !hasPassenger(player)) {
            player.connection.send(new ClientboundTeleportEntityPacket(this));
        }
    }

    @Override public double lerpTargetX() { return lerpSteps > 0 ? lerpX : getX(); }
    @Override public double lerpTargetY() { return lerpSteps > 0 ? lerpY : getY(); }
    @Override public double lerpTargetZ() { return lerpSteps > 0 ? lerpZ : getZ(); }
    @Override public float lerpTargetYRot() { return lerpSteps > 0 ? (float)lerpYRot : getYRot(); }
    @Override public float lerpTargetXRot() { return lerpSteps > 0 ? (float)lerpXRot : getXRot(); }

    private void tickLerp() {
        // A rider can be a packet ahead of the server on release. Let the first
        // updates catch up instead of drawing a backwards step along the flight path.
        if (handoffTicks > 0) {
            handoffTicks--;
            if (lerpSteps > 0 && new Vec3(lerpX, lerpY, lerpZ).subtract(position()).dot(getDeltaMovement()) < 0) return;
        }
        if (this.lerpSteps > 0) {
            lerpPositionAndRotationStep(lerpSteps, lerpX, lerpY, lerpZ, lerpYRot, lerpXRot);
            this.lerpSteps--;
        }
    }

    //  ГЛАВНЫЙ ТИК
    @Override
    public void tick() {
        super.tick();

        if (level() instanceof ServerLevel server) {
            syncDismount(server);
            tickBoostServer();
            if (!isVehicle()) applyFallPhysics();
        } else if (isControlledByLocalInstance() && getRider() != null) {
            lerpSteps = 0;
            handoffTicks = 0;
            tickRiding(getRider());
            syncPacketPositionCodec(getX(), getY(), getZ());
        } else {
            tickLerp();
        }
    }

    private void tickBoostServer() {
        int ticks = getBoostTicksRemaining();
        if (ticks <= 0) return;

        ticks--;
        setBoostTicksRemaining(ticks);

        if (ticks == 0) {
            setBoosted(false);
            // Уведомляем пассажира об окончании буста
            Player rider = getRider();
            if (rider != null) {
                rider.displayClientMessage(
                        Component.translatable("entity.lostdreams.meteor_mount.boost_expired"),
                        true
                );
            }
            this.level().playSound(null, this.blockPosition(),
                    SoundEvents.BEACON_DEACTIVATE, SoundSource.NEUTRAL, 0.5f, 1.2f);
        }
    }

    private void applyFallPhysics() {
        if (!this.onGround() && !isNoGravity()) {
            this.setDeltaMovement(this.getDeltaMovement().add(0, -0.04, 0));
        } else {
            Vec3 vel = this.getDeltaMovement();
            this.setDeltaMovement(vel.x * 0.5, 0, vel.z * 0.5);
        }

        this.move(MoverType.SELF, this.getDeltaMovement());
        this.setDeltaMovement(this.getDeltaMovement().scale(0.98));
    }

    private void tickRiding(Player rider) {
        Vec3 vel = this.getDeltaMovement();

        Vec3 desired = calculateDesiredVelocity(rider);

        if (desired.lengthSqr() > 1e-6) {
            vel = vel.lerp(desired, 0.25);
        } else {
            vel = vel.scale(FRICTION);
        }

        // Лимит скорости зависит от состояния буста
        double currentMaxSpeed = isBoosted() ? BOOST_MAX_SPEED : MAX_SPEED;
        if (vel.length() > currentMaxSpeed) {
            vel = vel.normalize().scale(currentMaxSpeed);
        }

        Vec3 before = position();
        this.setDeltaMovement(vel);
        this.move(MoverType.SELF, this.getDeltaMovement());
        Vec3 travel = position().subtract(before);
        if (travel.horizontalDistanceSqr() > 1.0E-6) {
            setYRot((float) (Mth.atan2(-travel.x, travel.z) * Mth.RAD_TO_DEG));
        }
        if (travel.lengthSqr() > 1.0E-6) {
            setXRot((float) (-Mth.atan2(travel.y, travel.horizontalDistance()) * Mth.RAD_TO_DEG));
        }
    }

    private Vec3 calculateDesiredVelocity(Player rider) {
        float yRot = rider.getYRot();
        Vec3 look = rider.getLookAngle();
        boolean forward  = rider.zza > 0;
        boolean backward = rider.zza < 0;
        boolean left     = rider.xxa > 0;
        boolean right    = rider.xxa < 0;
        boolean sprint   = rider.isSprinting();

        // Применяем множитель буста к базовым скоростям
        double boostFactor = isBoosted() ? BOOST_MULTIPLIER : 1.0;
        double flySpeed    = FLY_SPEED * boostFactor;

        Vec3 desired = Vec3.ZERO;
        if (forward)  desired = desired.add(look.scale(sprint ? flySpeed * SPRINT_MULTIPLIER : flySpeed));
        if (backward) desired = desired.add(look.scale(-flySpeed * 0.5));
        if (left || right) {
            Vec3 strafe = calculateStrafeDirection(yRot);
            desired = desired.add(strafe.scale((left ? 1.0 : -1.0) * flySpeed * 0.7));
        }

        return desired;
    }

    private Vec3 calculateStrafeDirection(float yRot) {
        float yRad = (yRot - 90.0f) * Mth.DEG_TO_RAD;
        return new Vec3(-Mth.sin(yRad), 0, Mth.cos(yRad)).normalize();
    }
}
