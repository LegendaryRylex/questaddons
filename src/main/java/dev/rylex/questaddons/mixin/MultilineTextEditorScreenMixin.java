package dev.rylex.questaddons.mixin;

import dev.ftb.mods.ftblibrary.icon.Icons;
import dev.ftb.mods.ftblibrary.ui.BaseScreen;
import dev.ftb.mods.ftblibrary.ui.MultilineTextBox;
import dev.ftb.mods.ftblibrary.ui.Panel;
import dev.ftb.mods.ftblibrary.ui.PanelScrollBar;
import dev.ftb.mods.ftblibrary.ui.Widget;
import dev.ftb.mods.ftblibrary.ui.input.Key;
import dev.ftb.mods.ftblibrary.ui.input.MouseButton;
import dev.ftb.mods.ftbquests.client.FTBQuestsClient;
import dev.ftb.mods.ftbquests.client.gui.CustomToast;
import dev.ftb.mods.ftbquests.client.gui.MultilineTextEditorScreen;
import dev.rylex.questaddons.client.ComponentJson;
import dev.rylex.questaddons.client.DescriptionEditor;
import dev.rylex.questaddons.client.DescriptionInsert;
import dev.rylex.questaddons.client.DescriptionJsonFixer;
import dev.rylex.questaddons.client.EditorButtonRow;
import dev.rylex.questaddons.client.ElementInsertion;
import dev.rylex.questaddons.client.ImageInsertion;
import dev.rylex.questaddons.client.InsertContext;
import dev.rylex.questaddons.client.ToolbarElements;
import dev.rylex.questaddons.client.TypedCharGuard;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Whence;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = MultilineTextEditorScreen.class, remap = false)
public abstract class MultilineTextEditorScreenMixin implements DescriptionEditor {
    @Shadow
    @Final
    private MultilineTextBox textBox;

    @Shadow
    @Final
    private Panel outerPanel;

    @Shadow
    @Final
    private Panel toolbarPanel;

    @Shadow
    @Final
    private Panel textBoxPanel;

    @Shadow
    @Final
    private PanelScrollBar scrollBar;

    @Shadow
    @Final
    private PanelScrollBar previewScrollBar;

    @Unique
    private static final int LINE_HEIGHT = 9;

    @Unique
    private static final int TEXT_PADDING = 4;

    @Unique
    private InsertContext questaddons$insertContext;

    @Unique
    private EditorButtonRow questaddons$buttonRow;

    @Override
    public EditorButtonRow questaddons$buttonRow() {
        if (questaddons$buttonRow == null) {
            questaddons$buttonRow = new EditorButtonRow(outerPanel, this);
        }
        return questaddons$buttonRow;
    }

