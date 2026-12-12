package com.gtnewhorizons.dashboard.client.infotext;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Random;
import java.util.function.Function;

import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityClientPlayerMP;
import net.minecraft.client.gui.GuiPlayerInfo;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.StatCollector;
import net.minecraft.util.Vec3;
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
    private static final int FULL_AIR = 300;
    private static final int AIR_BUBBLES = 10;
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

        player("look_block", "look", 2, player -> {
            ItemStack block = getLookedBlock(player);
            return block != null ? block.getDisplayName() : "";
        });
        player("look_block_id", "look", 2, player -> getItemId(getLookedBlock(player)));
        player("look_distance", "look", 2, VanillaInfoTags::getLookDistance);
        player("look_light", "look", 5, player -> getLookLight(player, EnumSkyBlock.Block));
        player("look_sky_light", "look", 5, player -> getLookLight(player, EnumSkyBlock.Sky));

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
        player("absorption", "player", 2, EntityLivingBase::getAbsorptionAmount);
        player("air", "player", 2, VanillaInfoTags::getAirBubbles);
        player("armor", "player", 5, EntityPlayer::getTotalArmorValue);
        player("xp_level", "player", 5, player -> player.experienceLevel);
        player("xp_total", "player", 5, player -> player.experienceTotal);
        player("xp_progress", "player", 5, player -> player.experience);
        player("gamemode", "player", 20, VanillaInfoTags::getGameMode);
        InfoTags.register("minecraft:fps", "player", 20, VanillaInfoTags::getFps);
        InfoTags.register(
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

        player("held_name", "held", 2, player -> {
            ItemStack held = player.getHeldItem();
            return held != null ? held.getDisplayName() : "";
        });
        player("held_id", "held", 2, player -> getItemId(player.getHeldItem()));
        player("held_count", "held", 2, player -> {
            ItemStack held = player.getHeldItem();
            return held != null ? held.stackSize : 0;
        });
        player("held_total", "held", 5, VanillaInfoTags::getHeldTotal);
        player("held_durability", "held", 2, player -> {
            ItemStack held = player.getHeldItem();
            return held != null && held.isItemStackDamageable() ? held.getMaxDamage() - held.getItemDamage() : null;
        });
        player("held_max_durability", "held", 2, player -> {
            ItemStack held = player.getHeldItem();
            return held != null && held.isItemStackDamageable() ? held.getMaxDamage() : null;
        });

        player("free_slots", "inventory", 5, VanillaInfoTags::getFreeSlots);
        player("hotbar_slot", "inventory", 1, player -> player.inventory.currentItem + 1);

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

    /**
     * The block you look at as the item middle click would give, so mod blocks get their real name. Null while not
     * looking at a block, or when that block has no item.
     */
    private static ItemStack getLookedBlock(EntityClientPlayerMP player) {
        MovingObjectPosition look = getLook();
        if (look == null) {
            return null;
        }
        Block block = player.worldObj.getBlock(look.blockX, look.blockY, look.blockZ);
        try {
            return block.getPickBlock(look, player.worldObj, look.blockX, look.blockY, look.blockZ, player);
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

    /** What you ride when it has health, like a horse. Null on foot or in a minecart, the tags then give 0. */
    private static EntityLivingBase getLivingMount(EntityClientPlayerMP player) {
        return player.ridingEntity instanceof EntityLivingBase ? (EntityLivingBase) player.ridingEntity : null;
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
