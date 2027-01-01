package net.fantik.lostdreams.block;

import net.fantik.lostdreams.LostDreams;
import net.fantik.lostdreams.util.PortalDefinition;
import net.fantik.lostdreams.util.PortalDefinition.Tier;
import net.fantik.lostdreams.util.PortalRegistry;
import net.fantik.lostdreams.world.dimension.ApartmentsDimension;
import net.fantik.lostdreams.world.dimension.RetrowaveDimension;
import net.fantik.lostdreams.world.dimension.ChessDimension;
import net.fantik.lostdreams.world.dimension.NullZoneDimension;
import net.fantik.lostdreams.world.dimension.SkyBlockDimension;
import net.fantik.lostdreams.world.dimension.SurrealAsteroidsDimension;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;

@EventBusSubscriber(modid = LostDreams.MOD_ID, bus = EventBusSubscriber.Bus.MOD)
public class ModPortals {

    @SubscribeEvent
    public static void onCommonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            // Null Zone портал
            PortalRegistry.register(PortalDefinition.builder(Tier.ZERO)
                    .frame(ModBlocks.NULL_STONE.get())
                    .portalBlock(ModBlocks.NULL_ZONE_PORTAL.get())
                    .destination(NullZoneDimension.NULL_ZONE_KEY)
                    .minWidth(2).minHeight(3)
                    .build());

            PortalRegistry.register(PortalDefinition.builder(Tier.ONE)
                    .frame(ModBlocks.SURREAL_BLUE_ROCK.get(), ModBlocks.SURREAL_LIGHTBLUE_ROCK.get(),
                            ModBlocks.SURREAL_GREEN_ROCK.get(), ModBlocks.SURREAL_RED_ROCK.get(),
                            ModBlocks.SURREAL_YELLOW_ROCK.get(), ModBlocks.SURREAL_PURPLE_ROCK.get())
                    .portalBlock(ModBlocks.ASTEROID_PORTAL.get())
                    .destination(SurrealAsteroidsDimension.SURREAL_ASTEROIDS_KEY)
                    .minWidth(2).minHeight(3)
                    .build());

            PortalRegistry.register(PortalDefinition.builder(Tier.ONE)
                    .frame(ModBlocks.BLUE_KNOWLEDGE_BLOCK.get(), ModBlocks.GREEN_KNOWLEDGE_BLOCK.get(),
                            ModBlocks.PINK_KNOWLEDGE_BLOCK.get())
                    .portalBlock(ModBlocks.SKYBLOCK_PORTAL)
                    .destination(SkyBlockDimension.SKYBLOCK_KEY)
                    .build());

            PortalRegistry.register(PortalDefinition.builder(Tier.ONE)
                    .frame(ModBlocks.DUSTY_STONE)
                    .portalBlock(ModBlocks.GIGA_APARTMENTS_PORTAL)
                    .destination(ApartmentsDimension.APARTMENTS_KEY)
                    .build());

            PortalRegistry.register(PortalDefinition.builder(Tier.TWO)
                    .frame(ModBlocks.RETROWAVE_STONE)
                    .portalBlock(ModBlocks.RETROWAVE_PORTAL)
                    .destination(RetrowaveDimension.KEY)
                    .build());

            PortalRegistry.register(PortalDefinition.builder(Tier.TWO)
                    .frame(ModBlocks.CHESS_WHITE_PART.get(), ModBlocks.CHESS_BLACK_PART.get(),
                            ModBlocks.CHESS_GRAY_PART.get(), ModBlocks.CHESS_LIGHTGRAY_PART.get())
                    .portalBlock(ModBlocks.CHESS_PORTAL)
                    .destination(ChessDimension.CHESS_KEY)
                    .build());
        });
    }
}
