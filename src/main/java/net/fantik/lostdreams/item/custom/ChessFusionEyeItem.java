package net.fantik.lostdreams.item.custom;

import net.fantik.lostdreams.entity.ChessPieceEntity;
import net.fantik.lostdreams.item.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;

import java.util.List;

public final class ChessFusionEyeItem extends Item {
    private static final String MARK = "LostDreamsFusion";
    private static final int COST = 2;

    public ChessFusionEyeItem() {
        super(new Properties().durability(12).rarity(Rarity.EPIC).fireResistant());
    }

    public static void restore(Player player) {
        ItemStack best = ItemStack.EMPTY;
        var inventory = player.getInventory();
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            ItemStack stack = inventory.getItem(i);
            if (stack.is(ModItems.CHESS_FUSION_EYE.get()) && stack.getDamageValue() > best.getDamageValue()) best = stack;
        }
        if (!best.isEmpty()) best.setDamageValue(Math.max(0, best.getDamageValue() - 2));
    }

    private static void clear(ItemStack stack) {
        CustomData.update(DataComponents.CUSTOM_DATA, stack, data -> data.remove(MARK));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        var stack = player.getItemInHand(hand);
        if (!player.isShiftKeyDown()) return InteractionResultHolder.pass(stack);
        if (!level.isClientSide) clear(stack);
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player user, LivingEntity target, InteractionHand hand) {
        if (!(target instanceof ChessPieceEntity piece)) return InteractionResult.PASS;
        if (!(user instanceof ServerPlayer player)) return InteractionResult.SUCCESS;
        var level = player.serverLevel();
        if (player.isShiftKeyDown()) {
            clear(stack);
            return InteractionResult.CONSUME;
        }
        if (!player.isCreative() && stack.getDamageValue() + COST > stack.getMaxDamage()) {
            player.displayClientMessage(Component.translatable("message.lostdreams.eye_empty"), true);
            return InteractionResult.FAIL;
        }
        if (!piece.canFuse(player)) return invalid(player);
        var mark = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag().getCompound(MARK);
        if (mark.hasUUID("Player") && mark.getUUID("Player").equals(player.getUUID())
                && mark.hasUUID("First") && level.getGameTime() < mark.getLong("Until")
                && level.getEntity(mark.getUUID("First")) instanceof ChessPieceEntity first
                && first.canFuse(player) && player.distanceToSqr(first) <= 24 * 24) {
            if (piece == first) {
                clear(stack);
                return InteractionResult.CONSUME;
            }
            if (piece.white() == first.white() || piece.belongsTo(player) != first.belongsTo(player)) return invalid(player);
            first.fuseWith(piece, player);
            clear(stack);
            // An exhausted eye remains repairable even at zero durability.
            if (!player.isCreative()) stack.setDamageValue(stack.getDamageValue() + COST);
            first.playSound(SoundEvents.ILLUSIONER_MIRROR_MOVE, 1, 0.68F);
            level.sendParticles(ParticleTypes.END_ROD, first.getX(), first.getY(0.5), first.getZ(), 32, 0.45, 0.7, 0.45, 0.05);
        } else {
            var selection = new CompoundTag();
            selection.putUUID("Player", player.getUUID());
            selection.putUUID("First", piece.getUUID());
            selection.putLong("Until", level.getGameTime() + 600);
            CustomData.update(DataComponents.CUSTOM_DATA, stack, data -> data.put(MARK, selection));
            player.displayClientMessage(Component.translatable("message.lostdreams.eye_marked", piece.getName()), true);
            piece.playSound(SoundEvents.AMETHYST_BLOCK_CHIME, 1, 1.15F);
        }
        return InteractionResult.CONSUME;
    }

    private static InteractionResult invalid(Player player) {
        player.displayClientMessage(Component.translatable("message.lostdreams.eye_invalid"), true);
        return InteractionResult.FAIL;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        lines.add(Component.translatable(getDescriptionId() + ".hint").withStyle(ChatFormatting.AQUA));
        lines.add(Component.translatable(getDescriptionId() + ".repair").withStyle(ChatFormatting.GRAY));
    }
}
