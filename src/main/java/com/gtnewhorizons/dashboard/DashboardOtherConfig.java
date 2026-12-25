package com.gtnewhorizons.dashboard;

import com.gtnewhorizon.gtnhlib.config.Config;
import com.gtnewhorizons.dashboard.client.HudLayout;
import com.gtnewhorizons.dashboard.client.PickupFeed;

/** Settings that can only be changed in the config, unlike the ones in {@link DashboardConfig}. */
@Config(modid = Dashboard.MODID, category = "other", configSubDirectory = "dashboard", filename = "editor")
@Config.LangKey("dashboard.config.other")
public class DashboardOtherConfig {

    @Config.Comment("Show a button in the Esc menu that opens the HUD editor")
    @Config.LangKey("dashboard.config.other.esc_menu_button")
    @Config.DefaultBoolean(true)
    public static boolean escMenuButton;

    @Config.Comment("For when you can't sleep")
    @Config.LangKey("dashboard.config.other.counting_sheep")
    @Config.DefaultBoolean(true)
    public static boolean countingSheep;

    @Config.Comment("How often it happens, in percent")
    @Config.LangKey("dashboard.config.other.counting_sheep_chance")
    @Config.DefaultInt(1)
    @Config.RangeInt(min = 0, max = 100)
    public static int countingSheepChance;

    @Config.Comment("Show pictures from resource packs and the config/dashboard/images folder, toggled with a key")
    @Config.LangKey("dashboard.config.other.show_images")
    @Config.DefaultBoolean(true)
    public static boolean showImages;

    @Config.Comment("How long each row of the item pickups shows, in seconds")
    @Config.LangKey("dashboard.config.other.pickup_feed_seconds")
    @Config.DefaultInt(PickupFeed.DEFAULT_SECONDS)
    @Config.RangeInt(min = 1, max = PickupFeed.MAX_SECONDS)
    public static int pickupFeedSeconds;

    @Config.Comment("How long each row of the item pickups takes to slide away, in milliseconds, 0 to just disappear")
    @Config.LangKey("dashboard.config.other.pickup_feed_slide_out")
    @Config.DefaultInt(PickupFeed.DEFAULT_SLIDE_OUT_MILLIS)
    @Config.RangeInt(min = 0, max = PickupFeed.MAX_SLIDE_OUT_MILLIS)
    public static int pickupFeedSlideOutMillis;

    @Config.Comment("Draw the Extra Utilities /xu_tps line with the HUD, behind open screens. Off: over everything, like Extra Utilities does")
    @Config.LangKey("dashboard.config.other.extra_utilities_tps_with_hud")
    @Config.DefaultBoolean(true)
    public static boolean extraUtilitiesTpsWithHud;

    @Config.Comment("Which of the HUD layouts is used. Each one remembers its own element positions, sizes and looks")
    @Config.LangKey("dashboard.config.other.active_layout")
    @Config.DefaultInt(1)
    @Config.RangeInt(min = 1, max = HudLayout.LAYOUT_COUNT)
    public static int activeLayout;
}
