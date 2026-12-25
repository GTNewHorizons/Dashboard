package com.gtnewhorizons.dashboard.mixins.early;

import net.minecraft.client.gui.GuiTextField;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(GuiTextField.class)
public interface GuiTextFieldAccessor {

    /** The first character shown, once the text is scrolled sideways. */
    @Accessor("lineScrollOffset")
    int dashboard$getLineScrollOffset();

    /** Scrolls sideways without moving the cursor. Must stay within the text, or drawing it crashes. */
    @Accessor("lineScrollOffset")
    void dashboard$setLineScrollOffset(int offset);

    /** Counts up each tick, for the blinking cursor. */
    @Accessor("cursorCounter")
    int dashboard$getCursorCounter();

    /** The blue selection box, drawn over the text. */
    @Invoker("drawCursorVertical")
    void dashboard$drawSelection(int startX, int startY, int endX, int endY);
}
