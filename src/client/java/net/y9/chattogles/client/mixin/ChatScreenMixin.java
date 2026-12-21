package net.y9.chattogles.client.mixin;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.CommandSuggestions;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.y9.chattogles.client.config.ToggleState;
import net.y9.chattogles.client.utils.Toggle;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ChatScreen.class)
public class ChatScreenMixin extends Screen {

    @Shadow
    protected EditBox input;

    @Shadow
    CommandSuggestions commandSuggestions;

    @Unique
    private StringWidget preview;

    protected ChatScreenMixin(Component component) {
        super(component);
    }

    @ModifyVariable(method = "handleChatInput", at = @At("HEAD"), argsOnly = true)
    public String modifyChatInput(String string) {
        Toggle toggle = ToggleState.getCurrentToggle();

        if (!ToggleState.isEnabled() || toggle == null || !toggle.enabled || string.startsWith("/") || string.isEmpty()) {
            return string;
        }

        return chattoggles$withPrefix(toggle, string);
    }

    @ModifyArg(method = "handleChatInput", at =
    @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/components/ChatComponent;addRecentChat(Ljava/lang/String;)V")
    )
    public String modifyRecentChat(String string) {
        Toggle toggle = ToggleState.getCurrentToggle();

        if (toggle == null || !toggle.enabled || !ToggleState.isEnabled()) {
            return string;
        }

        // Keep the history free of the prefix so recalling a message does not stack prefixes.
        String prefix = toggle.chatPreset.trim();
        String head = prefix + " ";

        if (!prefix.isEmpty() && string.startsWith(head)) {
            return string.substring(head.length());
        }

        return string;
    }

    @Unique
    private static String chattoggles$withPrefix(Toggle toggle, String text) {
        String prefix = toggle.chatPreset.trim();

        return prefix.isEmpty() ? text : prefix + " " + text;
    }

    @Unique
    private Component formatPreview(MutableComponent component) {
        return component.setStyle(Style.EMPTY.withItalic(true).withColor(0xD3D3D3));
    }

    @Unique
    private void chattoggles$updatePreview() {
        // onEdited can fire from init() before the preview widget exists.
        if (preview == null || input == null) {
            return;
        }

        Toggle toggle = ToggleState.getCurrentToggle();
        String value = input.getValue();
        String text = toggle == null || value.startsWith("/") ? value : chattoggles$withPrefix(toggle, value);

        preview.setMessage(formatPreview(Component.literal(text)));
        preview.setX(input.getX() + 10 + font.width(value));
        preview.setY(input.getY());
    }

    @Inject(method = "onEdited", at = @At("RETURN"))
    public void editPreviewText(String string, CallbackInfo ci) {
        chattoggles$updatePreview();
    }

    @Inject(method = "init", at = @At("TAIL"))
    public void initPreview(CallbackInfo ci) {
        preview = new StringWidget(Component.empty(), font);
        chattoggles$updatePreview();
    }

    @Inject(method = "extractRenderState", at = @At("HEAD"))
    public void extractPreview(GuiGraphicsExtractor guiGraphics, int i, int j, float f, CallbackInfo ci) {
        Toggle toggle = ToggleState.getCurrentToggle();
        boolean shouldRender = ToggleState.isPreviewEnabled();

        if (preview == null || input.getValue().isEmpty() || toggle == null || !toggle.enabled) shouldRender = false;

        if (preview != null) {
            chattoggles$updatePreview();
        }

        if (shouldRender && !commandSuggestions.isVisible()) {
            preview.extractRenderState(guiGraphics, i, j, f);
        }
    }
}
