package com.gtnewhorizons.dashboard.mixins.early;

import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiIngame;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.gtnewhorizons.dashboard.DashboardConfig;
import com.gtnewhorizons.dashboard.client.VanillaHudElements;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

/** Hides the red score numbers on the scoreboard sidebar. */
@Mixin(GuiIngame.class)
public class MixinGuiIngame_Scoreboard {

    // Each row is measured as "Name: §c12" to find the width
    @WrapOperation(
        method = "func_96136_a",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/FontRenderer;getStringWidth(Ljava/lang/String;)I",
            ordinal = 1))
    private int dashboard$measureWithoutNumber(FontRenderer font, String row, Operation<Integer> original) {
        return original.call(font, DashboardConfig.scoreboardNumbers ? row : VanillaHudElements.withoutScore(row));
    }

    // The red score at the right of each row
    @WrapOperation(
        method = "func_96136_a",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/FontRenderer;drawString(Ljava/lang/String;III)I",
            ordinal = 1))
    private int dashboard$skipNumber(FontRenderer font, String score, int x, int y, int color,
        Operation<Integer> original) {
        return DashboardConfig.scoreboardNumbers ? original.call(font, score, x, y, color) : 0;
    }
}
