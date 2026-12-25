package com.gtnewhorizons.dashboard.client.infotext;

import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.function.Function;

import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityClientPlayerMP;
import net.minecraft.client.gui.GuiPlayerInfo;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.resources.ResourcePackRepository;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.passive.EntityHorse;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumAction;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.StatCollector;
import net.minecraft.util.Vec3;
import net.minecraft.world.EnumSkyBlock;
import net.minecraft.world.World;
import net.minecraft.world.WorldSettings.GameType;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.common.util.ForgeDirection;

import org.apache.commons.lang3.text.WordUtils;

import com.gtnewhorizon.gtnhlib.eventbus.EventBusSubscriber;
import com.gtnewhorizon.gtnhlib.util.ClientUtil;
import com.gtnewhorizon.gtnhlib.util.DirectionUtil;
import com.gtnewhorizons.dashboard.api.InfoTagRegistry;
import com.gtnewhorizons.dashboard.compat.AppleCoreCompat;
import com.gtnewhorizons.dashboard.compat.Mods;
import com.gtnewhorizons.dashboard.mixins.early.PlayerControllerMPAccessor;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.network.FMLNetworkEvent;
import cpw.mods.fml.common.registry.GameData;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Minecraft's own values, as minecraft: tags. */
@SideOnly(Side.CLIENT)
@EventBusSubscriber(side = Side.CLIENT)
public final class VanillaInfoTags {

    private static final int TICKS_PER_DAY = 24000;
    private static final int TICKS_PER_HOUR = 1000;
    private static final int DAYS_PER_YEAR = 365;
    private static final int TICKS_PER_SECOND = 20;
    /** Minecraft's own numbers for slime chunks: 1 in 10 chunks, picked by this seed. */
    private static final long SLIME_SEED = 987234911L;
    private static final int SLIME_CHANCE = 10;
    private static final float SNOW_TEMPERATURE = 0.15F;
    private static final int MAX_LIGHT = 15;
    private static final int FULL_AIR = 300;
    private static final int AIR_BUBBLES = 10;
    /** What Minecraft's push and ground friction make of a speed of 1, in blocks per tick. */
    private static final double BLOCKS_PER_SPEED = 0.98 / (1 - 0.546);
    private static final String[] ARMOR_SLOTS = { "boots", "leggings", "chestplate", "helmet" };
    /** From a player's yaw 0, which looks south, turning right. */
    private static final String[] FINE_DIRECTIONS = { "south", "south_west", "west", "north_west", "north",
        "north_east", "east", "south_east" };
    private static final DateTimeFormatter REAL_TIME = DateTimeFormatter.ofPattern("HH:mm");
    private static final DateTimeFormatter REAL_TIME_12 = DateTimeFormatter.ofPattern("hh:mm a", Locale.ENGLISH);
    private static final DateTimeFormatter REAL_DATE = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final long BYTES_PER_MB = 1024 * 1024;

