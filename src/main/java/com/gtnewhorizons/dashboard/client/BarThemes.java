package com.gtnewhorizons.dashboard.client;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.resources.IResource;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.opengl.GL11;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.gtnewhorizon.gtnhlib.color.ImmutableColor;
import com.gtnewhorizon.gtnhlib.color.RGBColor;
import com.gtnewhorizon.gtnhlib.util.ResourceUtil;
import com.gtnewhorizons.dashboard.Dashboard;
import com.gtnewhorizons.dashboard.api.HudElement;
import com.gtnewhorizons.dashboard.client.BarSlot.Layer;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Bar looks from resource packs, drawn instead of vanilla's icons. Each theme is a sheet listed in themes.json. */
@SideOnly(Side.CLIENT)
public final class BarThemes {

    public static final float PREVIEW_FILL = 2 / 3f;
    public static final int PADDING = 8;

    private static final int SHEET_SIZE = 512;
    private static final String FOLDER = "textures/gui/";
    private static final String CROSSHAIRS_KEY = "crosshairs";
    private static final String HEALTH_LAYERS_KEY = "health_layers";
    /** The most colors a theme can list. */
    private static final int MAX_HEALTH_COLORS = 10;
    private static final Map<String, ResourceLocation> TEXTURES = new HashMap<>();
    private static final Map<String, String> THEMES = new LinkedHashMap<>();
    private static final Map<String, List<ImmutableColor>> HEALTH_LAYERS = new HashMap<>();
    private static final List<String> THEME_IDS = new ArrayList<>();

    private BarThemes() {}

    /** Themes whose texture exists, in the order they were listed. */
    public static List<String> getThemes() {
        return Collections.unmodifiableList(THEME_IDS);
    }

    public static boolean isAvailable(String theme) {
        return THEMES.containsKey(theme);
    }

    public static String getDisplayName(String theme) {
        return THEMES.getOrDefault(theme, theme);
    }

    /** Called again whenever resource packs change. */
    public static void load(IResourceManager resources) {
        THEMES.clear();
        HEALTH_LAYERS.clear();
        Crosshairs.setStyleCount(0);
        List<?> lists;
        try {
            lists = resources.getAllResources(new ResourceLocation(Dashboard.MODID, FOLDER + "themes.json"));
        } catch (IOException e) {
            lists = Collections.emptyList();
        }
        for (Object entry : lists) {
            IResource list = (IResource) entry;
            try (Reader reader = new InputStreamReader(list.getInputStream(), StandardCharsets.UTF_8)) {
                for (Map.Entry<String, JsonElement> theme : new JsonParser().parse(reader)
                    .getAsJsonObject()
                    .entrySet()) {
                    // Not a theme: how many crosshairs crosshairs.png holds
                    if (theme.getKey()
                        .equals(CROSSHAIRS_KEY)) {
                        Crosshairs.setStyleCount(
                            theme.getValue()
                                .getAsInt());
                    } else if (ResourceUtil.resourceExists(getTexture(theme.getKey()))) {
                        addTheme(theme.getKey(), theme.getValue());
                    } else {
                        Dashboard.LOG.warn("Bar theme {} has no texture, skipping it", theme.getKey());
                    }
                }
            } catch (IOException | RuntimeException e) {
                Dashboard.LOG.error("Could not read a bar themes.json", e);
            }
        }
        THEME_IDS.clear();
        THEME_IDS.addAll(THEMES.keySet());
    }

    /** The value is only the theme's name, or an object with its name and health colors. */
    private static void addTheme(String theme, JsonElement value) {
        HEALTH_LAYERS.remove(theme);
        if (!value.isJsonObject()) {
            THEMES.put(theme, value.getAsString());
            return;
        }
        JsonObject settings = value.getAsJsonObject();
        THEMES.put(
            theme,
            settings.has("name") ? settings.get("name")
                .getAsString() : theme);
        if (settings.has(HEALTH_LAYERS_KEY)) {
            try {
                List<ImmutableColor> colors = new ArrayList<>();
                for (JsonElement color : settings.getAsJsonArray(HEALTH_LAYERS_KEY)) {
                    if (colors.size() == MAX_HEALTH_COLORS) {
                        Dashboard.LOG.warn("Bar theme {} has over {} health colors", theme, MAX_HEALTH_COLORS);
                        break;
                    }
                    colors.add(parseColor(color.getAsString()));
                }
                HEALTH_LAYERS.put(theme, colors);
            } catch (RuntimeException e) {
                Dashboard.LOG.warn("Could not read the health colors of bar theme {}", theme, e);
            }
        }
    }

