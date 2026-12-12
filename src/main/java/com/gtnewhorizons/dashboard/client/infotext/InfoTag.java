package com.gtnewhorizons.dashboard.client.infotext;

import java.util.function.Supplier;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * A live value lines can show, like {minecraft:x}. Null while it can not be known (like outside a world), which shows
 * as {?}. It is kept until its refresh comes up.
 */
@SideOnly(Side.CLIENT)
public final class InfoTag {

    private final String id;
    private final String name;
    private final String group;
    private final int refreshTicks;
    private final Supplier<Object> value;
    private Object kept;
    private int keptAt;
    private boolean isKept;

    InfoTag(String id, String group, int refreshTicks, Supplier<Object> value) {
        this.id = id;
        this.name = id.substring(id.indexOf(':') + 1);
        this.group = group;
        this.refreshTicks = refreshTicks;
        this.value = value;
    }

    public String getId() {
        return id;
    }

    /** The id without its prefix, like x for minecraft:x. */
    public String getName() {
        return name;
    }

    /** The heading it is listed under in the Tags box. Null when it is left out of it. */
    public String getGroup() {
        return group;
    }

    public String getTooltipKey() {
        return "dashboard.info_text.tag." + id.replace(':', '.');
    }

    /** The current value, worked out again once its refresh comes up. */
    Object getValue(int tick) {
        if (!isKept || tick - keptAt >= refreshTicks || tick < keptAt) {
            kept = readValue();
            keptAt = tick;
            isKept = true;
        }
        return kept;
    }

    /** Null when it fails, so one broken tag only shows {?} instead of crashing the HUD. */
    private Object readValue() {
        try {
            return value.get();
        } catch (RuntimeException e) {
            return null;
        }
    }
}
