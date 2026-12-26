package com.gtnewhorizons.dashboard.client.infotext;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiChat;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StatCollector;
import net.minecraftforge.client.event.RenderGameOverlayEvent;

import org.lwjgl.opengl.GL11;

import com.gtnewhorizon.gtnhlib.eventbus.EventBusSubscriber;
import com.gtnewhorizons.dashboard.api.HudBounds;
import com.gtnewhorizons.dashboard.api.HudElement;
import com.gtnewhorizons.dashboard.api.HudRegistry;
import com.gtnewhorizons.dashboard.client.ColorUtils;
import com.gtnewhorizons.dashboard.client.HudLayout;
import com.gtnewhorizons.dashboard.client.PreviewDrawing;
import com.gtnewhorizons.dashboard.client.StatusEffects;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * The player's Info Text blocks. Each is an element that lives in the layout file, so every layout has its own. An
 * element stays registered once seen, and is only active while the current layout has its block.
 */
@SideOnly(Side.CLIENT)
@EventBusSubscriber(side = Side.CLIENT)
public final class InfoText {

    public static final String ID_PREFIX = "dashboard:info_text_";
    public static final int LINE_HEIGHT = 10;
    private static final int MARGIN = 2;
    private static final int EMPTY_WIDTH = 40;
    private static final int MAX_READ_LINES = 4096;
    static final int ITEM_ICON_SIZE = 8;
    private static final int PING_ICON_WIDTH = 10;
    private static final int PING_ICON_HEIGHT = 8;

    /** Every block seen in any layout, by element id. */
    private static final Map<String, Block> BLOCKS = new LinkedHashMap<>();
    /** Forgets the line used longest ago once full. */
    private static final Map<String, InfoTextLine> READ_LINES = new LinkedHashMap<>(16, 0.75F, true) {

        @Override
        protected boolean removeEldestEntry(Map.Entry<String, InfoTextLine> eldest) {
            return size() > MAX_READ_LINES;
        }
    };

    private InfoText() {}

    public static void register() {
        VanillaInfoTags.register();
        NearbyPlayerInfoTags.register();
        ServerInfoTags.register();
        HudRegistry.addLayoutListener(InfoText::refresh);
        refresh();
    }

    public static void registerAfterMods() {
        PotionInfoTags.register();
        // Read again, in case a line used one of these tags before it existed
        READ_LINES.clear();
    }

    private static void refresh() {
        // Read first, since loading another layout calls this again
        Map<String, InfoTextBlock> active = HudLayout.getInfoTextBlocks();
        for (Block block : BLOCKS.values()) {
            block.text = null;
        }
        List<String> shownLines = new ArrayList<>();
        for (Map.Entry<String, InfoTextBlock> entry : active.entrySet()) {
            Block block = BLOCKS.computeIfAbsent(entry.getKey(), Block::new);
            block.text = entry.getValue();
            if (HudLayout.isVisible(block.element)) {
                shownLines.addAll(block.text.lines);
            }
        }
        ServerInfoTags.updateNeeded(shownLines);
    }

    @SubscribeEvent
    public static void onRenderOverlay(RenderGameOverlayEvent.Post event) {
        if (event.type != RenderGameOverlayEvent.ElementType.ALL) {
            return;
        }
        int screenWidth = event.resolution.getScaledWidth();
        int screenHeight = event.resolution.getScaledHeight();
        for (Block block : BLOCKS.values()) {
            if (block.text != null) {
                HudRegistry
                    .render(block.element, () -> draw(block.text, block.getDefaultBounds(screenWidth, screenHeight)));
            }
        }
    }

    /** The name the player gave it, or the number from its id. */
    public static String getName(String elementId, InfoTextBlock text) {
        return text != null && text.name != null && !text.name.isEmpty() ? text.name
            : elementId.substring(ID_PREFIX.length());
    }

    /** As wide as the longest shown line and as tall as the shown lines, at the given top left corner. */
    public static HudBounds measure(InfoTextBlock text, int x, int y) {
        if (text == null || text.lines == null) {
            return new HudBounds(x, y, EMPTY_WIDTH, LINE_HEIGHT - 1);
        }
        FontRenderer font = Minecraft.getMinecraft().fontRenderer;
        int width = 0;
        int shownLines = 0;
        for (String line : text.lines) {
            InfoTextLine.Shown shown = getRead(line).getShown(false);
            if (shown != null) {
                width = Math.max(width, shown.getWidth(font));
                shownLines++;
            }
        }
        if (shownLines == 0) {
            return new HudBounds(x, y, EMPTY_WIDTH, LINE_HEIGHT - 1);
        }
        return new HudBounds(x, y, Math.max(width, 1), shownLines * LINE_HEIGHT - 1);
    }

