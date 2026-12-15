package com.gtnewhorizons.dashboard.client;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StatCollector;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent.ElementType;

import org.lwjgl.opengl.GL11;

import com.gtnewhorizon.gtnhlib.eventbus.EventBusSubscriber;
import com.gtnewhorizon.gtnhlib.util.numberformatting.RomanNumerals;
import com.gtnewhorizons.dashboard.Dashboard;
import com.gtnewhorizons.dashboard.DashboardConfig;
import com.gtnewhorizons.dashboard.api.HudBounds;
import com.gtnewhorizons.dashboard.api.HudElement;
import com.gtnewhorizons.dashboard.api.HudRegistry;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** The player's potion effects, which 1.7.10 only shows in the inventory. */
@SideOnly(Side.CLIENT)
@EventBusSubscriber(side = Side.CLIENT)
public final class StatusEffects {

    private static final ResourceLocation INVENTORY = new ResourceLocation("textures/gui/container/inventory.png");
    public static final int ICON_SIZE = 18;
    private static final int ICON_X = 6;
    private static final int ICON_Y = 7;
    private static final int TEXT_X = 28;
    private static final int NAME_Y = 6;
    private static final int TIME_Y = 16;
    private static final int TEXT_RIGHT_PADDING = 6;
    private static final int BOX_V = 166;
    private static final int BOX_TEXTURE_WIDTH = 120;
    private static final int BOX_EDGE = 4;
    private static final int BOX_MIDDLE_U = 40;
    private static final int BOX_MIDDLE_WIDTH = 60;
    private static final int BOX_HEIGHT = 32;
    public static final int DEFAULT_TEXT_GAP = TEXT_X - ICON_X - ICON_SIZE;
    // Down to the icon's left edge, so the text can sit on the icon
    public static final int MIN_TEXT_GAP = -ICON_SIZE;
    public static final int MAX_TEXT_GAP = 16;
    public static final int DEFAULT_SPACING = 1;
    public static final int MIN_SPACING = -15;
    public static final int MAX_SPACING = 20;
    public static final int DEFAULT_PULSE_SECONDS = 20;
    public static final int MAX_PULSE_SECONDS = 120;
    static final int PULSE_STEP_SECONDS = 5;
    public static final int LEVEL_IN_NAME = 0;
    public static final int LEVEL_ON_ICON = 1;
    public static final int LEVEL_HIDDEN = 2;
    public static final int LEVEL_MODES = 3;
    public static final int CORNER_TOP_LEFT = 0;
    public static final int CORNER_TOP_RIGHT = 1;
    public static final int CORNER_BOTTOM_LEFT = 2;
    public static final int CORNER_BOTTOM_RIGHT = 3;
    public static final int CORNER_MIDDLE = 4;
    public static final int CORNERS = 5;
    public static final int MIN_SIZE = 50;
    public static final int MAX_SIZE = 100;
    private static final int RIGHT_MARGIN = 162;
    private static final int TOP_MARGIN = 5;
    private static final List<PotionEffect> SAMPLES = Arrays.asList(
        new PotionEffect(Potion.moveSpeed.id, 3600),
        new PotionEffect(Potion.poison.id, 300),
        new PotionEffect(Potion.regeneration.id, 900, 1));
    private static final Comparator<PotionEffect> BY_GROUP = Comparator.comparing(StatusEffects::isBad);
    private static final Comparator<PotionEffect> BY_TIME = Comparator.comparingInt(StatusEffects::getTicksLeft);
    private static final Comparator<PotionEffect> BY_GROUP_THEN_TIME = BY_GROUP.thenComparing(BY_TIME);
    // Strongest first, the same level keeps the order they were added
    private static final Comparator<PotionEffect> BY_LEVEL = Comparator.comparingInt(effect -> -effect.getAmplifier());
    private static final Comparator<PotionEffect> BY_GROUP_THEN_LEVEL = BY_GROUP.thenComparing(BY_LEVEL);

    public static final HudElement ELEMENT = new HudElement(
        "minecraft:status_effects",
        "dashboard.element.minecraft.status_effects",
        StatusEffects::getBounds).setModId(Dashboard.MODID);

    private static final int KEPT_UP_MAX_TICKS = 40 * 20;
    private static final int KEPT_UP_RENEWALS = 2;

