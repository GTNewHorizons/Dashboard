package com.gtnewhorizons.dashboard.client;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.InputStreamReader;
import java.io.Reader;
import java.io.StringReader;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Map;

import org.junit.jupiter.api.Test;

import com.gtnewhorizons.dashboard.api.AvoidSide;
import com.gtnewhorizons.dashboard.client.infotext.InfoTextBlock;

/** Players' saved layouts must keep loading: renaming a saved field or enum value would wipe them. */
class HudLayoutFileTest {

    private static Map<String, HudElementState> readExample() throws Exception {
        try (Reader reader = new InputStreamReader(
            HudLayoutFileTest.class.getResourceAsStream("/hud_layout_example.json"),
            StandardCharsets.UTF_8)) {
            return HudLayout.readStates(reader);
        }
    }

    @Test
    void readsEverySavedValue() throws Exception {
        Map<String, HudElementState> states = readExample();

        HudElementState health = states.get("minecraft:health");
        assertEquals(Boolean.TRUE, health.visible);
        assertTrue(health.moved);
        assertEquals(0.5f, health.anchorX);
        assertEquals(1.0f, health.anchorY);
        assertEquals(-91, health.offsetX);
        assertEquals(-39, health.offsetY);
        assertEquals("classic", health.theme);
        assertTrue(health.flipped);
        assertTrue(health.decorationHidden);
        assertTrue(health.numberOn);
        assertEquals(NumberStyle.PERCENT, health.numberStyle);
        assertEquals(1, health.numberDecimals);
        assertEquals(2, health.sizeStep);
        assertEquals(60, health.opacity);
        assertEquals(Boolean.TRUE, health.locked);
        assertTrue(health.detached);

        HudElementState image = states.get("dashboard:image_logo");
        assertEquals(Boolean.FALSE, image.visible);
        assertEquals(2.5f, image.zoom);
        assertEquals(0.25f, image.viewX);
        assertEquals(0.75f, image.viewY);

        HudElementState infoText = states.get("dashboard:info_text_1");
        assertNull(infoText.visible);
        assertEquals("minecraft:health", infoText.attachedTo);
        assertArrayEquals(new String[] { "minecraft:chat", "waila:block_info" }, infoText.avoid);
        assertEquals(AvoidSide.ABOVE, infoText.avoidFirstSide);
        assertEquals("Coords", infoText.infoText.name);
        assertEquals(InfoTextBlock.Alignment.CENTER, infoText.infoText.alignment);
        assertEquals(
            Arrays.asList("X: {x}  Y: {y}  Z: {z}", "{if light < 8}{red}Dark{end_if}"),
            infoText.infoText.lines);
    }

    @Test
    void savingAndLoadingKeepsEverything() throws Exception {
        Map<String, HudElementState> states = readExample();
        StringWriter saved = new StringWriter();
        HudLayout.writeStates(states, saved);

        StringWriter savedAgain = new StringWriter();
        HudLayout.writeStates(HudLayout.readStates(new StringReader(saved.toString())), savedAgain);

        assertEquals(saved.toString(), savedAgain.toString());
        assertFalse(
            saved.toString()
                .isEmpty());
    }

    @Test
    void emptyFileLoadsAsNothing() {
        assertNull(HudLayout.readStates(new StringReader("")));
    }
}