    private static InfoTextLine getRead(String line) {
        InfoTextLine read = READ_LINES.get(line);
        if (read == null) {
            read = InfoTextLine.read(line);
            READ_LINES.put(line, read);
        }
        return read;
    }

    public static boolean hasMistakes(String line) {
        return !getRead(line).getMistakes()
            .isEmpty();
    }

    /** What is written wrong in the line. */
    public static List<String> getMistakes(String line) {
        List<String> texts = new ArrayList<>();
        for (InfoTextMistake mistake : getRead(line).getMistakes()) {
            texts.add(mistake.getText());
        }
        return texts;
    }

    /** How many of the first lines are shown right now, leaving out those an if hides. */
    public static int countShownLines(InfoTextBlock text, int lines, boolean markMistakes) {
        int shown = 0;
        for (int i = 0; i < Math.min(lines, text.lines.size()); i++) {
            if (getRead(text.lines.get(i)).getShown(markMistakes) != null) {
                shown++;
            }
        }
        return shown;
    }

    public static void draw(InfoTextBlock text, HudBounds bounds) {
        draw(text, bounds, false);
    }

    /**
     * Each shown line aligned inside the bounds. Also the editor's preview, so both always look the same, except that
     * the preview marks mistakes red.
     */
    public static void draw(InfoTextBlock text, HudBounds bounds, boolean markMistakes) {
        if (text == null || text.lines == null) {
            return;
        }
        Minecraft minecraft = Minecraft.getMinecraft();
        FontRenderer font = minecraft.fontRenderer;
        boolean inChat = minecraft.currentScreen instanceof GuiChat;
        int y = bounds.y;
        for (String typed : text.lines) {
            InfoTextLine.Shown shown = getRead(typed).getShown(markMistakes);
            if (shown == null) {
                continue;
            }
            int x = getLineX(text, bounds, shown.getWidth(font));
            font.drawStringWithShadow(shown.getText(), x, y, 0xFFFFFF);
            for (int i = 0; i < shown.getIconCount(); i++) {
                shown.getIcon(i)
                    .draw(x + shown.getIconX(i, font), y);
            }
            if (inChat) {
                drawClickLines(shown, font, x, y);
            }
            y += LINE_HEIGHT;
        }
    }

    private static int getLineX(InfoTextBlock text, HudBounds bounds, int lineWidth) {
        return switch (text.alignment) {
            case CENTER -> bounds.x + (bounds.width - lineWidth) / 2;
            case RIGHT -> bounds.getRight() - lineWidth;
            default -> bounds.x;
        };
    }

    /**
     * The value with |copy or |run= at this spot on the screen. Null when there is none.
     *
     * @param wholeLine for a value with |copy, the line it is in instead
     */
    public static InfoTextClickSpot findClickSpot(int mouseX, int mouseY, int screenWidth, int screenHeight,
        boolean wholeLine) {
        FontRenderer font = Minecraft.getMinecraft().fontRenderer;
        InfoTextClickSpot found = null;
        for (Block block : BLOCKS.values()) {
            if (block.text == null || !HudLayout.isVisible(block.element)) {
                continue;
            }
            HudBounds placed = HudLayout.getBounds(block.element, screenWidth, screenHeight);
            if (!placed.contains(mouseX, mouseY)) {
                continue;
            }
            float scale = HudLayout.getScale(block.element);
            HudBounds unscaled = measure(block.text, 0, 0);
            int y = 0;
            for (String typed : block.text.lines) {
                InfoTextLine.Shown shown = getRead(typed).getShown(false);
                if (shown == null) {
                    continue;
                }
                int lineWidth = shown.getWidth(font);
                int x = getLineX(block.text, unscaled, lineWidth);
                for (InfoTextLine.ClickPlace place : shown.getClickPlaces(font)) {
                    HudBounds value = getScreenBounds(placed, scale, x + place.left, y, place.right - place.left);
                    if (value.contains(mouseX, mouseY)) {
                        found = wholeLine && place.command == null
                            ? new InfoTextClickSpot(
                                shown.getPlainText(),
                                null,
                                getScreenBounds(placed, scale, x, y, lineWidth))
                            : new InfoTextClickSpot(shown.getPlainText(place), place.command, value);
                    }
                }
                y += LINE_HEIGHT;
            }
        }
        return found;
    }