    /** Always ARGB. */
    private static ImmutableColor parseColor(String hex) {
        if (hex.length() != 8) {
            throw new IllegalArgumentException("Not an ARGB color: " + hex);
        }
        return RGBColor.fromARGB(Integer.parseUnsignedInt(hex, 16));
    }

    private static ResourceLocation getTexture(String theme) {
        return TEXTURES.computeIfAbsent(theme, id -> new ResourceLocation(Dashboard.MODID, FOLDER + id + ".png"));
    }

    /** Vanilla's side for the bar, unless the player flipped it. */
    public static boolean fillsFromRight(HudElement element, BarSlot slot) {
        return slot.fromRight != HudLayout.isFlipped(element);
    }

    /**
     * The empty bar, the fill, then one decoration: the active one while the bar is full. Sheets are painted filling
     * from the left, so a bar filling from the right is drawn mirrored. Decorated is false when the player hid them.
     */
    public static void drawBar(String theme, BarSlot slot, int x, int y, float fraction, boolean fromRight,
        boolean decorated) {
        drawBarBase(theme, slot, x, y, fraction, fromRight);
        if (decorated) {
            drawDecoration(theme, slot, x, y, isFull(slot, fraction), fromRight);
        }
    }

    public static void drawBarBase(String theme, BarSlot slot, int x, int y, float fraction, boolean fromRight) {
        drawWhole(theme, slot, Layer.EMPTY, x, y, fromRight);
        drawFillRange(theme, slot, x, y, 0, fraction, fromRight);
    }

    /** With only one color, all layers would look the same. */
    public static boolean hasHealthLayers(String theme) {
        return getHealthColors(theme).size() > 1;
    }

    /** Whether the theme has health layers and the player left them on. */
    public static boolean showsHealthLayers(HudElement element, String theme) {
        return hasHealthLayers(theme) && !HudLayout.isHealthLayersOff(element);
    }

    private static List<ImmutableColor> getHealthColors(String theme) {
        return HEALTH_LAYERS.getOrDefault(theme, Collections.emptyList());
    }

    /**
     * Health in its state, with the flash row and the health just lost while flashing (flash null when not), the
     * hardcore overlay and the regen shine (step -1 for none). In hardcore, the hardcore decoration replaces the
     * state's. Every layerHealth fills the bar once, over the ones before, or it is maxHealth for a single bar.
     */
    public static void drawHealth(String theme, BarSlot state, BarSlot flash, int x, int y, float health,
        float lastHealth, float maxHealth, float layerHealth, boolean hardcore, int regenStep, boolean fromRight,
        boolean decorated) {
        List<ImmutableColor> colors = getHealthColors(theme);
        float fill = health / layerHealth;
        float lastFill = lastHealth / layerHealth;
        boolean showsLost = flash != null && lastFill > fill;
        int top = 0;
        if (layerHealth < maxHealth) {
            // Exactly full, the health just lost was on the layer above
            top = showsLost ? (int) fill : Math.max(0, MathHelper.ceiling_float_int(fill) - 1);
        }

        drawWhole(theme, flash != null ? BarSlot.HEALTH_FLASH : state, Layer.EMPTY, x, y, fromRight);
        if (hardcore) {
            drawWhole(theme, BarSlot.HEALTH_HARDCORE, Layer.EMPTY, x, y, fromRight);
        }
        for (int layer = getLowestVisibleLayer(colors, top); layer < top; layer++) {
            drawHealthLayer(theme, BarSlot.HEALTH, colors, layer, x, y, 1, fromRight);
        }
        if (showsLost) {
            drawFillRange(theme, flash, x, y, fill - top, lastFill - top, fromRight);
        }
        drawHealthLayer(theme, state, colors, top, x, y, fill - top, fromRight);
        if (hardcore) {
            drawFillRange(theme, BarSlot.HEALTH_HARDCORE, x, y, 0, fill, fromRight);
        }
        drawRegenShine(theme, x, y, regenStep, fromRight);
        if (decorated) {
            boolean full = isFull(state, health / maxHealth);
            drawDecoration(theme, hardcore ? BarSlot.HEALTH_HARDCORE : state, x, y, full, fromRight);
        }
    }

