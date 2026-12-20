package com.gtnewhorizons.dashboard.server;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;

import net.minecraft.entity.player.EntityPlayerMP;

/** A value only the server knows. Both sides list the same ones, so the client can ask for them by name. */
public enum ServerTag {

    TPS("tps", 0.1, true, player -> getTps(player.mcServer.tickTimeArray));

    private static final Map<String, ServerTag> BY_NAME = new HashMap<>();
    private static final double MAX_TPS = 20;
    private static final double NANOS_PER_MILLI = 1_000_000;

    static {
        for (ServerTag tag : values()) {
            BY_NAME.put(tag.name, tag);
        }
    }

    private final String name;
    private final double minChange;
    private final boolean debug;
    private final Function<EntityPlayerMP, Object> value;

    ServerTag(String name, double minChange, boolean debug, Function<EntityPlayerMP, Object> value) {
        this.name = name;
        this.minChange = minChange;
        this.debug = debug;
        this.value = value;
    }

    public String getName() {
        return name;
    }

    boolean isDebug() {
        return debug;
    }

    /** Null when it fails, so one broken tag only shows {?}. */
    Object read(EntityPlayerMP player) {
        try {
            return value.apply(player);
        } catch (RuntimeException e) {
            return null;
        }
    }

    /** Numbers only count once they moved by at least its smallest change, so small wobbles are not sent. */
    boolean hasChanged(Object sent, Object now) {
        if (sent instanceof Number && now instanceof Number) {
            return Math.abs(((Number) now).doubleValue() - ((Number) sent).doubleValue()) >= minChange;
        }
        return !Objects.equals(sent, now);
    }

    /** Null when there is no such tag, like one from a newer Dashboard. */
    static ServerTag find(String name) {
        return BY_NAME.get(name);
    }

    /** From the time the last ticks took, in nanoseconds. */
    private static double getTps(long[] tickTimes) {
        double total = 0;
        for (long time : tickTimes) {
            total += time;
        }
        double millis = total / tickTimes.length / NANOS_PER_MILLI;
        double tps = millis > 0 ? Math.min(MAX_TPS, 1000 / millis) : MAX_TPS;
        return Math.round(tps * 100) / 100.0;
    }
}
