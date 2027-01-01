package net.fantik.lostdreams.entity;

import net.fantik.lostdreams.LostDreams;
import net.fantik.lostdreams.util.ChessPieces.PieceType;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.monster.Spider;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.monster.Skeleton;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ModEntities {

    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(Registries.ENTITY_TYPE, LostDreams.MOD_ID);

    public static final DeferredHolder<EntityType<?>, EntityType<FusedKingEntity>> FUSED_CHESS_KING =
            ENTITY_TYPES.register("fused_chess_king", () -> EntityType.Builder.of(FusedKingEntity::new, MobCategory.MONSTER)
                    .sized(2.1F, 4.45F).eyeHeight(3.52F).fireImmune().clientTrackingRange(8)
                    .build("lostdreams:fused_chess_king"));

    public static final DeferredHolder<EntityType<?>, EntityType<ChessFireball>> CHESS_FIREBALL =
            ENTITY_TYPES.register("chess_fireball", () -> EntityType.Builder.of(ChessFireball::new, MobCategory.MISC)
                    .sized(.54F, .54F).noSave().noSummon().fireImmune().clientTrackingRange(6).updateInterval(1)
                    .build("lostdreams:chess_fireball"));

    public static final DeferredHolder<EntityType<?>, EntityType<ChessSpike>> CHESS_SPIKE =
            ENTITY_TYPES.register("chess_spike", () -> EntityType.Builder.of(ChessSpike::new, MobCategory.MISC)
                    .sized(1F, 2.4F).noSave().noSummon().fireImmune().clientTrackingRange(6)
                    .build("lostdreams:chess_spike"));

    public record Figure(PieceType rank, boolean white, String id,
                         DeferredHolder<EntityType<?>, EntityType<ChessPieceEntity>> type) {}

    public static final List<Figure> CHESS_FIGURES = registerFigures();

    private static List<Figure> registerFigures() {
        List<Figure> figures = new ArrayList<>();
        for (boolean white : List.of(true, false)) {
            for (PieceType rank : PieceType.values()) {
                String id = (white ? "white_" : "black_") + rank.name().toLowerCase(Locale.ROOT);
                var type = ENTITY_TYPES.register(id, () -> {
                    var builder = EntityType.Builder.<ChessPieceEntity>of(
                            (entityType, level) -> new ChessPieceEntity(entityType, level, rank, white), MobCategory.MONSTER);
                    switch (rank) {
                        case PAWN -> builder.sized(0.77F, 1.50F).eyeHeight(1.28F);
                        case ROOK -> builder.sized(1.26F, 2.0F).eyeHeight(1.78F);
                        case KNIGHT -> builder.sized(1.32F, 2.23F).eyeHeight(1.90F);
                        case BISHOP -> builder.sized(0.96F, 1.95F).eyeHeight(1.73F);
                        case QUEEN -> builder.sized(1.01F, 2.35F).eyeHeight(1.84F);
                        case KING -> builder.sized(1.24F, 2.68F).eyeHeight(1.92F);
                    }
                    return builder.clientTrackingRange(8).build(LostDreams.MOD_ID + ":" + id);
                });
                figures.add(new Figure(rank, white, id, type));
            }
        }
        return List.copyOf(figures);
    }

    public static final DeferredHolder<EntityType<?>, EntityType<Spider>> DUSTY_SPIDER =
            ENTITY_TYPES.register("dusty_spider", () ->
                    EntityType.Builder.<Spider>of(Spider::new, MobCategory.MONSTER)
                            .sized(1.4F, 0.9F).eyeHeight(0.65F).passengerAttachments(0.765F)
                            .clientTrackingRange(8).build("lostdreams:dusty_spider"));

    public static final DeferredHolder<EntityType<?>, EntityType<Zombie>> DUSTY_ZOMBIE =
            ENTITY_TYPES.register("dusty_zombie", () ->
                    EntityType.Builder.<Zombie>of(Zombie::new, MobCategory.MONSTER)
                            .sized(0.6F, 1.95F).eyeHeight(1.74F).passengerAttachments(2.0125F).ridingOffset(-0.7F)
                            .clientTrackingRange(8).build("lostdreams:dusty_zombie"));

    public static final DeferredHolder<EntityType<?>, EntityType<Skeleton>> DUSTY_SKELETON =
            ENTITY_TYPES.register("dusty_skeleton", () ->
                    EntityType.Builder.<Skeleton>of(Skeleton::new, MobCategory.MONSTER)
                            .sized(0.6F, 1.99F).eyeHeight(1.74F).ridingOffset(-0.7F)
                            .clientTrackingRange(8).build("lostdreams:dusty_skeleton"));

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

    public static final DeferredHolder<EntityType<?>, EntityType<SleepParalysisEntity>> NULL_SLEEP_PARALYSIS =
            ENTITY_TYPES.register("null_sleep_paralysis", () ->
                    EntityType.Builder.of(SleepParalysisEntity::new, MobCategory.MONSTER)
                            .sized(0.88F, 1.98F).eyeHeight(1.78F).clientTrackingRange(8)
                            .build("lostdreams:null_sleep_paralysis"));

    public static final DeferredHolder<EntityType<?>, EntityType<SleepParalysisEntity>> STRANGE_SLEEP_PARALYSIS =
            ENTITY_TYPES.register("strange_sleep_paralysis", () ->
                    EntityType.Builder.of(SleepParalysisEntity::new, MobCategory.MONSTER)
                            .sized(0.88F, 1.98F).eyeHeight(1.84F).clientTrackingRange(8)
                            .build("lostdreams:strange_sleep_paralysis"));

    public static final DeferredHolder<EntityType<?>, EntityType<SleepParalysisEntity>> SLEEP_PARALYSIS =
            ENTITY_TYPES.register("sleep_paralysis", () ->
                    EntityType.Builder.of(SleepParalysisEntity::new, MobCategory.MONSTER)
                            .sized(0.76F, 1.98F).eyeHeight(1.82F).clientTrackingRange(8)
                            .build("lostdreams:sleep_paralysis"));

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