    private static long joinedAt = System.currentTimeMillis();
    private static ItemStack lookedBlock;
    private static int lookedBlockTick = -1;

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
        player("eye_y", "position", 1, player -> player.posY);
        player("in_chunk_x", "position", 1, player -> MathHelper.floor_double(player.posX) & 15);
        player("in_chunk_z", "position", 1, player -> MathHelper.floor_double(player.posZ) & 15);
        player("yaw", "position", 1, player -> MathHelper.wrapAngleTo180_float(player.rotationYaw));
        player("pitch", "position", 1, player -> player.rotationPitch);
        player("facing", "position", 1, VanillaInfoTags::getFacing);
        player("fine_facing", "position", 1, VanillaInfoTags::getFineFacing);
        player("facing_name", "position", 1, player -> translate("direction." + getFacing(player)));
        player("fine_facing_name", "position", 1, player -> translate("direction." + getFineFacing(player)));
        player("facing_short", "position", 1, player -> translate("direction.short." + getFacing(player)));
        player("fine_facing_short", "position", 1, player -> translate("direction.short." + getFineFacing(player)));
        player("compass", "position", 1, VanillaInfoTags::getCompass);
        player("speed", "position", 2, VanillaInfoTags::getSpeed);
        player(
            "horizontal_speed",
            "position",
            2,
            player -> perSecond(Math.hypot(getMovedX(player), getMovedZ(player))));
        player("speed_x", "position", 2, player -> perSecond(Math.abs(getMovedX(player))));
        player("speed_y", "position", 2, player -> perSecond(Math.abs(player.posY - player.prevPosY)));
        player("speed_z", "position", 2, player -> perSecond(Math.abs(getMovedZ(player))));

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
        player("difficulty_id", "world", 20, player -> player.worldObj.difficultySetting.getDifficultyId());
        player(
            "hardcore",
            "world",
            20,
            player -> player.worldObj.getWorldInfo()
                .isHardcoreModeEnabled());
        player("light", "world", 5, player -> getLight(player, EnumSkyBlock.Block, false));
        player("sky_light", "world", 5, player -> getLight(player, EnumSkyBlock.Sky, false));
        player("sun_light", "world", 5, player -> getSunLight(player, false));
        player("total_light", "world", 5, player -> getTotalLight(player, false));
        player("head_light", "world", 5, player -> getLight(player, EnumSkyBlock.Block, true));
        player("head_sun_light", "world", 5, player -> getSunLight(player, true));
        player("head_total_light", "world", 5, player -> getTotalLight(player, true));
        player(
            "weather",
            "world",
            20,
            player -> player.worldObj.isThundering() ? "thunder" : player.worldObj.isRaining() ? "rain" : "clear");
        player(
            "raining",
            "world",
            10,
            player -> player.worldObj.isRaining() && hasDownfall(getBiome(player)) && !canSnow(player));
        player("snowing", "world", 10, player -> player.worldObj.isRaining() && canSnow(player));
        player("thundering", "world", 10, player -> player.worldObj.isThundering() && hasDownfall(getBiome(player)));
        player("moon_phase", "world", 20, player -> player.worldObj.getMoonPhase());
        player("moon_name", "world", 20, player -> translate("moon." + player.worldObj.getMoonPhase()));
        player("temperature", "world", 10, VanillaInfoTags::getTemperature);
        player("biome_temperature", "world", 10, player -> getBiome(player).temperature);
        player("rainfall", "world", 10, player -> getBiome(player).rainfall);
        player("can_snow", "world", 10, VanillaInfoTags::canSnow);
        player("slime_chunk", "world", 20, VanillaInfoTags::isSlimeChunk);

        player("look_block", "look", 2, player -> {
            ItemStack block = getLookedBlock(player);
            return block != null ? block.getDisplayName() : "";
        });
        player("look_block_id", "look", 2, player -> getItemId(getLookedBlock(player)));
        player("look_distance", "look", 2, VanillaInfoTags::getLookDistance);
        player("look_light", "look", 5, player -> getLookLight(player, EnumSkyBlock.Block));
        player("look_sky_light", "look", 5, player -> getLookLight(player, EnumSkyBlock.Sky));
        player("look_name", "look", 2, VanillaInfoTags::getLookName);
        player("look_id", "look", 2, VanillaInfoTags::getLookId);
        player("look_number_id", "look", 2, player -> {
            Entity entity = getLookedEntity();
            return entity != null ? entity.getEntityId()
                : getAtLook(player, (world, x, y, z) -> Block.getIdFromBlock(world.getBlock(x, y, z)));
        });
        player("look_meta", "look", 2, player -> getAtLook(player, World::getBlockMetadata));
        player("look_power", "look", 2, player -> getAtLook(player, World::getStrongestIndirectPower));
        player("look_strong_power", "look", 2, player -> getAtLook(player, World::getBlockPowerInput));
        player("look_power_out", "look", 2, player -> getAtLook(player, VanillaInfoTags::getStrongPowerOut));

