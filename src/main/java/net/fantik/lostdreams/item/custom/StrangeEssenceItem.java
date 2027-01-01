package net.fantik.lostdreams.item.custom;

import net.fantik.lostdreams.item.ModItems;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;

public final class StrangeEssenceItem extends Item {
    public StrangeEssenceItem(Properties properties) {
        super(properties);
    }

    // Only dropped essence in water needs to look for ingredients.
    @Override
    public boolean onEntityItemUpdate(ItemStack stack, ItemEntity essence) {
        if (!(essence.level() instanceof ServerLevel level) || !essence.isInWater()
                || essence.tickCount % 10 != 0 || !essence.isAlive()) return false;

        ItemEntity rod = null;
        ItemEntity core = null;
        for (var drop : level.getEntitiesOfClass(ItemEntity.class, essence.getBoundingBox().inflate(2),
                item -> item.isAlive() && item.isInWater() && item.distanceToSqr(essence) <= 4
                        && (item.getItem().is(Items.BLAZE_ROD) || item.getItem().is(ModItems.METEOR_CORE.get())))) {
            if (level.clip(new ClipContext(essence.position(), drop.position(), ClipContext.Block.COLLIDER,
                    ClipContext.Fluid.NONE, essence)).getType() != HitResult.Type.MISS) continue;
            if (drop.getItem().is(Items.BLAZE_ROD)) rod = drop;
            else core = drop;
            if (rod != null && core != null) break;
        }
        if (rod == null || core == null) return false;

        var staff = new ItemEntity(level, essence.getX(), essence.getY(), essence.getZ(),
                new ItemStack(ModItems.STRANGE_STAFF.get()), 0, 0.08, 0);
        staff.setDefaultPickUpDelay();
        if (!level.addFreshEntity(staff)) return false;
        consumeOne(rod);
        consumeOne(core);
        consumeOne(essence);
        level.sendParticles(ParticleTypes.END_ROD, staff.getX(), staff.getY(), staff.getZ(), 18, 0.25, 0.3, 0.25, 0.04);
        level.playSound(null, staff.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 1, 0.75F);
        return essence.isRemoved();
    }

    private static void consumeOne(ItemEntity entity) {
        var stack = entity.getItem();
        if (stack.getCount() == 1) entity.discard();
        else entity.setItem(stack.copyWithCount(stack.getCount() - 1));
    }
}
