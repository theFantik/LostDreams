package net.fantik.lostdreams.world.dimension;

import net.fantik.lostdreams.util.IslandShapeUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public class SkyBlockIslandGenerator {

    private static final int LEGACY_SLOTS = 10_000;

    // Keep new floating features out of starter sites, including the overflow rows.
    public static boolean nearStarterSite(BlockPos pos) {
        if (pos.getX() < 10 || pos.getX() > 19860 || pos.getZ() < 10 || Math.abs(pos.getY() - 80) > 25) {
            return false;
        }
        return Math.abs(pos.getX() % 200 - 35) <= 25 && Math.abs(pos.getZ() % 200 - 35) <= 25;
    }

    private static BlockPos origin(int slot) {
        return new BlockPos((slot % 100) * 200 + 35, 80, (slot / 100) * 200 + 35);
    }

    public static Optional<BlockPos> getOrCreateLanding(ServerLevel level, ServerPlayer player) {
        Islands data = level.getDataStorage().computeIfAbsent(Islands.FACTORY, "lostdreams_islands");
        UUID owner = player.getUUID();
        Integer previous = data.slots.get(owner);
        if (previous != null) return findLanding(level, origin(previous));

        // Keep old worlds at their original coordinates, even if the middle block was mined.
        int slot = Math.abs(owner.hashCode() % LEGACY_SLOTS);
        if (data.occupied.contains(slot)) {
            // Allocate collisions outside the legacy grid so existing islands remain available.
            slot = LEGACY_SLOTS;
            while (data.occupied.contains(slot)) slot++;
        }
        BlockPos base = origin(slot);
        if (!level.getWorldBorder().isWithinBounds(base)) return Optional.empty();
        if (isEmptySite(level, base)) {
            generateIsland(level, base);
        }
        // A previously built island is adopted without replacing any of its blocks.
        data.slots.put(owner, slot);
        data.occupied.add(slot);
        data.setDirty();
        return findLanding(level, base);
    }

    private static boolean isEmptySite(ServerLevel level, BlockPos base) {
        // Covers the maximum radius, underside, tree canopy and chest.
        for (BlockPos pos : BlockPos.betweenClosed(base.offset(-9, -10, -9), base.offset(9, 10, 9))) {
            if (!level.isEmptyBlock(pos)) return false;
        }
        return true;
    }

    private static Optional<BlockPos> findLanding(ServerLevel level, BlockPos base) {
        for (BlockPos feet : BlockPos.withinManhattan(base.above(2), 10, 12, 10)) {
            if (!level.getWorldBorder().isWithinBounds(feet)
                    || !level.isEmptyBlock(feet) || !level.isEmptyBlock(feet.above())) continue;
            BlockPos floor = feet.below();
            var state = level.getBlockState(floor);
            if (state.isFaceSturdy(level, floor, Direction.UP) && state.getFluidState().isEmpty()
                    && !state.is(Blocks.MAGMA_BLOCK) && !state.is(Blocks.CAMPFIRE)
                    && !state.is(Blocks.SOUL_CAMPFIRE)) {
                return Optional.of(feet.immutable());
            }
        }
        return Optional.empty();
    }

    private static final class Islands extends SavedData {
        static final Factory<Islands> FACTORY = new Factory<>(Islands::new, Islands::load);
        final Map<UUID, Integer> slots = new HashMap<>();
        final Set<Integer> occupied = new HashSet<>();

        static Islands load(CompoundTag tag, HolderLookup.Provider registries) {
            Islands data = new Islands();
            ListTag entries = tag.getList("Islands", Tag.TAG_COMPOUND);
            for (int i = 0; i < entries.size(); i++) {
                CompoundTag entry = entries.getCompound(i);
                int slot = entry.getInt("Slot");
                data.slots.put(entry.getUUID("Owner"), slot);
                data.occupied.add(slot);
            }
            return data;
        }

        @Override
        public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
            ListTag entries = new ListTag();
            slots.forEach((owner, slot) -> {
                CompoundTag entry = new CompoundTag();
                entry.putUUID("Owner", owner);
                entry.putInt("Slot", slot);
                entries.add(entry);
            });
            tag.put("Islands", entries);
            return tag;
        }
    }

    private static void generateIsland(ServerLevel level, BlockPos base) {
        var random = level.getRandom();
        int radiusX = 6 + random.nextInt(4);
        int radiusZ = 6 + random.nextInt(4);

        // Тело острова через IslandShapeUtil
        int surfaceY = IslandShapeUtil.buildIsland(level, base, radiusX, radiusZ, random,
                Blocks.GRASS_BLOCK.defaultBlockState(),
                Blocks.DIRT.defaultBlockState(),
                Blocks.STONE.defaultBlockState());

        // Дерево
        BlockPos treeBase = base.above(surfaceY + 1);
        int trunkHeight = 4 + random.nextInt(2);
        for (int y = 0; y < trunkHeight; y++) {
            level.setBlock(treeBase.above(y), Blocks.OAK_LOG.defaultBlockState(), 2);
        }
        BlockPos leafCenter = treeBase.above(trunkHeight - 1);
        for (int x = -2; x <= 2; x++) {
            for (int y = -1; y <= 2; y++) {
                for (int z = -2; z <= 2; z++) {
                    if (Math.abs(x) == 2 && Math.abs(z) == 2 && y <= 0) continue;
                    BlockPos lpos = leafCenter.offset(x, y, z);
                    if (level.getBlockState(lpos).isAir()) {
                        level.setBlock(lpos, Blocks.OAK_LEAVES.defaultBlockState()
                                .setValue(LeavesBlock.PERSISTENT, false), 2);
                    }
                }
            }
        }

        // Сундук
        BlockPos chestPos = base.offset(2, surfaceY + 1, 0);
        while (level.isEmptyBlock(chestPos.below()) && chestPos.getY() > base.getY()) {
            chestPos = chestPos.below();
        }
        level.setBlock(chestPos, Blocks.CHEST.defaultBlockState(), 2);

        net.minecraft.world.level.block.entity.ChestBlockEntity chest =
                (net.minecraft.world.level.block.entity.ChestBlockEntity) level.getBlockEntity(chestPos);
        if (chest != null) {
            chest.setItem(0, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.ICE, 2));
            chest.setItem(1, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.LAVA_BUCKET, 1));
            chest.setItem(2, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.BREAD, 16));
            chest.setItem(3, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.OAK_SAPLING, 1));
        }
    }
}
