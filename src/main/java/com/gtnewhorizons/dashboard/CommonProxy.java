package com.gtnewhorizons.dashboard;

import com.gtnewhorizon.gtnhlib.config.ConfigException;
import com.gtnewhorizon.gtnhlib.config.ConfigurationManager;
import com.gtnewhorizons.dashboard.server.DashboardNetwork;
import com.gtnewhorizons.dashboard.server.ServerTag;

import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.event.FMLServerStartedEvent;

public class CommonProxy {

    /** On both sides, since singleplayer runs its own server. */
    public void preInit(FMLPreInitializationEvent event) {
        try {
            ConfigurationManager.registerConfig(DashboardServerConfig.class);
        } catch (ConfigException e) {
            Dashboard.LOG.error("Failed to load the Dashboard server config, using defaults", e);
        }
        DashboardNetwork.register();
    }

    public void init(FMLInitializationEvent event) {}

    public void postInit(FMLPostInitializationEvent event) {}

    public void serverStarted(FMLServerStartedEvent event) {
        ServerTag.onServerStarted();
    }
}