    // By potion id
    private static final Map<Integer, Integer> RENEWALS = new HashMap<>();

    private static long widthKey = Long.MIN_VALUE;
    private static int measuredWidth;

    private StatusEffects() {}

    public static void register() {
        HudRegistry.register(ELEMENT);
        PreviewDrawing.setImitationInBounds(ELEMENT, bounds -> draw(SAMPLES, bounds));
    }

    /** Big enough for current effects, or for the preview samples when you have none. */
    private static HudBounds getBounds(int screenWidth, int screenHeight) {
        Collection<PotionEffect> effects = getEffects();
        if (effects.isEmpty()) {
            effects = SAMPLES;
        }
        int width = getWidth(effects.size(), getBoxWidth(effects));
        return new HudBounds(screenWidth - width - RIGHT_MARGIN, TOP_MARGIN, width, getHeight(effects.size()));
    }

    /** A column, or a row with the horizontal setting. */
    private static int getWidth(int count, int boxWidth) {
        return DashboardConfig.statusEffectHorizontal ? count * (boxWidth + getSpacing()) - getSpacing() : boxWidth;
    }

    private static int getHeight(int count) {
        return DashboardConfig.statusEffectHorizontal ? BOX_HEIGHT : count * (BOX_HEIGHT + getSpacing()) - getSpacing();
    }

    private static int getSpacing() {
        return MathHelper.clamp_int(DashboardConfig.statusEffectSpacing, MIN_SPACING, MAX_SPACING);
    }

    static int getSamplesWidth() {
        return getWidth(SAMPLES.size(), getBoxWidth(SAMPLES));
    }

    static int getSamplesHeight() {
        return getHeight(SAMPLES.size());
    }

    /** The tallest the samples get, so the Customize preview keeps one size. */
    static int getMaxSamplesHeight() {
        return SAMPLES.size() * (BOX_HEIGHT + MAX_SPACING) - MAX_SPACING;
    }

    /** The poison sample counts down through the pulse time, so the pulsing can be seen. */
    static void drawSamples(int x, int y) {
        List<PotionEffect> samples = SAMPLES;
        int pulseTicks = getPulseTicks();
        if (pulseTicks > 0) {
            int ticks = pulseTicks - (int) (Minecraft.getSystemTime() / 50 % pulseTicks);
            samples = Arrays.asList(SAMPLES.get(0), new PotionEffect(Potion.poison.id, ticks), SAMPLES.get(2));
        }
        draw(samples, new HudBounds(x, y, getSamplesWidth(), getHeight(samples.size())));
    }

    private static int getPulseTicks() {
        return MathHelper.clamp_int(DashboardConfig.statusEffectPulseSeconds, 0, MAX_PULSE_SECONDS) * 20;
    }

    /** A steady pulse twice a second, between fully and a quarter visible. 1 while not pulsing. */
    private static float getPulseAlpha(PotionEffect effect) {
        int pulseTicks = getPulseTicks();
        int ticks = effect.getDuration();
        if (pulseTicks == 0 || ticks > pulseTicks || isPermanent(effect)) {
            return 1;
        }
        return 0.625f + 0.375f * MathHelper.cos(ticks * (float) Math.PI / 5f);
    }

    /** Good effects first with the group setting, then by level or time left with the sort settings. */
    private static Collection<PotionEffect> order(Collection<PotionEffect> effects) {
        Comparator<PotionEffect> comparator = getOrder();
        if (comparator == null) {
            return effects;
        }
        // A copy, so the player's own list is not reordered
        List<PotionEffect> ordered = new ArrayList<>(effects);
        ordered.sort(comparator);
        return ordered;
    }

    /** Null when the effects stay in the order they were added. Level wins over time left if both are set. */
    private static Comparator<PotionEffect> getOrder() {
        Comparator<PotionEffect> sort = DashboardConfig.statusEffectSortByLevel ? BY_LEVEL
            : DashboardConfig.statusEffectSortByTime ? BY_TIME : null;
        if (!DashboardConfig.statusEffectGroup) {
            return sort;
        }
        return sort == BY_LEVEL ? BY_GROUP_THEN_LEVEL : sort == BY_TIME ? BY_GROUP_THEN_TIME : BY_GROUP;
    }

