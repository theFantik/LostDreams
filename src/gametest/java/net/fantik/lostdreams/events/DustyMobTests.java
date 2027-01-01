package net.fantik.lostdreams.events;

import net.fantik.lostdreams.LostDreams;
import net.fantik.lostdreams.block.ModBlocks;
import net.fantik.lostdreams.entity.ModEntities;
import net.fantik.lostdreams.item.ModItems;
import net.fantik.lostdreams.world.dimension.ApartmentsDimension;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.EventHooks;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@GameTestHolder(LostDreams.MOD_ID)
@PrefixGameTestTemplate(false)
public class DustyMobTests {
    @GameTest(template = "empty", batch = "apartments")
    public static void districtSpawns(GameTestHelper helper) {
        var level = helper.getLevel().getServer().getLevel(ApartmentsDimension.APARTMENTS_KEY);
        var generator = level.getChunkSource().getGenerator();
        var spider = ModEntities.DUSTY_SPIDER.get();
        var zombie = ModEntities.DUSTY_ZOMBIE.get();
        var skeleton = ModEntities.DUSTY_SKELETON.get();
        var biome = level.getBiome(BlockPos.ZERO);
        for (int y : new int[]{-90, -64, -63, -32, -7, -6, 0, 1, 15, 16, 17, 200, 448, 449}) {
            for (var category : MobCategory.values()) {
                var pos = new BlockPos(0, y, 0);
                var actual = generator.getMobsAt(biome, level.structureManager(), category, pos)
                        .unwrap().stream().map(entry -> entry.type).collect(Collectors.toSet());
                Set<EntityType<?>> expected = Set.of();
                if (category == MobCategory.MONSTER) {
                    if (y >= -63 && y <= -7) expected = Set.of(spider);
                    if (y >= 17 && y <= 448) expected = Set.of(zombie, skeleton);
                }
                helper.assertTrue(expected.equals(actual), "Invalid " + category + " at Y=" + y);
            }
        }
        helper.assertTrue(spider.is(EntityTypeTags.ARTHROPOD) && zombie.is(EntityTypeTags.UNDEAD)
                && skeleton.is(EntityTypeTags.UNDEAD), "Incorrect mob families");
        for (var type : List.of(spider, zombie, skeleton)) {
            helper.assertTrue(SpawnPlacements.getPlacementType(type) == SpawnPlacementTypes.ON_GROUND, "Ground placement");
            var mob = type.create(level);
            mob.moveTo(0.5, type == spider ? -30 : 42, 0.5, 0, 0);
            EventHooks.finalizeMobSpawn(mob, level, level.getCurrentDifficultyAt(mob.blockPosition()), MobSpawnType.NATURAL, null);
            helper.assertTrue(!mob.isSpawnCancelled(), "Rejected valid mob " + type);
            if (type == skeleton) helper.assertTrue(mob.getMainHandItem().is(Items.BOW), "Missing bow");
        }
        for (var reason : List.of(MobSpawnType.NATURAL, MobSpawnType.JOCKEY, MobSpawnType.REINFORCEMENT, MobSpawnType.SPAWN_EGG)) {
            var mob = EntityType.ZOMBIE.create(level);
            mob.moveTo(0.5, 42, 0.5, 0, 0);
            EventHooks.finalizeMobSpawn(mob, level, level.getCurrentDifficultyAt(mob.blockPosition()), reason, null);
            helper.assertTrue(mob.isSpawnCancelled() == (reason != MobSpawnType.SPAWN_EGG), "Wrong spawn rule for " + reason);
        }
        helper.succeed();
    }

    @GameTest(template = "empty", batch = "apartments")
    public static void dustyDrops(GameTestHelper helper) {
        var level = helper.getLevel();
        var registry = level.getServer().reloadableRegistries();
        var dust = ModBlocks.DUST.get().asItem();
        var essence = ModItems.STRANGE_ESSENCE.get();
        for (var type : List.of(ModEntities.DUSTY_SPIDER.get(), ModEntities.DUSTY_ZOMBIE.get(), ModEntities.DUSTY_SKELETON.get())) {
            var base = type == ModEntities.DUSTY_SPIDER.get() ? EntityType.SPIDER
                    : type == ModEntities.DUSTY_ZOMBIE.get() ? EntityType.ZOMBIE : EntityType.SKELETON;
            var loot = registry.getLootTable(type.getDefaultLootTable());
            var vanilla = registry.getLootTable(base.getDefaultLootTable());
            var params = new LootParams.Builder(level).withParameter(LootContextParams.THIS_ENTITY, type.create(level))
                    .withParameter(LootContextParams.DAMAGE_SOURCE, level.damageSources().generic())
                    .withParameter(LootContextParams.ORIGIN, Vec3.ZERO).create(LootContextParamSets.ENTITY);
            int powders = 0, essences = 0, both = 0;
            for (int i = 1; i <= 256; i++) {
                long seed = i * 104729L;
                var drops = loot.getRandomItems(params, seed);
                boolean d = drops.stream().anyMatch(stack -> stack.is(dust));
                boolean e = drops.stream().anyMatch(stack -> stack.is(essence));
                if (d) powders++;
                if (e) essences++;
                if (e && d) both++;
                var standard = drops.stream().filter(stack -> !stack.is(dust) && !stack.is(essence)).toList();
                var expected = vanilla.getRandomItems(params, seed);
                helper.assertTrue(net.minecraft.world.item.ItemStack.listMatches(standard, expected), "Base loot changed for " + type);
            }
            helper.assertTrue(powders > 50 && powders < 130 && essences > 50 && essences < 130
                    && both > 0 && both < Math.min(powders, essences), "Missing independent drops for " + type);
        }
        helper.succeed();
    }

    @GameTest(template = "empty", batch = "apartments")
    public static void staffSupplies(GameTestHelper helper) {
        var level = helper.getLevel();
        var params = new LootParams.Builder(level).withParameter(LootContextParams.ORIGIN, Vec3.ZERO)
                .create(LootContextParamSets.CHEST);
        var ingredients = Set.of(Items.BLAZE_ROD, ModItems.METEOR_CORE.get(), ModItems.STRANGE_ESSENCE.get());
        for (String kind : List.of("furnished", "abandoned")) {
            var loot = level.getServer().reloadableRegistries().getLootTable(ResourceKey.create(Registries.LOOT_TABLE,
                    ResourceLocation.fromNamespaceAndPath(LostDreams.MOD_ID, "chests/" + kind + "_apartment")));
            var seen = new java.util.HashSet<net.minecraft.world.item.Item>();
            int hits = 0;
            for (int i = 1; i <= 512; i++) {
                var drops = loot.getRandomItems(params, i * 104729L);
                var extra = drops.stream().filter(s -> ingredients.contains(s.getItem())).toList();
                helper.assertTrue(extra.size() <= 1 && drops.size() > extra.size(), "Chest lost its normal supplies");
                if (!extra.isEmpty()) {
                    seen.add(extra.getFirst().getItem());
                    hits++;
                }
            }
            helper.assertTrue(seen.equals(ingredients) && hits > 0 && hits < 256, "Wrong ingredients in " + kind);
        }
        helper.succeed();
    }
}
