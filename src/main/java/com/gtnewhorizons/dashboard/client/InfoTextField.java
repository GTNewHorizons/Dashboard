package com.gtnewhorizons.dashboard.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.util.MathHelper;

import org.lwjgl.input.Keyboard;

import com.gtnewhorizon.gtnhlib.color.ColorResource;
import com.gtnewhorizons.dashboard.client.infotext.InfoTextHighlight;
import com.gtnewhorizons.dashboard.mixins.early.GuiTextFieldAccessor;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * A text box for Info Text lines. Fills in braces while typing, selects text with the mouse, scrolls sideways, and can
 * color tags, ifs, formats and mistakes. Drawn like the vanilla box, with the text cut into colored pieces.
 */
@SideOnly(Side.CLIENT)
final class InfoTextField extends GuiTextField {

    private static final int DOUBLE_CLICK_MILLIS = 300;
    private static final int LETTERS_PER_SCROLL = 4;

    private final FontRenderer font;
    private final boolean highlighted;
    private String highlightText;
    private InfoTextHighlight.Result highlight;
    private boolean dragging;
    private long lastClickTime;
    private int lastClickIndex = -1;

    InfoTextField(FontRenderer font, int x, int y, int width, int height, boolean highlighted) {
        super(font, x, y, width, height);
        this.font = font;
        this.highlighted = highlighted;
    }

    /** Places the cursor like vanilla, then Shift extends the selection to it and a double click selects a word. */
    @Override
    public void mouseClicked(int mouseX, int mouseY, int mouseButton) {
        boolean wasFocused = isFocused();
        int anchor = getCursorPosition();
        super.mouseClicked(mouseX, mouseY, mouseButton);
        dragging = false;
        if (mouseButton != 0 || !isFocused() || !isInside(mouseX, mouseY)) {
            return;
        }
        int index = getCursorPosition();
        long now = Minecraft.getSystemTime();
        boolean doubleClick = index == lastClickIndex && now - lastClickTime < DOUBLE_CLICK_MILLIS;
        lastClickTime = now;
        lastClickIndex = index;
        if (doubleClick) {
            selectWordAt(index);
        } else if (wasFocused && GuiScreen.isShiftKeyDown()) {
            setCursorPosition(anchor);
            setSelectionPos(index);
        } else {
            dragging = true;
        }
    }

    /** Moves the selection's end with the mouse, scrolling when it goes past either side. */
    void mouseDragged(int mouseX) {
        if (dragging) {
            setSelectionPos(getIndexAt(mouseX));
        }
    }

    void mouseReleased() {
        dragging = false;
    }

    /** Carries a drag and the last click over from the box this one replaces, like when the editor rebuilds. */
    void takeMouseState(InfoTextField replaced) {
        dragging = replaced.dragging;
        lastClickTime = replaced.lastClickTime;
        lastClickIndex = replaced.lastClickIndex;
    }

    /** Vanilla scrolls by letters, not by their width, so it can stop before the cursor shows and draw a selection. */
    @Override
    public void setSelectionPos(int position) {
        super.setSelectionPos(position);
        while (getSelectionEnd() > getScroll() + getShownText().length()) {
            super.setSelectionPos(position);
        }
    }

    /** Vanilla does not scroll back when Delete shortens the text, which can end before the scrolled place. */
    @Override
    public void deleteFromCursor(int count) {
        super.deleteFromCursor(count);
        setSelectionPos(getSelectionEnd());
    }

    private GuiTextFieldAccessor access() {
        return (GuiTextFieldAccessor) (Object) this;
    }

    /** The first character shown, once the text is scrolled sideways. */
    private int getScroll() {
        return access().dashboard$getLineScrollOffset();
    }

    private String getShownText() {
        return font.trimStringToWidth(getText().substring(getScroll()), getWidth());
    }