    /** Where a part of a line is on the screen, from its place in a block that is not moved or resized. */
    private static HudBounds getScreenBounds(HudBounds placed, float scale, int x, int y, int width) {
        int left = placed.x + MathHelper.floor_float(x * scale);
        int top = placed.y + MathHelper.floor_float(y * scale);
        // Without the gap after the last letter
        int right = placed.x + MathHelper.ceiling_float_int((x + width - 1) * scale);
        int bottom = placed.y + MathHelper.ceiling_float_int((y + LINE_HEIGHT - 1) * scale);
        return new HudBounds(left, top, right - left, bottom - top);
    }

    /** Under each value with |copy or |run=. */
    private static void drawClickLines(InfoTextLine.Shown shown, FontRenderer font, int x, int y) {
        for (InfoTextLine.ClickPlace place : shown.getClickPlaces(font)) {
            int color = (place.command != null ? ColorUtils.runLine : ColorUtils.copyLine).getColor();
            // Without the gap after the last letter
            Gui.drawRect(x + place.left, y + 8, x + place.right - 1, y + 9, color);
            GL11.glColor4f(1, 1, 1, 1);
        }
    }

    /** What {icon:name} shows right now. Null for an unknown name or an empty slot. */
    public static InfoTextIcon findIcon(String name) {
        return InfoTextLine.findIcon(name);
    }

    /** Icon at half size, so it fits a text line. */
    static void drawItemIcon(ItemStack stack, int x, int y) {
        GL11.glPushMatrix();
        try {
            GL11.glTranslatef(x, y, 0);
            GL11.glScalef(0.5F, 0.5F, 1);
            PreviewDrawing.drawItem(stack, 0, 0, false);
        } finally {
            GL11.glPopMatrix();
        }
    }

    /** As big as a half size item, so both fit a text line the same. */
    static void drawEffectIcon(Potion potion, PotionEffect effect, int x, int y) {
        float scale = ITEM_ICON_SIZE / (float) StatusEffects.ICON_SIZE;
        GL11.glPushMatrix();
        try {
            GL11.glTranslatef(x, y, 0);
            GL11.glScalef(scale, scale, 1);
            GL11.glColor4f(1, 1, 1, 1);
            StatusEffects.drawIcon(potion, effect, 0, 0);
        } finally {
            GL11.glPopMatrix();
        }
    }

    /** The whole picture squeezed into an item icon's square, whatever its size. */
    static void drawTextureIcon(ResourceLocation texture, int x, int y) {
        PreviewDrawing.bindTexture(texture);
        Gui.func_146110_a(x, y, 0, 0, ITEM_ICON_SIZE, ITEM_ICON_SIZE, ITEM_ICON_SIZE, ITEM_ICON_SIZE);
    }

    /** The Tab list's signal bars, shrunk to an item's width and kept on the line's bottom. */
    static void drawPingIcon(int ping, int x, int y) {
        int row = ping < 0 ? 5 : ping < 150 ? 0 : ping < 300 ? 1 : ping < 600 ? 2 : ping < 1000 ? 3 : 4;
        float scale = ITEM_ICON_SIZE / (float) PING_ICON_WIDTH;
        GL11.glPushMatrix();
        try {
            GL11.glTranslatef(x, y + ITEM_ICON_SIZE - PING_ICON_HEIGHT * scale, 0);
            GL11.glScalef(scale, scale, 1);
            PreviewDrawing.bindTexture(Gui.icons);
            PreviewDrawing.drawTexture(0, 0, 0, 176 + row * PING_ICON_HEIGHT, PING_ICON_WIDTH, PING_ICON_HEIGHT);
        } finally {
            GL11.glPopMatrix();
        }
    }

    private static final class Block {

        private final HudElement element;
        private InfoTextBlock text;

        private Block(String elementId) {
            element = new HudElement(elementId, this::getDefaultBounds).setActiveCheck(() -> text != null)
                .setDisplayName(
                    () -> StatCollector
                        .translateToLocalFormatted("dashboard.element.info_text", getName(elementId, text)));
            PreviewDrawing.setImitationInBounds(element, bounds -> draw(text, bounds));
            HudRegistry.register(element);
        }

        /** In the top left corner. */
        private HudBounds getDefaultBounds(int screenWidth, int screenHeight) {
            return measure(text, MARGIN, MARGIN);
        }
    }
}
