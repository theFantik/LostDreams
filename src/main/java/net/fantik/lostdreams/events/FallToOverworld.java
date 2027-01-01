package net.fantik.lostdreams.events;

import net.fantik.lostdreams.util.DreamLanding;
import net.fantik.lostdreams.LostDreams;
import net.fantik.lostdreams.effect.ModEffects;
import net.fantik.lostdreams.item.DreamKnowledge;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.Optional;
import java.util.Set;

@EventBusSubscriber(modid = LostDreams.MOD_ID, bus = EventBusSubscriber.Bus.GAME)
public class FallToOverworld {

    private static final double FALL_THRESHOLD = -63.0;
    private static final int SLOW_FALLING_DURATION_TICKS = 3 * 20;

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if (player.getY() >= FALL_THRESHOLD || !DreamKnowledge.isDream(player.level())) return;

        ServerLevel overworld = player.serverLevel().getServer().overworld();
        BlockPos home = player.getRespawnPosition();
        if (home == null || !player.getRespawnDimension().equals(Level.OVERWORLD)
                || !overworld.getWorldBorder().isWithinBounds(home)) home = overworld.getSharedSpawnPos();

        var landing = overworld.getBlockState(home).getBlock() instanceof BedBlock
                ? DreamLanding.besideBed(overworld, home, player, player.getRespawnAngle())
                : Optional.<Vec3>empty();
        if (landing.isEmpty()) landing = DreamLanding.find(overworld, home).map(Vec3::atBottomCenterOf);
        if (landing.isEmpty()) return;
        Vec3 pos = landing.get();
        if (!player.teleportTo(overworld, pos.x, pos.y, pos.z, Set.of(), player.getYRot(), player.getXRot())) return;
        player.setDeltaMovement(Vec3.ZERO);
        player.hurtMarked = true;
        player.resetFallDistance();
        player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, SLOW_FALLING_DURATION_TICKS, 0, false, false, true));
        player.addEffect(new MobEffectInstance(ModEffects.AFTER_DREAMING, 200, 0, false, false, true));
    }
}
