package com.gtnewhorizons.dashboard.client;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;

import org.lwjgl.input.Mouse;

import com.gtnewhorizons.dashboard.api.HudBounds;
import com.gtnewhorizons.dashboard.client.infotext.InfoText;
import com.gtnewhorizons.dashboard.client.infotext.InfoTextCopySpot;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Copying Info Text values with |copy by clicking them while chat is open. Other clicks still go to chat. */
@SideOnly(Side.CLIENT)
public final class ChatCopyControls {

    private static final int LEFT_BUTTON = 0;
    private static final int COPIED_MILLIS = 1500;
    private static final int MAX_COPIED_WIDTH = 200;

    private static String copied;
    private static long copiedAt;

    private ChatCopyControls() {}

    /** Called by the mixin for each mouse event in chat. True if it copied something, so chat should not use it. */
    public static boolean handleMouseInput(int screenWidth, int screenHeight) {
        if (!Mouse.getEventButtonState() || Mouse.getEventButton() != LEFT_BUTTON) {
            return false;
        }
        InfoTextCopySpot spot = InfoText.findCopySpot(
            GuiHelpers.getEventMouseX(screenWidth),
            GuiHelpers.getEventMouseY(screenHeight),
            screenWidth,
            screenHeight,
            GuiScreen.isShiftKeyDown());
        if (spot == null) {
            return false;
        }
        GuiScreen.setClipboardString(spot.text);
        GuiHelpers.playClickSound();
        copied = spot.text;
        copiedAt = Minecraft.getSystemTime();
        return true;
    }

    /** Outlines what a click would copy. Returns its tooltip, or null when the mouse is not over a value. */
    public static List<String> drawHovered(int mouseX, int mouseY, int screenWidth, int screenHeight) {
        boolean wholeLine = GuiScreen.isShiftKeyDown();
        InfoTextCopySpot spot = InfoText.findCopySpot(mouseX, mouseY, screenWidth, screenHeight, wholeLine);
        if (spot == null) {
            return null;
        }
        HudBounds text = spot.bounds;
        GuiHudEditor.drawOutline(
            new HudBounds(text.x - 1, text.y - 1, text.width + 2, text.height + 2),
            ColorUtils.copyLine.getColor());
        if (copied != null && Minecraft.getSystemTime() - copiedAt < COPIED_MILLIS) {
            String shown = GuiHelpers.fitToWidth(Minecraft.getMinecraft().fontRenderer, copied, MAX_COPIED_WIDTH);
            return Collections.singletonList(
                EnumChatFormatting.GREEN
                    + StatCollector.translateToLocalFormatted("dashboard.info_text.click_copy.done", shown));
        }
        if (wholeLine) {
            return GuiHelpers.getTooltip("dashboard.info_text.click_copy.line");
        }
        return Arrays.asList(
            StatCollector.translateToLocal("dashboard.info_text.click_copy"),
            EnumChatFormatting.GRAY + StatCollector.translateToLocal("dashboard.info_text.click_copy.shift"));
    }
}
