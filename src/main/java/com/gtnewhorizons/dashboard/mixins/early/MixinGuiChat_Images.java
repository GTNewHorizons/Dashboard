package com.gtnewhorizons.dashboard.mixins.early;

import java.util.List;

import net.minecraft.client.gui.GuiChat;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;

import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.gtnewhorizons.dashboard.client.ChatClickControls;
import com.gtnewhorizons.dashboard.client.ChatImageControls;
import com.gtnewhorizons.dashboard.client.HudLayout;

/** Lets image elements and Info Text values take mouse input in chat, and saves what was changed when chat closes. */
@Mixin(GuiChat.class)
public abstract class MixinGuiChat_Images extends GuiScreen {

    @Shadow
    protected GuiTextField inputField;

    @Inject(method = "handleMouseInput", at = @At("HEAD"), cancellable = true)
    private void dashboard$handleImages(CallbackInfo ci) {
        if (ChatClickControls.handleMouseInput((GuiChat) (Object) this, inputField.getMaxStringLength())
            || ChatImageControls.handleMouseInput(width, height)) {
            ci.cancel();
        }
    }

    @Inject(method = "drawScreen", at = @At("RETURN"))
    private void dashboard$drawClickTooltip(int mouseX, int mouseY, float partialTicks, CallbackInfo ci) {
        List<String> tooltip = ChatClickControls
            .drawHovered((GuiChat) (Object) this, inputField.getMaxStringLength(), mouseX, mouseY);
        if (tooltip != null) {
            drawHoveringText(tooltip, mouseX, mouseY, fontRendererObj);
            GL11.glDisable(GL11.GL_LIGHTING);
        }
    }

    @Inject(method = "onGuiClosed", at = @At("HEAD"))
    private void dashboard$saveLayout(CallbackInfo ci) {
        HudLayout.save();
    }
}
