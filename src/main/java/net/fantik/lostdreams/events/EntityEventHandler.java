package net.fantik.lostdreams.events;

import net.fantik.lostdreams.LostDreams;
import net.fantik.lostdreams.client.model.MeteorModel;
import net.fantik.lostdreams.client.model.MeteorWatcherModel;
import net.fantik.lostdreams.client.renderer.*;
import net.fantik.lostdreams.entity.*;
import net.minecraft.world.entity.monster.Spider;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.monster.Skeleton;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;

@EventBusSubscriber(modid = LostDreams.MOD_ID, bus = EventBusSubscriber.Bus.MOD)
public class EntityEventHandler {

    @SubscribeEvent
    public static void onAttributeCreate(EntityAttributeCreationEvent event) {
        for (var figure : ModEntities.CHESS_FIGURES) {
            event.put(figure.type().get(), ChessPieceEntity.attributes(figure.rank()).build());
        }
        event.put(ModEntities.DUSTY_SPIDER.get(), Spider.createAttributes().build());
        event.put(ModEntities.DUSTY_ZOMBIE.get(), Zombie.createAttributes().build());
        event.put(ModEntities.DUSTY_SKELETON.get(), Skeleton.createAttributes().build());
        event.put(ModEntities.NULL_BUG.get(), NullBugEntity.createAttributes());
        event.put(ModEntities.LUCID_WASTE.get(), LucidWasteEntity.createAttributes().build());
        event.put(ModEntities.NULL_SLEEP_PARALYSIS.get(), SleepParalysisEntity.createAttributes().build());
        event.put(ModEntities.STRANGE_SLEEP_PARALYSIS.get(), SleepParalysisEntity.createAttributes().build());
        event.put(ModEntities.SLEEP_PARALYSIS.get(), SleepParalysisEntity.createAttributes().build());
        event.put(ModEntities.FUSED_CHESS_KING.get(), FusedKingEntity.createAttributes().build());
        event.put(ModEntities.LUCID_STALKER.get(), LucidStalkerEntity.createAttributes().build());
        event.put(ModEntities.METEOR.get(), MeteorEntity.createAttributes().build());
        event.put(ModEntities.METEOR_WATCHER.get(), MeteorWatcherEntity.createAttributes().build());
    }

    @SubscribeEvent
    public static void registerPlacements(RegisterSpawnPlacementsEvent event) {
        for (var figure : ModEntities.CHESS_FIGURES) {
            event.register(figure.type().get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                    ChessPieceEntity::checkSpawn, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        }
        groundMonster(event, ModEntities.DUSTY_SPIDER.get());
        groundMonster(event, ModEntities.DUSTY_ZOMBIE.get());
        groundMonster(event, ModEntities.DUSTY_SKELETON.get());
    }

    private static <T extends Monster> void groundMonster(RegisterSpawnPlacementsEvent event, EntityType<T> type) {
        event.register(type, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Monster::checkMonsterSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
    }

    @EventBusSubscriber(modid = LostDreams.MOD_ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static class ClientEvents {

        @SubscribeEvent
        public static void onRegisterLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
            event.registerLayerDefinition(MeteorModel.LAYER_LOCATION, MeteorModel::createBodyLayer);
            event.registerLayerDefinition(MeteorWatcherModel.LAYER_LOCATION, MeteorWatcherModel::createBodyLayer);
        }



        @SubscribeEvent
        public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
            for (var figure : ModEntities.CHESS_FIGURES) {
                event.registerEntityRenderer(figure.type().get(), context -> new ChessPieceRenderer(context, figure));
            }
            event.registerEntityRenderer(ModEntities.DUSTY_SPIDER.get(), DustyRenderers.DustySpider::new);
            event.registerEntityRenderer(ModEntities.DUSTY_ZOMBIE.get(), DustyRenderers.DustyZombie::new);
            event.registerEntityRenderer(ModEntities.DUSTY_SKELETON.get(), DustyRenderers.DustySkeleton::new);
            event.registerEntityRenderer(ModEntities.NULL_BUG.get(), NullBugRenderer::new);
            event.registerEntityRenderer(ModEntities.LUCID_WASTE.get(), LucidWispRenderer::new);
            event.registerEntityRenderer(ModEntities.NULL_SLEEP_PARALYSIS.get(),
                    context -> new SleepParalysisRenderer(context, "null_sleep_paralysis"));
            event.registerEntityRenderer(ModEntities.STRANGE_SLEEP_PARALYSIS.get(),
                    context -> new SleepParalysisRenderer(context, "strange_sleep_paralysis"));
            event.registerEntityRenderer(ModEntities.SLEEP_PARALYSIS.get(), SleepParalysisRenderer::new);
            event.registerEntityRenderer(ModEntities.FUSED_CHESS_KING.get(), FusedKingRenderer::new);
            event.registerEntityRenderer(ModEntities.CHESS_FIREBALL.get(), ChessSpellRenderer.Fireball::new);
            event.registerEntityRenderer(ModEntities.CHESS_SPIKE.get(), ChessSpellRenderer.Spike::new);
            event.registerEntityRenderer(ModEntities.LUCID_STALKER.get(), LucidStalkerRenderer::new);
            event.registerEntityRenderer(ModEntities.STALKER_SPELL.get(), StalkerSpellRenderer::new);
            event.registerEntityRenderer(ModEntities.METEOR.get(), MeteorRenderer::new);
            event.registerEntityRenderer(ModEntities.METEOR_WATCHER.get(), MeteorWatcherRenderer::new);
            event.registerEntityRenderer(ModEntities.METEOR_MOUNT.get(), MeteorMountRenderer::new);
        }
    }
}
