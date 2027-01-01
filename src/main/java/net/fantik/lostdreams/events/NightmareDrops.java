package net.fantik.lostdreams.events;

import net.fantik.lostdreams.LostDreams;
import net.fantik.lostdreams.item.DreamKnowledge;
import net.fantik.lostdreams.item.ModItems;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;

@EventBusSubscriber(modid = LostDreams.MOD_ID)
public final class NightmareDrops {
    private NightmareDrops() {}

    @SubscribeEvent
    public static void addEssence(LivingDropsEvent event) {
        if (!(event.getEntity() instanceof Mob mob) || !(mob.level() instanceof ServerLevel level)
                || !DreamKnowledge.isTierTwo(level) || !level.getGameRules().getBoolean(GameRules.RULE_DOMOBLOOT)) return;
        var drop = new ItemEntity(level, mob.getX(), mob.getY(), mob.getZ(), new ItemStack(ModItems.NIGHTMARE_ESSENCE.get()));
        drop.setDefaultPickUpDelay();
        event.getDrops().add(drop);
    }
}
