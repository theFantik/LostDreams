package net.fantik.lostdreams.item.custom;

import net.fantik.lostdreams.entity.MeteorMountEntity;
import net.fantik.lostdreams.entity.ModEntities;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

public class MeteorMountItem extends Item {

    public MeteorMountItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack itemstack = player.getItemInHand(hand);

        BlockHitResult hit = getPlayerPOVHitResult(level, player, ClipContext.Fluid.ANY);
        if (hit.getType() != HitResult.Type.BLOCK) return InteractionResultHolder.pass(itemstack);
        if (level.isClientSide) return InteractionResultHolder.success(itemstack);

        MeteorMountEntity meteor = ModEntities.METEOR_MOUNT.get().create(level);
        if (meteor == null) return InteractionResultHolder.fail(itemstack);
        var face = hit.getDirection();
        double radius = meteor.getBbWidth() * 0.5 + 0.001;
        var point = hit.getLocation().add(face.getStepX() * radius,
                face.getStepY() < 0 ? -meteor.getBbHeight() - 0.001 : 0, face.getStepZ() * radius);
        meteor.moveTo(point.x, point.y, point.z, player.getYRot(), 0);
        if (!level.noCollision(meteor) || !level.addFreshEntity(meteor)) {
            return InteractionResultHolder.fail(itemstack);
        }
        itemstack.consume(1, player);
        return InteractionResultHolder.consume(itemstack);
    }
}
