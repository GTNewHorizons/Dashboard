package com.gtnewhorizons.dashboard.client;

import net.minecraft.client.gui.Gui;

import com.gtnewhorizons.dashboard.api.HudBounds;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * Snaps a dragged element to other elements: lining up their edges and centers, or sitting right next to them. Each
 * axis takes the closest spot within the snap distance, or stays where it is, and remembers the line it lined up with.
 */
@SideOnly(Side.CLIENT)
final class ElementSnap {

    private final HudBounds moving;
    private final int distance;
    private final int minX;
    private final int minY;
    private final int maxX;
    private final int maxY;
    private int x;
    private int y;
    private int distanceX;
    private int distanceY;
    private int lineX;
    private int lineY;
    private HudBounds otherX;
    private HudBounds otherY;

    /**
     * moving is where the element would be without snapping. Spots for its top left corner outside min and max are
     * skipped, since the element could not get there.
     */
    ElementSnap(HudBounds moving, int distance, int minX, int minY, int maxX, int maxY) {
        this.moving = moving;
        this.distance = distance;
        this.minX = minX;
        this.minY = minY;
        this.maxX = maxX;
        this.maxY = maxY;
        x = moving.x;
        y = moving.y;
        distanceX = distance + 1;
        distanceY = distance + 1;
    }

    /**
     * Side by side only counts when the elements are level with each other, so far away elements do not pull it over.
     */
    void consider(HudBounds other, int sideGap) {
        boolean levelY = moving.y < other.getBottom() + distance && moving.getBottom() > other.y - distance;
        boolean levelX = moving.x < other.getRight() + distance && moving.getRight() > other.x - distance;
        int lineShift = sideGap > 0 ? 0 : 1;
        considerX(other.x, other.x - 1, other);
        considerX(other.getRight() - moving.width, other.getRight(), other);
        considerX(other.x + (other.width - moving.width) / 2, other.x + other.width / 2, other);
        if (levelY) {
            considerX(other.getRight() + sideGap, other.getRight() - lineShift, other);
            considerX(other.x - moving.width - sideGap, other.x - 1 + lineShift, other);
        }
        considerY(other.y, other.y - 1, other);
        considerY(other.getBottom() - moving.height, other.getBottom(), other);
        considerY(other.y + (other.height - moving.height) / 2, other.y + other.height / 2, other);
        if (levelX) {
            considerY(other.getBottom() + sideGap, other.getBottom() - lineShift, other);
            considerY(other.y - moving.height - sideGap, other.y - 1 + lineShift, other);
        }
    }

    private void considerX(int spot, int line, HudBounds other) {
        int gap = Math.abs(moving.x - spot);
        if (gap < distanceX && spot >= minX && spot <= maxX) {
            distanceX = gap;
            x = spot;
            lineX = line;
            otherX = other;
        }
    }

    private void considerY(int spot, int line, HudBounds other) {
        int gap = Math.abs(moving.y - spot);
        if (gap < distanceY && spot >= minY && spot <= maxY) {
            distanceY = gap;
            y = spot;
            lineY = line;
            otherY = other;
        }
    }

    int getX() {
        return x;
    }

    int getY() {
        return y;
    }

    boolean snappedX() {
        return distanceX <= distance;
    }

    boolean snappedY() {
        return distanceY <= distance;
    }

    /** A line along the edge it lined up with, from one element to the other, where an axis snapped. */
    void drawGuides() {
        int color = ColorUtils.avoidLine.getColor();
        if (snappedX()) {
            int top = Math.min(y, otherX.y) - 1;
            int bottom = Math.max(y + moving.height, otherX.getBottom()) + 1;
            Gui.drawRect(lineX, top, lineX + 1, bottom, color);
        }
        if (snappedY()) {
            int left = Math.min(x, otherY.x) - 1;
            int right = Math.max(x + moving.width, otherY.getRight()) + 1;
            Gui.drawRect(left, lineY, right, lineY + 1, color);
        }
    }
}
