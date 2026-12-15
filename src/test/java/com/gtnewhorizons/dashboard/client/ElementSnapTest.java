package com.gtnewhorizons.dashboard.client;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import com.gtnewhorizons.dashboard.api.HudBounds;

/**
 * Where a dragged element snaps next to another one. Boxes are written as "x y width height". The snap distance is 4,
 * and the top left corner may go from minX, 0 to 1000, 1000.
 */
class ElementSnapTest {

    private static final int DISTANCE = 4;
    private static final int MAX = 1000;

    private static HudBounds box(String text) {
        String[] numbers = text.trim()
            .split(" +");
        return new HudBounds(
            Integer.parseInt(numbers[0]),
            Integer.parseInt(numbers[1]),
            Integer.parseInt(numbers[2]),
            Integer.parseInt(numbers[3]));
    }

    @ParameterizedTest
    @CsvSource(
        delimiter = ';',
        value = {
            // Left edges line up, too far below to snap up or down
            "102 50 20 10; 100 0 30 10; 0; 0; 100 50 true false",
            // Right next to it, level with it, so both axes snap
            "133 2 20 10; 100 0 30 10; 0; 0; 130 0 true true",
            // The same with a gap between them
            "133 2 20 10; 100 0 30 10; 2; 0; 132 0 true true",
            // Too far away
            "500 500 20 10; 100 0 30 10; 0; 0; 500 500 false false",
            // Every spot on the x axis is left of where the element may go
            "3 50 20 10; 0 0 20 10; 0; 2; 3 50 false false" })
    void snapsToTheClosestSpot(String moving, String other, int sideGap, int minX, String expected) {
        ElementSnap snap = new ElementSnap(box(moving), DISTANCE, minX, 0, MAX, MAX);
        snap.consider(box(other), sideGap);
        assertEquals(expected, snap.getX() + " " + snap.getY() + " " + snap.snappedX() + " " + snap.snappedY());
    }
}
