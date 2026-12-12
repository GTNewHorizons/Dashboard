package com.gtnewhorizons.dashboard.client.infotext;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Random;
import java.util.function.Function;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityClientPlayerMP;
import net.minecraft.client.gui.GuiPlayerInfo;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.StatCollector;
import net.minecraft.world.EnumSkyBlock;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.common.util.ForgeDirection;

import com.gtnewhorizon.gtnhlib.util.ClientUtil;
import com.gtnewhorizon.gtnhlib.util.DirectionUtil;

import cpw.mods.fml.common.registry.GameData;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Minecraft's own values, as minecraft: tags. */
@SideOnly(Side.CLIENT)
final class VanillaInfoTags {

    private static final int TICKS_PER_DAY = 24000;
    private static final int DAYS_PER_YEAR = 365;
    private static final int TICKS_PER_SECOND = 20;
    /** Minecraft's own numbers for slime chunks: 1 in 10 chunks, picked by this seed. */
    private static final long SLIME_SEED = 987234911L;
    private static final int SLIME_CHANCE = 10;
    private static final float SNOW_TEMPERATURE = 0.15F;
    private static final DateTimeFormatter REAL_TIME = DateTimeFormatter.ofPattern("HH:mm");

    private VanillaInfoTags() {}

    static void register() {
        player("x", "position", 1, player -> MathHelper.floor_double(player.posX));
        player("y", "position", 1, player -> MathHelper.floor_double(player.boundingBox.minY));
        player("z", "position", 1, player -> MathHelper.floor_double(player.posZ));
        player("chunk_x", "position", 1, player -> MathHelper.floor_double(player.posX) >> 4);
        player("chunk_z", "position", 1, player -> MathHelper.floor_double(player.posZ) >> 4);
        player("exact_x", "position", 1, player -> player.posX);
        player("exact_y", "position", 1, player -> player.boundingBox.minY);
        player("exact_z", "position", 1, player -> player.posZ);
        player("in_chunk_x", "position", 1, player -> MathHelper.floor_double(player.posX) & 15);
        player("in_chunk_z", "position", 1, player -> MathHelper.floor_double(player.posZ) & 15);
        player("yaw", "position", 1, player -> MathHelper.wrapAngleTo180_float(player.rotationYaw));
        player("pitch", "position", 1, player -> player.rotationPitch);
        // GTNHLib counts 0 as north, a player's 0 is south
        player(
            "facing",
            "position",
            1,
            player -> DirectionUtil.yawToDirection(player.rotationYaw + 180)
                .name()
                .toLowerCase(Locale.ROOT));
        player("speed", "position", 2, VanillaInfoTags::getSpeed);

        player("biome", "world", 10, player -> getBiome(player).biomeName);
        player("biome_id", "world", 10, player -> getBiome(player).biomeID);
        player("dimension", "world", 20, player -> player.worldObj.provider.getDimensionName());
        player("dimension_id", "world", 20, player -> player.worldObj.provider.dimensionId);
        player(
            "difficulty",
            "world",
            20,
            player -> player.worldObj.difficultySetting.name()
                .toLowerCase(Locale.ROOT));
        player("light", "world", 5, player -> getLightAtFeet(player, EnumSkyBlock.Block));
        player("sky_light", "world", 5, player -> getLightAtFeet(player, EnumSkyBlock.Sky));
        player("look_light", "world", 5, player -> getLookLight(player, EnumSkyBlock.Block));
        player("look_sky_light", "world", 5, player -> getLookLight(player, EnumSkyBlock.Sky));
        player(
            "weather",
            "world",
            20,
            player -> player.worldObj.isThundering() ? "thunder" : player.worldObj.isRaining() ? "rain" : "clear");
        player("moon_phase", "world", 20, player -> player.worldObj.getMoonPhase());
        player(
            "moon_name",
            "world",
            20,
            player -> StatCollector.translateToLocal("dashboard.info_text.moon." + player.worldObj.getMoonPhase()));
        player("temperature", "world", 10, VanillaInfoTags::getTemperature);
        player("rainfall", "world", 10, player -> getBiome(player).rainfall);
        player("can_snow", "world", 10, VanillaInfoTags::canSnow);
        player("slime_chunk", "world", 20, VanillaInfoTags::isSlimeChunk);

        player("day", "time", 20, player -> player.worldObj.getWorldTime() / TICKS_PER_DAY);
        player("day_time", "time", 1, player -> player.worldObj.getWorldTime() % TICKS_PER_DAY);
        player("is_day", "time", 10, player -> player.worldObj.isDaytime());
        player("is_night", "time", 10, player -> !player.worldObj.isDaytime());
        player("year", "time", 20, player -> player.worldObj.getWorldTime() / TICKS_PER_DAY / DAYS_PER_YEAR + 1);
        player("time_24", "time", 10, player -> getTimeOfDay(player.worldObj.getWorldTime(), false));
        player("time_12", "time", 10, player -> getTimeOfDay(player.worldObj.getWorldTime(), true));
        InfoTags.register(
            "minecraft:real_time",
            "time",
            20,
            () -> LocalTime.now()
                .format(REAL_TIME));

        player("health", "player", 2, EntityLivingBase::getHealth);
        player("max_health", "player", 2, EntityLivingBase::getMaxHealth);
        player(
            "food",
            "player",
            2,
            player -> player.getFoodStats()
                .getFoodLevel());
        player(
            "saturation",
            "player",
            2,
            player -> player.getFoodStats()
                .getSaturationLevel());
        player("armor", "player", 5, EntityPlayer::getTotalArmorValue);
        player("xp_level", "player", 5, player -> player.experienceLevel);
        player("xp_total", "player", 5, player -> player.experienceTotal);
        player("gamemode", "player", 20, VanillaInfoTags::getGameMode);
        InfoTags.register("minecraft:fps", "player", 20, VanillaInfoTags::getFps);
        InfoTags.register(
            "minecraft:username",
            "player",
            200,
            () -> Minecraft.getMinecraft()
                .getSession()
                .getUsername());

        player("held_name", "held", 2, player -> {
            ItemStack held = player.getHeldItem();
            return held != null ? held.getDisplayName() : "";
        });
        player("held_id", "held", 2, VanillaInfoTags::getHeldId);
        player("held_durability", "held", 2, player -> {
            ItemStack held = player.getHeldItem();
            return held != null && held.isItemStackDamageable() ? held.getMaxDamage() - held.getItemDamage() : null;
        });
        player("held_max_durability", "held", 2, player -> {
            ItemStack held = player.getHeldItem();
            return held != null && held.isItemStackDamageable() ? held.getMaxDamage() : null;
        });

        player("ping", "server", 20, VanillaInfoTags::getPing);
        player("players", "server", 20, player -> player.sendQueue.playerInfoList.size());
        player("view_distance", "server", 100, player -> ClientUtil.getServerViewDistance());
    }