    /** Sideways, leaving the cursor where it is. Stops once the last letter is at the right edge. */
    void scroll(int steps) {
        String text = getText();
        int lastScroll = text.length() - font.trimStringToWidth(text, getWidth(), true)
            .length();
        access().dashboard$setLineScrollOffset(
            MathHelper.clamp_int(getScroll() + steps * LETTERS_PER_SCROLL, 0, lastScroll));
    }

    private boolean isInside(int mouseX, int mouseY) {
        return mouseX >= xPosition && mouseX < xPosition + width && mouseY >= yPosition && mouseY < yPosition + height;
    }

    /**
     * The character place under the mouse, found like vanilla does for a click. One past the shown text off the sides.
     */
    private int getIndexAt(int mouseX) {
        int scroll = getScroll();
        int offset = mouseX - xPosition - (getEnableBackgroundDrawing() ? 4 : 0);
        if (offset < 0) {
            return Math.max(0, scroll - 1);
        }
        String shown = getShownText();
        if (offset > font.getStringWidth(shown)) {
            return Math.min(getText().length(), scroll + shown.length() + 1);
        }
        return scroll + font.trimStringToWidth(shown, offset)
            .length();
    }

    /** A whole part in { } when the place is inside one, otherwise the letters and digits around it. */
    private void selectWordAt(int index) {
        String text = getText();
        if (text.isEmpty()) {
            return;
        }
        int place = Math.min(index, text.length() - 1);
        int open = text.lastIndexOf('{', place);
        int close = text.indexOf('}', place);
        if (open >= 0 && close >= 0 && text.lastIndexOf('}', place - 1) < open) {
            setCursorPosition(open);
            setSelectionPos(close + 1);
            return;
        }
        if (!isWordChar(text.charAt(place)) && place > 0 && isWordChar(text.charAt(place - 1))) {
            place--;
        }
        if (!isWordChar(text.charAt(place))) {
            return;
        }
        int start = place;
        while (start > 0 && isWordChar(text.charAt(start - 1))) {
            start--;
        }
        int end = place + 1;
        while (end < text.length() && isWordChar(text.charAt(end))) {
            end++;
        }
        setCursorPosition(start);
        setSelectionPos(end);
    }

    private static boolean isWordChar(char character) {
        return Character.isLetterOrDigit(character) || character == '_';
    }

    /**
     * Typing { writes {} with the cursor inside, or wraps the selected text. Typing } steps over the } after the
     * cursor, and Backspace in an empty {} removes both.
     */
    @Override
    public boolean textboxKeyTyped(char typedChar, int keyCode) {
        if (!isFocused()) {
            return false;
        }
        String before = getText();
        int cursor = getCursorPosition();
        int start = Math.min(cursor, getSelectionEnd());
        String selected = getSelectedText();
        if (selected.isEmpty() && keyCode == Keyboard.KEY_BACK
            && !GuiScreen.isCtrlKeyDown()
            && cursor > 0
            && cursor < before.length()
            && before.charAt(cursor - 1) == '{'
            && before.charAt(cursor) == '}') {
            setCursorPosition(cursor + 1);
            deleteFromCursor(-2);
            return true;
        }
        // Vanilla types first, then the brace is fixed up from what really landed: lwjgl3ify hands typed text to
        // the box apart from the key, and it is only taken through vanilla's typing
        boolean changed = super.textboxKeyTyped(typedChar, keyCode);
        String after = getText();
        boolean typedOne = getCursorPosition() == start + 1
            && after.length() == before.length() - selected.length() + 1;
        if (!typedOne) {
            return changed;
        }
        char typed = after.charAt(start);
        if (typed == '{' && after.length() + selected.length() + 1 <= getMaxStringLength()) {
            writeText(selected + "}");
            setCursorPosition(start + 1 + selected.length());
            setSelectionPos(start + 1);
        } else if (typed == '}' && selected.isEmpty() && cursor < before.length() && before.charAt(cursor) == '}') {
            deleteFromCursor(1);
        }
        return changed;
    }