    @Inject(method = "alignWidgets", at = @At("TAIL"))
    private void questaddons$placeButtonRow(CallbackInfo ci) {
        int shift = questaddons$buttonRow().place(toolbarPanel);
        if (shift == 0) {
            return;
        }
        for (Widget widget : List.of(textBoxPanel, scrollBar, previewScrollBar.getPanel(), previewScrollBar)) {
            widget.setPosAndSize(widget.posX, widget.posY + shift, widget.width, Math.max(0, widget.height - shift));
            if (widget instanceof Panel panel) {
                panel.alignWidgets();
            }
        }
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void questaddons$refreshTextHeight(CallbackInfo ci) {
        ((PanelAccessor) textBoxPanel).questaddons$setContentHeight(-1);
    }

    @Inject(method = "keyPressed", at = @At("HEAD"), cancellable = true)
    private void questaddons$handleKeys(Key key, CallbackInfoReturnable<Boolean> cir) {
        if (key.esc() && questaddons$insertContext != null && questaddons$insertContext.dismissPrompt()) {
            cir.setReturnValue(true);
            return;
        }
        questaddons$buttonRow().pressedBy(key).ifPresent(button -> {
            button.onClicked(MouseButton.LEFT);
            TypedCharGuard.swallowNextChar();
            cir.setReturnValue(true);
        });
    }

    @Override
    public void questaddons$fixJson() {
        String text = textBox.getText();
        DescriptionJsonFixer.Result result = DescriptionJsonFixer.fix(text, FTBQuestsClient.holderLookup());
        if (!result.unfixable().isEmpty()) {
            if (result.fixed() > 0) {
                questaddons$setText(result.text());
            }
            textBox.seekCursor(
                    Whence.ABSOLUTE, lineStart(result.text(), result.unfixable().getFirst()));
        } else if (result.fixed() > 0) {
            questaddons$replaceKeepingView(text, result.text());
        }
        textBox.setFocused(true);
        toast(result);
    }

    @Override
    public void questaddons$insert(DescriptionInsert insert, int anchorX, int anchorY) {
        MultilineTextBox.StringExtents selected = textBox.getSelected();
        int start = selected.start();
        int end = selected.end();
        String selection = textBox.getText().substring(start, end);
        textBox.setFocused(false);
        questaddons$insertContext = new InsertContext(
                (BaseScreen) (Object) this,
                anchorX,
                anchorY,
                selection.indexOf('\n') >= 0 ? "" : selection,
                element -> questaddons$put(start, end, element),
                (tag, atLineStart, placeholder) -> questaddons$putImage(start, tag, atLineStart, placeholder),
                () -> textBox.setFocused(true));
        insert.open(questaddons$insertContext);
    }

    @Inject(method = "doTextInsertion", at = @At("HEAD"), cancellable = true)
    private void questaddons$wrapSelection(Function<String, String> template, CallbackInfo ci) {
        MultilineTextBox.StringExtents selected = textBox.getSelected();
        String text = textBox.getText();
        if (!ToolbarElements.singleLine(text, selected.start(), selected.end())) {
            return;
        }
        ToolbarElements.fromTemplate(template::apply, text.substring(selected.start(), selected.end()))
                .ifPresent(element -> {
                    questaddons$put(selected.start(), selected.end(), element);
                    ci.cancel();
                });
    }

    @Inject(method = "insertFormatting(Ljava/lang/String;)V", at = @At("HEAD"), cancellable = true)
    private void questaddons$styleComponentSelection(String formatting, CallbackInfo ci) {
        MultilineTextBox.StringExtents selected = textBox.getSelected();
        String text = textBox.getText();
        if (ToolbarElements.onComponentLine(text, selected.start(), selected.end())) {
            ToolbarElements.styled(text.substring(selected.start(), selected.end()), formatting)
                    .ifPresent(element -> {
                        questaddons$put(selected.start(), selected.end(), element);
                        ci.cancel();
                    });
        }
    }

    private void questaddons$put(int start, int end, String element) {
        String text = textBox.getText();
        int from = Math.min(start, text.length());
        ElementInsertion.Result result = ElementInsertion.insert(
                text,
                from,
                Math.max(from, Math.min(end, text.length())),
                element,
                marked -> ComponentJson.plainLineToJson(marked, element, FTBQuestsClient.holderLookup()));
        textBox.setSelecting(false);
        questaddons$setText(result.text());
        textBox.seekCursor(Whence.ABSOLUTE, result.cursor());
        textBox.setFocused(true);
    }

    private void questaddons$putImage(int start, String tag, boolean atLineStart, String placeholder) {
        String text = textBox.getText();
        ElementInsertion.Result result = ImageInsertion.insert(
                text, Math.min(start, text.length()), tag, atLineStart, placeholder, line -> DescriptionJsonFixer.fix(
                                line, FTBQuestsClient.holderLookup())
                        .text());
        textBox.setSelecting(false);
        questaddons$setText(result.text());
        textBox.seekCursor(Whence.ABSOLUTE, result.cursor());
        textBox.setFocused(true);
    }

    @Unique
    private void questaddons$setText(String text) {
        textBox.setText(text);
        ((PanelAccessor) textBoxPanel).questaddons$setContentHeight(-1);
    }

    @Unique
    private void questaddons$replaceKeepingView(String before, String after) {
        int cursor = textBox.cursorPos();
        double scroll = textBoxPanel.getScrollY();
        int row = questaddons$visualLine(cursor) * LINE_HEIGHT - (int) scroll;
        boolean cursorShown = row >= 0 && row < textBoxPanel.height;
        questaddons$setText(after);
        int moved = questaddons$sameSpot(before, after, cursor);
        textBox.seekCursor(Whence.ABSOLUTE, moved);
        double target = cursorShown ? questaddons$visualLine(moved) * LINE_HEIGHT - row : scroll;
        double clamped = Mth.clamp(target, 0, Math.max(0, textBox.height - textBoxPanel.height));
        textBoxPanel.setScrollY(clamped);
        scrollBar.setValue(clamped);
    }

    @Unique
    private int questaddons$visualLine(int cursor) {
        int lines = (textBox.height - 2 * TEXT_PADDING) / LINE_HEIGHT;
        for (int i = 0; i < lines; i++) {
            MultilineTextBox.StringExtents view = textBox.getLineView(i);
            if (cursor >= view.start() && cursor <= view.end()) {
                return i;
            }
        }
        return 0;
    }

    @Unique
    private static int questaddons$sameSpot(String before, String after, int cursor) {
        int lineFrom = before.lastIndexOf('\n', cursor - 1) + 1;
        int lineTo = before.indexOf('\n', cursor);
        boolean atEnd = lineTo < 0 ? cursor == before.length() : cursor == lineTo;
        int line = (int)
                before.substring(0, lineFrom).chars().filter(c -> c == '\n').count();
        int start = lineStart(after, line + 1);
        int end = after.indexOf('\n', start);
        if (end < 0) {
            end = after.length();
        }
        return atEnd ? end : Math.min(start + cursor - lineFrom, end);
    }

    private static void toast(DescriptionJsonFixer.Result result) {
        Component title = Component.translatable("questaddons.gui.fix_json");
        Component message;
        if (!result.unfixable().isEmpty()) {
            String lines = result.unfixable().stream().map(String::valueOf).collect(Collectors.joining(", "));
            message = Component.translatable("questaddons.gui.fix_json.unfixable", result.fixed(), lines);
        } else if (result.fixed() > 0) {
            message = Component.translatable("questaddons.gui.fix_json.fixed", result.fixed());
        } else {
            message = Component.translatable("questaddons.gui.fix_json.nothing");
        }
        Minecraft.getInstance()
                .getToasts()
                .addToast(new CustomToast(title, result.unfixable().isEmpty() ? Icons.CHECK : Icons.BARRIER, message));
    }

    private static int lineStart(String text, int line) {
        int pos = 0;
        for (int i = 1; i < line; i++) {
            pos = text.indexOf('\n', pos) + 1;
        }
        return pos;
    }
}
