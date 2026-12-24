package com.gtnewhorizons.dashboard.compat;

import java.util.function.ToIntBiFunction;

import com.gtnewhorizons.dashboard.api.InfoTagRegistry;
import com.gtnewhorizons.dashboard.mixins.late.thaumcraft.WarpEventsInvoker;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import thaumcraft.common.Thaumcraft;
import thaumcraft.common.lib.research.PlayerKnowledge;

@SideOnly(Side.CLIENT)
final class ThaumcraftTags {

    private static final String GROUP = "thaumcraft";
    private static final int REFRESH_TICKS = 20;

    private ThaumcraftTags() {}

    static void register() {
        registerWarp("warp_total", PlayerKnowledge::getWarpTotal);
        registerWarp("warp_permanent", PlayerKnowledge::getWarpPerm);
        registerWarp("warp_sticky", PlayerKnowledge::getWarpSticky);
        registerWarp("warp_temporary", PlayerKnowledge::getWarpTemp);
        InfoTagRegistry.registerPlayer(
            "thaumcraft:warp_equipped",
            GROUP,
            REFRESH_TICKS,
            WarpEventsInvoker::dashboard$getWarpFromGear);
    }

    private static void registerWarp(String name, ToIntBiFunction<PlayerKnowledge, String> warp) {
        InfoTagRegistry.registerPlayer(
            "thaumcraft:" + name,
            GROUP,
            REFRESH_TICKS,
            player -> warp.applyAsInt(Thaumcraft.proxy.getPlayerKnowledge(), player.getCommandSenderName()));
    }
}
