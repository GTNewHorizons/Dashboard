package com.gtnewhorizons.dashboard.client;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import com.gtnewhorizons.dashboard.api.AvoidSide;
import com.gtnewhorizons.dashboard.api.HudBounds;

/**
 * Where an element moves to make room: it must end up clear of the others, fully on screen and as close as it can.
 * Boxes are written as "x y width height", several split by commas. The screen is 200 x 100.
 */
class AvoidOverlapTest {

    private static final int SCREEN_WIDTH = 200;
    private static final int SCREEN_HEIGHT = 100;

    private static HudBounds box(String text) {
        String[] numbers = text.trim()
            .split(" +");
        return new HudBounds(
            Integer.parseInt(numbers[0]),
            Integer.parseInt(numbers[1]),
            Integer.parseInt(numbers[2]),
            Integer.parseInt(numbers[3]));
    }

    private static List<HudBounds> boxes(String text) {
        List<HudBounds> boxes = new ArrayList<>();
        for (String one : text.split(",")) {
            boxes.add(box(one));
        }
        return boxes;
    }

    /** "x y", or "none" when no spot was found. */
    private static String place(HudBounds bounds) {
        return bounds == null ? "none" : bounds.x + " " + bounds.y;
    }

    @ParameterizedTest
    @CsvSource(
        delimiter = ';',
        value = { "10 10 20 10; 15 5 20 20; BELOW; 10 27", "10 10 20 10; 15 5 20 20; RIGHT; 37 10",
            // Would end up off screen
            "10 10 20 10; 15 5 20 20; ABOVE; none", "10 10 20 10; 15 5 20 20; LEFT; none",
            // Pushed past the first one into the second, so past that one too
            "10 10 20 10; 15 5 20 20, 10 27 30 10; BELOW; 10 39",
            // Nothing in the way
            "10 10 20 10; 100 50 20 20; BELOW; 10 10" })
    void pushesAsideToOneSide(String moving, String inTheWay, AvoidSide side, String expected) {
        assertEquals(
            expected,
            place(AvoidOverlap.pushAside(box(moving), side, boxes(inTheWay), SCREEN_WIDTH, SCREEN_HEIGHT)));
    }

    @ParameterizedTest
    @CsvSource(
        delimiter = ';',
        value = { "10 10 20 10; 15 5 20 20; ; 10 27",
            // The side already tried is skipped
            "10 10 20 10; 15 5 20 20; BELOW; 37 10",
            // No side fits on screen, so it stays
            "0 0 200 100; 0 0 200 100; ; 0 0" })
    void picksTheClosestFreeSpot(String moving, String inTheWay, AvoidSide tried, String expected) {
        assertEquals(
            expected,
            place(AvoidOverlap.findClosestSpot(box(moving), tried, boxes(inTheWay), SCREEN_WIDTH, SCREEN_HEIGHT)));
    }
}
