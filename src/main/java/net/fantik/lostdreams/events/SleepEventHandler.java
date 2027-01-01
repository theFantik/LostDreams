package net.fantik.lostdreams.events;

import net.fantik.lostdreams.util.DreamLanding;
import net.fantik.lostdreams.LostDreams;
import net.fantik.lostdreams.entity.SleepParalysisEntity;
import net.fantik.lostdreams.item.ModItems;
import net.fantik.lostdreams.item.custom.BoundThreadItem;
import net.fantik.lostdreams.world.dimension.ApartmentsDimension;
import net.fantik.lostdreams.world.dimension.RetrowaveDimension;
import net.fantik.lostdreams.world.dimension.ChessDimension;
import net.fantik.lostdreams.world.dimension.NullZoneDimension;
import net.fantik.lostdreams.world.dimension.SkyBlockDimension;
import net.fantik.lostdreams.world.dimension.SkyBlockIslandGenerator;
import net.fantik.lostdreams.world.dimension.SurrealAsteroidsDimension;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.TickTask;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.entity.player.PlayerWakeUpEvent;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@EventBusSubscriber(modid = LostDreams.MOD_ID, bus = EventBusSubscriber.Bus.GAME)
public class SleepEventHandler {

    private static final Set<UUID> TELEPORTING = new HashSet<>();
    private static final int SLOW_FALLING_DURATION_TICKS = 20 * 20;

    static final String CURSE_TAG = "lostdreams_bed_curse";
    static final String CURSE_TYPE_NULL = "null_zone";
    static final String CURSE_TYPE_LUCID = "lucid";
    static final String CURSE_TYPE_STRANGE = "strange";
    private static final List<ResourceKey<Level>> TIER_TWO = List.of(ChessDimension.CHESS_KEY, RetrowaveDimension.KEY);

    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        Level level = event.getLevel();
        BlockPos clickedPos = event.getPos();
        BlockState bed = level.getBlockState(clickedPos);
        if (!(bed.getBlock() instanceof BedBlock) || event.getItemStack().getItem() instanceof BoundThreadItem) return;
        if (NullZoneDimension.isNullZone(level) || SurrealAsteroidsDimension.isSurrealAsteroids(level)) {
            rejectBed(event, "message.lostdreams.sleep_warning");
            return;
        }
        if (event.getHand() != InteractionHand.MAIN_HAND) return;
        var stack = event.getItemStack();
        String curse;
        if (stack.is(ModItems.STRANGE_PILLOW.get())) curse = CURSE_TYPE_STRANGE;
        else if (stack.is(ModItems.NULL_PILLOW.get())) curse = CURSE_TYPE_LUCID;
        else if (stack.is(ModItems.PILLOW.get())) curse = CURSE_TYPE_NULL;
        else return;

