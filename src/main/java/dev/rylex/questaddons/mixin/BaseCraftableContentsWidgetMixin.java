package dev.rylex.questaddons.mixin;

import dev.ftb.mods.ftblibrary.config.ConfigCallback;
import dev.ftb.mods.ftblibrary.config.ConfigGroup;
import dev.ftb.mods.ftbquests.client.gui.quests.embedded.BaseCraftableContentsWidget;
import dev.rylex.questaddons.client.RecipePickerConfig;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = BaseCraftableContentsWidget.class, remap = false)
public abstract class BaseCraftableContentsWidgetMixin {
    @Shadow
    @Final
    protected String key;

    @Inject(method = "makeEditGroup", at = @At("RETURN"))
    private void questaddons$addRecipePicker(
            boolean editing, ConfigCallback callback, CallbackInfoReturnable<ConfigGroup> cir) {
        RecipePickerConfig.addTo(cir.getReturnValue(), key);
    }
}
