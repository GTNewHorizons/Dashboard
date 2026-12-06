package com.gtnewhorizons.dashboard.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.event.RenderGameOverlayEvent;

import com.gtnewhorizon.gtnhlib.eventbus.EventBusSubscriber;
import com.gtnewhorizons.dashboard.DashboardConfig;
import com.gtnewhorizons.dashboard.api.HudBounds;
import com.gtnewhorizons.dashboard.api.HudElement;
import com.gtnewhorizons.dashboard.api.HudRegistry;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** The worn armor, one element per piece, each in a hotbar-like slot. */
@SideOnly(Side.CLIENT)
@EventBusSubscriber(side = Side.CLIENT)
public final class ArmorHud {

    static final int SLOT_SIZE = 22;
    private static final int BODY_U = 21;
    private static final int BODY_V = 1;
    private static final int BODY_SIZE = 20;
    private static final int OUTLINE_U = 22;
    private static final int OUTLINE_V = 0;
    private static final float TEXTURE_SIZE = 256;
    private static final int ITEM_OFFSET = 3;
    private static final int HOTBAR_GAP = 46;
    private static final int JOIN_OVERLAP = SLOT_SIZE - BODY_SIZE;
    private static final int LEFT = 0;
    private static final int RIGHT = 1;
    private static final int TOP = 2;
    private static final int BOTTOM = 3;
    private static final int TEXT_HEIGHT = 8;
    private static final int TEXT_GAP = 1;
    private static final int SAMPLE_CURRENT = 200;
    private static final int SAMPLE_MAX = 240;
    private static final Piece[] PIECES = Piece.values();

    private ArmorHud() {}

    public static void register() {
        for (Piece piece : PIECES) {
            PreviewDrawing
                .setImitation(piece.element, (screenWidth, screenHeight) -> draw(piece, screenWidth, screenHeight));
            PreviewDrawing.setImitation(
                piece.durability,
                (screenWidth,
                    screenHeight) -> drawDurability(piece, screenWidth, screenHeight, getDurabilityText(piece, true)));
            HudRegistry.register(piece.element);
            HudRegistry.register(piece.durability);
            if (piece != Piece.HELMET) {
                piece.element.setAttachedByDefault(Piece.HELMET.element.getId());
            }
            piece.durability.setAttachedByDefault(piece.element.getId());
            HudLayout.sizeByDefault(piece.durability, -1);
        }
    }

    /** The durability text elements, helmet first. */
    static HudElement[] getDurabilityElements() {
        HudElement[] elements = new HudElement[PIECES.length];
        for (int i = 0; i < PIECES.length; i++) {
            elements[i] = PIECES[i].durability;
        }
        return elements;
    }

    @SubscribeEvent
    public static void onRenderOverlay(RenderGameOverlayEvent.Post event) {
        if (event.type != RenderGameOverlayEvent.ElementType.ALL || Minecraft.getMinecraft().thePlayer == null) {
            return;
        }
        int screenWidth = event.resolution.getScaledWidth();
        int screenHeight = event.resolution.getScaledHeight();
        for (Piece piece : PIECES) {
            if (hasSlotContent(piece)) {
                HudRegistry.render(piece.element, () -> draw(piece, screenWidth, screenHeight));
            }
            String text = getDurabilityText(piece, false);
            if (text != null) {
                HudRegistry.render(piece.durability, () -> drawDurability(piece, screenWidth, screenHeight, text));
            }
        }
    }

    /** Worn armor, the background or empty slot icon to show in its place. */
    private static boolean hasSlotContent(Piece piece) {
        return DashboardConfig.armorSlotBackground || DashboardConfig.armorEmptyIcon
            || Minecraft.getMinecraft().thePlayer.inventory.armorInventory[piece.inventorySlot] != null;
    }

    /**
     * For snapping side by side: armor slots of the same size overlap so they join, other elements keep 1 pixel apart.
     * Differently sized slots, or slots without a background, have nothing to join, so they get the normal spacing.
     */
    static int getSideGap(HudElement element, HudElement other) {
        boolean joinable = DashboardConfig.armorSlotBackground && isPiecePair(element, other)
            && HudLayout.getScale(element) == HudLayout.getScale(other);
        return joinable ? -getJoinOverlap(element) : 1;
    }

