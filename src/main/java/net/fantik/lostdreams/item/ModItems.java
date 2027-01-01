package net.fantik.lostdreams.item;

import net.fantik.lostdreams.LostDreams;
import net.fantik.lostdreams.block.ModBlocks;
import net.fantik.lostdreams.entity.ModEntities;
import net.fantik.lostdreams.item.custom.DreamMythologyItem;
import net.fantik.lostdreams.item.custom.ChessFusionEyeItem;
import net.fantik.lostdreams.item.custom.SummoningGrimoireItem;
import net.fantik.lostdreams.item.custom.FireVortexItem;
import net.fantik.lostdreams.item.custom.MeteorMountItem;
import net.fantik.lostdreams.item.custom.NullBerryItem;
import net.fantik.lostdreams.item.custom.NullSeedItem;
import net.fantik.lostdreams.item.custom.PortalActivatorItem;
import net.fantik.lostdreams.item.custom.BoundThreadItem;
import net.fantik.lostdreams.item.custom.BlueClawSwordItem;
import net.fantik.lostdreams.item.custom.StrangeEssenceItem;
import net.fantik.lostdreams.item.custom.StrangeStaffItem;
import net.fantik.lostdreams.item.custom.ZirconFertilizerItem;
import net.minecraft.core.Direction;
import net.minecraft.world.item.*;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.List;

