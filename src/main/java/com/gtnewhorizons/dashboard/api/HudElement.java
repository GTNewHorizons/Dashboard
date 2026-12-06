package com.gtnewhorizons.dashboard.api;

import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.util.StatCollector;

import org.apache.commons.lang3.text.WordUtils;

import com.gtnewhorizons.dashboard.client.HudFrames;

import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.ModContainer;

/** Something drawn on the HUD that the player can move, resize or hide in the HUD editor. */
public final class HudElement {

    private static final long SHOWING_TIMEOUT_MILLIS = 500;
    private static final String KEY_PREFIX = "dashboard.element.";
    private static final String[] NO_KEY_BINDINGS = {};
    private static final String[] NO_IDS = {};

    @FunctionalInterface
    public interface DefaultBoundsProvider {

        /** Where the element is drawn, and how big it is, when the player has not moved it. */
        HudBounds getDefaultBounds(int screenWidth, int screenHeight);
    }

    @FunctionalInterface
    public interface PreviewRenderer {

        /**
         * Draw through {@link HudRegistry#beginRender} or {@link HudRegistry#render}, so the sample moves and resizes
         * like the real element.
         */
        void drawPreview(int screenWidth, int screenHeight);
    }

    private final String id;
    private final String translationKey;
    private Supplier<String> displayName;
    private final DefaultBoundsProvider defaultBoundsProvider;
    private PreviewRenderer previewRenderer;
    private boolean previewOnTop;
    private BooleanSupplier activeCheck = () -> true;
    private String modId;
    private String modName;
    private String modNameAddon;
    private String ownSettingsKey;
    private String[] ownSettingsKeyBindings = NO_KEY_BINDINGS;
    private boolean visibleByDefault = true;
    private String descriptionKey;
    private String[] descriptionKeyBindings = NO_KEY_BINDINGS;
    private String[] avoidIds = NO_IDS;
    private AvoidSide[] avoidSides;
    private boolean neverMove;
    private String attachedByDefaultId;
    private boolean lockedByDefault;
    private long lastRenderTime;
    private int lastRenderFrame = -2;
    private int shownSinceFrame;
    private boolean replaced;

    /**
     * Named by Dashboard's lang key {@code dashboard.element.<id with ':' as '.'>}, like
     * {@code dashboard.element.mymod.mana_bar}.
     *
     * @param id unique id used in the saved layout, like {@code "mymod:mana_bar"}
     */
    public HudElement(String id, DefaultBoundsProvider defaultBoundsProvider) {
        this(id, KEY_PREFIX + id.replace(':', '.'), defaultBoundsProvider);
    }

    /**
     * The tooltip also shows {@code <translationKey>.description} and {@code <translationKey>.own_settings} when those
     * keys exist, see {@link #setDescription} and {@link #setOwnSettings}.
     *
     * @param id             unique id used in the saved layout, like {@code "mymod:mana_bar"}
     * @param translationKey lang key of the name shown in the editor
     */
    public HudElement(String id, String translationKey, DefaultBoundsProvider defaultBoundsProvider) {
        this.id = id;
        this.translationKey = translationKey;
        this.defaultBoundsProvider = defaultBoundsProvider;
        this.descriptionKey = translationKey + ".description";
        this.ownSettingsKey = translationKey + ".own_settings";
    }

    public String getId() {
        return id;
    }

    public String getDisplayName() {
        return displayName != null ? displayName.get() : StatCollector.translateToLocal(translationKey);
    }

    /** A name worked out each time it is shown instead of the translated key, for elements the player names. */
    public HudElement setDisplayName(Supplier<String> displayName) {
        this.displayName = displayName;
        return this;
    }

    public HudBounds getDefaultBounds(int screenWidth, int screenHeight) {
        return defaultBoundsProvider.getDefaultBounds(screenWidth, screenHeight);
    }

    /** Sample content the editor shows while the real element is not showing. Optional. */
    public HudElement setPreview(PreviewRenderer previewRenderer) {
        this.previewRenderer = previewRenderer;
        return this;
    }