        player("day", "time", 20, player -> player.worldObj.getWorldTime() / TICKS_PER_DAY);
        player("day_time", "time", 1, player -> player.worldObj.getWorldTime() % TICKS_PER_DAY);
        player("is_day", "time", 10, player -> player.worldObj.isDaytime());
        player("is_night", "time", 10, player -> !player.worldObj.isDaytime());
        player("year", "time", 20, player -> player.worldObj.getWorldTime() / TICKS_PER_DAY / DAYS_PER_YEAR + 1);
        player("time_24", "time", 10, player -> getTimeOfDay(player.worldObj.getWorldTime(), false));
        player("time_12", "time", 10, player -> getTimeOfDay(player.worldObj.getWorldTime(), true));
        player("hour", "time", 10, player -> getHour(player.worldObj.getWorldTime()));
        player("minute", "time", 10, player -> getMinute(player.worldObj.getWorldTime()));
        player("world_age", "time", 20, player -> player.worldObj.getTotalWorldTime() / TICKS_PER_SECOND);
        InfoTagRegistry.register(
            "minecraft:real_time",
            "time",
            20,
            () -> LocalTime.now()
                .format(REAL_TIME));
        InfoTagRegistry.register(
            "minecraft:real_time_12",
            "time",
            20,
            () -> LocalTime.now()
                .format(REAL_TIME_12));
        InfoTagRegistry.register(
            "minecraft:real_date",
            "time",
            100,
            () -> LocalDate.now()
                .format(REAL_DATE));
        InfoTagRegistry.register(
            "minecraft:real_day_of_week",
            "time",
            100,
            () -> LocalDate.now()
                .getDayOfWeek()
                .getDisplayName(TextStyle.FULL, Locale.ENGLISH));
        player("play_time", "time", 20, player -> getPlayTime());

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
        // Minecraft keeps it on the server, only AppleCore sends it
        player(
            "exhaustion",
            "player",
            2,
            player -> Mods.APPLECORE.isModLoaded() ? AppleCoreCompat.getExhaustion(player) : null);
        player("absorption", "player", 2, EntityLivingBase::getAbsorptionAmount);
        player("air", "player", 2, VanillaInfoTags::getAirBubbles);
        player("air_ticks", "player", 2, EntityPlayer::getAir);
        player("armor", "player", 5, EntityPlayer::getTotalArmorValue);
        player("xp_level", "player", 5, player -> player.experienceLevel);
        player("xp_total", "player", 5, player -> player.experienceTotal);
        player("xp_progress", "player", 5, player -> player.experience);
        player("xp_this_level", "player", 5, VanillaInfoTags::getXpThisLevel);
        player("xp_until_next", "player", 5, player -> player.xpBarCap() - getXpThisLevel(player));
        player("xp_cap", "player", 5, EntityPlayer::xpBarCap);
        player("score", "player", 5, EntityPlayer::getScore);
        player("alive", "player", 2, EntityLivingBase::isEntityAlive);
        player("burning", "player", 2, EntityPlayer::isBurning);
        player("wet", "player", 2, EntityPlayer::isWet);
        player("eating", "player", 2, VanillaInfoTags::isEating);
        player("invisible", "player", 2, EntityPlayer::isInvisible);
        player("invulnerable", "player", 5, player -> player.capabilities.disableDamage);
        player("gamemode", "player", 20, player -> WordUtils.capitalize(getGameMode().getName()));
        player("gamemode_id", "player", 20, player -> getGameMode().getID());
        InfoTagRegistry.register(
            "minecraft:username",
            "player",
            200,
            () -> Minecraft.getMinecraft()
                .getSession()
                .getUsername());

        player("sneaking", "movement", 1, EntityPlayer::isSneaking);
        player("sprinting", "movement", 1, EntityPlayer::isSprinting);
        player("flying", "movement", 1, player -> player.capabilities.isFlying);
        player("on_ground", "movement", 1, player -> player.onGround);
        player("in_water", "movement", 1, EntityPlayer::isInWater);
        player("riding", "movement", 1, EntityPlayer::isRiding);
        player(
            "mount_name",
            "movement",
            5,
            player -> player.ridingEntity != null ? player.ridingEntity.getCommandSenderName() : "");
        player("mount_health", "movement", 2, player -> {
            EntityLivingBase mount = getLivingMount(player);
            return mount != null ? mount.getHealth() : 0;
        });
        player("mount_max_health", "movement", 2, player -> {
            EntityLivingBase mount = getLivingMount(player);
            return mount != null ? mount.getMaxHealth() : 0;
        });
        player("riding_horse", "movement", 2, player -> player.ridingEntity instanceof EntityHorse);
        player("mount_speed", "movement", 5, VanillaInfoTags::getHorseSpeed);
        player("mount_jump", "movement", 5, VanillaInfoTags::getHorseJump);

