package net.fantik.lostdreams.item;

import net.fantik.lostdreams.LostDreams;
import net.fantik.lostdreams.block.ModBlocks;
import net.minecraft.core.dispenser.BoatDispenseItemBehavior;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DispenserBlock;
import net.neoforged.fml.common.asm.enumextension.EnumProxy;

import java.util.function.Supplier;

public final class ModBoatTypes {
    // Boat.Type is extended during bootstrap, before the mod's registries are available.
    public static final EnumProxy<Boat.Type> NULL_WOOD = type("null", () -> ModBlocks.NULL_PLANKS.get(),
            () -> ModItems.NULL_BOAT.get(), () -> ModItems.NULL_CHEST_BOAT.get());
    public static final EnumProxy<Boat.Type> DUSKWILLOW = type("duskwillow", () -> ModBlocks.DUSKWILLOW_PLANKS.get(),
            () -> ModItems.DUSKWILLOW_BOAT.get(), () -> ModItems.DUSKWILLOW_CHEST_BOAT.get());
    public static final EnumProxy<Boat.Type> RETROWAVE_PALM = type("retrowave_palm", () -> ModBlocks.RETROWAVE_PALM_PLANKS.get(),
            () -> ModItems.RETROWAVE_PALM_BOAT.get(), () -> ModItems.RETROWAVE_PALM_CHEST_BOAT.get());

    private ModBoatTypes() {}

    private static EnumProxy<Boat.Type> type(String wood, Supplier<Block> planks,
                                             Supplier<Item> boat, Supplier<Item> chestBoat) {
        return new EnumProxy<>(Boat.Type.class, planks, LostDreams.MOD_ID + ":" + wood, boat, chestBoat,
                (Supplier<Item>) () -> Items.STICK, false);
    }

    public static void registerDispensers() {
        registerPair(NULL_WOOD.getValue(), ModItems.NULL_BOAT.get(), ModItems.NULL_CHEST_BOAT.get());
        registerPair(DUSKWILLOW.getValue(), ModItems.DUSKWILLOW_BOAT.get(), ModItems.DUSKWILLOW_CHEST_BOAT.get());
        registerPair(RETROWAVE_PALM.getValue(), ModItems.RETROWAVE_PALM_BOAT.get(), ModItems.RETROWAVE_PALM_CHEST_BOAT.get());
    }

    private static void registerPair(Boat.Type type, Item boat, Item chestBoat) {
        DispenserBlock.registerBehavior(boat, new BoatDispenseItemBehavior(type));
        DispenserBlock.registerBehavior(chestBoat, new BoatDispenseItemBehavior(type, true));
    }
}
