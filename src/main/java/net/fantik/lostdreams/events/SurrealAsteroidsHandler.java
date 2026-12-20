package net.fantik.lostdreams.events;

import net.fantik.lostdreams.LostDreams;
import net.fantik.lostdreams.world.dimension.SurrealAsteroidsDimension;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

@EventBusSubscriber(modid = LostDreams.MOD_ID, bus = EventBusSubscriber.Bus.GAME)
public class SurrealAsteroidsHandler {

    private static final AttributeModifier LOW_GRAVITY = new AttributeModifier(
            ResourceLocation.fromNamespaceAndPath(LostDreams.MOD_ID, "asteroid_gravity"),
            0.005 / 0.08 - 1.0, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);

    private static void updateGravity(PlayerEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        AttributeInstance gravity = player.getAttribute(Attributes.GRAVITY);
        if (gravity == null) return;
        if (SurrealAsteroidsDimension.isSurrealAsteroids(player.level())) {
            gravity.addOrUpdateTransientModifier(LOW_GRAVITY);
        } else {
            gravity.removeModifier(LOW_GRAVITY.id());
        }
    }

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        updateGravity(event);
    }

    @SubscribeEvent
    public static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        updateGravity(event);
    }

    @SubscribeEvent
    public static void onChangeDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        updateGravity(event);
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (event.getEntity() instanceof ServerPlayer player
                && SurrealAsteroidsDimension.isSurrealAsteroids(player.level())) {
            player.fallDistance = 0f;
        }
    }
}