    @Override
    public void drawTextBox() {
        if (!getVisible()) {
            return;
        }
        boolean background = getEnableBackgroundDrawing();
        if (background) {
            Gui.drawRect(xPosition - 1, yPosition - 1, xPosition + width + 1, yPosition + height + 1, 0xFFA0A0A0);
            Gui.drawRect(xPosition, yPosition, xPosition + width, yPosition + height, 0xFF000000);
        }
        String text = getText();
        int scroll = getScroll();
        String shown = getShownText();
        int cursor = getCursorPosition() - scroll;
        int selection = getSelectionEnd() - scroll;
        int x = background ? xPosition + 4 : xPosition;
        int y = background ? yPosition + (height - 8) / 2 : yPosition;
        drawColored(text, scroll, shown, x, y);

        boolean cursorShown = cursor >= 0 && cursor <= shown.length();
        if (isFocused() && cursorShown && access().dashboard$getCursorCounter() / 6 % 2 == 0) {
            int cursorX = x + font.getStringWidth(shown.substring(0, cursor));
            // Like vanilla: a line between characters, or an underscore after the last one
            if (getCursorPosition() < text.length() || text.length() >= getMaxStringLength()) {
                Gui.drawRect(cursorX, y - 1, cursorX + 1, y + 1 + font.FONT_HEIGHT, 0xFFD0D0D0);
            } else {
                font.drawStringWithShadow(
                    "_",
                    shown.isEmpty() ? cursorX : cursorX + 1,
                    y,
                    ColorUtils.textInput.getColor());
            }
        }
        // Only the part in view, since either end can be scrolled out of it
        int selectionStart = MathHelper.clamp_int(Math.min(cursor, selection), 0, shown.length());
        int selectionEnd = MathHelper.clamp_int(Math.max(cursor, selection), 0, shown.length());
        if (selectionStart < selectionEnd) {
            access().dashboard$drawSelection(
                x + font.getStringWidth(shown.substring(0, selectionStart)),
                y - 1,
                x + font.getStringWidth(shown.substring(0, selectionEnd)) - 1,
                y + 1 + font.FONT_HEIGHT);
        }
    }

    /** The shown part of the text, one piece per run of the same color. */
    private void drawColored(String text, int scroll, String shown, int x, int y) {
        if (!highlighted) {
            font.drawStringWithShadow(shown, x, y, ColorUtils.textInput.getColor());
            return;
        }
        if (!text.equals(highlightText)) {
            highlightText = text;
            highlight = InfoTextHighlight.read(text);
        }
        int pieceStart = 0;
        int pieceColor = getColor(scroll);
        for (int i = 1; i <= shown.length(); i++) {
            int color = i < shown.length() ? getColor(scroll + i) : 0;
            if (i == shown.length() || color != pieceColor) {
                String piece = shown.substring(pieceStart, i);
                font.drawStringWithShadow(piece, x, y, pieceColor);
                x += font.getStringWidth(piece);
                pieceStart = i;
                pieceColor = color;
            }
        }
    }

    /** Of the character at that place in the whole text. */
    private int getColor(int index) {
        if (index >= highlight.kinds.length) {
            return 0;
        }
        InfoTextHighlight.Kind kind = highlight.kinds[index];
        return kind == InfoTextHighlight.Kind.COLOR ? highlight.colors[index] : getKindColor(kind).getColor();
    }

    private static ColorResource getKindColor(InfoTextHighlight.Kind kind) {
        return switch (kind) {
            case SYMBOL -> ColorUtils.syntaxSymbol;
            case TAG -> ColorUtils.syntaxTag;
            case KEYWORD -> ColorUtils.syntaxKeyword;
            case NUMBER -> ColorUtils.syntaxNumber;
            case QUOTED -> ColorUtils.syntaxQuoted;
            case FORMAT -> ColorUtils.syntaxFormat;
            case ICON -> ColorUtils.syntaxIcon;
            case MISTAKE -> ColorUtils.syntaxMistake;
            case TEXT, COLOR -> ColorUtils.textInput;
        };
    }
}
