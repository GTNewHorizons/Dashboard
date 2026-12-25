package com.gtnewhorizons.dashboard.mixins;

import javax.annotation.Nonnull;

import com.gtnewhorizon.gtnhmixins.builders.IMixins;
import com.gtnewhorizon.gtnhmixins.builders.MixinBuilder;
import com.gtnewhorizons.dashboard.compat.Mods;

public enum Mixins implements IMixins {

    HOTBAR_TEXT(
        new MixinBuilder("Make the text above the hotbar movable").addClientMixins("MixinGuiIngameForge_HudText")
            .setPhase(Phase.EARLY)),
    HOTBAR_NUMBERS(new MixinBuilder("Draw the hotbar slot numbers under the items")
        .addClientMixins("MixinGuiIngameForge_HotbarNumbers")
        .setPhase(Phase.EARLY)),
    HIDDEN_HELD_ITEMS(new MixinBuilder("Draw an empty hand for hidden items in first person")
        .addClientMixins("MixinItemRenderer_HiddenItems")
        .setPhase(Phase.EARLY)),
    ACHIEVEMENT(new MixinBuilder("Make the achievement popup movable").addClientMixins("MixinGuiAchievement")
        .setPhase(Phase.EARLY)),
    CHAT_IMAGES(new MixinBuilder("Move and zoom image elements and copy Info Text values while chat is open")
        .addClientMixins("MixinGuiChat_Images")
        .setPhase(Phase.EARLY)),
    CHAT(new MixinBuilder("Make the chat movable").addClientMixins("GuiNewChatAccessor", "MixinGuiNewChat_Clicks")
        .setPhase(Phase.EARLY)),
    INFO_TEXT_FIELD(new MixinBuilder("Color the lines in the Info Text editor").addClientMixins("GuiTextFieldAccessor")
        .setPhase(Phase.EARLY)),
    INFO_TEXT_GAMEMODE(
        new MixinBuilder("Read the game mode for Info Text").addClientMixins("PlayerControllerMPAccessor")
            .setPhase(Phase.EARLY)),
    SCOREBOARD(new MixinBuilder("Hide the scoreboard numbers").addClientMixins("MixinGuiIngame_Scoreboard")
        .setPhase(Phase.EARLY)),
    BOSS_HEALTH(new MixinBuilder("Remember the boss for its health number").addClientMixins("MixinBossStatus")
        .setPhase(Phase.EARLY)),
    PICKUP_FEED(
        new MixinBuilder("Show picked up items in the pickup feed").addClientMixins("MixinNetHandlerPlayClient_Pickup")
            .setPhase(Phase.EARLY)),
    STATUS_EFFECTS(new MixinBuilder("Spot status effects kept up by equipment or food")
        .addClientMixins("MixinNetHandlerPlayClient_StatusEffects")
        .setPhase(Phase.EARLY)),
    SCREEN_OVERLAYS(new MixinBuilder("Change the screen overlays")
        .addClientMixins(
            "MixinGuiIngame_Overlays",
            "MixinItemRenderer_Fire",
            "MixinItemRenderer_Water",
            "MixinGuiIngameForge_SleepFade",
            "MixinEntityRenderer_Camera")
        .setPhase(Phase.EARLY)),
    STAY_AWAKE(
        new MixinBuilder("Count sheep in bed without falling asleep").addCommonMixins("MixinWorldServer_StayAwake")
            .setPhase(Phase.EARLY)),
    EXTRAUTILITIES_HUD(new MixinBuilder("Make the Extra Utilities TPS line movable")
        .addClientMixins("extrautilities.MixinCommandTPSTimer_Hud")
        .addRequiredMod(Mods.EXTRAUTILITIES)
        .setPhase(Phase.LATE)),
    GRAVISUITE_HUD(new MixinBuilder("Make the GraviSuite status text movable")
        .addClientMixins("gravisuite.MixinClientTickHandler_Hud")
        .addRequiredMod(Mods.GRAVISUITE)
        .setPhase(Phase.LATE)),
    HUNGEROVERHAUL_HUD(new MixinBuilder("Make the Hunger Overhaul status text movable")
        .addClientMixins("hungeroverhaul.MixinIguanaEventHook_Hud")
        .addRequiredMod(Mods.HUNGEROVERHAUL)
        .setPhase(Phase.LATE)),
    THAUMCRAFT_HUD(new MixinBuilder("Make the Thaumcraft HUD movable")
        .addClientMixins(
            "thaumcraft.MixinClientTickEventsFML_Hud",
            "thaumcraft.MixinREHNotifyHandler_Hud",
            "thaumcraft.ClientTickEventsFMLInvoker",
            "thaumcraft.WarpEventsInvoker")
        .addRequiredMod(Mods.THAUMCRAFT)
        .setPhase(Phase.LATE)),
    WITCHERY_HUD(new MixinBuilder("Make the Witchery HUD movable")
        .addClientMixins("witchery.MixinClientEvents_Hud", "witchery.MixinPlayerRender_Hud")
        .addRequiredMod(Mods.WITCHERY)
        .setPhase(Phase.LATE)),
    IC2_HUD(new MixinBuilder("Make the IC2 helmet HUD movable").addClientMixins("ic2.MixinGuiOverlayer_Hud")
        .addRequiredMod(Mods.IC2)
        .setPhase(Phase.LATE));

    private final MixinBuilder builder;

    Mixins(MixinBuilder builder) {
        this.builder = builder;
    }

    @Nonnull
    @Override
    public MixinBuilder getBuilder() {
        return builder;
    }
}
