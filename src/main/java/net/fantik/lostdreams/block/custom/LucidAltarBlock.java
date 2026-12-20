package net.fantik.lostdreams.block.custom;

import net.fantik.lostdreams.entity.LucidStalkerEntity;
import net.fantik.lostdreams.entity.ModEntities;
import net.fantik.lostdreams.item.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;

public class LucidAltarBlock extends Block {
    private static final int COST = 10;

    public LucidAltarBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
                                               BlockHitResult hit) {
        if (!(level instanceof ServerLevel server)) return InteractionResult.SUCCESS;
        if (player.isSpectator()) return InteractionResult.PASS;
        if (level.getDifficulty() == Difficulty.PEACEFUL) return deny(player, "peaceful");
        if (!level.getEntitiesOfClass(LucidStalkerEntity.class, new AABB(pos).inflate(48),
                LucidStalkerEntity::isAlive).isEmpty()) return deny(player, "active");

        var inventory = player.getInventory();
        var essence = ModItems.LUCID_ESSENCE.get();
        if (inventory.countItem(essence) < COST) return deny(player, "cost");

        LucidStalkerEntity boss = ModEntities.LUCID_STALKER.get().create(server);
        if (boss == null) return deny(player, "blocked");
        boss.moveTo(pos.getX() + 0.5, pos.getY() + 3, pos.getZ() + 0.5, player.getYRot() + 180, 0);
        if (!server.noCollision(boss) || !server.addFreshEntity(boss)) return deny(player, "blocked");

        // Commit the cost only after the spawn succeeds, including split stacks and offhand.
        int remaining = COST;
        for (int slot = 0; slot < inventory.getContainerSize() && remaining > 0; slot++) {
            if (inventory.getItem(slot).is(essence)) {
                remaining -= inventory.removeItem(slot, remaining).getCount();
            }
        }
        inventory.setChanged();
        server.sendParticles(ParticleTypes.FLAME, boss.getX(), boss.getY(), boss.getZ(), 90, 1, 1.4, 1, 0.09);
        server.playSound(null, pos, SoundEvents.RESPAWN_ANCHOR_DEPLETE.value(), SoundSource.HOSTILE, 2, 0.6F);
        return InteractionResult.CONSUME;
    }

    private InteractionResult deny(Player player, String reason) {
        player.displayClientMessage(Component.translatable("message.lostdreams.altar." + reason, COST), true);
        return InteractionResult.CONSUME;
    }
}
