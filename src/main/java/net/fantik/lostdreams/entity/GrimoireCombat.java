package net.fantik.lostdreams.entity;

import net.fantik.lostdreams.LostDreams;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;

@EventBusSubscriber(modid = LostDreams.MOD_ID)
public final class GrimoireCombat {
    private GrimoireCombat() {}

    @SubscribeEvent
    public static void onDamage(LivingDamageEvent.Post event) {
        // The causing entity also resolves arrows and other indirect hits to their shooter.
        if (event.getNewDamage() <= 0 || !(event.getSource().getEntity() instanceof LivingEntity attacker)) return;
        var victim = event.getEntity();
        if (victim instanceof ServerPlayer owner) assist(owner, attacker);
        if (attacker instanceof ServerPlayer owner) assist(owner, victim);
    }

    private static void assist(ServerPlayer owner, LivingEntity opponent) {
        for (var piece : owner.serverLevel().getEntitiesOfClass(ChessPieceEntity.class,
                owner.getBoundingBox().inflate(32))) {
            piece.assist(owner, opponent);
        }
    }
}