    public PreviewRenderer getPreview() {
        return previewRenderer;
    }

    /**
     * Draws the sample on top of other elements, even where one is showing, like a bar a mod draws over another one.
     * Without it, the sample is left out where another element shows, so samples do not pile up.
     */
    public HudElement setPreviewOnTop() {
        this.previewOnTop = true;
        return this;
    }

    public boolean isPreviewOnTop() {
        return previewOnTop;
    }

    /** False hides the element from the editor completely, like for a mod feature that is turned off. */
    public HudElement setActiveCheck(BooleanSupplier activeCheck) {
        this.activeCheck = activeCheck;
        return this;
    }

    public boolean isActive() {
        return activeCheck.getAsBoolean();
    }

    /** For HUD the player did not have before, like Dashboard's own additions, which they turn on in the editor. */
    public HudElement setHiddenByDefault() {
        this.visibleByDefault = false;
        return this;
    }

    public boolean isVisibleByDefault() {
        return visibleByDefault;
    }

    /**
     * While one of these elements is on screen and would overlap this one, this one moves out of its way. Passing ids
     * instead of elements means the other mod does not have to be a dependency. Ids nobody registered are ignored.
     */
    public HudElement setAvoid(String... elementIds) {
        this.avoidIds = elementIds;
        return this;
    }

    public String[] getAvoid() {
        return avoidIds;
    }

    /**
     * Which way to move to avoid overlapping, tried in order. When not set, the element moves to the closest free spot,
     * the side where it has to move the least.
     */
    public HudElement setAvoidSides(AvoidSide... sides) {
        this.avoidSides = sides.length > 0 ? sides : null;
        return this;
    }

    /** Null when not set, then the sides are picked from where the element is. */
    public AvoidSide[] getAvoidSides() {
        return avoidSides;
    }

    /** Keeps this element in place, for one meant to sit on top of others. Other elements still make room for it. */
    public HudElement setNeverMove() {
        this.neverMove = true;
        return this;
    }

    public boolean isNeverMove() {
        return neverMove;
    }

    /**
     * Follows this element until the player detaches it, like a number drawn on a bar: moving or resizing that one
     * takes this one along. Passing an id instead of an element means the other mod does not have to be a dependency.
     * An id nobody registered is ignored.
     */
    public HudElement setAttachedByDefault(String elementId) {
        this.attachedByDefaultId = elementId;
        return this;
    }

    /** Null when not set. */
    public String getAttachedByDefault() {
        return attachedByDefaultId;
    }

    /**
     * Starts locked, so it can not be moved or resized by accident, and Avoid Overlap leaves it in place. The player
     * can still unlock it in the editor.
     */
    public HudElement setLockedByDefault() {
        this.lockedByDefault = true;
        return this;
    }

    public boolean isLockedByDefault() {
        return lockedByDefault;
    }

    /**
     * Extra lines in the element's editor tooltip, explaining what it is. Only needed for another key or for key
     * bindings, since {@code <name key>.description} is used by default.
     *
     * @param translationKey lang key of the text, with {@code %s} for key bindings, see {@link #translate}
     * @param keyBindings    descriptions of those keys in Controls, in order
     */
    public HudElement setDescription(String translationKey, String... keyBindings) {
        this.descriptionKey = translationKey;
        this.descriptionKeyBindings = keyBindings;
        return this;
    }

    /** Null if its lang key does not exist. */
    public String getDescription() {
        return translate(descriptionKey, descriptionKeyBindings);
    }

    /** Only needed when the part of the id before ':' is not the mod id (ignoring case). */
    public HudElement setModId(String modId) {
        this.modId = modId;
        this.modName = null;
        return this;
    }

    /** The mod this element belongs to: the one set with {@link #setModId}, or the part of the id before ':'. */
    public String getModId() {
        return modId != null ? modId : id.substring(0, Math.max(0, id.indexOf(':')));
    }

    /** The name of the mod this element belongs to, as shown in the mod list. */
    public String getModName() {
        if (modName == null) {
            modName = findModName();
        }
        return modName;
    }

