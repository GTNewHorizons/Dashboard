package com.gtnewhorizons.dashboard.client;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiIngameMenu;
import net.minecraft.util.StatCollector;
import net.minecraftforge.client.event.GuiScreenEvent;

import com.gtnewhorizon.gtnhlib.eventbus.EventBusSubscriber;
import com.gtnewhorizons.dashboard.DashboardOtherConfig;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Opens the HUD editor from the Esc menu. */
@SideOnly(Side.CLIENT)
@EventBusSubscriber(side = Side.CLIENT)
public final class EscMenuButton {

    private static final int ID = -7340921;
    private static final int WIDTH = 98;
    private static final int BOTTOM_PADDING = 4;

    private EscMenuButton() {}

    @SubscribeEvent
    @SuppressWarnings("unchecked")
    public static void onInitGui(GuiScreenEvent.InitGuiEvent.Post event) {
        if (!DashboardOtherConfig.escMenuButton || !(event.gui instanceof GuiIngameMenu)) {
            return;
        }
        GuiButton button = GuiHelpers.button(
            ID,
            (event.gui.width - WIDTH) / 2,
            WIDTH,
            StatCollector.translateToLocal("dashboard.config.open_editor"));
        button.yPosition = event.gui.height - BOTTOM_PADDING - GuiHelpers.BUTTON_HEIGHT;
        event.buttonList.add(button);
    }

    @SubscribeEvent
    public static void onButtonPressed(GuiScreenEvent.ActionPerformedEvent.Post event) {
        if (event.gui instanceof GuiIngameMenu && event.button.id == ID) {
            event.gui.mc.displayGuiScreen(new GuiHudEditor());
        }
    }
}
