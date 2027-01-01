package net.fantik.lostdreams.item;

import net.fantik.lostdreams.LostDreams;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.GameType;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.List;

@GameTestHolder(LostDreams.MOD_ID)
@PrefixGameTestTemplate(false)
public class DreamMythologyTests {
    @GameTest(template = "empty", batch = "handbook")
    public static void craftAndReadWithoutJei(GameTestHelper helper) {
        var level = helper.getLevel();
        var input = CraftingInput.of(2, 1, List.of(new ItemStack(Items.FEATHER), new ItemStack(Items.BOOK)));
        var recipe = level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, input, level).orElseThrow();
        var stack = recipe.value().assemble(input, level.registryAccess());
        helper.assertTrue(stack.is(ModItems.DREAM_MYTHOLOGY.get()), "Book + feather must make the handbook");
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        var result = stack.use(level, player, InteractionHand.MAIN_HAND);
        helper.assertTrue(result.getResult().consumesAction() && result.getObject() == stack && stack.getCount() == 1,
                "Reading must succeed without consuming the book or loading client code on the server");
        helper.succeed();
    }
}
