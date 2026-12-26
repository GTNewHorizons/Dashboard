package com.gtnewhorizons.dashboard.client;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiChat;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;

import org.lwjgl.input.Mouse;

import com.gtnewhorizons.dashboard.api.HudBounds;
import com.gtnewhorizons.dashboard.client.infotext.InfoText;
import com.gtnewhorizons.dashboard.client.infotext.InfoTextClickSpot;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * Clicking Info Text values while chat is open: |copy copies them, |run= runs their command. Other clicks still go to
 * chat.
 */
@SideOnly(Side.CLIENT)
public final class ChatClickControls {

    private static final int LEFT_BUTTON = 0;
    private static final int COPIED_MILLIS = 1500;
    private static final int MAX_COPIED_WIDTH = 200;
    private static final int TYPING_BAR_HEIGHT = 14;

    private static String copied;
    private static long copiedAt;

    private ChatClickControls() {}

    /**
     * Called by the mixin for each mouse event in chat. True if it was on a value, so chat should not use it.
     *
     * @param maxLength how long a message can be in this chat
     */
    public static boolean handleMouseInput(GuiChat chat, int maxLength) {
        if (!Mouse.getEventButtonState() || Mouse.getEventButton() != LEFT_BUTTON) {
            return false;
        }
        InfoTextClickSpot spot = findSpot(
            chat,
            GuiHelpers.getEventMouseX(chat.width),
            GuiHelpers.getEventMouseY(chat.height),
            GuiScreen.isShiftKeyDown());
        if (spot == null) {
            return false;
        }
        if (spot.command == null) {
            GuiHelpers.playClickSound();
            GuiScreen.setClipboardString(spot.text);
            copied = spot.text;
            copiedAt = Minecraft.getSystemTime();
        } else if (spot.command.length() <= maxLength) {
            GuiHelpers.playClickSound();
            // Same as typing it, so whoever runs it still checks if the player is allowed to
            chat.func_146403_a(spot.command);
        }
        return true;
    }

    /** Null over chat messages and the typing bar too, so a click meant for chat never runs a command. */
    private static InfoTextClickSpot findSpot(GuiChat chat, int mouseX, int mouseY, boolean wholeLine) {
        if (mouseY >= chat.height - TYPING_BAR_HEIGHT) {
            return null;
        }
        InfoTextClickSpot spot = InfoText.findClickSpot(mouseX, mouseY, chat.width, chat.height, wholeLine);
        return spot != null && isOverChatMessage() ? null : spot;
    }

    private static boolean isOverChatMessage() {
        return Minecraft.getMinecraft().ingameGUI.getChatGUI()
            .func_146236_a(Mouse.getX(), Mouse.getY()) != null;
    }

    /** Outlines what a click would copy or run. Returns its tooltip, or null when the mouse is not over a value. */
    public static List<String> drawHovered(GuiChat chat, int maxLength, int mouseX, int mouseY) {
        boolean wholeLine = GuiScreen.isShiftKeyDown();
        InfoTextClickSpot spot = findSpot(chat, mouseX, mouseY, wholeLine);
        if (spot == null) {
            return null;
        }
        HudBounds text = spot.bounds;
        GuiHudEditor.drawOutline(
            new HudBounds(text.x - 1, text.y - 1, text.width + 2, text.height + 2),
            (spot.command != null ? ColorUtils.runLine : ColorUtils.copyLine).getColor());
        FontRenderer font = Minecraft.getMinecraft().fontRenderer;
        List<String> tooltip = new ArrayList<>();
        if (spot.command != null) {
            if (spot.command.length() <= maxLength) {
                tooltip.add(StatCollector.translateToLocal("dashboard.info_text.click_run"));
            } else {
                tooltip.add(
                    EnumChatFormatting.RED
                        + StatCollector.translateToLocalFormatted("dashboard.info_text.click_run.too_long", maxLength));
            }
            // Never cut, so a shared layout can not hide what its command does
            tooltip.add(EnumChatFormatting.GRAY + spot.command);
            GuiHelpers.wrapTooltip(tooltip, font, mouseX, chat.width);
        } else if (copied != null && Minecraft.getSystemTime() - copiedAt < COPIED_MILLIS) {
            String shown = GuiHelpers.fitToWidth(font, copied, MAX_COPIED_WIDTH);
            tooltip.add(
                EnumChatFormatting.GREEN
                    + StatCollector.translateToLocalFormatted("dashboard.info_text.click_copy.done", shown));
        } else if (wholeLine) {
            tooltip.add(StatCollector.translateToLocal("dashboard.info_text.click_copy.line"));
        } else {
            tooltip.add(StatCollector.translateToLocal("dashboard.info_text.click_copy"));
            tooltip
                .add(EnumChatFormatting.GRAY + StatCollector.translateToLocal("dashboard.info_text.click_copy.shift"));
        }
        return tooltip;
    }
}
