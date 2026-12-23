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
    MSPT("mspt", "server", 0.1, Access.DEBUG, false, player -> getMspt(player.mcServer.tickTimeArray)),
    DIMENSION_TPS("dimension_tps", "server", 0.1, Access.DEBUG, false,
        player -> getTps(player.mcServer.worldTickTimes.get(player.dimension))),
    DIMENSION_MSPT("dimension_mspt", "server", 0.1, Access.DEBUG, false,
        player -> getMspt(player.mcServer.worldTickTimes.get(player.dimension))),
    SERVER_CHUNKS("server_chunks", "server", 1, Access.DEBUG, false,
        player -> player.getServerForPlayer().theChunkProviderServer.getLoadedChunkCount()),
    SERVER_ENTITIES("server_entities", "server", 1, Access.DEBUG, false,
        player -> player.worldObj.loadedEntityList.size()),
    SERVER_TILE_ENTITIES("server_tile_entities", "server", 1, Access.DEBUG, false,
        player -> player.worldObj.loadedTileEntityList.size()),
    SERVER_MEMORY_USED("server_memory_used", "server", 1, Access.DEBUG, false, player -> getMemoryUsed()),
    SERVER_MEMORY_MAX("server_memory_max", "server", 1, Access.DEBUG, false, player -> getMemoryMax()),
    SERVER_UPTIME("server_uptime", "server", 1, Access.DEBUG, false, player -> getUptime()),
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
    private static final long BYTES_PER_MB = 1024 * 1024;

    private static long startedAt = System.currentTimeMillis();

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

    /** For {server_uptime}. In singleplayer, when your world opened. */
    public static void onServerStarted() {
        startedAt = System.currentTimeMillis();
    }

    /** From the time the last ticks took, in nanoseconds. */
    private static double getTps(long[] tickTimes) {
        double millis = getAverageMillis(tickTimes);
        return roundToHundredths(millis > 0 ? Math.min(MAX_TPS, 1000 / millis) : MAX_TPS);
    }

    private static double getMspt(long[] tickTimes) {
        return roundToHundredths(getAverageMillis(tickTimes));
    }

    private static double getAverageMillis(long[] tickTimes) {
        double total = 0;
        for (long time : tickTimes) {
            total += time;
        }
        return total / tickTimes.length / NANOS_PER_MILLI;
    }

    private static double roundToHundredths(double value) {
        return Math.round(value * 100) / 100.0;
    }

    private static long getMemoryUsed() {
        Runtime runtime = Runtime.getRuntime();
        return (runtime.totalMemory() - runtime.freeMemory()) / BYTES_PER_MB;
    }

    private static long getMemoryMax() {
        return Runtime.getRuntime()
            .maxMemory() / BYTES_PER_MB;
    }

    /** In seconds. */
    private static long getUptime() {
        return (System.currentTimeMillis() - startedAt) / 1000;
    }

    /** The world tick when the ticks left run out. The client's world counts the same ticks. */
    private static Long getEndTick(EntityPlayerMP player, ToIntFunction<WorldInfo> ticksLeft) {
        if (player.worldObj.provider.hasNoSky) {
            return null;
        }
        return player.worldObj.getTotalWorldTime() + ticksLeft.applyAsInt(player.worldObj.getWorldInfo());
    }
}