    /** Both outlines, as wide as they are drawn at the slot's size. */
    private static int getJoinOverlap(HudElement element) {
        return Math.round(JOIN_OVERLAP * HudLayout.getScale(element));
    }

    /** Two armor slots, which overlap on purpose where they join, so they never make room for each other. */
    static boolean isPiecePair(HudElement element, HudElement other) {
        return isPiece(element) && isPiece(other);
    }

    private static boolean isPiece(HudElement element) {
        for (Piece piece : PIECES) {
            if (piece.element == element) {
                return true;
            }
        }
        return false;
    }

    /** In a joined row at the bottom, left of the hotbar, helmet first. */
    private static HudBounds getDefaultBounds(int place, int screenWidth, int screenHeight) {
        int rowWidth = BODY_SIZE * PIECES.length + JOIN_OVERLAP;
        int hotbarLeft = screenWidth / 2 - PreviewDrawing.HOTBAR_WIDTH / 2;
        int rowX = Math.max(0, hotbarLeft - HOTBAR_GAP - rowWidth);
        int rowY = rowX + rowWidth > hotbarLeft ? screenHeight - SLOT_SIZE * 2 : screenHeight - SLOT_SIZE;
        return new HudBounds(rowX + place * BODY_SIZE, rowY, SLOT_SIZE, SLOT_SIZE);
    }

    private static void draw(Piece piece, int screenWidth, int screenHeight) {
        EntityPlayer player = Minecraft.getMinecraft().thePlayer;
        if (player == null) {
            return;
        }
        HudBounds bounds = piece.element.getDefaultBounds(screenWidth, screenHeight);
        if (DashboardConfig.armorSlotBackground) {
            drawSlot(bounds.x, bounds.y, findJoins(piece, screenWidth, screenHeight));
        }
        ItemStack stack = player.inventory.armorInventory[piece.inventorySlot];
        int itemX = bounds.x + ITEM_OFFSET;
        int itemY = bounds.y + ITEM_OFFSET;
        if (stack != null) {
            PreviewDrawing.drawItem(stack, itemX, itemY, DashboardConfig.armorDamageBar);
        } else if (DashboardConfig.armorEmptyIcon) {
            PreviewDrawing.drawItemIcon(ItemArmor.func_94602_b(piece.armorType), itemX, itemY);
        }
    }

    private static HudBounds getDurabilityBounds(Piece piece, int screenWidth, int screenHeight) {
        return getDurabilityBounds(piece, screenWidth, screenHeight, getDurabilityText(piece, true));
    }

    /** Centered above its slot, as wide as the text. */
    private static HudBounds getDurabilityBounds(Piece piece, int screenWidth, int screenHeight, String text) {
        HudBounds slot = getDefaultBounds(piece.armorType, screenWidth, screenHeight);
        int width = Math.max(1, Minecraft.getMinecraft().fontRenderer.getStringWidth(text));
        return new HudBounds(slot.x + (slot.width - width) / 2, slot.y - TEXT_GAP - TEXT_HEIGHT, width, TEXT_HEIGHT);
    }

    private static void drawDurability(Piece piece, int screenWidth, int screenHeight, String text) {
        HudBounds bounds = getDurabilityBounds(piece, screenWidth, screenHeight, text);
        Minecraft.getMinecraft().fontRenderer.drawStringWithShadow(text, bounds.x, bounds.y, 0xFFFFFF);
    }

    /** Null for an empty slot or armor without durability, unless the sample is wanted then. */
    private static String getDurabilityText(Piece piece, boolean sampleIfNone) {
        EntityPlayer player = Minecraft.getMinecraft().thePlayer;
        ItemStack stack = player != null ? player.inventory.armorInventory[piece.inventorySlot] : null;
        if (stack != null && stack.isItemStackDamageable()) {
            int max = stack.getMaxDamage();
            return formatDurability(max - stack.getItemDamage(), max);
        }
        return sampleIfNone ? getSampleDurability() : null;
    }

    static String getSampleDurability() {
        return formatDurability(SAMPLE_CURRENT, SAMPLE_MAX);
    }

    private static String formatDurability(int current, int max) {
        return DashboardConfig.armorDurabilityStyle
            .format(String.valueOf(current), String.valueOf(max), String.valueOf(Math.round(current * 100f / max)));
    }

