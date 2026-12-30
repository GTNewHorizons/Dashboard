package com.gtnewhorizons.dashboard.client;

import com.gtnewhorizons.dashboard.api.AvoidSide;
import com.gtnewhorizons.dashboard.client.infotext.InfoTextBlock;

/**
 * What the player changed about one HUD element. Saved as JSON.
 * <p>
 * A moved element is placed relative to an anchor:
 * <p>
 * - 0 is the left (or top) screen edge
 * <p>
 * - 0.5 is the center
 * <p>
 * - 1 is the right(or bottom) edge
 * <p>
 * The offset is the distance from that anchor, so the element stays near the same edge when the
 * window size or GUI scale changes.
 * <p>
 * An element attached to another one has that one's id in attachedTo, and its offset is the distance from that
 * element's top left corner instead, so it follows it around.
 * <p>
 * avoid and avoidFirstSide are the player's Avoid Overlap choice, null to use the mod's or the automatic one. locked is
 * null to use the element's default.
 */
public class HudElementState {

    public Boolean visible;
    public boolean moved = false;
    public float anchorX;
    public float anchorY;
    public int offsetX;
    public int offsetY;
    public String theme;
    public boolean flipped;
    public boolean decorationHidden;
    public boolean healthLayersOff;
    public boolean numberOn;
    public NumberStyle numberStyle;
    public Integer numberDecimals;
    public Integer sizeStep;
    public Float zoom;
    public float viewX;
    public float viewY;
    public Integer opacity;
    public Boolean locked;
    public String attachedTo;
    public boolean detached;
    public String[] avoid;
    public AvoidSide avoidFirstSide;
    public InfoTextBlock infoText;

    boolean isDefault() {
        return visible == null && !moved
            && attachedTo == null
            && !detached
            && theme == null
            && !flipped
            && !decorationHidden
            && !healthLayersOff
            && !numberOn
            && numberStyle == null
            && numberDecimals == null
            && sizeStep == null
            && zoom == null
            && opacity == null
            && locked == null
            && avoid == null
            && avoidFirstSide == null
            && infoText == null;
    }
}
