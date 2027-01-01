package net.fantik.lostdreams.compat.jei;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.fantik.lostdreams.LostDreams;
import net.fantik.lostdreams.block.ModBlocks;
import net.fantik.lostdreams.block.entity.ZirconCampfireBlockEntity;
import net.fantik.lostdreams.client.DreamRitual;
import net.fantik.lostdreams.item.ModItems;
import net.minecraft.SharedConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@JeiPlugin
public final class LostDreamsJeiPlugin implements IModPlugin {
    private static final RecipeType<DreamRitual> PORTALS =
            RecipeType.create(LostDreams.MOD_ID, "portal_activation", DreamRitual.class);
    private static final RecipeType<Cooking> CAMPFIRE =
            RecipeType.create(LostDreams.MOD_ID, "zircon_campfire", Cooking.class);
    private static final RecipeType<DreamRitual> ALTAR =
            RecipeType.create(LostDreams.MOD_ID, "lucid_altar", DreamRitual.class);

    @Override
    public ResourceLocation getPluginUid() {
        return ResourceLocation.fromNamespaceAndPath(LostDreams.MOD_ID, "jei");
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        var gui = registration.getJeiHelpers().getGuiHelper();
        registration.addRecipeCategories(
                new RitualCategory(PORTALS, ModBlocks.ASTEROID_PORTAL, gui),
                new CampfireCategory(gui),
                new RitualCategory(ALTAR, ModBlocks.LUCID_ALTAR, gui));
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addRecipeCatalyst(ModBlocks.ZIRCON_CAMPFIRE, CAMPFIRE);
        registration.addRecipeCatalyst(ModBlocks.LUCID_ALTAR, ALTAR);
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        registration.addRecipes(PORTALS, DreamRitual.portals());
        registration.addRecipes(CAMPFIRE, Cooking.recipes());
        registration.addRecipes(ALTAR, List.of(DreamRitual.altar()));

        info(registration, "welcome", ModItems.DREAM_MYTHOLOGY);
        info(registration, "pillow", ModItems.PILLOW);
        info(registration, "paralysis", ModItems.SLEEP_PARALYSIS_BLOOD, ModItems.SLEEP_PARALYSIS_SPAWN_EGG);
        info(registration, "thread", ModItems.BOUND_THREAD);
        info(registration, "null_paralysis", ModItems.NULL_SLEEP_PARALYSIS_BLOOD,
                ModItems.LUCID_ESSENCE, ModItems.NULL_SLEEP_PARALYSIS_SPAWN_EGG);
        info(registration, "null_thread", ModItems.NULL_BOUND_THREAD);
        info(registration, "dust_caves", ModBlocks.DUST);
        info(registration, "null_pillow", ModItems.NULL_PILLOW);
        info(registration, "strange_pillow", ModItems.STRANGE_PILLOW);
        info(registration, "strange_paralysis", ModItems.STRANGE_SLEEP_PARALYSIS_BLOOD,
                ModItems.STRANGE_SLEEP_PARALYSIS_SPAWN_EGG, ModItems.STRANGE_ESSENCE);
        info(registration, "strange_thread", ModItems.STRANGE_BOUND_THREAD);
        info(registration, "claw_sword", ModItems.BLUE_CLAW, ModItems.BLUE_CLAW_SWORD);
        info(registration, "coal", ModItems.ACTIVATED_COAL);
        info(registration, "heart", ModItems.KINGS_HEART);
        info(registration, "fused_king", ModItems.FUSED_CHESS_KING_SPAWN_EGG);
        info(registration, "nightmare", ModItems.NIGHTMARE_ESSENCE);
        info(registration, "fusion_eye", ModItems.CHESS_FUSION_EYE);
        info(registration, "grimoire", ModItems.SUMMONING_GRIMOIRE);
        for (var egg : ModItems.CHESS_EGGS) info(registration, "chess_armies", egg);
        info(registration, "bug", ModItems.BUG_ANTENNA);
        info(registration, "wisp", ModItems.LUCID_ESSENCE);
        info(registration, "meteors", ModItems.METEOR_CORE, ModItems.STRANGE_ESSENCE);
        info(registration, "mount", ModItems.METEOR_MOUNT_ITEM);
        info(registration, "altar", ModBlocks.LUCID_ALTAR);
        info(registration, "vortex", ModItems.FIRE_VORTEX);
        info(registration, "catcher", ModItems.DREAM_CATCHER);
        info(registration, "lucid_catcher", ModItems.LUCID_CATCHER);
        info(registration, "berries", ModItems.NULL_BERRY);
        info(registration, "farm", ModItems.NULL_SEED);
        info(registration, "generator", ModBlocks.DREAM_GENERATOR);
        info(registration, "advanced", ModBlocks.DREAM_ADVANCED_GENERATOR);
        info(registration, "elite", ModBlocks.DREAM_ELITE_GENERATOR);
    }

    private static void info(IRecipeRegistration registration, String page, ItemLike... items) {
        for (var item : items) {
            registration.addItemStackInfo(new ItemStack(item), Component.translatable("guide.lostdreams." + page + ".text"));
        }
    }