    /** Shown after the mod name in the editor, like another mod that draws this element. Optional. */
    public HudElement setModNameAddon(String modNameAddon) {
        this.modNameAddon = modNameAddon;
        return this;
    }

    /** The mod name as shown in the editor, with the {@link #setModNameAddon addon} after it. */
    public String getDisplayModName() {
        return modNameAddon != null ? getModName() + " / " + modNameAddon : getModName();
    }

    /**
     * Where the mod's own position setting for this element is, shown in the editor, since moving the element there
     * overrides it. Only needed for another key or for key bindings, since {@code <name key>.own_settings} is used by
     * default.
     *
     * @param translationKey lang key of the text, with {@code %s} for key bindings, like the one that opens
     *                       the settings
     * @param keyBindings    descriptions of those keys in Controls, in order
     */
    public HudElement setOwnSettings(String translationKey, String... keyBindings) {
        this.ownSettingsKey = translationKey;
        this.ownSettingsKeyBindings = keyBindings;
        return this;
    }

    /** Null if its lang key does not exist. */
    public String getOwnSettings() {
        return translate(ownSettingsKey, ownSettingsKeyBindings);
    }

    /**
     * Null if the key does not exist. Each key binding fills two {@code %s} in order: the bound key, then its name in
     * Controls. A text with a single key can leave out the name.
     */
    private static String translate(String translationKey, String[] keyBindings) {
        if (!StatCollector.canTranslate(translationKey)) {
            return null;
        }
        if (keyBindings.length == 0) {
            return StatCollector.translateToLocal(translationKey);
        }
        Object[] keyTexts = new Object[keyBindings.length * 2];
        for (int i = 0; i < keyBindings.length; i++) {
            keyTexts[i * 2] = getKeyName(keyBindings[i]);
            keyTexts[i * 2 + 1] = StatCollector.translateToLocal(keyBindings[i]);
        }
        return StatCollector.translateToLocalFormatted(translationKey, keyTexts);
    }

    /** The key the player bound, so the text stays right when they change it. */
    private static String getKeyName(String keyBinding) {
        for (KeyBinding key : Minecraft.getMinecraft().gameSettings.keyBindings) {
            if (key.getKeyDescription()
                .equals(keyBinding) && key.getKeyCode() != 0) {
                return WordUtils.capitalizeFully(GameSettings.getKeyDisplayString(key.getKeyCode()));
            }
        }
        return StatCollector.translateToLocal("dashboard.editor.element_tooltip.key_not_set");
    }

    private String findModName() {
        String wantedModId = getModId();
        if (wantedModId.equalsIgnoreCase("minecraft")) {
            return "Minecraft";
        }
        for (ModContainer mod : Loader.instance()
            .getActiveModList()) {
            if (mod.getModId()
                .equalsIgnoreCase(wantedModId)) {
                return mod.getName();
            }
        }
        return wantedModId;
    }

    /** True if the element was drawn recently, even if the player hid it. */
    public boolean isCurrentlyShowing() {
        return System.currentTimeMillis() - lastRenderTime < SHOWING_TIMEOUT_MILLIS;
    }

    /**
     * True if the element was drawn in this HUD frame or the one before, even if the player hid it. The frame before
     * counts too, since elements drawn later in the frame have not been drawn yet.
     */
    public boolean isDrawnNow() {
        return HudFrames.current() - lastRenderFrame <= 1;
    }

    /** The HUD frame it started showing in, this time. Only meaningful while {@link #isDrawnNow()}. */
    public int getShownSinceFrame() {
        return shownSinceFrame;
    }

    void markRendered() {
        int frame = HudFrames.current();
        if (!isDrawnNow()) {
            shownSinceFrame = frame;
        }
        lastRenderTime = System.currentTimeMillis();
        lastRenderFrame = frame;
    }

    /** True for a fallback whose mod registered the same element itself, see {@link HudRegistry#registerFallback}. */
    boolean isReplaced() {
        return replaced;
    }

    void markReplaced() {
        replaced = true;
    }
}