        // Prevent the off hand from also using the bed.
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide));
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        boolean strange = CURSE_TYPE_STRANGE.equals(curse);
        if (!level.dimensionType().bedWorks() || (!strange && SkyBlockDimension.isSkyBlock(level))
                || (strange && destinations(player.serverLevel()).isEmpty())) {
            rejectBed(event, "message.lostdreams.sleep_warning");
            return;
        }

        Direction facing = bed.getValue(BedBlock.FACING);
        BlockPos head = bed.getValue(BedBlock.PART) == BedPart.HEAD ? clickedPos : clickedPos.relative(facing);
        BlockPos foot = head.relative(facing.getOpposite());
        BlockEntity headBE = level.getBlockEntity(head);
        BlockEntity footBE = level.getBlockEntity(foot);
        if (headBE == null || footBE == null || !headBE.getBlockState().is(bed.getBlock())
                || !footBE.getBlockState().is(bed.getBlock())
                || headBE.getBlockState().getValue(BedBlock.PART) != BedPart.HEAD
                || footBE.getBlockState().getValue(BedBlock.PART) != BedPart.FOOT
                || headBE.getBlockState().getValue(BedBlock.FACING) != footBE.getBlockState().getValue(BedBlock.FACING)) return;
        if (headBE.getPersistentData().contains(CURSE_TAG) || footBE.getPersistentData().contains(CURSE_TAG)) {
            rejectBed(event, "message.lostdreams.curse_warning");
            return;
        }
        for (BlockEntity half : List.of(headBE, footBE)) {
            half.getPersistentData().putString(CURSE_TAG, curse);
            half.setChanged();
        }
        if (!player.isCreative()) stack.shrink(1);
        if (strange) {
            player.serverLevel().sendParticles(ParticleTypes.REVERSE_PORTAL,
                    head.getX() + 0.5, head.getY() + 0.65, head.getZ() + 0.5, 45, 0.5, 0.3, 0.5, 0.08);
        } else if (CURSE_TYPE_LUCID.equals(curse)) {
            spawnAsteroidsParticles(player.serverLevel(), clickedPos);
        } else {
            spawnNullZoneParticles(player.serverLevel(), clickedPos);
        }
    }

    private static void rejectBed(PlayerInteractEvent.RightClickBlock event, String message) {
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.FAIL);
        if (event.getEntity() instanceof ServerPlayer player) {
            player.displayClientMessage(Component.translatable(message).withStyle(style -> style.withColor(0xC82323)), true);
        }
    }

    private static List<ServerLevel> destinations(ServerLevel source) {
        return TIER_TWO.stream().map(source.getServer()::getLevel)
                .filter(level -> level != null && level != source).toList();
    }

    @SubscribeEvent
    public static void onPlayerWakeUp(PlayerWakeUpEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || !player.isAlive()) return;
        ServerLevel source = player.serverLevel();
        if (NullZoneDimension.isNullZone(source) || SurrealAsteroidsDimension.isSurrealAsteroids(source)) return;
        BlockPos bed = player.getSleepingPos().orElse(null);
        if (bed == null) return;
        BlockEntity be = source.getBlockEntity(bed);
        String curse = be == null ? "" : be.getPersistentData().getString(CURSE_TAG);
        if (SkyBlockDimension.isSkyBlock(source) && !CURSE_TYPE_STRANGE.equals(curse)) return;
        if (!TELEPORTING.add(player.getUUID())) return;

        // Finish the vanilla wake-up before changing dimensions on the server thread.
        MinecraftServer server = source.getServer();
        int strangeRoll = CURSE_TYPE_STRANGE.equals(curse) ? player.getRandom().nextInt(100) : 0;
        server.tell(new TickTask(server.getTickCount(), () -> {
            try {
                if (!player.isAlive() || player.isRemoved() || player.isSleeping() || player.level() != source) return;
                if (CURSE_TYPE_STRANGE.equals(curse)) {
                    wakeWithStrangePillow(player, bed, strangeRoll);
                } else if (CURSE_TYPE_LUCID.equals(curse)) {
                    teleportToTierOne(player, bed, player.getRandom().nextFloat());
                } else if (CURSE_TYPE_NULL.equals(curse)) {
                    wakeWithPillow(player, bed, player.getRandom().nextInt(100));
                } else if (player.getRandom().nextFloat() < 0.4f) {
                    travelToNullZone(player, bed);
                }
            } finally {
                TELEPORTING.remove(player.getUUID());
            }
        }));
    }

    private static void travelToNullZone(ServerPlayer player, BlockPos bed) {
        ServerLevel target = player.serverLevel().getServer().getLevel(NullZoneDimension.NULL_ZONE_KEY);
        if (target == null || !arrive(player, target, DreamLanding.find(target, bed))) {
            player.displayClientMessage(Component.translatable("message.lostdreams.no_safe_landing"), true);
        }
    }

    static void wakeWithPillow(ServerPlayer player, BlockPos bed, int roll) {
        // Of the 30 rolls that leave the player at home, exactly half are nightmares.
        if (roll < 70) {
            travelToNullZone(player, bed);
        } else if (roll < 85) {
            SleepParalysisEntity.appearByBed(player, bed);
        }
    }

    static void teleportToTierOne(ServerPlayer player, BlockPos bed, float roll) {
        MinecraftServer server = player.serverLevel().getServer();
        // Keep all three 30% destinations. Split only the remaining 10% in half.
        if (roll >= 0.90f) {
            if (roll < 0.95f) SleepParalysisEntity.appearOnNullBed(player, bed);
            return;
        }
        ServerLevel target = server.getLevel(roll < 0.30f ? SkyBlockDimension.SKYBLOCK_KEY
                : roll < 0.60f ? SurrealAsteroidsDimension.SURREAL_ASTEROIDS_KEY : ApartmentsDimension.APARTMENTS_KEY);
        if (target != null) {
            var landing = SkyBlockDimension.isSkyBlock(target) ? SkyBlockIslandGenerator.getOrCreateLanding(target, player)
                    : ApartmentsDimension.isApartments(target) ? ApartmentsDimension.findLanding(target, bed)
                    : DreamLanding.find(target, bed);
            if (arrive(player, target, landing)) return;
        }
        player.displayClientMessage(Component.translatable("message.lostdreams.no_safe_landing"), true);
        if (player.getRandom().nextBoolean()) SleepParalysisEntity.appearOnNullBed(player, bed);
    }

    static void wakeWithStrangePillow(ServerPlayer player, BlockPos bed, int roll) {
        if (roll >= 80) {
            if (roll < 90) SleepParalysisEntity.appearOnStrangeBed(player, bed);
            return;
        }

        ServerLevel source = player.serverLevel();
        List<ServerLevel> targets = destinations(source);
        if (!targets.isEmpty()) {
            ServerLevel target = targets.get(player.getRandom().nextInt(targets.size()));
            if (arrive(player, target, DreamLanding.find(target, bed))) return;
        }
        player.displayClientMessage(Component.translatable("message.lostdreams.no_safe_landing"), true);
        if (player.level() == source && player.getRandom().nextBoolean()) {
            SleepParalysisEntity.appearOnStrangeBed(player, bed);
        }
    }

    private static boolean arrive(ServerPlayer player, ServerLevel target, Optional<BlockPos> landing) {
        if (landing.isEmpty()) return false;
        BlockPos feet = landing.get();
        boolean sunset = RetrowaveDimension.isRetrowave(target);
        if (!player.teleportTo(target, feet.getX() + 0.5, feet.getY(), feet.getZ() + 0.5,
                Set.of(), sunset ? 0 : player.getYRot(), sunset ? -8 : player.getXRot())) return false;
        player.setDeltaMovement(Vec3.ZERO);
        player.hurtMarked = true;
        player.resetFallDistance();
        int duration = SLOW_FALLING_DURATION_TICKS * (SurrealAsteroidsDimension.isSurrealAsteroids(target) ? 3 : 1);
        player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, duration, 0, false, true, true));
        return true;
    }

    private static void spawnNullZoneParticles(ServerLevel level, BlockPos pos) {
        double cx = pos.getX() + 0.5;
        double cy = pos.getY() + 0.6;
        double cz = pos.getZ() + 0.5;

        for (int i = 0; i < 40; i++) {
            double angle = i * (Math.PI * 2 / 20);
            double radius = 0.5 + (i / 40.0) * 0.4;
            double dx = Math.cos(angle) * radius;
            double dz = Math.sin(angle) * radius;
            double dy = (i / 40.0) * 1.2;
            level.sendParticles(ParticleTypes.PORTAL, cx + dx, cy + dy, cz + dz, 1, 0, 0, 0, 0.05);
        }
        level.sendParticles(ParticleTypes.LARGE_SMOKE, cx, cy + 0.5, cz, 8, 0.3, 0.2, 0.3, 0.01);
        level.sendParticles(ParticleTypes.ENCHANT, cx, cy + 0.5, cz, 20, 0.4, 0.4, 0.4, 0.1);
    }

    private static void spawnAsteroidsParticles(ServerLevel level, BlockPos pos) {
        double cx = pos.getX() + 0.5;
        double cy = pos.getY() + 0.6;
        double cz = pos.getZ() + 0.5;

        level.sendParticles(ParticleTypes.ASH, cx, cy + 0.5, cz, 40, 0.5, 0.5, 0.5, 0.02);
        level.sendParticles(ParticleTypes.LARGE_SMOKE, cx, cy + 0.5, cz, 15, 0.4, 0.2, 0.4, 0.03);
        level.sendParticles(ParticleTypes.CRIMSON_SPORE, cx, cy + 0.5, cz, 30, 0.6, 0.6, 0.6, 0.05);
        level.sendParticles(ParticleTypes.FLAME, cx, cy + 0.2, cz, 10, 0.3, 0.1, 0.3, 0.02);
    }
}
