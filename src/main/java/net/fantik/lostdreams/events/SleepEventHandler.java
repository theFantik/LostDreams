package net.fantik.lostdreams.events;

import net.fantik.lostdreams.LostDreams;
import net.fantik.lostdreams.item.ModItems;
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
import net.minecraft.world.level.levelgen.Heightmap;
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
    private static final List<ResourceKey<Level>> TIER_TWO = List.of(ChessDimension.CHESS_KEY);

    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        Level level = event.getLevel();
        BlockPos clickedPos = event.getPos();
        BlockState bed = level.getBlockState(clickedPos);
        if (!(bed.getBlock() instanceof BedBlock)) return;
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

        // Не запускаем ванильное взаимодействие с кроватью во второй руке.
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

        // PlayerWakeUpEvent приходит до окончания сна. execute() на серверном потоке
        // выполняется сразу, поэтому ставим переход в очередь после ванильного пробуждения.
        MinecraftServer server = source.getServer();
        server.tell(new TickTask(server.getTickCount(), () -> {
            try {
                if (!player.isAlive() || player.isRemoved() || player.isSleeping() || player.level() != source) return;
                if (CURSE_TYPE_STRANGE.equals(curse)) {
                    teleportToTierTwo(player, source, bed);
                } else if (CURSE_TYPE_LUCID.equals(curse)) {
                    float roll = player.getRandom().nextFloat();
                    if (roll < 0.30f) teleportToSkyBlock(player, server);
                    else if (roll < 0.60f) teleportToSurrealAsteroids(player, server);
                } else if (CURSE_TYPE_NULL.equals(curse) || player.getRandom().nextFloat() < 0.4f) {
                    ServerLevel nullZone = server.getLevel(NullZoneDimension.NULL_ZONE_KEY);
                    if (nullZone != null) teleportToNullZone(player, nullZone);
                }
            } finally {
                TELEPORTING.remove(player.getUUID());
            }
        }));
    }

    private static void teleportToTierTwo(ServerPlayer player, ServerLevel source, BlockPos bed) {
        List<ServerLevel> targets = destinations(source);
        if (!targets.isEmpty()) {
            ServerLevel target = targets.get(player.getRandom().nextInt(targets.size()));
            for (BlockPos pos : BlockPos.spiralAround(bed, 24, Direction.EAST, Direction.SOUTH)) {
                if (!target.getWorldBorder().isWithinBounds(pos)) continue;
                // Level.getHeight возвращает minY для ещё не загруженного чанка.
                var chunk = target.getChunkAt(pos);
                int floorY = chunk.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                        pos.getX() & 15, pos.getZ() & 15);
                if (ChessDimension.isChessDim(target) && floorY > ChessDimension.MAX_TERRACE_Y) continue;
                BlockPos feet = pos.atY(floorY + 1);
                if (feet.getY() <= target.getMinBuildHeight() || feet.getY() + 1 >= target.getMaxBuildHeight()) continue;
                if (!isSafeForPlayer(target, feet) || !target.getBlockState(feet.below())
                        .isFaceSturdy(target, feet.below(), Direction.UP)
                        || !target.getFluidState(feet.below()).isEmpty()) continue;
                player.teleportTo(target, feet.getX() + 0.5, feet.getY(), feet.getZ() + 0.5,
                        player.getYRot(), player.getXRot());
                player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING,
                        SLOW_FALLING_DURATION_TICKS, 0, false, true, true));
                return;
            }
        }
        player.displayClientMessage(Component.translatable("message.lostdreams.no_safe_landing"), true);
    }

    private static void teleportToNullZone(ServerPlayer player, ServerLevel nullZone) {
        BlockPos safePos = findSafeSpawnPos(nullZone, player.blockPosition());
        LostDreams.LOGGER.info("Teleporting {} to Null Zone at {}", player.getName().getString(), safePos);
        player.teleportTo(nullZone,
                safePos.getX() + 0.5, safePos.getY(), safePos.getZ() + 0.5,
                player.getYRot(), player.getXRot());
        player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING,
                SLOW_FALLING_DURATION_TICKS, 0, false, true, true));
    }

    private static void teleportToSkyBlock(ServerPlayer player, MinecraftServer server) {
        ServerLevel skyblock = server.getLevel(SkyBlockDimension.SKYBLOCK_KEY);
        if (skyblock == null) {
            LostDreams.LOGGER.warn("SkyBlock dimension not found!");
            return;
        }

        var landing = SkyBlockIslandGenerator.getOrCreateLanding(skyblock, player);
        if (landing.isEmpty()) {
            player.displayClientMessage(Component.translatable("message.lostdreams.no_safe_landing"), true);
            return;
        }
        BlockPos feet = landing.get();
        player.teleportTo(skyblock, feet.getX() + 0.5, feet.getY(), feet.getZ() + 0.5,
                player.getYRot(), player.getXRot());

        player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING,
                SLOW_FALLING_DURATION_TICKS, 0, false, true, true));
    }

    private static void teleportToSurrealAsteroids(ServerPlayer player, MinecraftServer server) {
        ServerLevel asteroids = server.getLevel(SurrealAsteroidsDimension.SURREAL_ASTEROIDS_KEY);
        if (asteroids == null) {
            LostDreams.LOGGER.warn("Surreal Asteroids dimension not found!");
            return;
        }

        BlockPos spawnPos = findAsteroidSurface(asteroids, player.blockPosition());

        player.teleportTo(asteroids,
                spawnPos.getX() + 0.5,
                spawnPos.getY() + 1,
                spawnPos.getZ() + 0.5,
                player.getYRot(), player.getXRot());

        player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING,
                SLOW_FALLING_DURATION_TICKS * 3, 0, false, true, true));
    }

    private static BlockPos findAsteroidSurface(ServerLevel level, BlockPos reference) {
        for (int attempt = 0; attempt < 20; attempt++) {
            int x = reference.getX() + level.getRandom().nextInt(64) - 32;
            int z = reference.getZ() + level.getRandom().nextInt(64) - 32;
            for (int y = 150; y >= -32; y--) {
                BlockPos pos = new BlockPos(x, y, z);
                if (!level.getBlockState(pos).isAir() &&
                        level.getBlockState(pos.above()).isAir()) {
                    return pos;
                }
            }
        }
        return new BlockPos(reference.getX(), 80, reference.getZ());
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

    private static BlockPos findSafeSpawnPos(ServerLevel level, BlockPos referencePos) {
        int x = referencePos.getX();
        int z = referencePos.getZ();

        for (int y = 110; y >= level.getMinBuildHeight(); y--) {
            BlockPos pos = new BlockPos(x, y, z);
            if (isSafeForPlayer(level, pos)) return pos;
        }

        return new BlockPos(x, 64, z);
    }

    private static boolean isSafeForPlayer(ServerLevel level, BlockPos feetPos) {
        boolean groundSolid = !level.getBlockState(feetPos.below()).isAir();
        boolean feetClear = level.getBlockState(feetPos).isAir();
        boolean headClear = level.getBlockState(feetPos.above()).isAir();
        return groundSolid && feetClear && headClear;
    }
}