public class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(LostDreams.MOD_ID);

    public static final DeferredItem<DeferredSpawnEggItem> FUSED_CHESS_KING_SPAWN_EGG =
            ITEMS.register("fused_chess_king_spawn_egg", () -> new DeferredSpawnEggItem(
                    ModEntities.FUSED_CHESS_KING, 0xffffff, 0xffffff, new Item.Properties()));
    public static final DeferredItem<ChessFusionEyeItem> CHESS_FUSION_EYE =
            ITEMS.register("chess_fusion_eye", ChessFusionEyeItem::new);
    public static final DeferredItem<SummoningGrimoireItem> SUMMONING_GRIMOIRE =
            ITEMS.register("summoning_grimoire", SummoningGrimoireItem::new);

    public static final List<DeferredItem<DeferredSpawnEggItem>> CHESS_EGGS =
            ModEntities.CHESS_FIGURES.stream()
                    .map(figure -> ITEMS.register(figure.id() + "_spawn_egg",
                            () -> new DeferredSpawnEggItem(figure.type(), 0xffffff, 0xffffff, new Item.Properties())))
                    .toList();

    public static final DeferredItem<BoatItem> NULL_BOAT = ITEMS.register("null_boat",
            () -> new BoatItem(false, ModBoatTypes.NULL_WOOD.getValue(), new Item.Properties().stacksTo(1)));
    public static final DeferredItem<BoatItem> NULL_CHEST_BOAT = ITEMS.register("null_chest_boat",
            () -> new BoatItem(true, ModBoatTypes.NULL_WOOD.getValue(), new Item.Properties().stacksTo(1)));
    public static final DeferredItem<BoatItem> DUSKWILLOW_BOAT = ITEMS.register("duskwillow_boat",
            () -> new BoatItem(false, ModBoatTypes.DUSKWILLOW.getValue(), new Item.Properties().stacksTo(1)));
    public static final DeferredItem<BoatItem> RETROWAVE_PALM_BOAT = ITEMS.register("retrowave_palm_boat",
            () -> new BoatItem(false, ModBoatTypes.RETROWAVE_PALM.getValue(), new Item.Properties().stacksTo(1)));
    public static final DeferredItem<BoatItem> DUSKWILLOW_CHEST_BOAT = ITEMS.register("duskwillow_chest_boat",
            () -> new BoatItem(true, ModBoatTypes.DUSKWILLOW.getValue(), new Item.Properties().stacksTo(1)));
    public static final DeferredItem<BoatItem> RETROWAVE_PALM_CHEST_BOAT = ITEMS.register("retrowave_palm_chest_boat",
            () -> new BoatItem(true, ModBoatTypes.RETROWAVE_PALM.getValue(), new Item.Properties().stacksTo(1)));

    public static final DeferredItem<DreamMythologyItem> DREAM_MYTHOLOGY =
            ITEMS.register("dream_mythology", DreamMythologyItem::new);

    public static final DeferredItem<Item> PILLOW = ITEMS.register("pillow",
            () -> new Item(new Item.Properties()));

    public static final DeferredItem<Item> NULL_PILLOW = ITEMS.register("null_pillow",
            () -> new Item(new Item.Properties()));

    public static final DeferredItem<Item> STRANGE_PILLOW = ITEMS.register("strange_pillow",
            () -> new Item(new Item.Properties()));

    public static final DeferredItem<Item> STRANGE_SLEEP_PARALYSIS_BLOOD = ITEMS.register("strange_sleep_paralysis_blood",
            () -> new Item(new Item.Properties()));
    public static final DeferredItem<BoundThreadItem> STRANGE_BOUND_THREAD = ITEMS.register("strange_bound_thread",
            () -> new BoundThreadItem(new Item.Properties().durability(6).setNoRepair().rarity(Rarity.EPIC)));
    public static final DeferredItem<DeferredSpawnEggItem> STRANGE_SLEEP_PARALYSIS_SPAWN_EGG =
            ITEMS.register("strange_sleep_paralysis_spawn_egg", () ->
                    new DeferredSpawnEggItem(ModEntities.STRANGE_SLEEP_PARALYSIS, 0xffffff, 0xffffff, new Item.Properties()));
    public static final DeferredItem<Item> BLUE_CLAW = ITEMS.register("blue_claw",
            () -> new Item(new Item.Properties().rarity(Rarity.RARE)));
    public static final DeferredItem<BlueClawSwordItem> BLUE_CLAW_SWORD =
            ITEMS.register("blue_claw_sword", BlueClawSwordItem::new);

    public static final DeferredItem<Item> NULL_SLEEP_PARALYSIS_BLOOD = ITEMS.register("null_sleep_paralysis_blood",
            () -> new Item(new Item.Properties()));
    public static final DeferredItem<BoundThreadItem> NULL_BOUND_THREAD = ITEMS.register("null_bound_thread",
            () -> new BoundThreadItem(new Item.Properties().durability(3).setNoRepair().rarity(Rarity.RARE)));
    public static final DeferredItem<DeferredSpawnEggItem> NULL_SLEEP_PARALYSIS_SPAWN_EGG =
            ITEMS.register("null_sleep_paralysis_spawn_egg", () ->
                    new DeferredSpawnEggItem(ModEntities.NULL_SLEEP_PARALYSIS, 0xffffff, 0xffffff, new Item.Properties()));

    public static final DeferredItem<Item> SLEEP_PARALYSIS_BLOOD = ITEMS.register("sleep_paralysis_blood",
            () -> new Item(new Item.Properties()));
    public static final DeferredItem<BoundThreadItem> BOUND_THREAD = ITEMS.register("bound_thread", () -> new BoundThreadItem());
    public static final DeferredItem<DeferredSpawnEggItem> DUSTY_SPIDER_SPAWN_EGG =
            ITEMS.register("dusty_spider_spawn_egg", () ->
                    new DeferredSpawnEggItem(ModEntities.DUSTY_SPIDER, 0x554e49, 0xc4b49c, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> DUSTY_ZOMBIE_SPAWN_EGG =
            ITEMS.register("dusty_zombie_spawn_egg", () ->
                    new DeferredSpawnEggItem(ModEntities.DUSTY_ZOMBIE, 0x65705a, 0xc6b598, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> DUSTY_SKELETON_SPAWN_EGG =
            ITEMS.register("dusty_skeleton_spawn_egg", () ->
                    new DeferredSpawnEggItem(ModEntities.DUSTY_SKELETON, 0xc4b79f, 0x6b5d51, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> SLEEP_PARALYSIS_SPAWN_EGG =
            ITEMS.register("sleep_paralysis_spawn_egg", () ->
                    new DeferredSpawnEggItem(ModEntities.SLEEP_PARALYSIS, 0xffffff, 0xffffff, new Item.Properties()));

    public static final DeferredItem<Item> BUG_ANTENNA = ITEMS.register("bug_antenna",
            () -> new Item(new Item.Properties()));

    public static final DeferredItem<PortalActivatorItem> ACTIVATED_COAL =
            ITEMS.register("activated_coal", PortalActivatorItem::activatedCoal);
    public static final DeferredItem<StrangeStaffItem> STRANGE_STAFF =
            ITEMS.register("strange_staff", StrangeStaffItem::new);
    public static final DeferredItem<PortalActivatorItem> KINGS_HEART =
            ITEMS.register("kings_heart", PortalActivatorItem::kingsHeart);

    public static final DeferredItem<Item> FIRE_VORTEX = ITEMS.register("fire_vortex",
            () -> new FireVortexItem(new Item.Properties().stacksTo(1).fireResistant().rarity(Rarity.EPIC)));

    public static final DeferredItem<Item> LUCID_ESSENCE = ITEMS.register("lucid_essence", () -> new Item(new Item.Properties()) );
    public static final DeferredItem<Item> NIGHTMARE_ESSENCE = ITEMS.register("nightmare_essence",
            () -> new Item(new Item.Properties().rarity(Rarity.RARE)));
    public static final DeferredItem<Item> STRANGE_ESSENCE = ITEMS.register("strange_essence", () -> new StrangeEssenceItem(new Item.Properties()));
    public static final DeferredItem<Item> METEOR_CORE = ITEMS.register("meteor_core", () -> new Item(new Item.Properties()) );

    // функциональное

    public static final DeferredItem<Item> DREAM_CATCHER = ITEMS.register("dream_catcher",
            () -> new Item(new Item.Properties()));

    public static final DeferredItem<Item> LUCID_CATCHER = ITEMS.register("lucid_catcher",
            () -> new Item(new Item.Properties()));


    // яички

    public static final DeferredItem<Item> NULL_BUG_SPAWN_EGG = ITEMS.register("null_bug_spawn_egg",
            () -> new SpawnEggItem(ModEntities.NULL_BUG.get(), 0xffffff, 0xffffff, new Item.Properties()));

    public static final DeferredItem<Item> LUCID_WASTE_SPAWN_EGG = ITEMS.register("lucid_waste_spawn_egg",
            () -> new SpawnEggItem(ModEntities.LUCID_WASTE.get(), 0xffffff, 0xffffff, new Item.Properties()));

    public static final DeferredItem<Item> LUCID_STALKER_SPAWN_EGG = ITEMS.register("lucid_stalker_spawn_egg",
            () -> new SpawnEggItem(ModEntities.LUCID_STALKER.get(), 0xffffff, 0xffffff, new Item.Properties()));

    public static final DeferredItem<Item> METEOR_SPAWN_EGG = ITEMS.register("meteor_spawn_egg",
            () -> new SpawnEggItem(ModEntities.METEOR.get(), 0xffffff,0xffffff, new Item.Properties()));

    public static final DeferredItem<Item> METEOR_WATCHER_SPAWN_EGG = ITEMS.register("meteor_watcher_spawn_egg",
            () -> new SpawnEggItem(ModEntities.METEOR_WATCHER.get(), 0xffffff,0xffffff, new Item.Properties()));

    // еда

    public static final DeferredItem<Item> NULL_BERRY =
            ITEMS.register("null_berry",
                    () -> new NullBerryItem(new Item.Properties()));



    public static final DeferredItem<Item> NULL_SEED =
            ITEMS.register("null_seed",
                    () -> new NullSeedItem(new Item.Properties()));

    public static final DeferredItem<Item> ZIRCON =
            ITEMS.register("zircon",
                    () -> new Item(new Item.Properties()));

    public static final DeferredItem<Item> ZIRCON_FERTILIZER =
            ITEMS.register("zircon_fertilizer",
                    () -> new ZirconFertilizerItem(new Item.Properties()
                            .stacksTo(16)));

    public static final DeferredItem<Item> METEOR_MOUNT_ITEM = ITEMS.register("meteor_mount_item", () -> new MeteorMountItem(new Item.Properties().stacksTo(1)));

    public static final DeferredItem<StandingAndWallBlockItem> STURDY_TORCH_ITEM =
            ITEMS.register("sturdy_torch", () -> new StandingAndWallBlockItem(
                    ModBlocks.STURDY_TORCH.get(), ModBlocks.STURDY_WALL_TORCH.get(),
                    new Item.Properties(), Direction.DOWN));

    public static final DeferredItem<StandingAndWallBlockItem> ZIRCON_TORCH_ITEM =
            ITEMS.register("zircon_torch",
                    () -> new StandingAndWallBlockItem(
                            ModBlocks.ZIRCON_TORCH.get(),
                            ModBlocks.ZIRCON_WALL_TORCH.get(),
                            new Item.Properties(), Direction.DOWN));

    public static final DeferredItem<SignItem> NULL_SIGN_ITEM = ITEMS.register("null_sign",
            () -> new SignItem(new Item.Properties().stacksTo(16),
                    ModBlocks.NULL_SIGN.get(),
                    ModBlocks.NULL_WALL_SIGN.get()));
    public static final DeferredItem<SignItem> RETROWAVE_PALM_SIGN_ITEM = ITEMS.register("retrowave_palm_sign",
            () -> new SignItem(new Item.Properties().stacksTo(16),
                    ModBlocks.RETROWAVE_PALM_SIGN.get(),
                    ModBlocks.RETROWAVE_PALM_WALL_SIGN.get()));
    public static final DeferredItem<SignItem> DUSKWILLOW_SIGN_ITEM = ITEMS.register("duskwillow_sign",
            () -> new SignItem(new Item.Properties().stacksTo(16),
                    ModBlocks.DUSKWILLOW_SIGN.get(),
                    ModBlocks.DUSKWILLOW_WALL_SIGN.get()));

    public static final DeferredItem<HangingSignItem> NULL_HANGING_SIGN_ITEM = ITEMS.register("null_hanging_sign",
            () -> new HangingSignItem(
                    ModBlocks.NULL_HANGING_SIGN.get(),
                    ModBlocks.NULL_WALL_HANGING_SIGN.get(),
                    new Item.Properties().stacksTo(16)));
    public static final DeferredItem<HangingSignItem> RETROWAVE_PALM_HANGING_SIGN_ITEM = ITEMS.register("retrowave_palm_hanging_sign",
            () -> new HangingSignItem(
                    ModBlocks.RETROWAVE_PALM_HANGING_SIGN.get(),
                    ModBlocks.RETROWAVE_PALM_WALL_HANGING_SIGN.get(),
                    new Item.Properties().stacksTo(16)));
    public static final DeferredItem<HangingSignItem> DUSKWILLOW_HANGING_SIGN_ITEM = ITEMS.register("duskwillow_hanging_sign",
            () -> new HangingSignItem(
                    ModBlocks.DUSKWILLOW_HANGING_SIGN.get(),
                    ModBlocks.DUSKWILLOW_WALL_HANGING_SIGN.get(),
                    new Item.Properties().stacksTo(16)));





    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }
}
