package net.fantik.lostdreams.events;

import net.fantik.lostdreams.LostDreams;
import net.fantik.lostdreams.block.ModBlocks;
import net.fantik.lostdreams.item.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.entity.vehicle.ChestBoat;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.entity.DispenserBlockEntity;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.List;

@GameTestHolder(LostDreams.MOD_ID)
@PrefixGameTestTemplate(false)
public class DreamBoatTests {
    private static ItemStack craft(GameTestHelper helper, int width, ItemStack... ingredients) {
        var level = helper.getLevel();
        var input = CraftingInput.of(width, ingredients.length / width, List.of(ingredients));
        return level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, input, level).orElseThrow()
                .value().assemble(input, level.registryAccess());
    }

    @GameTest(template = "empty", batch = "dream_boats")
    public static void duskwillowSigns(GameTestHelper helper) {
        var planks = new ItemStack(ModBlocks.DUSKWILLOW_PLANKS.get());
        var log = new ItemStack(ModBlocks.STRIPPED_DUSKWILLOW_LOG.get());
        var sign = craft(helper, 3, planks, planks, planks, planks, planks, planks,
                ItemStack.EMPTY, new ItemStack(Items.STICK), ItemStack.EMPTY);
        var hanging = craft(helper, 3, new ItemStack(Items.CHAIN), ItemStack.EMPTY, new ItemStack(Items.CHAIN),
                log, log, log, log, log, log);
        helper.assertTrue(sign.is(ModItems.DUSKWILLOW_SIGN_ITEM.get()) && sign.is(ItemTags.SIGNS)
                && sign.getCount() == 3, "Incorrect Duskwillow signs");
        helper.assertTrue(hanging.is(ModItems.DUSKWILLOW_HANGING_SIGN_ITEM.get()) && hanging.is(ItemTags.HANGING_SIGNS)
                && hanging.getCount() == 6, "Incorrect hanging signs");

        var level = helper.getLevel();
        var pos = helper.absolutePos(new BlockPos(1, 2, 1));
        for (var block : List.of(ModBlocks.DUSKWILLOW_SIGN.get(), ModBlocks.DUSKWILLOW_WALL_SIGN.get(),
                ModBlocks.DUSKWILLOW_HANGING_SIGN.get(), ModBlocks.DUSKWILLOW_WALL_HANGING_SIGN.get())) {
            var state = block.defaultBlockState();
            level.setBlock(pos, state, 18);
            var entity = level.getBlockEntity(pos);
            helper.assertTrue(entity instanceof net.minecraft.world.level.block.entity.SignBlockEntity
                    && entity.getType().isValid(state), "Unregistered sign block entity for " + block);
            var loot = Block.getDrops(state, level, pos, entity);
            var expected = block == ModBlocks.DUSKWILLOW_SIGN.get() || block == ModBlocks.DUSKWILLOW_WALL_SIGN.get()
                    ? sign : hanging;
            helper.assertTrue(loot.size() == 1 && loot.getFirst().is(expected.getItem()), "Bad drop for " + block);
            level.setBlock(pos, Blocks.AIR.defaultBlockState(), 18);
        }
        helper.succeed();
    }

    @GameTest(template = "empty", batch = "dream_boats")
    public static void dustyPane(GameTestHelper helper) {
        var result = craft(helper, 2, new ItemStack(ModBlocks.DUST.get()), new ItemStack(Items.GLASS_PANE));
        helper.assertTrue(result.getCount() == 1 && result.is(ModBlocks.DUSTY_WINDOW.get().asItem()), "Wrong pane recipe");
        helper.succeed();
    }

    @GameTest(template = "empty", batch = "dream_boats")
    public static void boatVariants(GameTestHelper helper) {
        checkWood(helper, "null", ModBlocks.NULL_PLANKS.get(), ModItems.NULL_BOAT.get(), ModItems.NULL_CHEST_BOAT.get());
        checkWood(helper, "retrowave_palm", ModBlocks.RETROWAVE_PALM_PLANKS.get(),
                ModItems.RETROWAVE_PALM_BOAT.get(), ModItems.RETROWAVE_PALM_CHEST_BOAT.get());
        checkWood(helper, "duskwillow", ModBlocks.DUSKWILLOW_PLANKS.get(),
                ModItems.DUSKWILLOW_BOAT.get(), ModItems.DUSKWILLOW_CHEST_BOAT.get());
        helper.succeed();
    }

    private static void checkWood(GameTestHelper helper, String wood, Block planks, Item boat, Item chestBoat) {
        var type = Boat.Type.byName(LostDreams.MOD_ID + ":" + wood);
        helper.assertTrue(type.getPlanks() == planks && type.getSticks() == Items.STICK
                && Boat.Type.byId(type.ordinal()) == type, "Bad boat type for " + wood);
        var stack = craft(helper, 3, new ItemStack(planks), ItemStack.EMPTY, new ItemStack(planks),
                new ItemStack(planks), new ItemStack(planks), new ItemStack(planks));
        helper.assertTrue(stack.is(boat) && stack.is(ItemTags.BOATS), "Bad boat recipe or tag for " + wood);
        var loaded = craft(helper, 2, stack.copy(), new ItemStack(Items.CHEST));
        helper.assertTrue(loaded.is(chestBoat) && loaded.is(ItemTags.CHEST_BOATS), "Bad chest boat recipe or tag for " + wood);
        launch(helper, stack, type, false);
        launch(helper, loaded, type, true);
    }

    private static void launch(GameTestHelper helper, ItemStack stack, Boat.Type type, boolean withChest) {
        var level = helper.getLevel();
        var pos = helper.absolutePos(new BlockPos(1, 1, 2));
        var dispenser = Blocks.DISPENSER.defaultBlockState().setValue(DispenserBlock.FACING, Direction.EAST);
        level.setBlock(pos, dispenser, 2);
        level.setBlock(pos.east(), Blocks.WATER.defaultBlockState(), 2);
        var inventory = (DispenserBlockEntity) level.getBlockEntity(pos);
        var original = stack.getItem();
        inventory.setItem(0, stack);
        dispenser.tick(level, pos, level.random);
        var launched = level.getEntitiesOfClass(Boat.class, new AABB(pos.east().above()).inflate(1));
        helper.assertTrue(launched.size() == 1 && inventory.isEmpty(), "Dispenser failed for " + original);
        var entity = launched.getFirst();
        helper.assertTrue(entity.getVariant() == type && (entity instanceof ChestBoat) == withChest
                && entity.getDropItem() == original && entity.getPickResult().is(original), "Wrong boat or drop for " + original);
        if (entity instanceof ChestBoat chest) chest.setItem(7, new ItemStack(Items.EMERALD, 5));
        var saved = entity.saveWithoutId(new CompoundTag());
        var restored = (Boat) entity.getType().create(level);
        entity.discard();
        restored.load(saved);
        helper.assertTrue(restored.getVariant() == type && restored.getDropItem() == original, "Lost wood type on reload");
        if (withChest) {
            var chest = (ChestBoat) restored;
            helper.assertTrue(chest.getContainerSize() == 27 && chest.getItem(7).is(Items.EMERALD)
                    && chest.getItem(7).getCount() == 5, "Lost chest contents on reload");
        }
    }
}
