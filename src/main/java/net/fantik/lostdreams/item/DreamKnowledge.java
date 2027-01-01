package net.fantik.lostdreams.item;

import net.fantik.lostdreams.LostDreams;
import net.fantik.lostdreams.world.dimension.ApartmentsDimension;
import net.fantik.lostdreams.world.dimension.ChessDimension;
import net.fantik.lostdreams.world.dimension.NullZoneDimension;
import net.fantik.lostdreams.world.dimension.RetrowaveDimension;
import net.fantik.lostdreams.world.dimension.SkyBlockDimension;
import net.fantik.lostdreams.world.dimension.SurrealAsteroidsDimension;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

import java.util.Map;

/** Stable bits in the player's death-persistent data. Keep existing assignments when adding worlds. */
@EventBusSubscriber(modid = LostDreams.MOD_ID)
public record DreamKnowledge(int visited) {
    private static final String TAG = LostDreams.MOD_ID + ":visited_dreams";
    public static final int NULL_ZONE = 1;
    public static final int ASTEROIDS = 2;
    public static final int SKYBLOCK = 4;
    public static final int APARTMENTS = 8;
    public static final int CHESS = 16;
    public static final int RETROWAVE = 32;
    public static final int TIER_ONE = ASTEROIDS | SKYBLOCK | APARTMENTS;
    public static final int TIER_TWO = CHESS | RETROWAVE;
    private static final Map<ResourceKey<Level>, Integer> WORLDS = Map.of(
            NullZoneDimension.NULL_ZONE_KEY, NULL_ZONE,
            SurrealAsteroidsDimension.SURREAL_ASTEROIDS_KEY, ASTEROIDS,
            SkyBlockDimension.SKYBLOCK_KEY, SKYBLOCK,
            ApartmentsDimension.APARTMENTS_KEY, APARTMENTS,
            ChessDimension.CHESS_KEY, CHESS,
            RetrowaveDimension.KEY, RETROWAVE);

    public static boolean isDream(Level level) {
        return WORLDS.containsKey(level.dimension());
    }

    public static boolean isTierTwo(Level level) {
        return (WORLDS.getOrDefault(level.dimension(), 0) & TIER_TWO) != 0;
    }

    public boolean knows(int worlds) {
        return (visited & worlds) != 0;
    }

    public int total() {
        return WORLDS.size();
    }

    public int count() {
        return Integer.bitCount(visited & (NULL_ZONE | TIER_ONE | TIER_TWO));
    }

    public static DreamKnowledge read(ServerPlayer player) {
        return new DreamKnowledge(player.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG).getInt(TAG));
    }

    private static void discover(ServerPlayer player) {
        Integer bit = WORLDS.get(player.level().dimension());
        if (bit == null) return;
        var data = player.getPersistentData();
        var persisted = data.getCompound(Player.PERSISTED_NBT_TAG);
        int previous = persisted.getInt(TAG);
        if ((previous & bit) != 0) return;
        persisted.putInt(TAG, previous | bit);
        data.put(Player.PERSISTED_NBT_TAG, persisted);
        player.displayClientMessage(Component.translatable("guide.lostdreams.unlock"), true);
    }

    @SubscribeEvent
    public static void onTravel(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) discover(player);
    }

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) discover(player);
    }

    @SubscribeEvent
    public static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) discover(player);
    }
}
