package dev.rylex.questaddons.compat.jei;

import dev.rylex.questaddons.client.LegacyLinks;
import java.util.Optional;
import mezz.jei.api.gui.ingredient.IRecipeSlotView;
import mezz.jei.api.ingredients.ITypedIngredient;
import mezz.jei.api.neoforge.NeoForgeTypes;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.IRecipeManager;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;

final class JeiRecipeLinks {
    private JeiRecipeLinks() {}

    static Optional<LegacyLinks.Output> output(String category, String recipeId) {
        IJeiRuntime runtime = QuestAddonsJeiPlugin.runtime();
        ResourceLocation uid = ResourceLocation.tryParse(category);
        ResourceLocation id = ResourceLocation.tryParse(recipeId);
        if (runtime == null || uid == null || id == null) {
            return Optional.empty();
        }
        return runtime.getJeiHelpers().getRecipeType(uid).flatMap(type -> output(runtime, type, id));
    }

    private static <T> Optional<LegacyLinks.Output> output(
            IJeiRuntime runtime, RecipeType<T> type, ResourceLocation id) {
        IRecipeManager recipes = runtime.getRecipeManager();
        IRecipeCategory<T> category = recipes.getRecipeCategory(type);
        IFocusGroup none = runtime.getJeiHelpers().getFocusFactory().getEmptyFocusGroup();
        return recipes.createRecipeLookup(type)
                .get()
                .filter(recipe -> id.equals(category.getRegistryName(recipe)))
                .findFirst()
                .flatMap(recipe -> recipes.createRecipeLayoutDrawable(category, recipe, none))
                .flatMap(layout -> layout.getRecipeSlotsView().getSlotViews(RecipeIngredientRole.OUTPUT).stream()
                        .flatMap(IRecipeSlotView::getAllIngredients)
                        .map(JeiRecipeLinks::output)
                        .flatMap(Optional::stream)
                        .findFirst());
    }

    private static Optional<LegacyLinks.Output> output(ITypedIngredient<?> ingredient) {
        return ingredient
                .getItemStack()
                .filter(stack -> !stack.isEmpty())
                .map(stack -> new LegacyLinks.Output(
                        "item", BuiltInRegistries.ITEM.getKey(stack.getItem()).toString()))
                .or(() -> ingredient
                        .getIngredient(NeoForgeTypes.FLUID_STACK)
                        .filter(fluid -> !fluid.isEmpty())
                        .map(fluid -> new LegacyLinks.Output(
                                "fluid",
                                BuiltInRegistries.FLUID.getKey(fluid.getFluid()).toString())));
    }
}