    /** The last solid layer below the top one, which hides the ones before it. */
    private static int getLowestVisibleLayer(List<ImmutableColor> colors, int top) {
        // Deeper transparent layers barely show, and huge health would draw a lot of them
        int lowest = Math.max(0, top - MAX_HEALTH_COLORS);
        int layer = top - 1;
        while (layer > lowest && getLayerColor(colors, layer).getAlpha() < 255) {
            layer--;
        }
        return Math.max(0, layer);
    }

    /** After the last color, it cycles from the second. */
    private static ImmutableColor getLayerColor(List<ImmutableColor> colors, int layer) {
        return colors.get(layer < colors.size() ? layer : 1 + (layer - 1) % (colors.size() - 1));
    }

    /** States like poison keep their painted colors. */
    private static void drawHealthLayer(String theme, BarSlot state, List<ImmutableColor> colors, int layer, int x,
        int y, float fill, boolean fromRight) {
        bindTexture(theme);
        if (state == BarSlot.HEALTH && !colors.isEmpty()) {
            getLayerColor(colors, layer).makeActive();
        }
        drawFill(state, x, y, 0, fill, fromRight);
        GL11.glColor4f(1, 1, 1, 1);
    }

    /** A layer drawn with its 8 px space, like the empty bar or a single piece. */
    public static void drawWhole(String theme, BarSlot slot, Layer layer, int x, int y, boolean mirrored) {
        bindTexture(theme);
        drawFromSheet(
            x - PADDING,
            y - PADDING,
            slot.getU(layer),
            slot.getV(layer),
            slot.width + PADDING * 2,
            slot.height + PADDING * 2,
            mirrored);
    }

    public static void drawDecoration(String theme, BarSlot slot, int x, int y, boolean active, boolean mirrored) {
        drawWhole(theme, slot, active ? Layer.DECORATION_ACTIVE : Layer.DECORATION, x, y, mirrored);
    }

    /** Full once the fill covers every pixel of the bar. */
    public static boolean isFull(BarSlot slot, float fraction) {
        return Math.round(MathHelper.clamp_float(fraction, 0, 1) * slot.width) >= slot.width;
    }

    /** Overlays like the regen shine sit on a health bar, since on their own they would mean nothing. */
    public static void drawSample(String theme, BarSlot slot, int x, int y, boolean fromRight, boolean decorated,
        boolean layered) {
        switch (slot) {
            case HEALTH -> drawHealthSample(theme, slot, null, 0, false, -1, x, y, fromRight, decorated, layered);
            case HEALTH_REGEN -> drawHealthSample(
                theme,
                BarSlot.HEALTH,
                null,
                0,
                false,
                getSampleRegenStep(),
                x,
                y,
                fromRight,
                decorated,
                layered);
            case HEALTH_HARDCORE -> drawHealthSample(
                theme,
                BarSlot.HEALTH,
                null,
                0,
                true,
                -1,
                x,
                y,
                fromRight,
                decorated,
                layered);
            case HEALTH_FLASH, HEALTH_FLASH_POISONED, HEALTH_FLASH_WITHERED -> {
                // The rest of the bar shows as just lost
                BarSlot state = slot == BarSlot.HEALTH_FLASH ? BarSlot.HEALTH
                    : slot == BarSlot.HEALTH_FLASH_POISONED ? BarSlot.HEALTH_POISONED : BarSlot.HEALTH_WITHERED;
                drawHealthSample(theme, state, slot, 1, false, -1, x, y, fromRight, decorated, layered);
            }
            case AIR_POP -> {
                drawBarBase(theme, BarSlot.AIR, x, y, PREVIEW_FILL, fromRight);
                drawAirPop(theme, x, y, PREVIEW_FILL, fromRight);
                if (decorated) {
                    drawDecoration(theme, BarSlot.AIR, x, y, false, fromRight);
                }
            }
            case FOOD_SATURATION, FOOD_EXHAUSTION -> {
                drawBarBase(theme, BarSlot.FOOD, x, y, PREVIEW_FILL, fromRight);
                drawFillRange(theme, slot, x, y, 0, PREVIEW_FILL / 2, fromRight);
                if (decorated) {
                    drawDecoration(theme, BarSlot.FOOD, x, y, false, fromRight);
                }
            }
            default -> drawBar(theme, slot, x, y, PREVIEW_FILL, fromRight, decorated);
        }
    }

