package dev.rylex.questaddons.client;

import dev.ftb.mods.ftblibrary.config.ConfigCallback;
import dev.ftb.mods.ftblibrary.config.ConfigGroup;
import dev.ftb.mods.ftblibrary.config.ConfigValue;
import dev.ftb.mods.ftblibrary.icon.Icon;
import dev.ftb.mods.ftblibrary.icon.ItemIcon;
import dev.ftb.mods.ftblibrary.ui.BaseScreen;
import dev.ftb.mods.ftblibrary.ui.ContextMenuItem;
import dev.ftb.mods.ftblibrary.ui.DropDownMenu;
import dev.ftb.mods.ftblibrary.ui.TextBox;
import dev.ftb.mods.ftblibrary.ui.Widget;
import dev.ftb.mods.ftblibrary.ui.input.MouseButton;
import dev.rylex.questaddons.compat.jei.JeiCompat;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidType;

public final class RecipePickerConfig extends ConfigValue<String> {
    private static final String ID = "questaddons_recipe";
    private static final String NAME_KEY = "questaddons.resource.recipe";
    private static final String RECIPE_TYPE = "recipe_type";
    private static final String RECIPE_ID = "recipe_id";
    private static final int ORDER = 0;
    private static final int RECIPE_ID_WIDTH = 300;

    private final String resourceKey;

    private RecipePickerConfig(String resourceKey) {
        this.resourceKey = resourceKey;
    }

    public static void addTo(ConfigGroup group, String resourceKey) {
        if (!JeiCompat.isLoaded()) {
            return;
        }
        group.add(ID, new RecipePickerConfig(resourceKey), "", picked -> {}, "")
                .setNameKey(NAME_KEY)
                .setOrder(ORDER);
    }

    @Override
    public Component getStringForGUI(String value) {
        return Component.translatable(NAME_KEY + ".pick").withStyle(ChatFormatting.GRAY);
    }

    @Override
    public void onClicked(Widget clicked, MouseButton button, ConfigCallback callback) {
        if (!getCanEdit()) {
            return;
        }
        List<ContextMenuItem> items =
                target().map(found -> items(found, callback)).orElseGet(() -> List.of(notice("no_resource")));
        BaseScreen gui = clicked.getGui();
        DropDownMenu menu = gui.openDropdownMenu(items);
        int x = MenuPlacement.within(
                clicked.getX(), menu.width, 0, gui.getWindow().getGuiScaledWidth());
        int y = MenuPlacement.within(
                clicked.getY() + clicked.height, menu.height, 0, gui.getWindow().getGuiScaledHeight());
        menu.setPos(x - gui.getX(), y - gui.getY());
        menu.getWidgets().stream().filter(TextBox.class::isInstance).forEach(widget -> ((TextBox) widget)
                .setFocused(true));
    }

    private List<ContextMenuItem> items(RecipeTarget target, ConfigCallback callback) {
        List<RecipeChoice> choices = JeiCompat.recipesMaking(target);
        if (choices.isEmpty()) {
            return List.of(notice("none"));
        }
        List<ContextMenuItem> items = new ArrayList<>();
        items.add(new ContextMenuItem(
                Component.translatable(NAME_KEY + ".any"), Icon.empty(), picked -> pick("", "", callback)));
        String wholeType = Component.translatable(NAME_KEY + ".whole_type").getString();
        for (RecipeChoice choice : choices) {
            items.add(new ContextMenuItem(
                    MenuLabel.of(
                            choice.category().getString(),
                            choice.wholeType() ? wholeType : choice.recipe(),
                            RECIPE_ID_WIDTH),
                    choice.catalyst().isEmpty() ? Icon.empty() : ItemIcon.getItemIcon(choice.catalyst()),
                    picked -> pick(choice.type(), choice.recipe(), callback)));
        }
        return items;
    }

    private Optional<RecipeTarget> target() {
        Object value = sibling(resourceKey).map(ConfigValue::getValue).orElse(null);
        if (value instanceof ItemStack stack && !stack.isEmpty()) {
            return Optional.of(RecipeTarget.item(stack));
        }
        if (value instanceof dev.architectury.fluid.FluidStack fluid && !fluid.isEmpty()) {
            return Optional.of(RecipeTarget.fluid(new FluidStack(fluid.getFluid(), FluidType.BUCKET_VOLUME)));
        }
        return Optional.empty();
    }

    private void pick(String type, String recipe, ConfigCallback callback) {
        set(RECIPE_TYPE, type);
        set(RECIPE_ID, recipe);
        callback.save(true);
    }

    @SuppressWarnings("unchecked")
    private void set(String id, String value) {
        sibling(id).ifPresent(config -> ((ConfigValue<String>) config).setCurrentValue(value));
    }

    private Optional<ConfigValue<?>> sibling(String id) {
        return getGroup().getValues().stream()
                .filter(config -> config.id.equals(id))
                .findFirst();
    }

    private static ContextMenuItem notice(String key) {
        return new ContextMenuItem(Component.translatable(NAME_KEY + "." + key), Icon.empty(), picked -> {});
    }
}
