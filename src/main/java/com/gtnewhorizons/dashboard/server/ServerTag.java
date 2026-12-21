package com.gtnewhorizons.dashboard.server;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.function.ToIntFunction;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.world.storage.WorldInfo;

/** A value only the server knows. Both sides list the same ones, so the client can ask for them by name. */
public enum ServerTag {

    TPS("tps", "server", 0.1, Access.DEBUG, false, player -> getTps(player.mcServer.tickTimeArray)),
    SEED("seed", "world", 0, Access.SEED, false, player -> Long.toString(player.worldObj.getSeed())),
    RAIN_TIME("rain_time", "world", 20, Access.ANYONE, true, player -> getEndTick(player, WorldInfo::getRainTime)),
    THUNDER_TIME("thunder_time", "world", 20, Access.ANYONE, true,
        player -> getEndTick(player, WorldInfo::getThunderTime));

    /** Who may get a tag. The server config decides for debug tags and the seed. */
    enum Access {
        ANYONE,
        DEBUG,
        SEED
    }

    private static final Map<String, ServerTag> BY_NAME = new HashMap<>();
    private static final double MAX_TPS = 20;
    private static final double NANOS_PER_MILLI = 1_000_000;

    static {
        for (ServerTag tag : values()) {
            BY_NAME.put(tag.name, tag);
        }
    }

    private final String name;
    private final String group;
    private final double minChange;
    private final Access access;
    private final boolean countdown;
    private final Function<EntityPlayerMP, Object> value;

    ServerTag(String name, String group, double minChange, Access access, boolean countdown,
        Function<EntityPlayerMP, Object> value) {
        this.name = name;
        this.group = group;
        this.minChange = minChange;
        this.access = access;
        this.countdown = countdown;
        this.value = value;
    }

    public String getName() {
        return name;
    }

    /** Where the Tags box lists it. */
    public String getGroup() {
        return group;
    }

    /**
     * Sent as the world tick it ends at, which stays the same while it counts down, so it is only sent again when
     * something like /weather changes it. The client works out the seconds left.
     */
    public boolean isCountdown() {
        return countdown;
    }

    Access getAccess() {
        return access;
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

    /** The world tick when the ticks left run out. The client's world counts the same ticks. */
    private static long getEndTick(EntityPlayerMP player, ToIntFunction<WorldInfo> ticksLeft) {
        return player.worldObj.getTotalWorldTime() + ticksLeft.applyAsInt(player.worldObj.getWorldInfo());
    }
}