    /** Layered shows the sample over a full first layer. */
    private static void drawHealthSample(String theme, BarSlot state, BarSlot flash, float lastFill, boolean hardcore,
        int regenStep, int x, int y, boolean fromRight, boolean decorated, boolean layered) {
        int below = layered ? 1 : 0;
        drawHealth(
            theme,
            state,
            flash,
            x,
            y,
            below + PREVIEW_FILL,
            below + lastFill,
            below + 1,
            1,
            hardcore,
            regenStep,
            fromRight,
            decorated);
    }

    /** From the clock, since samples have no game ticks. */
    public static int getSampleRegenStep() {
        return getRegenStep((int) (System.currentTimeMillis() / 50 % 100_000));
    }

    /** Same timing as vanilla's regen heart wave. */
    public static int getRegenStep(int ticks) {
        int step = ticks % 25;
        return step < 10 ? step : -1;
    }

    public static void drawRegenShine(String theme, int barX, int barY, int step, boolean fromRight) {
        if (step < 0) {
            return;
        }
        int offset = step * 8;
        int x = fromRight ? barX + BarSlot.HEALTH.width - BarSlot.HEALTH_REGEN.width - offset : barX + offset;
        drawWhole(theme, BarSlot.HEALTH_REGEN, Layer.EMPTY, x, barY, fromRight);
    }

    public static void drawAirPop(String theme, int barX, int barY, float fill, boolean fromRight) {
        int width = BarSlot.AIR.width;
        int pop = BarSlot.AIR_POP.width;
        int edge = Math.min(Math.round(MathHelper.clamp_float(fill, 0, 1) * width), width - pop);
        int x = fromRight ? barX + width - edge - pop : barX + edge;
        drawWhole(theme, BarSlot.AIR_POP, Layer.EMPTY, x, barY, fromRight);
    }

    /** Only part of the fill, like the health lost in a damage flash. */
    public static void drawFillRange(String theme, BarSlot slot, int x, int y, float from, float to,
        boolean fromRight) {
        drawFillRange(theme, slot, x, y, from, to, fromRight, 1);
    }

    /** See-through, like the blinking held food preview. */
    public static void drawFillRange(String theme, BarSlot slot, int x, int y, float from, float to, boolean fromRight,
        float alpha) {
        bindTexture(theme);
        GL11.glColor4f(1, 1, 1, alpha);
        drawFill(slot, x, y, from, to, fromRight);
        GL11.glColor4f(1, 1, 1, 1);
    }

    private static void drawFill(BarSlot slot, int x, int y, float from, float to, boolean fromRight) {
        int start = Math.round(MathHelper.clamp_float(from, 0, 1) * slot.width);
        int end = Math.round(MathHelper.clamp_float(to, 0, 1) * slot.width);
        if (end <= start) {
            return;
        }
        drawFromSheet(
            x + (fromRight ? slot.width - end : start),
            y,
            slot.getU(Layer.FULL) + PADDING + start,
            slot.getV(Layer.FULL) + PADDING,
            end - start,
            slot.height,
            fromRight);
    }

    /** Like Gui.func_146110_a, which can not mirror. */
    private static void drawFromSheet(int x, int y, int u, int v, int width, int height, boolean mirrored) {
        float left = (float) u / SHEET_SIZE;
        float right = (float) (u + width) / SHEET_SIZE;
        float top = (float) v / SHEET_SIZE;
        float bottom = (float) (v + height) / SHEET_SIZE;
        if (mirrored) {
            float swap = left;
            left = right;
            right = swap;
        }
        Tessellator tessellator = Tessellator.instance;
        tessellator.startDrawingQuads();
        tessellator.addVertexWithUV(x, y + height, 0, left, bottom);
        tessellator.addVertexWithUV(x + width, y + height, 0, right, bottom);
        tessellator.addVertexWithUV(x + width, y, 0, right, top);
        tessellator.addVertexWithUV(x, y, 0, left, top);
        tessellator.draw();
    }

    private static void bindTexture(String theme) {
        PreviewDrawing.bindTexture(getTexture(theme));
    }
}
