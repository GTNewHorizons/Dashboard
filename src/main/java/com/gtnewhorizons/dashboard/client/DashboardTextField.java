package com.gtnewhorizons.dashboard.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.input.Keyboard;

import com.gtnewhorizons.dashboard.Dashboard;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * Vanilla's text box, plus: double-clicking it selects all, right-clicking it empties it, and Ctrl+Z brings the text
 * back until something else is typed.
 */
@SideOnly(Side.CLIENT)
class DashboardTextField extends GuiTextField {

    private static final long DOUBLE_CLICK_TIME = 250;
    private static final int TEXT_PADDING = 4;
    private static final ResourceLocation TEXTURE = new ResourceLocation(
        Dashboard.MODID,
        "textures/gui/text_field.png");
    private static final int TILE = 8;
    private static final int CORNER = 3;
    private static final int[] TILE_CUTS = { 0, CORNER, TILE - CORNER, TILE };

    private final FontRenderer font;
    private final Runnable onCleared;
    private String hint = "";
    private String textBeforeClear;
    private long lastClickTime;

    /** onCleared runs after a right-click emptied the box, since vanilla only reports changes made by keys. */
    DashboardTextField(FontRenderer font, int x, int y, int width, int height, Runnable onCleared) {
        super(font, x, y, width, height);
        this.font = font;
        this.onCleared = onCleared;
    }

    void setHint(String hint) {
        this.hint = hint;
    }

    @Override
    public void drawTextBox() {
        if (!getVisible()) {
            return;
        }
        drawBackground();
        int x = xPosition;
        int y = yPosition;
        int boxWidth = width;
        xPosition += TEXT_PADDING;
        yPosition += (height - 8) / 2;
        width -= TEXT_PADDING * 2;
        setEnableBackgroundDrawing(false);
        super.drawTextBox();
        setEnableBackgroundDrawing(true);
        xPosition = x;
        yPosition = y;
        width = boxWidth;
        if (!hint.isEmpty() && !isFocused() && getText().isEmpty()) {
            font.drawStringWithShadow(
                GuiHelpers.fitToWidth(font, hint, width - TEXT_PADDING * 2),
                xPosition + TEXT_PADDING,
                yPosition + (height - 8) / 2,
                ColorUtils.textHint.getColor());
        }
    }

    /** 1 pixel outside the box, where vanilla draws its border. */
    private void drawBackground() {
        PreviewDrawing.bindTexture(TEXTURE);
        int left = xPosition - 1;
        int top = yPosition - 1;
        int right = xPosition + width + 1;
        int bottom = yPosition + height + 1;
        int[] xs = { left, left + CORNER, right - CORNER, right };
        int[] ys = { top, top + CORNER, bottom - CORNER, bottom };
        int tileU = isFocused() ? TILE : 0;
        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 3; column++) {
                Gui.func_152125_a(
                    xs[column],
                    ys[row],
                    tileU + TILE_CUTS[column],
                    TILE_CUTS[row],
                    TILE_CUTS[column + 1] - TILE_CUTS[column],
                    TILE_CUTS[row + 1] - TILE_CUTS[row],
                    xs[column + 1] - xs[column],
                    ys[row + 1] - ys[row],
                    TILE * 2,
                    TILE);
            }
        }
    }

    @Override
    public void mouseClicked(int mouseX, int mouseY, int mouseButton) {
        super.mouseClicked(mouseX, mouseY, mouseButton);
        if (mouseButton == 0 && isMouseOver(mouseX, mouseY)) {
            long now = Minecraft.getSystemTime();
            if (now - lastClickTime < DOUBLE_CLICK_TIME) {
                setCursorPositionEnd();
                setSelectionPos(0);
            }
            lastClickTime = now;
        } else if (mouseButton == 1 && isMouseOver(mouseX, mouseY) && !getText().isEmpty()) {
            textBeforeClear = getText();
            setText("");
            onCleared.run();
        }
    }

    @Override
    public boolean textboxKeyTyped(char typedChar, int keyCode) {
        if (isFocused() && textBeforeClear != null && keyCode == Keyboard.KEY_Z && GuiScreen.isCtrlKeyDown()) {
            setText(textBeforeClear);
            textBeforeClear = null;
            return true;
        }
        String before = getText();
        boolean handled = super.textboxKeyTyped(typedChar, keyCode);
        if (!getText().equals(before)) {
            textBeforeClear = null;
        }
        return handled;
    }

    private boolean isMouseOver(int mouseX, int mouseY) {
        return mouseX >= xPosition && mouseX < xPosition + width && mouseY >= yPosition && mouseY < yPosition + height;
    }
}
