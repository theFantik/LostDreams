package net.fantik.lostdreams.item.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.core.SectionPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.chunk.ChunkAccess;

import java.util.ArrayList;

public final class StrangeStaffItem extends PortalActivatorItem {
    private static final int RADIUS = 15;

    public StrangeStaffItem() {
        super(new Properties().durability(64).rarity(Rarity.RARE));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        var stack = player.getItemInHand(hand);
        if (!player.isShiftKeyDown()) return InteractionResultHolder.pass(stack);
        if (!player.mayBuild() || player.isSpectator() || player.getCooldowns().isOnCooldown(this)) {
            return InteractionResultHolder.fail(stack);
        }
        int cost = stack.getMaxDamage() / 2;
        if (!player.hasInfiniteMaterials() && stack.getDamageValue() + cost > stack.getMaxDamage()) {
            if (!level.isClientSide) player.displayClientMessage(Component.translatable("message.lostdreams.staff_worn"), true);
            return InteractionResultHolder.fail(stack);
        }
        if (level instanceof ServerLevel server) {
            BlockPos center = player.blockPosition();
            if (server.isOutsideBuildHeight(center)) return InteractionResultHolder.fail(stack);
            var current = server.getBiome(center);
            var choices = server.registryAccess().registryOrThrow(Registries.BIOME).holders()
                    .filter(biome -> !biome.is(Biomes.THE_VOID) && !biome.equals(current)).toList();
            if (choices.isEmpty()) return InteractionResultHolder.fail(stack);
            var biome = choices.get(server.random.nextInt(choices.size()));
            if (!changeBiome(server, center, biome)) return InteractionResultHolder.fail(stack);

            player.awardStat(Stats.ITEM_USED.get(this));
            stack.hurtAndBreak(cost, player, LivingEntity.getSlotForHand(hand));
            player.getCooldowns().addCooldown(this, 20);
            player.displayClientMessage(Component.translatable("message.lostdreams.new_biome",
                    Component.translatableWithFallback(biome.key().location().toLanguageKey("biome"),
                            biome.key().location().getPath())), true);
            server.playSound(null, center, SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 0.8F, 1.25F);
            server.sendParticles(ParticleTypes.ENCHANT, player.getX(), player.getY() + 1, player.getZ(), 60, 1, 1, 1, 1);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    private static boolean changeBiome(ServerLevel level, BlockPos center, Holder<Biome> biome) {
        // Check the entire footprint first. A cast must never generate chunks or paint only half a sphere.
        var chunks = new ArrayList<ChunkAccess>(9);
        var min = SectionPos.of(center.offset(-RADIUS, -RADIUS, -RADIUS));
        var max = SectionPos.of(center.offset(RADIUS, RADIUS, RADIUS));
        for (int x = min.x(); x <= max.x(); x++) {
            for (int z = min.z(); z <= max.z(); z++) {
                var chunk = level.getChunkSource().getChunkNow(x, z);
                if (chunk == null) return false;
                chunks.add(chunk);
            }
        }

        var sampler = level.getChunkSource().randomState().sampler();
        int minY = Math.max(min.y(), level.getMinSection());
        int maxY = Math.min(max.y(), level.getMaxSection() - 1);
        for (var chunk : chunks) {
            for (int y = minY; y <= maxY; y++) {
                var section = chunk.getSection(chunk.getSectionIndexFromSectionY(y));
                section.fillBiomesFromNoise((qx, qy, qz, climate) -> {
                    // Biomes are stored in 4x4x4 cells. Sample the centre of each cell.
                    int dx = QuartPos.toBlock(qx) + 2 - center.getX();
                    int dy = QuartPos.toBlock(qy) + 2 - center.getY();
                    int dz = QuartPos.toBlock(qz) + 2 - center.getZ();
                    return dx * dx + dy * dy + dz * dz <= RADIUS * RADIUS
                            ? biome : chunk.getNoiseBiome(qx, qy, qz);
                }, sampler, QuartPos.fromSection(chunk.getPos().x), QuartPos.fromSection(y), QuartPos.fromSection(chunk.getPos().z));
            }
            chunk.setUnsaved(true);
        }
        level.getChunkSource().chunkMap.resendBiomesForChunks(chunks);
        return true;
    }
}
