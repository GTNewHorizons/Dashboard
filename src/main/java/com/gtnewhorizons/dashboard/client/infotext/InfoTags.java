package com.gtnewhorizons.dashboard.client.infotext;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

import net.minecraft.client.Minecraft;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * Every tag lines can use, by id like minecraft:x. A tag can also be written by its name alone, like x, while no other
 * tag has that name.
 */
@SideOnly(Side.CLIENT)
public final class InfoTags {

    private static final Map<String, InfoTag> BY_ID = new LinkedHashMap<>();
    private static final Map<String, List<InfoTag>> BY_NAME = new HashMap<>();

    private InfoTags() {}

    /** The id is prefix:name. The value is worked out again every refreshTicks game ticks. Mods use the API's copy. */
    public static void register(String id, String group, int refreshTicks, Supplier<Object> value) {
        int colon = id.indexOf(':');
        if (colon <= 0 || colon == id.length() - 1) {
            throw new IllegalArgumentException("Info Text tag id " + id + " must be like modid:name");
        }
        if (refreshTicks < 1) {
            throw new IllegalArgumentException("Info Text tag " + id + " needs a refresh of at least 1 tick");
        }
        if (BY_ID.containsKey(id)) {
            throw new IllegalArgumentException("Info Text tag " + id + " is already registered");
        }
        InfoTag tag = new InfoTag(id, group, refreshTicks, value);
        BY_ID.put(id, tag);
        BY_NAME.computeIfAbsent(tag.getName(), name -> new ArrayList<>())
            .add(tag);
    }

    public static boolean isRegistered(String id) {
        return BY_ID.containsKey(id);
    }

    /** In the order they were added. */
    public static Collection<InfoTag> getAll() {
        return Collections.unmodifiableCollection(BY_ID.values());
    }

    /** By its id, or by its name while no other tag has it. Null when there is no such tag. */
    static InfoTag find(String typed) {
        if (typed.indexOf(':') >= 0) {
            return BY_ID.get(typed);
        }
        List<InfoTag> named = BY_NAME.get(typed);
        return named != null && named.size() == 1 ? named.get(0) : null;
    }

    /** The shortest way to write it in a line, like {x}, or {minecraft:x} when another tag has the same name. */
    public static String getShortestTag(InfoTag tag) {
        boolean nameIsUnique = BY_NAME.get(tag.getName())
            .size() == 1;
        return "{" + (nameIsUnique ? tag.getName() : tag.getId()) + "}";
    }

    /** Counts the game ticks, for the refresh of each tag. */
    static int getTick() {
        return Minecraft.getMinecraft().ingameGUI.getUpdateCounter();
    }
}
