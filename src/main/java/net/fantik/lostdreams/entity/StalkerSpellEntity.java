package net.fantik.lostdreams.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.fantik.lostdreams.sound.ModSounds;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/** A short-lived ground anchor. Both the renderer and the server use the same cast clock. */
public class StalkerSpellEntity extends Entity {
    public static final int CHARGE = 26;
    public static final int IMPACT = CHARGE + 10;
    public static final int WAVE_RANGE = 13;
    public static final float SPIKE_RADIUS = 1.12F;
    public static final float WAVE_WIDTH = 0.48F;
    private static final EntityDataAccessor<Long> START = SynchedEntityData.defineId(StalkerSpellEntity.class, EntityDataSerializers.LONG);
    private static final EntityDataAccessor<Float> HEIGHT = SynchedEntityData.defineId(StalkerSpellEntity.class, EntityDataSerializers.FLOAT);
    private final Set<UUID> hit = new HashSet<>();
    private LivingEntity owner;

    public StalkerSpellEntity(EntityType<? extends StalkerSpellEntity> type, Level level) {
        super(type, level);
        noPhysics = true;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(START, 0L);
        builder.define(HEIGHT, 0F);
    }

    public boolean isWave() {
        return height() == 0;
    }

    public float height() {
        return entityData.get(HEIGHT);
    }

    public float age(float partialTick) {
        return Math.max(0, level().getGameTime() - entityData.get(START) + partialTick);
    }

    public static float radius(float age) {
        return Mth.clamp((age - CHARGE) * 0.48F, 0, WAVE_RANGE);
    }

    public static boolean rain(ServerLevel level, LucidStalkerEntity owner, Player target) {
        Vec3 center = target.position();
        boolean placed = place(level, owner, center, false);
        double rotation = owner.getRandom().nextDouble() * Math.PI * 2;
        for (int i = 0; i < 6; i++) {
            double angle = rotation + i * Math.PI / 3;
            Vec3 point = center.add(Math.cos(angle) * 3.2, 0, Math.sin(angle) * 3.2);
            placed |= place(level, owner, point, false);
        }
        return placed;
    }

    public static boolean wave(ServerLevel level, LucidStalkerEntity owner, Player target) {
        return place(level, owner, new Vec3(owner.getX(), target.getY(), owner.getZ()), true);
    }

    public static boolean wave(ServerLevel level, Player player) {
        return place(level, player, player.position(), true);
    }

    private static HitResult ray(Level level, Vec3 from, Vec3 to, Entity source) {
        return level.clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, source));
    }

    private static boolean place(ServerLevel level, LivingEntity owner, Vec3 point, boolean wave) {
        if (!level.hasChunkAt(BlockPos.containing(point))) return false;
        HitResult floor = ray(level, point.add(0, 1.35, 0), point.add(0, -5, 0), owner);
        if (floor.getType() == HitResult.Type.MISS) return false;
        Vec3 pos = floor.getLocation().add(0, 0.04, 0);
        if (wave && Math.abs(pos.y - point.y) > 0.45
                && !(owner instanceof LucidStalkerEntity && pos.y - point.y > 0 && pos.y - point.y <= 1.05)) return false;
        var spell = new StalkerSpellEntity(ModEntities.STALKER_SPELL.get(), level);
        if (!wave) {
            HitResult roof = ray(level, pos, pos.add(0, 12, 0), owner);
            float clearance = (float) (roof.getLocation().y - pos.y);
            if (clearance < 1.7F) return false;
            spell.entityData.set(HEIGHT, clearance);
        }
        spell.owner = owner;
        spell.setPos(pos);
        spell.entityData.set(START, level.getGameTime());
        return level.addFreshEntity(spell);
    }

    @Override
    public void tick() {
        super.tick();
        if (!(level() instanceof ServerLevel level)) return;
        if (owner == null || !owner.isAlive() || owner.level() != level) {
            discard();
            return;
        }
        int age = (int) age(0);
        if (age < CHARGE) return;
        if (isWave()) {
            if (age == CHARGE) playSound(ModSounds.STALKER_IMPACT.get(), 1.1F, 0.88F);
            float r = radius(age);
            damage(level, r);
            if (r >= WAVE_RANGE) discard();
        } else {
            if (age == IMPACT) {
                damage(level, SPIKE_RADIUS);
                level.sendParticles(ParticleTypes.FLAME, getX(), getY() + 0.22, getZ(), 18, 0.3, 0.22, 0.3, 0.09);
                playSound(ModSounds.STALKER_IMPACT.get(), 0.32F, 1.25F + random.nextFloat() * 0.25F);
            }
            if (age >= IMPACT + 9) discard();
        }
    }

    private boolean canHit(LivingEntity target) {
        if (target == owner || !target.isAlive() || target.isSpectator() || hit.contains(target.getUUID())
                || !owner.canAttack(target) || owner.isAlliedTo(target)) return false;
        if (target instanceof Player player) {
            return !player.isCreative() && (!(owner instanceof Player caster) || caster.canHarmPlayer(player));
        }
        if (!isWave() || !(target instanceof Mob)) return false;
        if (!(owner instanceof Player caster)) return true;
        return !(target instanceof TamableAnimal pet && pet.isOwnedBy(caster));
    }

    private void damage(ServerLevel level, float radius) {
        double reach = radius + WAVE_WIDTH;
        AABB bounds = new AABB(position(), position()).inflate(reach, 0.35, reach)
                .expandTowards(0, isWave() ? 0.2 : 2.6, 0);
        if (isWave()) bounds = bounds.expandTowards(0, -0.7, 0);
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, bounds, this::canHit)) {
            double distance = target.position().subtract(position()).horizontalDistance();
            if (isWave() ? Math.abs(distance - radius) > WAVE_WIDTH : distance > radius) continue;
            // Trace along the wave plane over a ledge. A downward diagonal hits the ledge itself.
            if (isWave() && target.getY() < getY() - 1.05) continue;
            Vec3 to = target.position().add(0, 0.3, 0);
            if (isWave() && to.y < getY()) {
                to = new Vec3(to.x, getY() + 0.1, to.z);
                if (ray(level, to, target.position().add(0, 0.2, 0), this).getType() != HitResult.Type.MISS) continue;
            }
            if (ray(level, position().add(0, 0.24, 0), to, this).getType() != HitResult.Type.MISS) continue;
            hit.add(target.getUUID());
            var type = level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(DamageTypes.FIREBALL);
            if (target.hurt(new DamageSource(type, this, owner), isWave() ? 9 : 12)) {
                target.igniteForSeconds(3);
                if (isWave()) target.knockback(0.7, getX() - target.getX(), getZ() - target.getZ());
            }
        }
    }

    @Override
    public AABB getBoundingBoxForCulling() {
        return isWave() ? getBoundingBox().inflate(WAVE_RANGE + 1, 1, WAVE_RANGE + 1)
                : getBoundingBox().inflate(1.5, 0, 1.5).expandTowards(0, height(), 0);
    }

    @Override public boolean isAttackable() { return false; }
    @Override public boolean shouldRenderAtSqrDistance(double distance) { return distance < 80 * 80; }
    @Override protected void readAdditionalSaveData(CompoundTag tag) {}
    @Override protected void addAdditionalSaveData(CompoundTag tag) {}
}
