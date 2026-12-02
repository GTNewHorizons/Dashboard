package com.gtnewhorizons.dashboard.client.infotext;

import java.util.LinkedHashMap;
import java.util.Map;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.util.StatCollector;
import net.minecraftforge.client.event.RenderGameOverlayEvent;

import com.gtnewhorizon.gtnhlib.eventbus.EventBusSubscriber;
import com.gtnewhorizons.dashboard.api.HudBounds;
import com.gtnewhorizons.dashboard.api.HudElement;
import com.gtnewhorizons.dashboard.api.HudRegistry;
import com.gtnewhorizons.dashboard.client.HudLayout;
import com.gtnewhorizons.dashboard.client.PreviewDrawing;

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

    /** Every block seen in any layout, by element id. */
    private static final Map<String, Block> BLOCKS = new LinkedHashMap<>();

    private InfoText() {}

    public static void register() {
        HudRegistry.addLayoutListener(InfoText::refresh);
        refresh();
    }

    private static void refresh() {
        // Read first, since loading another layout calls this again
        Map<String, InfoTextBlock> active = HudLayout.getInfoTextBlocks();
        for (Block block : BLOCKS.values()) {
            block.text = null;
        }
        for (Map.Entry<String, InfoTextBlock> entry : active.entrySet()) {
            BLOCKS.computeIfAbsent(entry.getKey(), Block::new).text = entry.getValue();
        }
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

    /** As wide as the longest line and as tall as the lines, at the given top left corner. */
    public static HudBounds measure(InfoTextBlock text, int x, int y) {
        if (text == null || text.lines == null || text.lines.isEmpty()) {
            return new HudBounds(x, y, EMPTY_WIDTH, LINE_HEIGHT - 1);
        }
        FontRenderer font = Minecraft.getMinecraft().fontRenderer;
        int width = 0;
        for (String line : text.lines) {
            width = Math.max(width, font.getStringWidth(line));
        }
        return new HudBounds(x, y, Math.max(width, 1), text.lines.size() * LINE_HEIGHT - 1);
    }

    /** Each line aligned inside the bounds. Also the editor's preview, so both always look the same. */
    public static void draw(InfoTextBlock text, HudBounds bounds) {
        if (text == null || text.lines == null) {
            return;
        }
        FontRenderer font = Minecraft.getMinecraft().fontRenderer;
        for (int i = 0; i < text.lines.size(); i++) {
            String line = text.lines.get(i);
            int width = font.getStringWidth(line);
            int x = switch (text.alignment) {
                case CENTER -> bounds.x + (bounds.width - width) / 2;
                case RIGHT -> bounds.getRight() - width;
                default -> bounds.x;
            };
            font.drawStringWithShadow(line, x, bounds.y + i * LINE_HEIGHT, 0xFFFFFF);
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
