package com.gtnewhorizons.dashboard.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.SoundHandler;
import net.minecraft.client.gui.GuiButton;

import org.lwjgl.input.Mouse;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** A button that only works when held down. */
@SideOnly(Side.CLIENT)
final class HoldButton extends GuiButton {
    
    private static final int HOLD_MILLIS = 750;
    private static final int LEFT_BUTTON = 0;

    private final Runnable action;
    private boolean held;
    private long heldSince;

    /** Placed later by its screen. */
    HoldButton(int id, int width, String text, Runnable action) {
        super(id, 0, 0, width, GuiHelpers.BUTTON_HEIGHT, ButtonFit.cut(text, width));
        this.action = action;
    }

    void startHold() {
        held = true;
        // Vanilla only updates this when drawing, which can be after the next update
        field_146123_n = true;
        heldSince = Minecraft.getSystemTime();
    }

    boolean isHeld() {
        return held;
    }

    /** Runs the action once when held long enough. */
    void update() {
        stopIfLetGo();
        if (held && getHeldMillis() >= HOLD_MILLIS) {
            held = false;
            GuiHelpers.playClickSound();
            action.run();
        }
    }

    private void stopIfLetGo() {
        boolean hovered = field_146123_n;
        held &= visible && hovered && Mouse.isButtonDown(LEFT_BUTTON);
    }

    private long getHeldMillis() {
        return Minecraft.getSystemTime() - heldSince;
    }

    /** Vanilla calls this every frame, after the button and before its label. */
    @Override
    protected void mouseDragged(Minecraft mc, int mouseX, int mouseY) {
        stopIfLetGo();
        if (held) {
            int fill = (int) Math.min(width - 2, (width - 2) * getHeldMillis() / HOLD_MILLIS);
            drawRect(
                xPosition + 1,
                yPosition + 1,
                xPosition + 1 + fill,
                yPosition + height - 1,
                ColorUtils.resetHoldFill.getColor());
        }
    }

    /** The click sound, which plays once the action runs instead. */
    @Override
    public void func_146113_a(SoundHandler soundHandler) {}
}