    private static boolean isBad(PotionEffect effect) {
        Potion potion = Potion.potionTypes[effect.getPotionID()];
        return potion != null && potion.isBadEffect();
    }

    /** Endless effects count as the longest, so they sort last. */
    private static int getTicksLeft(PotionEffect effect) {
        return effect.getIsPotionDurationMax() ? Integer.MAX_VALUE : effect.getDuration();
    }

    @SuppressWarnings("unchecked")
    private static Collection<PotionEffect> getEffects() {
        EntityPlayer player = Minecraft.getMinecraft().thePlayer;
        if (player == null) {
            return Collections.emptyList();
        }
        Collection<PotionEffect> effects = player.getActivePotionEffects();
        if (DashboardConfig.statusEffectPermanent) {
            return effects;
        }
        List<PotionEffect> shown = new ArrayList<>();
        for (PotionEffect effect : effects) {
            if (!isPermanent(effect)) {
                shown.add(effect);
            }
        }
        return shown;
    }

    /** Infinite, or kept up by a beacon, equipment or food. */
    private static boolean isPermanent(PotionEffect effect) {
        return effect.getIsPotionDurationMax() || effect.getIsAmbient()
            || RENEWALS.getOrDefault(effect.getPotionID(), 0) >= KEPT_UP_RENEWALS;
    }

    /** Called by the mixin before the server's effect is added. Counts how often a short effect gets topped up. */
    public static void onEffectReceived(EntityPlayer player, PotionEffect effect) {
        int id = effect.getPotionID();
        Potion potion = id < Potion.potionTypes.length ? Potion.potionTypes[id] : null;
        PotionEffect current = potion == null ? null : player.getActivePotionEffect(potion);
        if (current == null) {
            RENEWALS.remove(id);
        } else if (effect.getDuration() > current.getDuration() && effect.getDuration() <= KEPT_UP_MAX_TICKS) {
            RENEWALS.merge(id, 1, Integer::sum);
        }
    }

    /** Measured again only when an effect, its time in seconds or a shown part changes. */
    private static int getBoxWidth(Collection<PotionEffect> effects) {
        long key = getWidthKey(effects);
        if (key != widthKey) {
            widthKey = key;
            measuredWidth = measureBoxWidth(effects);
        }
        return measuredWidth;
    }

    private static long getWidthKey(Collection<PotionEffect> effects) {
        long key = (DashboardConfig.statusEffectIcon ? 1 : 0) | (DashboardConfig.statusEffectName ? 2 : 0)
            | (DashboardConfig.statusEffectTime ? 4 : 0)
            | (isLevelInName() ? 8 : 0)
            | (DashboardConfig.statusEffectRomanLevel ? 16 : 0)
            | (DashboardConfig.statusEffectShowLevelOne ? 32 : 0);
        key = (key * 31 + getTextGap()) * 31 + getTextSize();
        for (PotionEffect effect : effects) {
            key = key * 31 + effect.getPotionID();
            key = key * 31 + effect.getAmplifier();
            key = key * 31 + (effect.getIsPotionDurationMax() ? -1 : effect.getDuration() / 20);
        }
        return key;
    }

    /** Vanilla's width with both name and time, otherwise only as wide as what is shown. */
    private static int measureBoxWidth(Collection<PotionEffect> effects) {
        FontRenderer font = Minecraft.getMinecraft().fontRenderer;
        int textWidth = 0;
        for (PotionEffect effect : effects) {
            Potion potion = Potion.potionTypes[effect.getPotionID()];
            if (potion == null) {
                continue;
            }
            if (DashboardConfig.statusEffectName) {
                textWidth = Math.max(textWidth, font.getStringWidth(getName(effect, potion)));
            }
            if (DashboardConfig.statusEffectTime) {
                textWidth = Math.max(textWidth, font.getStringWidth(getTime(effect)));
            }
        }
        int scaledWidth = MathHelper.ceiling_float_int(textWidth * getTextSize() / 100f);
        int iconWidth = ICON_X + ICON_SIZE + ICON_X;
        int width = textWidth > 0 ? getTextX() + scaledWidth + TEXT_RIGHT_PADDING : iconWidth;
        if (DashboardConfig.statusEffectIcon) {
            width = Math.max(width, iconWidth);
        }
        if (DashboardConfig.statusEffectName && DashboardConfig.statusEffectTime) {
            return Math.max(BOX_TEXTURE_WIDTH - (TEXT_X - getTextX()), width);
        }
        return width;
    }