        item("held", "held", 2, EntityPlayer::getHeldItem);
        player("held_count", "held", 2, player -> {
            ItemStack held = player.getHeldItem();
            return held != null ? held.stackSize : 0;
        });
        player("held_total", "held", 5, VanillaInfoTags::getHeldTotal);

        for (int i = ARMOR_SLOTS.length - 1; i >= 0; i--) {
            int slot = i;
            item(ARMOR_SLOTS[slot], "armor", 5, player -> player.inventory.armorInventory[slot]);
        }

        player("free_slots", "inventory", 5, VanillaInfoTags::getFreeSlots);
        player("hotbar_slot", "inventory", 1, player -> player.inventory.currentItem + 1);

        InfoTagRegistry.register("minecraft:fps", "debug", 20, () -> getDebugNumber(0));
        InfoTagRegistry.register("minecraft:chunk_updates", "debug", 20, () -> getDebugNumber(1));
        InfoTagRegistry.register("minecraft:memory_used", "debug", 20, () -> {
            Runtime runtime = Runtime.getRuntime();
            return (runtime.totalMemory() - runtime.freeMemory()) / BYTES_PER_MB;
        });
        InfoTagRegistry.register(
            "minecraft:memory_max",
            "debug",
            200,
            () -> Runtime.getRuntime()
                .maxMemory() / BYTES_PER_MB);
        InfoTagRegistry.register(
            "minecraft:memory_allocated",
            "debug",
            20,
            () -> Runtime.getRuntime()
                .totalMemory() / BYTES_PER_MB);
        InfoTagRegistry.register("minecraft:resource_pack", "debug", 100, VanillaInfoTags::getResourcePack);
        player("entities", "debug", 20, player -> player.worldObj.loadedEntityList.size());
        InfoTagRegistry.register("minecraft:entities_rendered", "debug", 20, VanillaInfoTags::getRenderedEntities);
        player(
            "loaded_chunks",
            "debug",
            20,
            player -> player.worldObj.getChunkProvider()
                .getLoadedChunkCount());