    private record RitualCategory(RecipeType<DreamRitual> type, IDrawable icon, IDrawable plus, IDrawable arrow)
            implements IRecipeCategory<DreamRitual> {
        RitualCategory(RecipeType<DreamRitual> type, ItemLike icon, IGuiHelper gui) {
            this(type, gui.createDrawableItemLike(icon), gui.getRecipePlusSign(), gui.getRecipeArrow());
        }

        @Override public RecipeType<DreamRitual> getRecipeType() { return type; }
        @Override public Component getTitle() {
            return type == PORTALS ? Component.translatable("jei.lostdreams.portal_activation") : ModBlocks.LUCID_ALTAR.get().getName();
        }
        @Override public IDrawable getIcon() { return icon; }
        @Override public int getWidth() { return 156; }
        @Override public int getHeight() { return slotY() + 64; }

        private int slotY() { return type == PORTALS ? 16 : 6; }

        @Override
        public void setRecipe(IRecipeLayoutBuilder builder, DreamRitual recipe, IFocusGroup focuses) {
            builder.addSlot(RecipeIngredientRole.CATALYST, 6, slotY()).setStandardSlotBackground().addItemStacks(recipe.stations());
            builder.addInputSlot(61, slotY()).setStandardSlotBackground().addItemStack(recipe.inputs().getFirst());
            builder.addOutputSlot(132, slotY()).setOutputSlotBackground().addItemStack(recipe.result());
        }

        @Override
        public void draw(DreamRitual recipe, IRecipeSlotsView slots, GuiGraphics graphics, double mouseX, double mouseY) {
            var font = Minecraft.getInstance().font;
            if (type == PORTALS) {
                var name = recipe.result().getHoverName();
                graphics.drawString(font, name, (getWidth() - font.width(name)) / 2, 1, 0x393254, false);
            }
            plus.draw(graphics, 35, slotY() + 2);
            arrow.draw(graphics, 93, slotY());
            graphics.drawWordWrap(font, recipe.instruction(), 3, slotY() + 26, 150, 0x383047);
        }
    }

    private record Cooking(List<ItemStack> inputs, ItemStack result, Component duration) {
        private Cooking(List<ItemStack> inputs, ItemStack result, int baseTicks) {
            this(inputs, result, Component.translatable("jei.lostdreams.cook_time",
                    BigDecimal.valueOf(ZirconCampfireBlockEntity.cookingTicks(baseTicks))
                            .divide(BigDecimal.valueOf(SharedConstants.TICKS_PER_SECOND)).toPlainString()));
        }

        static List<Cooking> recipes() {
            List<Cooking> recipes = new ArrayList<>();
            var coal = DreamRitual.activatedCoal();
            recipes.add(new Cooking(coal.inputs(), coal.result(), ZirconCampfireBlockEntity.COAL_BASE_TICKS));
            var level = Minecraft.getInstance().level;
            if (level == null) return recipes;

            // Mirror the active campfire recipes. Coal always takes precedence on this block.
            for (var holder : level.getRecipeManager().getAllRecipesFor(
                    net.minecraft.world.item.crafting.RecipeType.CAMPFIRE_COOKING)) {
                var recipe = holder.value();
                if (recipe.isSpecial() || recipe.getIngredients().isEmpty()) continue;
                var inputs = Arrays.stream(recipe.getIngredients().getFirst().getItems())
                        .filter(stack -> !stack.is(Items.COAL)).toList();
                var result = recipe.getResultItem(level.registryAccess());
                if (!inputs.isEmpty() && !result.isEmpty() && result.isItemEnabled(level.enabledFeatures())) {
                    recipes.add(new Cooking(inputs, result, recipe.getCookingTime()));
                }
            }
            return recipes;
        }
    }

    private record CampfireCategory(IDrawable icon, IDrawable flame, IDrawable arrow) implements IRecipeCategory<Cooking> {
        CampfireCategory(IGuiHelper gui) {
            this(gui.createDrawableItemLike(ModBlocks.ZIRCON_CAMPFIRE),
                    gui.createAnimatedRecipeFlame(80), gui.createAnimatedRecipeArrow(60));
        }

        @Override public RecipeType<Cooking> getRecipeType() { return CAMPFIRE; }
        @Override public Component getTitle() { return ModBlocks.ZIRCON_CAMPFIRE.get().getName(); }
        @Override public IDrawable getIcon() { return icon; }
        @Override public int getWidth() { return 156; }
        @Override public int getHeight() { return 36; }

        @Override
        public void setRecipe(IRecipeLayoutBuilder builder, Cooking recipe, IFocusGroup focuses) {
            builder.addInputSlot(12, 10).setStandardSlotBackground().addItemStacks(recipe.inputs());
            builder.addOutputSlot(126, 10).setOutputSlotBackground().addItemStack(recipe.result());
        }

        @Override
        public void draw(Cooking recipe, IRecipeSlotsView slots, GuiGraphics graphics, double mouseX, double mouseY) {
            flame.draw(graphics, 42, 11);
            arrow.draw(graphics, 73, 4);
            var font = Minecraft.getInstance().font;
            graphics.drawString(font, recipe.duration(), 85 - font.width(recipe.duration()) / 2, 22, 0x383047, false);
        }
    }
}
