package net.fantik.lostdreams.item.custom;

import net.fantik.lostdreams.util.DreamLanding;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.LodestoneTracker;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Optional;
import java.util.Set;

public final class BoundThreadItem extends Item {
    public BoundThreadItem() {
        this(new Properties().stacksTo(1).rarity(Rarity.UNCOMMON));
    }

    public BoundThreadItem(Properties properties) {
        super(properties);
    }

    // Store a dimension and position in the stack, with vanilla lodestone validation disabled.
    private static Optional<GlobalPos> destination(ItemStack stack) {
        var tracker = stack.get(DataComponents.LODESTONE_TRACKER);
        return tracker == null ? Optional.empty() : tracker.target();
    }

    private static boolean completeBed(Level level, BlockPos head) {
        var state = level.getBlockState(head);
        if (!(state.getBlock() instanceof BedBlock) || state.getValue(BedBlock.PART) != BedPart.HEAD) return false;
        var facing = state.getValue(BedBlock.FACING);
        var foot = level.getBlockState(head.relative(facing.getOpposite()));
        return foot.is(state.getBlock()) && foot.getValue(BedBlock.PART) == BedPart.FOOT
                && foot.getValue(BedBlock.FACING) == facing;
    }

    @Override
    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        var bed = level.getBlockState(pos);
        if (!(bed.getBlock() instanceof BedBlock)) return InteractionResult.PASS;
        // Intercept the click before a bed can set spawn, start sleeping or explode.
        if (level.isClientSide) return InteractionResult.SUCCESS;
        if (!(context.getPlayer() instanceof ServerPlayer player)) return InteractionResult.FAIL;
        BlockPos head = bed.getValue(BedBlock.PART) == BedPart.HEAD ? pos : pos.relative(bed.getValue(BedBlock.FACING));
        if (!completeBed(level, head)) return InteractionResult.FAIL;
        stack.set(DataComponents.LODESTONE_TRACKER, new LodestoneTracker(Optional.of(GlobalPos.of(level.dimension(), head)), false));
        player.displayClientMessage(Component.translatable("message.lostdreams.thread_bound", head.toShortString()), true);
        level.playSound(null, head, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1, 0.8f);
        return InteractionResult.CONSUME;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player user, InteractionHand hand) {
        ItemStack stack = user.getItemInHand(hand);
        var target = destination(stack);
        if (target.isEmpty()) {
            if (!level.isClientSide) user.displayClientMessage(Component.translatable("item.lostdreams.bound_thread.hint"), true);
            return InteractionResultHolder.fail(stack);
        }
        if (!(user instanceof ServerPlayer player)) return InteractionResultHolder.success(stack);
        ServerLevel home = player.serverLevel().getServer().getLevel(target.get().dimension());
        BlockPos head = target.get().pos();
        if (home == null || home.isOutsideBuildHeight(head) || !home.getWorldBorder().isWithinBounds(head)
                || !completeBed(home, head)) {
            player.displayClientMessage(Component.translatable("message.lostdreams.thread_broken"), true);
            return InteractionResultHolder.fail(stack);
        }
        var landing = DreamLanding.besideBed(home, head, player, player.getYRot());
        if (landing.isEmpty()) {
            player.displayClientMessage(Component.translatable("message.lostdreams.no_safe_landing"), true);
            return InteractionResultHolder.fail(stack);
        }
        Vec3 pos = landing.get();
        if (!player.teleportTo(home, pos.x, pos.y, pos.z, Set.of(), player.getYRot(), player.getXRot())
                || player.level() != home) return InteractionResultHolder.fail(stack);
        player.setDeltaMovement(Vec3.ZERO);
        player.hurtMarked = true;
        player.resetFallDistance();
        home.sendParticles(ParticleTypes.REVERSE_PORTAL, pos.x, pos.y + 1, pos.z, 35, 0.35, 0.55, 0.35, 0.08);
        home.playSound(null, head, SoundEvents.CHORUS_FRUIT_TELEPORT, SoundSource.PLAYERS, 0.8f, 0.9f);
        // Only a completed teleport costs a use, even after rebinding or upgrading.
        if (stack.getDamageValue() + 1 < stack.getMaxDamage()) {
            stack.setDamageValue(stack.getDamageValue() + 1);
        } else {
            stack.shrink(1);
        }
        return InteractionResultHolder.consume(stack);
    }

    @Override public boolean isFoil(ItemStack stack) { return destination(stack).isPresent() || super.isFoil(stack); }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        destination(stack).ifPresentOrElse(target -> {
            lines.add(Component.literal(target.dimension().location() + " • " + target.pos().toShortString()).withStyle(ChatFormatting.GRAY));
            if (stack.getMaxDamage() == 0) {
                lines.add(Component.translatable("item.lostdreams.bound_thread.return").withStyle(ChatFormatting.LIGHT_PURPLE));
            }
        }, () -> lines.add(Component.translatable("item.lostdreams.bound_thread.hint").withStyle(ChatFormatting.GRAY)));
        if (stack.getMaxDamage() > 0) {
            lines.add(Component.translatable("item.lostdreams.null_bound_thread.uses",
                    stack.getMaxDamage() - stack.getDamageValue(), stack.getMaxDamage()).withStyle(ChatFormatting.LIGHT_PURPLE));
        }
    }
}
