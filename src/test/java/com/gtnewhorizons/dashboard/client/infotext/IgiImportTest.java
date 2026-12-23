package com.gtnewhorizons.dashboard.client.infotext;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** Imported blocks must land where InGame Info XML drew them, at about the same size. */
class IgiImportTest {

    @ParameterizedTest
    @CsvSource({ "3, 1.0, 0", "3, 0.7, -1", "2, 0.5, -1", "2, 2.0, 2", "6, 2.0, 5" })
    void scaleBecomesClosestSizeStep(int guiScale, float igiScale, int expected) {
        assertEquals(expected, IgiImport.toSizeStep(guiScale, igiScale));
    }

    @ParameterizedTest
    @CsvSource({ "TOP_LEFT, 2, 2, 1, 0, 2, 2", "BOTTOM_CENTER, 0, -45, 1, 0, 0, -46", "MIDDLE_LEFT, 2, 0, 1, 30, 2, 15",
        "TOP_RIGHT, -2, 2, 0.6667, 0, -1, 1", "MIDDLE_RIGHT, -2, 0, 0.5, 29, -1, 7" })
    void moveBecomesOffsetFromAnchor(IgiFile.Area area, int x, int y, float scale, int height, int expectedX,
        int expectedY) {
        assertArrayEquals(
            new int[] { expectedX, expectedY },
            IgiImport.toOffset(area, new int[] { x, y }, scale, height));
    }
}
