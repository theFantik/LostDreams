package net.fantik.lostdreams.world.feature;

import net.fantik.lostdreams.LostDreams;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;

public class ModFeatures {

    public static final DeferredRegister<Feature<?>> FEATURES =
            DeferredRegister.create(Registries.FEATURE, LostDreams.MOD_ID);

    public static final DeferredHolder<Feature<?>, RetrowavePalmFeature> RETROWAVE_PALM =
            FEATURES.register("retrowave_palm", () -> new RetrowavePalmFeature(NoneFeatureConfiguration.CODEC));

    public static final DeferredHolder<Feature<?>, VoidHoleFeature> VOID_HOLE =
            FEATURES.register("void_hole", () -> new VoidHoleFeature(NoneFeatureConfiguration.CODEC));

    public static final DeferredHolder<Feature<?>, DreamBuildingFeature> DREAM_BUILDING =
            FEATURES.register("dream_building", () -> new DreamBuildingFeature(NoneFeatureConfiguration.CODEC));

    public static final DeferredHolder<Feature<?>, Feature<NoneFeatureConfiguration>> CLOUD =
            FEATURES.register("cloud", () -> new CloudFeature(NoneFeatureConfiguration.CODEC));

    public static final DeferredHolder<Feature<?>, Feature<NoneFeatureConfiguration>> SKYBLOCK_FLOATING_ISLANDS =
            FEATURES.register("skyblock_floating_islands", () -> new SkyBlockFloatingIslandsFeature(NoneFeatureConfiguration.CODEC));

    public static final DeferredHolder<Feature<?>, Feature<NoneFeatureConfiguration>> DEADN_NULL_TREE_FEATURE =
            FEATURES.register("dead_null_tree_feature",()-> new DeadNullTreeFeature(NoneFeatureConfiguration.CODEC));

    public static final DeferredHolder<Feature<?>, Feature<NoneFeatureConfiguration>> SURREAL_ASTEROIDS =
            FEATURES.register("surreal_asteroids", () -> new SurrealAsteroidsFeature(NoneFeatureConfiguration.CODEC));

    public static final DeferredHolder<Feature<?>, Feature<NoneFeatureConfiguration>> NULL_CAVE_SPAWNER =
            FEATURES.register("null_cave_spawner", () -> new NullCaveSpawnerFeature(NoneFeatureConfiguration.CODEC));





    public static void register(IEventBus eventBus) {
        FEATURES.register(eventBus);
    }
}