    /** Only known in a world, so null outside one. Without a group it works, but is left out of the Tags box. */
    static void player(String name, String group, int refreshTicks, Function<EntityClientPlayerMP, Object> value) {
        InfoTags.register("minecraft:" + name, group, refreshTicks, () -> {
            EntityClientPlayerMP player = Minecraft.getMinecraft().thePlayer;
            return player != null ? value.apply(player) : null;
        });
    }

    private static String getTimeOfDay(long worldTime, boolean twelveHours) {
        int ticks = (int) (worldTime % TICKS_PER_DAY);
        int hours = (ticks / 1000 + 6) % 24;
        int minutes = ticks % 1000 * 60 / 1000;
        if (!twelveHours) {
            return String.format("%02d:%02d", hours, minutes);
        }
        int shownHours = hours % 12 == 0 ? 12 : hours % 12;
        return String.format("%02d:%02d %s", shownHours, minutes, hours < 12 ? "AM" : "PM");
    }

    private static BiomeGenBase getBiome(EntityClientPlayerMP player) {
        return player.worldObj
            .getBiomeGenForCoords(MathHelper.floor_double(player.posX), MathHelper.floor_double(player.posZ));
    }

    private static float getTemperature(EntityClientPlayerMP player) {
        return getBiome(player).getFloatTemperature(
            MathHelper.floor_double(player.posX),
            MathHelper.floor_double(player.boundingBox.minY),
            MathHelper.floor_double(player.posZ));
    }

