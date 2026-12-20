package net.fantik.lostdreams.events;

import net.fantik.lostdreams.LostDreams;
import net.fantik.lostdreams.item.ModItems;
import net.fantik.lostdreams.network.GlowingBlocksPacket;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.chunk.LevelChunk;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

@EventBusSubscriber(modid = LostDreams.MOD_ID, bus = EventBusSubscriber.Bus.GAME)
public class LucidCatcherHandler {

    private static final int RANGE = 48;

    // Accessed only on the server thread. A dimension change invalidates the previous list.
    private static final Map<ServerPlayer, Set<BlockPos>> SENT = new WeakHashMap<>();

    static boolean isHolding(ServerPlayer player) {
        return player.getMainHandItem().is(ModItems.LUCID_CATCHER.get())
                || player.getOffhandItem().is(ModItems.LUCID_CATCHER.get());
    }

    @SubscribeEvent
    public static void onChangeDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) SENT.remove(player);
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) SENT.remove(player);
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if (!isHolding(player)) {
            clear(player);
            return;
        }

        int tick = player.tickCount + player.getId();
        if (tick % 10 != 0) return;
        DreamCatcherHandler.highlightMobs(player, RANGE);
        Set<BlockPos> positions = getBlockEntitiesInRange(player.serverLevel(), player.blockPosition());
        if (positions.isEmpty()) {
            clear(player);
        } else if (tick % 40 == 0 || !positions.equals(SENT.get(player))) {
            SENT.put(player, positions);
            PacketDistributor.sendToPlayer(player, new GlowingBlocksPacket(List.copyOf(positions)));
        }
    }

    private static void clear(ServerPlayer player) {
        if (SENT.remove(player) != null) {
            PacketDistributor.sendToPlayer(player, new GlowingBlocksPacket(List.of()));
        }
    }

    static Set<BlockPos> getBlockEntitiesInRange(ServerLevel level, BlockPos center) {
        Set<BlockPos> result = new HashSet<>();
        int minX = (center.getX() - RANGE) >> 4;
        int maxX = (center.getX() + RANGE) >> 4;
        int minZ = (center.getZ() - RANGE) >> 4;
        int maxZ = (center.getZ() + RANGE) >> 4;
        var chunks = level.getChunkSource();
        for (int cx = minX; cx <= maxX; cx++) {
            for (int cz = minZ; cz <= maxZ; cz++) {
                LevelChunk chunk = chunks.getChunkNow(cx, cz);
                if (chunk == null) continue;
                for (BlockPos pos : chunk.getBlockEntities().keySet()) {
                    if (pos.distSqr(center) <= RANGE * RANGE) result.add(pos);
                }
            }
        }
        return result;
    }
}
