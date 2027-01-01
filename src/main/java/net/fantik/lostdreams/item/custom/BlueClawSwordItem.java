package net.fantik.lostdreams.item.custom;

import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments;

import java.util.List;

public final class BlueClawSwordItem extends SwordItem {
    private static final int BONUS = 3;

    public BlueClawSwordItem() {
        super(Tiers.NETHERITE, new Properties().fireResistant().attributes(createAttributes(Tiers.NETHERITE, 5, -2.4F)));
    }

    // Gameplay levels include the claw. The anvil, enchanting table and grindstone see only real enchants.
    @Override
    public int getEnchantmentLevel(ItemStack stack, Holder<Enchantment> enchantment) {
        int level = super.getEnchantmentLevel(stack, enchantment);
        return enchantment.is(Enchantments.KNOCKBACK) || enchantment.is(Enchantments.LOOTING)
                ? Math.min(255, level + BONUS) : level;
    }

    @Override
    public ItemEnchantments getAllEnchantments(ItemStack stack, HolderLookup.RegistryLookup<Enchantment> lookup) {
        var levels = new ItemEnchantments.Mutable(super.getAllEnchantments(stack, lookup));
        var knockback = lookup.getOrThrow(Enchantments.KNOCKBACK);
        var looting = lookup.getOrThrow(Enchantments.LOOTING);
        levels.set(knockback, getEnchantmentLevel(stack, knockback));
        levels.set(looting, getEnchantmentLevel(stack, looting));
        return levels.toImmutable();
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        lines.add(Component.translatable("item.lostdreams.blue_claw_sword.bonus", BONUS).withStyle(ChatFormatting.AQUA));
    }
}
