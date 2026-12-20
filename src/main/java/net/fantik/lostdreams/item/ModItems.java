package net.fantik.lostdreams.item;

import net.fantik.lostdreams.LostDreams;
import net.fantik.lostdreams.block.ModBlocks;
import net.fantik.lostdreams.entity.ModEntities;
import net.fantik.lostdreams.item.custom.FireVortexItem;
import net.fantik.lostdreams.item.custom.MeteorMountItem;
import net.fantik.lostdreams.item.custom.NullBerryItem;
import net.fantik.lostdreams.item.custom.NullSeedItem;
import net.fantik.lostdreams.item.custom.ZirconFertilizerItem;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.item.*;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(LostDreams.MOD_ID);

    public static final DeferredItem<Item> PILLOW = ITEMS.register("pillow",
            () -> new Item(new Item.Properties()));

    public static final DeferredItem<Item> NULL_PILLOW = ITEMS.register("null_pillow",
            () -> new Item(new Item.Properties()));

    public static final DeferredItem<Item> STRANGE_PILLOW = ITEMS.register("strange_pillow",
            () -> new Item(new Item.Properties()));

    public static final DeferredItem<Item> BUG_ANTENNA = ITEMS.register("bug_antenna",
            () -> new Item(new Item.Properties()));

    public static final DeferredItem<Item> FIRE_VORTEX = ITEMS.register("fire_vortex",
            () -> new FireVortexItem(new Item.Properties().stacksTo(1).fireResistant().rarity(Rarity.EPIC)));

    public static final DeferredItem<Item> LUCID_ESSENCE = ITEMS.register("lucid_essence", () -> new Item(new Item.Properties()) );
    public static final DeferredItem<Item> STRANGE_ESSENCE = ITEMS.register("strange_essence", () -> new Item(new Item.Properties()) );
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

    public static final DeferredItem<HangingSignItem> NULL_HANGING_SIGN_ITEM = ITEMS.register("null_hanging_sign",
            () -> new HangingSignItem(
                    ModBlocks.NULL_HANGING_SIGN.get(),
                    ModBlocks.NULL_WALL_HANGING_SIGN.get(),
                    new Item.Properties().stacksTo(16)));





    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }
}
