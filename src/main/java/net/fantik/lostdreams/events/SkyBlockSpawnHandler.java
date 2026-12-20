package net.fantik.lostdreams.events;

import net.fantik.lostdreams.LostDreams;
import net.fantik.lostdreams.entity.ModEntities;
import net.fantik.lostdreams.world.dimension.SkyBlockDimension;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;

@EventBusSubscriber(modid = LostDreams.MOD_ID, bus = EventBusSubscriber.Bus.MOD)
public class SkyBlockSpawnHandler {

    @SubscribeEvent
    public static void registerSpawnPlacements(RegisterSpawnPlacementsEvent event) {
        // Add the island rule without replacing vanilla or other mods' predicates.
        registerAnimal(event, EntityType.SHEEP);
        registerAnimal(event, EntityType.COW);
        registerAnimal(event, EntityType.CHICKEN);

        event.register(ModEntities.NULL_BUG.get(), SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                (type, level, reason, pos, random) -> level.getBlockState(pos.below()).isSolid(),
                RegisterSpawnPlacementsEvent.Operation.OR);
        registerFlying(event, ModEntities.LUCID_WASTE.get());
        registerFlying(event, ModEntities.METEOR.get());
        registerFlying(event, ModEntities.METEOR_WATCHER.get());
    }

    private static <T extends Mob> void registerAnimal(
            RegisterSpawnPlacementsEvent event, EntityType<T> type) {
        event.register(type, (entityType, level, reason, pos, random) -> canSpawnPeaceful(level, pos));
        event.register(type, (entityType, level, reason, pos, random) ->
                !SkyBlockDimension.isSkyBlock(level.getLevel()) || canSpawnPeaceful(level, pos),
                RegisterSpawnPlacementsEvent.Operation.AND);
    }

    private static boolean canSpawnPeaceful(ServerLevelAccessor level, BlockPos pos) {
        return SkyBlockDimension.isSkyBlock(level.getLevel())
                && level.dayTime() % 24000 < 12000
                && !level.getBlockState(pos.below()).isAir();
    }

    private static <T extends Mob> void registerFlying(
            RegisterSpawnPlacementsEvent event, EntityType<T> type) {
        event.register(type, SpawnPlacementTypes.NO_RESTRICTIONS, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                (entityType, level, reason, pos, random) -> level.isEmptyBlock(pos),
                RegisterSpawnPlacementsEvent.Operation.OR);
    }
}