        player("server_name", "server", 100, VanillaInfoTags::getServerName);
        player("server_address", "server", 100, player -> {
            ServerData server = getServer();
            return server != null ? server.serverIP : "";
        });
        player("server_ip", "server", 100, player -> {
            InetSocketAddress server = getConnectedAddress(player);
            return server != null && server.getAddress() != null ? server.getAddress()
                .getHostAddress() : "";
        });
        player("server_port", "server", 100, player -> {
            InetSocketAddress server = getConnectedAddress(player);
            return server != null ? server.getPort() : "";
        });
        player("ping", "server", 20, VanillaInfoTags::getPing);
        player("players", "server", 20, player -> player.sendQueue.playerInfoList.size());
        player("view_distance", "server", 100, player -> ClientUtil.getServerViewDistance());
    }

    /** Only known in a world, so null outside one. Without a group it works, but is left out of the Tags box. */
    static void player(String name, String group, int refreshTicks, Function<EntityClientPlayerMP, Object> value) {
        InfoTagRegistry.registerPlayer("minecraft:" + name, group, refreshTicks, value);
    }

    /** The tags every item has, starting with its name, like held_id. */
    private static void item(String name, String group, int refreshTicks,
        Function<EntityClientPlayerMP, ItemStack> item) {
        player(name + "_name", group, refreshTicks, player -> {
            ItemStack stack = item.apply(player);
            return stack != null ? stack.getDisplayName() : "";
        });
        player(name + "_id", group, refreshTicks, player -> getItemId(item.apply(player)));
        player(name + "_number_id", group, refreshTicks, player -> {
            ItemStack stack = item.apply(player);
            return stack != null ? Item.getIdFromItem(stack.getItem()) : 0;
        });
        player(name + "_meta", group, refreshTicks, player -> {
            ItemStack stack = item.apply(player);
            return stack != null ? stack.getItemDamage() : 0;
        });
        player(name + "_durability", group, refreshTicks, player -> getDurability(item.apply(player)));
        player(name + "_max_durability", group, refreshTicks, player -> getMaxDurability(item.apply(player)));
    }

    private static String getTimeOfDay(long worldTime, boolean twelveHours) {
        int hours = getHour(worldTime);
        int minutes = getMinute(worldTime);
        if (!twelveHours) {
            return String.format("%02d:%02d", hours, minutes);
        }
        int shownHours = hours % 12 == 0 ? 12 : hours % 12;
        return String.format("%02d:%02d %s", shownHours, minutes, hours < 12 ? "AM" : "PM");
    }

    /** 0 to 23. Minecraft's day starts at 6 in the morning. */
    private static int getHour(long worldTime) {
        return (int) (worldTime % TICKS_PER_DAY / TICKS_PER_HOUR + 6) % 24;
    }

    private static int getMinute(long worldTime) {
        return (int) (worldTime % TICKS_PER_HOUR * 60 / TICKS_PER_HOUR);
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

    /** Rain or snow falls there at all, unlike in deserts. */
    private static boolean hasDownfall(BiomeGenBase biome) {
        return biome.getEnableSnow() || biome.canSpawnLightningBolt();
    }

    /** Like Minecraft's rain drawing: the biome has rain or snow, and it is cold enough for snow. */
    private static boolean canSnow(EntityClientPlayerMP player) {
        return hasDownfall(getBiome(player)) && getTemperature(player) < SNOW_TEMPERATURE;
    }

    /** At your feet, or at your eyes, which is where the player's position is on the client. */
    private static int getLight(EntityClientPlayerMP player, EnumSkyBlock type, boolean atHead) {
        return player.worldObj.getSavedLightValue(
            type,
            MathHelper.floor_double(player.posX),
            MathHelper.floor_double(atHead ? player.posY : player.boundingBox.minY),
            MathHelper.floor_double(player.posZ));
    }

    /** Sky light as it is right now, darker at night and in rain. */
    private static int getSunLight(EntityClientPlayerMP player, boolean atHead) {
        return MathHelper
            .clamp_int(getLight(player, EnumSkyBlock.Sky, atHead) - player.worldObj.skylightSubtracted, 0, MAX_LIGHT);
    }

    /** The brighter of block light and sun light, like Minecraft uses for mob spawning. */
    private static int getTotalLight(EntityClientPlayerMP player, boolean atHead) {
        return Math.max(getLight(player, EnumSkyBlock.Block, atHead), getSunLight(player, atHead));
    }

    /**
     * In the space next to the side you look at, since a solid block's own light is always 0. Null while not looking
     * at a block.
     */
    private static Object getLookLight(EntityClientPlayerMP player, EnumSkyBlock type) {
        MovingObjectPosition look = getLook();
        if (look == null) {
            return null;
        }
        ForgeDirection side = ForgeDirection.getOrientation(look.sideHit);
        return player.worldObj.getSavedLightValue(
            type,
            look.blockX + side.offsetX,
            look.blockY + side.offsetY,
            look.blockZ + side.offsetZ);
    }

    /** The block you look at, null while looking at air or an entity. */
    private static MovingObjectPosition getLook() {
        MovingObjectPosition look = Minecraft.getMinecraft().objectMouseOver;
        return look != null && look.typeOfHit == MovingObjectPosition.MovingObjectType.BLOCK ? look : null;
    }

    /** The mob, player or other entity you look at, null while looking at a block or air. */
    private static Entity getLookedEntity() {
        MovingObjectPosition look = Minecraft.getMinecraft().objectMouseOver;
        return look != null ? look.entityHit : null;
    }

    private static String getLookName(EntityClientPlayerMP player) {
        Entity entity = getLookedEntity();
        if (entity != null) {
            return entity.getCommandSenderName();
        }
        ItemStack item = getLookedBlock(player);
        if (item != null) {
            return item.getDisplayName();
        }
        MovingObjectPosition look = getLook();
        return look != null ? player.worldObj.getBlock(look.blockX, look.blockY, look.blockZ)
            .getLocalizedName() : "";
    }

    /** The name it is registered with, like minecraft:stone or Zombie. Players have none. */
    private static String getLookId(EntityClientPlayerMP player) {
        Entity entity = getLookedEntity();
        MovingObjectPosition look = getLook();
        String id = null;
        if (entity != null) {
            id = EntityList.getEntityString(entity);
        } else if (look != null) {
            id = GameData.getBlockRegistry()
                .getNameForObject(player.worldObj.getBlock(look.blockX, look.blockY, look.blockZ));
        }
        return id != null ? id : "";
    }

    /** 0 while not looking at a block. */
    private static int getAtLook(EntityClientPlayerMP player, BlockNumber number) {
        MovingObjectPosition look = getLook();
        return look != null ? number.get(player.worldObj, look.blockX, look.blockY, look.blockZ) : 0;
    }

    /** What the block itself powers strongly, on its strongest side. */
    private static int getStrongPowerOut(World world, int x, int y, int z) {
        int power = 0;
        for (ForgeDirection side : ForgeDirection.VALID_DIRECTIONS) {
            power = Math.max(power, world.isBlockProvidingPowerTo(x, y, z, side.ordinal()));
        }
        return power;
    }

    /**
     * The block you look at as the item middle click would give, so mod blocks get their real name. Null while not
     * looking at a block, or when that block has no item. Found once per tick for all the tags and the icon.
     */
    static ItemStack getLookedBlock(EntityPlayer player) {
        int tick = InfoTags.getTick();
        if (lookedBlockTick != tick) {
            lookedBlock = findLookedBlock(player);
            lookedBlockTick = tick;
        }
        return lookedBlock;
    }

    private static ItemStack findLookedBlock(EntityPlayer player) {
        MovingObjectPosition look = getLook();
        if (look == null) {
            return null;
        }
        Block block = player.worldObj.getBlock(look.blockX, look.blockY, look.blockZ);
        try {
            ItemStack picked = block.getPickBlock(look, player.worldObj, look.blockX, look.blockY, look.blockZ, player);
            // A stack without an item would crash when drawn
            return picked != null && picked.getItem() != null ? picked : null;
        } catch (RuntimeException e) {
            // Some mods' blocks throw here, they still get a plain name
            Item item = Item.getItemFromBlock(block);
            return item != null ? new ItemStack(item) : null;
        }
    }

    /** From your eyes to the spot you look at, null while not looking at a block. */
    private static Object getLookDistance(EntityClientPlayerMP player) {
        MovingObjectPosition look = getLook();
        if (look == null) {
            return null;
        }
        return look.hitVec
            .distanceTo(Vec3.createVectorHelper(player.posX, player.posY + player.getEyeHeight(), player.posZ));
    }

    /**
     * Written like an icon wants it, like minecraft:wool:14. The meta is only added for items with variants, since for
     * tools it is their damage. Empty without an item.
     */
    private static String getItemId(ItemStack stack) {
        if (stack == null || stack.getItem() == null) {
            return "";
        }
        String id = GameData.getItemRegistry()
            .getNameForObject(stack.getItem());
        return stack.getHasSubtypes() ? id + ":" + stack.getItemDamage() : id;
    }

    /**
     * Like Minecraft's Chunk.getRandomWithSeed, its int maths overflowing the same way. Null on servers that do not
     * share their seed.
     */
    private static Boolean isSlimeChunk(EntityClientPlayerMP player) {
        Long seed = getSeed();
        if (seed == null) {
            return null;
        }
        int x = MathHelper.floor_double(player.posX) >> 4;
        int z = MathHelper.floor_double(player.posZ) >> 4;
        Random random = new Random(
            seed + (long) (x * x * 4987142) + (long) (x * 5947611) + (long) (z * z) * 4392871L + (long) (z * 389711)
                ^ SLIME_SEED);
        return random.nextInt(SLIME_CHANCE) == 0;
    }

    /** Your own world's in singleplayer, else what the server sent. */
    private static Long getSeed() {
        IntegratedServer server = Minecraft.getMinecraft()
            .getIntegratedServer();
        if (server != null && server.worldServers != null && server.worldServers.length > 0) {
            return server.worldServers[0].getSeed();
        }
        return ServerInfoTags.getSeed();
    }

    /** Blocks per second, from how far you moved in the last tick. */
    private static double getSpeed(EntityClientPlayerMP player) {
        double x = getMovedX(player);
        double y = player.posY - player.prevPosY;
        double z = getMovedZ(player);
        return perSecond(Math.sqrt(x * x + y * y + z * z));
    }

    private static double getMovedX(EntityClientPlayerMP player) {
        return player.posX - player.prevPosX;
    }

    private static double getMovedZ(EntityClientPlayerMP player) {
        return player.posZ - player.prevPosZ;
    }

    /** From blocks moved in the last tick. */
    private static double perSecond(double blocksPerTick) {
        return blocksPerTick * TICKS_PER_SECOND;
    }

    /** Facing direction. GTNHLib counts 0 as north, a player's 0 is south. */
    private static String getFacing(EntityClientPlayerMP player) {
        return DirectionUtil.yawToDirection(player.rotationYaw + 180)
            .name()
            .toLowerCase(Locale.ROOT);
    }

    /** Like {@link #getFacing}, with the four ways in between too, like north_west. */
    private static String getFineFacing(EntityClientPlayerMP player) {
        return FINE_DIRECTIONS[MathHelper.floor_double(player.rotationYaw * FINE_DIRECTIONS.length / 360 + 0.5)
            & (FINE_DIRECTIONS.length - 1)];
    }

    private static String getCompass(EntityClientPlayerMP player) {
        int halfDirections = FINE_DIRECTIONS.length * 2;
        int step = MathHelper.floor_double(player.rotationYaw * halfDirections / 360 + 0.5) & (halfDirections - 1);
        int direction = step / 2;
        String left = getShortDirection(direction - 1);
        String middle = getShortDirection(direction);
        String right = getShortDirection(direction + 1);
        if (step % 2 == 0) {
            return left + "   " + EnumChatFormatting.RED + middle + EnumChatFormatting.RESET + "   " + right;
        }
        return String.format("   %2s   %2s   ", middle, right);
    }

    private static String getShortDirection(int index) {
        return translate("direction.short." + FINE_DIRECTIONS[index & (FINE_DIRECTIONS.length - 1)]);
    }

    private static String translate(String key) {
        return StatCollector.translateToLocal("dashboard.info_text." + key);
    }

    /** Uses left, 0 for no item or one without durability. */
    private static int getDurability(ItemStack stack) {
        return stack != null && stack.isItemStackDamageable() ? stack.getMaxDamage() - stack.getItemDamage() : 0;
    }

    private static int getMaxDurability(ItemStack stack) {
        return stack != null && stack.isItemStackDamageable() ? stack.getMaxDamage() : 0;
    }

    /** What you ride when it has health, like a horse. Null on foot or in a minecart, the tags then give 0. */
    private static EntityLivingBase getLivingMount(EntityClientPlayerMP player) {
        return player.ridingEntity instanceof EntityLivingBase ? (EntityLivingBase) player.ridingEntity : null;
    }

    /** Galloping on flat ground, in blocks per second. 0 when not on a horse. */
    private static double getHorseSpeed(EntityClientPlayerMP player) {
        if (!(player.ridingEntity instanceof EntityHorse)) {
            return 0;
        }
        double speed = ((EntityHorse) player.ridingEntity).getEntityAttribute(SharedMonsterAttributes.movementSpeed)
            .getAttributeValue();
        return perSecond(speed * BLOCKS_PER_SPEED);
    }

    /** How many blocks high a full jump goes, slowed down each tick like Minecraft does. 0 when not on a horse. */
    private static double getHorseJump(EntityClientPlayerMP player) {
        if (!(player.ridingEntity instanceof EntityHorse)) {
            return 0;
        }
        double height = 0;
        double upwards = ((EntityHorse) player.ridingEntity).getHorseJumpStrength();
        while (upwards > 0) {
            height += upwards;
            upwards = (upwards - 0.08) * 0.98;
        }
        return height;
    }

    /** All items like the held one in your inventory, the held stack included. 0 with an empty hand. */
    private static int getHeldTotal(EntityClientPlayerMP player) {
        ItemStack held = player.getHeldItem();
        if (held == null) {
            return 0;
        }
        int total = 0;
        for (ItemStack stack : player.inventory.mainInventory) {
            if (stack != null && stack.isItemEqual(held) && ItemStack.areItemStackTagsEqual(stack, held)) {
                total += stack.stackSize;
            }
        }
        return total;
    }

    /** Empty slots in your inventory and hotbar, armor left out. */
    private static int getFreeSlots(EntityClientPlayerMP player) {
        int free = 0;
        for (ItemStack stack : player.inventory.mainInventory) {
            if (stack == null) {
                free++;
            }
        }
        return free;
    }

    /** Counted like Minecraft's own air bar: 10 when full. */
    private static int getAirBubbles(EntityClientPlayerMP player) {
        return Math.max(0, MathHelper.ceiling_double_int((player.getAir() - 2) * AIR_BUBBLES / (double) FULL_AIR));
    }

    private static int getXpThisLevel(EntityClientPlayerMP player) {
        return Math.round(player.experience * player.xpBarCap());
    }

    /** Drinking counts too. Minecraft's own isEating is also true for drawing a bow or blocking with a sword. */
    private static boolean isEating(EntityClientPlayerMP player) {
        ItemStack used = player.getItemInUse();
        if (used == null) {
            return false;
        }
        EnumAction action = used.getItemUseAction();
        return action == EnumAction.eat || action == EnumAction.drink;
    }

    /** Includes additional game modes from other mods. */
    private static GameType getGameMode() {
        return ((PlayerControllerMPAccessor) Minecraft.getMinecraft().playerController).dashboard$getGameMode();
    }

    /** From the Tab list, null while you are not on it yet. */
    static Integer getPing(EntityClientPlayerMP player) {
        String name = player.getCommandSenderName();
        for (GuiPlayerInfo info : player.sendQueue.playerInfoList) {
            if (info.name.equals(name)) {
                return info.responseTime;
            }
        }
        return null;
    }

    /**
     * Minecraft keeps these numbers private, but also writes them in its debug text, like "60 fps, 12 chunk updates".
     * Part 0 is the fps, part 1 the chunk updates.
     */
    private static Object getDebugNumber(int part) {
        String debug = Minecraft.getMinecraft().debug;
        if (debug == null) {
            return null;
        }
        String[] parts = debug.split(", ");
        if (part >= parts.length) {
            return null;
        }
        int end = parts[part].indexOf(' ');
        try {
            return end > 0 ? Integer.parseInt(parts[part].substring(0, end)) : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /** The first number of F3's entity line, which Minecraft writes as "E: drawn/loaded. ...". */
    private static Object getRenderedEntities() {
        String debug = Minecraft.getMinecraft()
            .getEntityDebug();
        int start = debug.indexOf(' ') + 1;
        int end = debug.indexOf('/');
        try {
            return start > 0 && end > start ? Integer.parseInt(debug.substring(start, end)) : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /** The server you joined from the server list, null in singleplayer. */
    private static ServerData getServer() {
        Minecraft minecraft = Minecraft.getMinecraft();
        return minecraft.getIntegratedServer() == null ? minecraft.func_147104_D() : null;
    }

    /** Where the connection really goes, null in singleplayer. */
    private static InetSocketAddress getConnectedAddress(EntityClientPlayerMP player) {
        SocketAddress address = player.sendQueue.getNetworkManager()
            .getSocketAddress();
        return address instanceof InetSocketAddress ? (InetSocketAddress) address : null;
    }

    /** The top one, which wins over the others. Minecraft lists them from the bottom up. */
    private static String getResourcePack() {
        ResourcePackRepository packs = Minecraft.getMinecraft()
            .getResourcePackRepository();
        List<ResourcePackRepository.Entry> active = packs.getRepositoryEntries();
        return active.isEmpty() ? packs.rprDefaultResourcePack.getPackName()
            : active.get(active.size() - 1)
                .getResourcePackName();
    }

    /** The name from your server list, or the world's name in singleplayer. */
    private static String getServerName(EntityClientPlayerMP player) {
        IntegratedServer world = Minecraft.getMinecraft()
            .getIntegratedServer();
        if (world != null) {
            return world.getWorldName();
        }
        ServerData server = getServer();
        return server != null ? server.serverName : "";
    }

    /** Singleplayer worlds count too. */
    @SubscribeEvent
    public static void onConnected(FMLNetworkEvent.ClientConnectedToServerEvent event) {
        joinedAt = System.currentTimeMillis();
    }

    /** Seconds since you joined this world or server, kept through deaths and dimension changes. */
    private static long getPlayTime() {
        return (System.currentTimeMillis() - joinedAt) / 1000;
    }

    private interface BlockNumber {

        int get(World world, int x, int y, int z);
    }
}
