package net.fantik.lostdreams.item.custom;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

public class PortalActivatorItem extends Item {
    private static final int HEART_DURATION = 3 * 60 * 20;

    protected PortalActivatorItem(Properties properties) {
        super(properties);
    }

    public static PortalActivatorItem activatedCoal() {
        var food = new FoodProperties.Builder().nutrition(0).saturationModifier(0).alwaysEdible().build();
        return new PortalActivatorItem(new Properties().food(food)) {
            @Override
            public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity consumer) {
                if (!level.isClientSide) {
                    for (var effect : List.copyOf(consumer.getActiveEffects())) {
                        if (effect.getEffect().value().getCategory() == MobEffectCategory.HARMFUL) {
                            consumer.removeEffect(effect.getEffect());
                        }
                    }
                    consumer.heal(consumer.getMaxHealth() * 0.75F);
                }
                return super.finishUsingItem(stack, level, consumer);
            }
        };
    }

    public static PortalActivatorItem kingsHeart() {
        var food = new FoodProperties.Builder().nutrition(4).saturationModifier(1.2F).alwaysEdible()
                .effect(() -> new MobEffectInstance(MobEffects.REGENERATION, HEART_DURATION, 1), 1)
                .effect(() -> new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, HEART_DURATION, 0), 1)
                .effect(() -> new MobEffectInstance(MobEffects.FIRE_RESISTANCE, HEART_DURATION, 0), 1)
                .effect(() -> new MobEffectInstance(MobEffects.ABSORPTION, HEART_DURATION, 3), 1)
                .effect(() -> new MobEffectInstance(MobEffects.DAMAGE_BOOST, HEART_DURATION, 3), 1)
                .build();
        return new PortalActivatorItem(new Properties().food(food).rarity(Rarity.EPIC));
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        lines.add(Component.translatable(getDescriptionId() + ".portal").withStyle(ChatFormatting.AQUA));
        lines.add(Component.translatable(getDescriptionId() + ".ability").withStyle(ChatFormatting.GRAY));
    }
}