    private static int getTextX() {
        return DashboardConfig.statusEffectIcon ? ICON_X + ICON_SIZE + getTextGap() : ICON_X;
    }

    public static int getTextGap() {
        return MathHelper.clamp_int(DashboardConfig.statusEffectTextGap, MIN_TEXT_GAP, MAX_TEXT_GAP);
    }

    /** Like the inventory, with the level unless it shows elsewhere. */
    private static String getName(PotionEffect effect, Potion potion) {
        String name = StatCollector.translateToLocal(potion.getName());
        String level = getLevelText(effect);
        return level != null && isLevelInName() ? name + " " + level : name;
    }

    /** Null for level I, which vanilla leaves out, unless the setting shows it. */
    private static String getLevelText(PotionEffect effect) {
        int level = effect.getAmplifier() + 1;
        if (level < 1 || level == 1 && !DashboardConfig.statusEffectShowLevelOne) {
            return null;
        }
        // Any level, since vanilla's lang only goes up to X
        return DashboardConfig.statusEffectRomanLevel ? RomanNumerals.toRomanLimited(level, RomanNumerals.MAX)
            : String.valueOf(level);
    }

    /** On the icon falls back to the name while icons are hidden. */
    private static boolean isLevelInName() {
        return DashboardConfig.statusEffectLevel == LEVEL_IN_NAME
            || DashboardConfig.statusEffectLevel == LEVEL_ON_ICON && !DashboardConfig.statusEffectIcon;
    }

    static boolean isLevelOnIcon() {
        return DashboardConfig.statusEffectLevel == LEVEL_ON_ICON && DashboardConfig.statusEffectIcon;
    }

    /** In the chosen corner or the middle of the icon, with a shadow or outline so it reads over any icon. */
    private static void drawIconLevel(FontRenderer font, PotionEffect effect, int x, int y, int color) {
        String level = getLevelText(effect);
        if (level == null) {
            return;
        }
        int position = DashboardConfig.statusEffectLevelCorner;
        float scale = getLevelSize() / 100f;
        // How far into the free space around the text: 0 left or top, 0.5 middle, 1 right or bottom
        float alignX = position == CORNER_MIDDLE ? 0.5f
            : position == CORNER_TOP_RIGHT || position == CORNER_BOTTOM_RIGHT ? 1 : 0;
        float alignY = position == CORNER_MIDDLE ? 0.5f
            : position == CORNER_BOTTOM_LEFT || position == CORNER_BOTTOM_RIGHT ? 1 : 0;
        float textX = x + ICON_X + (ICON_SIZE - font.getStringWidth(level) * scale) * alignX;
        float textY = y + ICON_Y + (ICON_SIZE - (font.FONT_HEIGHT - 1) * scale) * alignY;
        if (DashboardConfig.statusEffectLevelOutline) {
            PreviewDrawing.drawOutlinedString(level, textX, textY, scale, color);
        } else {
            PreviewDrawing.drawScaledString(level, textX, textY, scale, color);
        }
    }

    public static int getLevelSize() {
        return MathHelper.clamp_int(DashboardConfig.statusEffectLevelSize, MIN_SIZE, MAX_SIZE);
    }

    public static int getTextSize() {
        return MathHelper.clamp_int(DashboardConfig.statusEffectTextSize, MIN_SIZE, MAX_SIZE);
    }

    /**
     * The name or time at the text size, smaller around the middle of its line. With a shadow or the outline setting's
     * XP-style outline.
     */
    private static void drawText(String text, int x, int y, int color) {
        float scale = getTextSize() / 100f;
        float lineHeight = Minecraft.getMinecraft().fontRenderer.FONT_HEIGHT - 1;
        float textY = y + lineHeight * (1 - scale) / 2;
        if (DashboardConfig.statusEffectTextOutline) {
            PreviewDrawing.drawOutlinedString(text, x, textY, scale, color);
        } else {
            PreviewDrawing.drawScaledString(text, x, textY, scale, color);
        }
    }

