package net.fantik.lostdreams.util;

import net.fantik.lostdreams.LostDreams;
import net.fantik.lostdreams.item.custom.PortalActivatorItem;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.util.TriState;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

@EventBusSubscriber(modid = LostDreams.MOD_ID)
public class PortalIgniterHandler {
    @SubscribeEvent
    public static void onRightClick(PlayerInteractEvent.RightClickBlock event) {
        var stack = event.getItemStack();
        if (!(stack.getItem() instanceof PortalActivatorItem) || event.getUseItem() == TriState.FALSE) return;

        var level = event.getLevel();
        var pos = event.getPos();
        var def = PortalRegistry.findByFrame(level.getBlockState(pos).getBlock());
        if (def == null) return;

        // Consume the interaction on both sides so a rejected activation never eats
        // the key or changes the biome as a fallback.
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
        var player = event.getEntity();
        if (level.isClientSide || !player.mayBuild() || player.isSpectator() || !level.mayInteract(player, pos)) return;

        for (var dir : Direction.values()) {
            var shape = PortalShape.find(level, pos.relative(dir), def).orElse(null);
            if (shape == null || shape.isComplete()) continue;
            if (!stack.is(def.getActivator())) {
                player.displayClientMessage(Component.translatable("message.lostdreams.portal_key",
                        def.getActivator().getDescription()), true);
                return;
            }
            shape.fill();
            player.awardStat(Stats.ITEM_USED.get(stack.getItem()));
            if (stack.getMaxDamage() > 0) {
                stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(event.getHand()));
            } else {
                stack.consume(1, player);
            }
            level.playSound(null, pos, SoundEvents.END_PORTAL_FRAME_FILL, SoundSource.BLOCKS, 1.0F, 1.0F);
            return;
        }
    }
}
