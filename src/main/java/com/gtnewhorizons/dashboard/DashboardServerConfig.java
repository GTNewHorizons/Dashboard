package com.gtnewhorizons.dashboard;

import com.gtnewhorizon.gtnhlib.config.Config;

/** Read by the server, which is your own world's in singleplayer. */
@Config(modid = Dashboard.MODID, category = "server", configSubDirectory = "dashboard", filename = "server")
@Config.LangKey("dashboard.config.server")
public class DashboardServerConfig {

    @Config.Comment("Send values only the server knows, like TPS, to players with Dashboard whose Info Text shows them")
    @Config.LangKey("dashboard.config.server.server_tags")
    @Config.DefaultBoolean(true)
    public static boolean serverTags;

    @Config.Comment("Send the debug tags too, like TPS")
    @Config.LangKey("dashboard.config.server.debug_tags")
    @Config.DefaultBoolean(true)
    public static boolean debugTags;

    @Config.Comment("Send the debug tags only to ops")
    @Config.LangKey("dashboard.config.server.debug_tags_ops_only")
    @Config.DefaultBoolean(false)
    public static boolean debugTagsOpsOnly;
}