    /** The effect's icon, its top left at x, y: from the inventory texture, or drawn by its mod. */
    public static void drawIcon(Potion potion, PotionEffect effect, int x, int y) {
        if (potion.hasStatusIcon()) {
            PreviewDrawing.bindTexture(INVENTORY);
            int index = potion.getStatusIconIndex();
            PreviewDrawing.drawTexture(x, y, index % 8 * ICON_SIZE, 198 + index / 8 * ICON_SIZE, ICON_SIZE, ICON_SIZE);
        }
        // Forge hook for mods that draw their own icon, given the corner of the inventory's effect box
        potion.renderInventoryEffect(x - ICON_X, y - ICON_Y, effect, Minecraft.getMinecraft());
    }

    /** "Infinite" instead of vanilla's **:** */
    public static String getTime(PotionEffect effect) {
        return effect.getIsPotionDurationMax() ? StatCollector.translateToLocal("dashboard.status_effects.infinite")
            : Potion.getDurationString(effect);
    }

    @SubscribeEvent
    public static void onPostRender(RenderGameOverlayEvent.Post event) {
        if (event.type != ElementType.ALL) {
            return;
        }
        Collection<PotionEffect> effects = getEffects();
        if (effects.isEmpty()) {
            return;
        }
        int screenWidth = event.resolution.getScaledWidth();
        int screenHeight = event.resolution.getScaledHeight();
        if (!HudRegistry.beginRender(ELEMENT, screenWidth, screenHeight)) {
            return;
        }
        try {
            draw(effects, ELEMENT.getDefaultBounds(screenWidth, screenHeight));
        } finally {
            HudRegistry.endRender();
        }
    }

    /** Icons like the inventory draws them, so modded effects with their own texture work too. */
    private static void draw(Collection<PotionEffect> effects, HudBounds bounds) {
        FontRenderer font = Minecraft.getMinecraft().fontRenderer;
        int boxWidth = getBoxWidth(effects);
        int x = bounds.x;
        int y = bounds.y;
        for (PotionEffect effect : order(effects)) {
            Potion potion = Potion.potionTypes[effect.getPotionID()];
            if (potion == null) {
                continue;
            }
            PreviewDrawing.bindTexture(INVENTORY);
            if (DashboardConfig.statusEffectBackground) {
                drawBox(x, y, boxWidth);
            }
            float alpha = getPulseAlpha(effect);
            if (DashboardConfig.statusEffectIcon) {
                GL11.glColor4f(1, 1, 1, alpha);
                drawIcon(potion, effect, x + ICON_X, y + ICON_Y);
            }
            int textColor = Math.max(4, Math.round(alpha * 255)) << 24 | 0xFFFFFF;
            if (isLevelOnIcon()) {
                drawIconLevel(font, effect, x, y, textColor);
            }
            int textX = x + getTextX();
            boolean text = potion.shouldRenderInvText(effect);
            boolean name = text && DashboardConfig.statusEffectName;
            boolean time = text && DashboardConfig.statusEffectTime;
            int centeredY = y + (BOX_HEIGHT - font.FONT_HEIGHT) / 2 + 1;
            if (name) {
                drawText(getName(effect, potion), textX, time ? y + NAME_Y : centeredY, textColor);
            }
            if (time) {
                drawText(getTime(effect), textX, name ? y + TIME_Y : centeredY, textColor);
            }
            if (DashboardConfig.statusEffectHorizontal) {
                x += boxWidth + getSpacing();
            } else {
                y += BOX_HEIGHT + getSpacing();
            }
        }
    }

    /** The texture's left part and right edge, with its plain middle repeated for long names. */
    private static void drawBox(int x, int y, int width) {
        int inner = width - BOX_EDGE;
        int drawn = Math.min(inner, BOX_TEXTURE_WIDTH - BOX_EDGE);
        PreviewDrawing.drawTexture(x, y, 0, BOX_V, drawn, BOX_HEIGHT);
        while (drawn < inner) {
            int piece = Math.min(inner - drawn, BOX_MIDDLE_WIDTH);
            PreviewDrawing.drawTexture(x + drawn, y, BOX_MIDDLE_U, BOX_V, piece, BOX_HEIGHT);
            drawn += piece;
        }
        PreviewDrawing.drawTexture(x + inner, y, BOX_TEXTURE_WIDTH - BOX_EDGE, BOX_V, BOX_EDGE, BOX_HEIGHT);
    }
}
