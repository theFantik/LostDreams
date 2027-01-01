package net.fantik.lostdreams.item;

import net.fantik.lostdreams.LostDreams;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public final class UpgradeRecipe extends ShapelessRecipe {
    public static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS =
            DeferredRegister.create(Registries.RECIPE_SERIALIZER, LostDreams.MOD_ID);
    private static final Supplier<RecipeSerializer<UpgradeRecipe>> NULL_THREAD = SERIALIZERS.register("thread_upgrade",
            () -> new SimpleCraftingRecipeSerializer<>(category -> new UpgradeRecipe(category, UpgradeRecipe.NULL_THREAD,
                    ModItems.BOUND_THREAD.get(), ModItems.NULL_SLEEP_PARALYSIS_BLOOD.get(), ModItems.NULL_BOUND_THREAD.get())));
    private static final Supplier<RecipeSerializer<UpgradeRecipe>> STRANGE_THREAD = SERIALIZERS.register("strange_thread_upgrade",
            () -> new SimpleCraftingRecipeSerializer<>(category -> new UpgradeRecipe(category, UpgradeRecipe.STRANGE_THREAD,
                    ModItems.NULL_BOUND_THREAD.get(), ModItems.STRANGE_SLEEP_PARALYSIS_BLOOD.get(), ModItems.STRANGE_BOUND_THREAD.get())));
    private static final Supplier<RecipeSerializer<UpgradeRecipe>> CLAW = SERIALIZERS.register("blue_claw_upgrade",
            () -> new SimpleCraftingRecipeSerializer<>(category -> new UpgradeRecipe(category, UpgradeRecipe.CLAW,
                    Items.NETHERITE_SWORD, ModItems.BLUE_CLAW.get(), ModItems.BLUE_CLAW_SWORD.get())));

    private final Supplier<RecipeSerializer<UpgradeRecipe>> serializer;
    private final Item base;

    private UpgradeRecipe(CraftingBookCategory category, Supplier<RecipeSerializer<UpgradeRecipe>> serializer,
                          Item base, Item material, Item result) {
        super("", category, new ItemStack(result),
                NonNullList.of(Ingredient.EMPTY, Ingredient.of(base), Ingredient.of(material)));
        this.serializer = serializer;
        this.base = base;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return serializer.get();
    }

    @Override
    public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) {
        // Copy the player's changes (bed, damage, name, enchantments) onto the upgraded item's defaults.
        for (ItemStack stack : input.items()) {
            if (stack.is(base)) return stack.transmuteCopy(getResultItem(registries).getItem(), 1);
        }
        return ItemStack.EMPTY;
    }
}
