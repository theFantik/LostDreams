package net.fantik.lostdreams.events;

import net.fantik.lostdreams.LostDreams;
import net.fantik.lostdreams.entity.ModEntities;
import net.fantik.lostdreams.world.dimension.ApartmentsDimension;
import net.minecraft.util.random.WeightedRandomList;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.FinalizeSpawnEvent;

import static net.fantik.lostdreams.world.ApartmentDistrict.*;

@EventBusSubscriber(modid = LostDreams.MOD_ID)
public final class ApartmentSpawns {
    private ApartmentSpawns() {}

    // Resolve entity holders only after registration. Keep the same entries for pack checks.
    private static final class Groups {
        static final WeightedRandomList<SpawnerData> EMPTY = WeightedRandomList.create();
        static final WeightedRandomList<SpawnerData> CAVES = WeightedRandomList.create(
                new SpawnerData(ModEntities.DUSTY_SPIDER.get(), 1, 1, 3));
        static final WeightedRandomList<SpawnerData> CITY = WeightedRandomList.create(
                new SpawnerData(ModEntities.DUSTY_ZOMBIE.get(), 1, 1, 3),
                new SpawnerData(ModEntities.DUSTY_SKELETON.get(), 1, 1, 3));
    }

    public static WeightedRandomList<SpawnerData> at(MobCategory category, int y) {
        if (category == MobCategory.MONSTER) {
            if (y > CAVE_BOTTOM && y <= CAVE_TOP) return Groups.CAVES;
            if (y > STREET && y <= ROOF) return Groups.CITY;
        }
        return Groups.EMPTY;
    }

    // Jockeys and zombie reinforcements bypass the generator's spawn list.
    @SubscribeEvent
    public static void restrictSpawn(FinalizeSpawnEvent event) {
        if (!ApartmentsDimension.isApartments(event.getLevel().getLevel())) return;
        switch (event.getSpawnType()) {
            case NATURAL, CHUNK_GENERATION, JOCKEY, REINFORCEMENT, PATROL, EVENT, STRUCTURE -> {
                var mob = event.getEntity();
                for (var entry : at(mob.getType().getCategory(), mob.getBlockY()).unwrap()) {
                    if (entry.type == mob.getType()) return;
                }
                event.setSpawnCancelled(true);
                event.setCanceled(true);
            }
            default -> { } // Manual summons, breeding and portal travel remain available.
        }
    }
}