    /** Which sides another shown armor slot is joined to, from where they are placed. */
    private static boolean[] findJoins(Piece piece, int screenWidth, int screenHeight) {
        boolean[] joins = new boolean[4];
        HudBounds own = HudLayout.getBounds(piece.element, screenWidth, screenHeight);
        int overlap = getJoinOverlap(piece.element);
        for (Piece other : PIECES) {
            if (other == piece || !HudLayout.isVisible(other.element)) {
                continue;
            }
            HudBounds bounds = HudLayout.getBounds(other.element, screenWidth, screenHeight);
            if (bounds.width != own.width || bounds.height != own.height) {
                continue;
            }
            if (bounds.y == own.y) {
                joins[LEFT] |= bounds.getRight() - own.x == overlap;
                joins[RIGHT] |= own.getRight() - bounds.x == overlap;
            }
            if (bounds.x == own.x) {
                joins[TOP] |= bounds.getBottom() - own.y == overlap;
                joins[BOTTOM] |= own.getBottom() - bounds.y == overlap;
            }
        }
        return joins;
    }

    /** A hotbar slot from widgets.png. Joined sides have no outline, so joined slots look like one strip. */
    private static void drawSlot(int x, int y, boolean[] joins) {
        PreviewDrawing.bindTexture(PreviewDrawing.HOTBAR_TEXTURE);
        PreviewDrawing.drawTexture(x + 1, y + 1, BODY_U, BODY_V, BODY_SIZE, BODY_SIZE);
        int right = x + SLOT_SIZE - 1;
        int bottom = y + SLOT_SIZE - 1;
        if (!joins[TOP]) {
            drawOutline(x + 1, y, BODY_SIZE, 1);
        }
        if (!joins[BOTTOM]) {
            drawOutline(x + 1, bottom, BODY_SIZE, 1);
        }
        if (!joins[LEFT]) {
            drawOutline(x, y + 1, 1, BODY_SIZE);
        }
        if (!joins[RIGHT]) {
            drawOutline(right, y + 1, 1, BODY_SIZE);
        }
        drawCorner(x, y, joins[TOP], joins[LEFT]);
        drawCorner(right, y, joins[TOP], joins[RIGHT]);
        drawCorner(x, bottom, joins[BOTTOM], joins[LEFT]);
        drawCorner(right, bottom, joins[BOTTOM], joins[RIGHT]);
    }

    private static void drawCorner(int x, int y, boolean joinedOneWay, boolean joinedOtherWay) {
        if (!joinedOneWay && !joinedOtherWay) {
            drawOutline(x, y, 1, 1);
        }
    }

    /** The outline pixel stretched into a line. */
    private static void drawOutline(int x, int y, int width, int height) {
        Gui.func_152125_a(x, y, OUTLINE_U, OUTLINE_V, 1, 1, width, height, TEXTURE_SIZE, TEXTURE_SIZE);
    }

    /** In order from the top, with where each sits in the player's armor slots and its empty slot icon. */
    private enum Piece {

        HELMET("helmet", 3, 0),
        CHESTPLATE("chestplate", 2, 1),
        LEGGINGS("leggings", 1, 2),
        BOOTS("boots", 0, 3);

        private final HudElement element;
        private final HudElement durability;
        private final int inventorySlot;
        private final int armorType;

        Piece(String name, int inventorySlot, int armorType) {
            this.inventorySlot = inventorySlot;
            this.armorType = armorType;
            element = new HudElement(
                "dashboard:armor_" + name,
                "dashboard.element.armor." + name,
                (screenWidth, screenHeight) -> getDefaultBounds(armorType, screenWidth, screenHeight))
                    .setHiddenByDefault()
                    .setDescription(
                        "dashboard.element.armor.description",
                        HudEditorKeybind.SNAP.getKeyDescription(),
                        HudEditorKeybind.ATTACH.getKeyDescription());
            durability = new HudElement(
                "dashboard:armor_" + name + "_durability",
                "dashboard.element.armor." + name + "_durability",
                (screenWidth, screenHeight) -> getDurabilityBounds(this, screenWidth, screenHeight))
                    .setHiddenByDefault();
        }
    }
}
