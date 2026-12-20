package net.fantik.lostdreams.item.custom;

import net.fantik.lostdreams.LostDreams;
import net.fantik.lostdreams.sound.ModSounds;
import net.fantik.lostdreams.entity.StalkerSpellEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.List;

@EventBusSubscriber(modid = LostDreams.MOD_ID)
public class FireVortexItem extends Item {
    private static final String WIND_TICKS = "lostdreams:fire_vortex_ticks";
    private static final int DURATION = 7 * 20;
    private static final int COOLDOWN = 10 * 20;

    public FireVortexItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.isSpectator() || player.getCooldowns().isOnCooldown(this)) return InteractionResultHolder.fail(stack);
        if (level instanceof ServerLevel server) {
            if (player.isShiftKeyDown()) {
                if (!StalkerSpellEntity.wave(server, player)) {
                    player.displayClientMessage(Component.translatable("message.lostdreams.fire_vortex.ground"), true);
                    return InteractionResultHolder.fail(stack);
                }
                server.playSound(null, player.blockPosition(), ModSounds.STALKER_WAVE.get(), SoundSource.PLAYERS, 1, 1.0F);
            } else {
                if (player.isPassenger()) return InteractionResultHolder.fail(stack);
                // Vanilla levitation lets dedicated servers recognise sustained airborne movement.
                player.addEffect(new MobEffectInstance(MobEffects.LEVITATION, DURATION, 0, false, false, false));
                player.getPersistentData().putInt(WIND_TICKS, DURATION);
                server.playSound(null, player.blockPosition(), SoundEvents.BLAZE_SHOOT, SoundSource.PLAYERS, 1, 1.5F);
            }
            player.getCooldowns().addCooldown(this, COOLDOWN);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @SubscribeEvent
    public static void wind(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (!(player.level() instanceof ServerLevel server)) return;
        var data = player.getPersistentData();
        int ticks = data.getInt(WIND_TICKS);
        if (ticks <= 0) return;
        if (!player.isAlive() || player.isSpectator() || player.isPassenger() || player.isSleeping()) {
            data.remove(WIND_TICKS);
            return;
        }
        if (ticks == 1) data.remove(WIND_TICKS);
        else data.putInt(WIND_TICKS, ticks - 1);

        var direction = player.getLookAngle();
        player.setDeltaMovement(player.getDeltaMovement().lerp(direction.scale(0.94), 0.55));
        player.hurtMarked = true;
        player.resetFallDistance();
        if (ticks % 2 == 0) {
            var trail = player.position().add(0, 0.8, 0).subtract(direction.scale(0.7));
            server.sendParticles(ParticleTypes.FLAME, trail.x, trail.y, trail.z, 3, 0.19, 0.19, 0.19, 0.025);
            server.sendParticles(ParticleTypes.CLOUD, trail.x, trail.y, trail.z, 2, 0.12, 0.12, 0.12, 0.02);
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        lines.add(Component.translatable("tooltip.lostdreams.fire_vortex.wind").withStyle(ChatFormatting.GOLD));
        lines.add(Component.translatable("tooltip.lostdreams.fire_vortex.wave").withStyle(ChatFormatting.RED));
        lines.add(Component.translatable("tooltip.lostdreams.fire_vortex.cooldown").withStyle(ChatFormatting.GRAY));
    }
}