    /** Like Minecraft's rain drawing: the biome has rain or snow, and it is cold enough for snow. */
    private static boolean canSnow(EntityClientPlayerMP player) {
        BiomeGenBase biome = getBiome(player);
        return (biome.getEnableSnow() || biome.canSpawnLightningBolt()) && getTemperature(player) < SNOW_TEMPERATURE;
    }

    private static int getLightAtFeet(EntityClientPlayerMP player, EnumSkyBlock type) {
        return player.worldObj.getSavedLightValue(
            type,
            MathHelper.floor_double(player.posX),
            MathHelper.floor_double(player.boundingBox.minY),
            MathHelper.floor_double(player.posZ));
    }

    /**
     * In the space next to the side you look at, since a solid block's own light is always 0. Null while not looking
     * at a block.
     */
    private static Object getLookLight(EntityClientPlayerMP player, EnumSkyBlock type) {
        MovingObjectPosition look = Minecraft.getMinecraft().objectMouseOver;
        if (look == null || look.typeOfHit != MovingObjectPosition.MovingObjectType.BLOCK) {
            return null;
        }
        ForgeDirection side = ForgeDirection.getOrientation(look.sideHit);
        return player.worldObj.getSavedLightValue(
            type,
            look.blockX + side.offsetX,
            look.blockY + side.offsetY,
            look.blockZ + side.offsetZ);
    }

    /**
     * Written like an icon wants it, like minecraft:wool:14. The meta is only added for items with variants, since for
     * tools it is their damage.
     */
    private static String getHeldId(EntityClientPlayerMP player) {
        ItemStack held = player.getHeldItem();
        if (held == null) {
            return "";
        }
        String id = GameData.getItemRegistry()
            .getNameForObject(held.getItem());
        return held.getHasSubtypes() ? id + ":" + held.getItemDamage() : id;
    }

    /**
     * Like Minecraft's Chunk.getRandomWithSeed, its int maths overflowing the same way. Only in singleplayer, where the
     * seed is known, so null on servers.
     */
    private static Boolean isSlimeChunk(EntityClientPlayerMP player) {
        IntegratedServer server = Minecraft.getMinecraft()
            .getIntegratedServer();
        if (server == null || server.worldServers == null || server.worldServers.length == 0) {
            return null;
        }
        long seed = server.worldServers[0].getSeed();
        int x = MathHelper.floor_double(player.posX) >> 4;
        int z = MathHelper.floor_double(player.posZ) >> 4;
        Random random = new Random(
            seed + (long) (x * x * 4987142) + (long) (x * 5947611) + (long) (z * z) * 4392871L + (long) (z * 389711)
                ^ SLIME_SEED);
        return random.nextInt(SLIME_CHANCE) == 0;
    }

    /** Blocks per second, from how far you moved in the last tick. */
    private static double getSpeed(EntityClientPlayerMP player) {
        double x = player.posX - player.prevPosX;
        double y = player.posY - player.prevPosY;
        double z = player.posZ - player.prevPosZ;
        return Math.sqrt(x * x + y * y + z * z) * TICKS_PER_SECOND;
    }

    /** Minecraft keeps the game mode private, but each mode sets what the player can do. */
    private static String getGameMode(EntityClientPlayerMP player) {
        if (Minecraft.getMinecraft().playerController.isInCreativeMode()) {
            return "creative";
        }
        return player.capabilities.allowEdit ? "survival" : "adventure";
    }

    /** From the Tab list, null while you are not on it yet. */
    private static Object getPing(EntityClientPlayerMP player) {
        String name = player.getCommandSenderName();
        for (GuiPlayerInfo info : player.sendQueue.playerInfoList) {
            if (info.name.equals(name)) {
                return info.responseTime;
            }
        }
        return null;
    }

    /** Minecraft keeps the number private, but also writes it at the start of its debug text, like "60 fps, ...". */
    private static Object getFps() {
        String debug = Minecraft.getMinecraft().debug;
        int end = debug != null ? debug.indexOf(' ') : -1;
        return end > 0 ? Integer.parseInt(debug.substring(0, end)) : null;
    }
}
