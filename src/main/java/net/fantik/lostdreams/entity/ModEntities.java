package net.fantik.lostdreams.entity;

import net.fantik.lostdreams.LostDreams;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;

import static javax.swing.text.html.parser.DTDConstants.ENTITIES;

public class ModEntities {

    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(Registries.ENTITY_TYPE, LostDreams.MOD_ID);

    public static final DeferredHolder<EntityType<?>, EntityType<NullBugEntity>> NULL_BUG =
            ENTITY_TYPES.register("null_bug", () ->
                    EntityType.Builder.<NullBugEntity>of(NullBugEntity::new, MobCategory.MONSTER)
                            .sized(0.6F, 0.5F)   // ширина, высота хитбокса
                            .build(ResourceLocation.parse("lostdreams:null_bug").toString())
            );

    public static final DeferredHolder<EntityType<?>, EntityType<LucidWasteEntity>> LUCID_WASTE =
            ENTITY_TYPES.register("lucid_waste", () ->
                    EntityType.Builder.<LucidWasteEntity>of(LucidWasteEntity::new, MobCategory.MONSTER)
                            .sized(0.6F, 1.0F)   // ширина, высота хитбокса
                            .build(ResourceLocation.parse("lostdreams:lucid_waste").toString())
            );

    public static final DeferredHolder<EntityType<?>, EntityType<LucidStalkerEntity>> LUCID_STALKER =
            ENTITY_TYPES.register("lucid_stalker", () ->
                    EntityType.Builder.of(LucidStalkerEntity::new, MobCategory.MONSTER)
                            .sized(2.2F, 3.0F).eyeHeight(2.6F).fireImmune().clientTrackingRange(5)
                            .build("lostdreams:lucid_stalker"));

    public static final DeferredHolder<EntityType<?>, EntityType<StalkerSpellEntity>> STALKER_SPELL =
            ENTITY_TYPES.register("stalker_spell", () ->
                    EntityType.Builder.of(StalkerSpellEntity::new, MobCategory.MISC)
                            .sized(0.5F, 0.5F).fireImmune().noSave().noSummon().clientTrackingRange(5)
                            .build("lostdreams:stalker_spell"));

    public static final DeferredHolder<EntityType<?>, EntityType<MeteorEntity>> METEOR =
            ENTITY_TYPES.register("meteor", () ->
                    EntityType.Builder.<MeteorEntity>of(MeteorEntity::new, MobCategory.MONSTER)
                            .sized(0.8f, 0.8f)
                            .clientTrackingRange(6)
                            .updateInterval(3)
                            .build(ResourceLocation.parse("lostdreams:meteor").toString())
            );

    public static final DeferredHolder<EntityType<?>, EntityType<MeteorWatcherEntity>> METEOR_WATCHER =
            ENTITY_TYPES.register("meteor_watcher", () ->
                    EntityType.Builder.of(MeteorWatcherEntity::new, MobCategory.MONSTER)
                            .sized(0.8f, 0.8f)
                            .clientTrackingRange(6)
                            .updateInterval(3)
                            .build(ResourceLocation.parse("lostdreams:meteor_watcher").toString())
            );

    public static final DeferredHolder<EntityType<?>, EntityType<MeteorMountEntity>> METEOR_MOUNT =
            ENTITY_TYPES.register("meteor_mount", () ->
                    EntityType.Builder.<MeteorMountEntity>of(MeteorMountEntity::new, MobCategory.MISC)
                            .sized(0.8f, 0.8f)
                            .clientTrackingRange(8)
                            .updateInterval(1)   // Каждый тик — важно для плавного движения
                            .build("meteor_mount")
            );





    public static void register(IEventBus eventBus) {
        ENTITY_TYPES.register(eventBus);
    }
}
