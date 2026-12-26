package com.gtnewhorizons.dashboard.client.infotext;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mockStatic;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.MockedStatic;

import cpw.mods.fml.common.Loader;

/**
 * Players' saved lines must keep showing the same: a change to the line reader, the maths, the formats or the colors
 * would quietly change every HUD that uses them.
 */
class InfoTextLineTest {

    private static final AtomicInteger REFRESHED = new AtomicInteger();
    /** No mods are loaded in tests, so Angelica counts as missing. */
    private static MockedStatic<Loader> loader;

    @BeforeAll
    static void setUp() {
        loader = mockStatic(Loader.class);
        InfoTags.register("test:hp", null, 1, () -> 7);
        InfoTags.register("test:name", null, 1, () -> "Steve");
        InfoTags.register("test:styled", null, 1, () -> "§cA§rB");
        InfoTags.register("test:broken", null, 1, () -> { throw new IllegalStateException("broken tag"); });
        InfoTags.register("test:same", null, 1, () -> 1);
        InfoTags.register("other:same", null, 1, () -> 2);
        InfoTags.register("test:counter", null, 20, REFRESHED::incrementAndGet);
    }

    @AfterAll
    static void tearDown() {
        loader.close();
    }

    private static String show(String line) {
        InfoTextLine.Shown shown = InfoTextLine.read(line)
            .getShown(false, 0);
        return shown != null ? shown.getText() : null;
    }

    @ParameterizedTest
    @CsvSource(
        delimiterString = " => ",
        value = { "Plain text => Plain text", "{2 + 3 * 4} => 14", "{(2 + 3) * 4} => 20", "{-3 + 1} => -2",
            "{7 % 3} => 1", "{10 / 4} => 2.5", "{10 / 3} => 3.33", "{10 / 0} => {?}",
            "{if 0 / 0 >= 50}a{else}b{end_if} => b", "{2 < 3} => true", "{\"a\" == \"a\" and not false} => true",
            "{1 > 2 or 2 >= 2} => true", "{12.6|round} => 13", "{12.9|floor} => 12", "{12.345|decimals=1} => 12.3",
            "{20|decimals=2} => 20.00", "{19.5} => 19.5", "{0.25|percent} => 25%", "{90|time} => 1:30",
            "{3725|time} => 1:02:05", "{if 1 > 2}a{else_if 2 > 1}b{else}c{end_if} => b",
            "{if 1 > 2}a{else}c{end_if} => c", "{if 1 < 2}x{if 2 < 1}y{else}z{end_if}{end_if} => xz", "\\{x\\} => {x}",
            "{red}A{bold}B{blue}C => §cA§lB§9C", "{gold}{styled} => §6§cA§r§6B",
            "{gold}{styled|uppercase} => §6§CA§R§6B", "{hp} => 7", "{test:hp * 2} => 14", "{name == \"Steve\"} => true",
            "{\"a}b\" == \"a}b\"} => true", "{broken} => {?}", "{test:same} + {other:same} => 1 + 2",
            "{#FF0000}A => §4A", "{rainbow}A => A", "{max(2, hp, 5)} => 7", "{min(3, 1 + 1) * 2} => 4",
            "{max(1, \"a\")} => {?}", "{round(3.456, 2)} => 3.46", "{round(2.5)} => 3", "{2|roman} => II",
            "{name|lowercase} => steve", "{name|uppercase} => STEVE", "{name|lowercase|capitalize} => Steve",
            "{3.6|round|copy} => 4", "{\"Day\"|run=/time set day|uppercase} => DAY" })
    void showsLine(String line, String expected) {
        assertEquals(expected, show(line));
    }

    @ParameterizedTest
    @CsvSource(
        delimiterString = " => ",
        value = { "{x => unclosed_part", "{2 +} => ends_early", "{(2} => missing_bracket", "{\"abc} => unclosed_text",
            "{{x}} => inner_braces", "{nope} => unknown_tag", "{same} => unknown_tag", "{else} => else_without_if",
            "{end_if} => end_if_without_if", "{if 1 < 2}a => unclosed_if",
            "{if 1 < 2}a{else}b{else}c{end_if} => after_else", "{if 2 + 2}a{end_if} => not_a_check",
            "{1|bogus} => unknown_format", "{1|} => empty_format", "{1|decimals=11} => bad_decimals",
            "{1|run=} => bad_command", "{1|run=home} => bad_command", "{1|run=/home|copy} => copy_and_run",
            "{1|run=/say §cRed} => command_character", "{1|run=/home|run=/spawn} => two_commands",
            "{#GG0000} => bad_hex", "{gradient #FF0000} => bad_gradient", "{#FF0000} => needs_angelica_color",
            "{rainbow} => needs_angelica", "{max(1)} => needs_two_values", "{min(1, 2} => missing_bracket",
            "{1, 2} => unexpected", "{round(1, 2, 3)} => round_values", "{icon:texture:} => unknown_texture",
            "{icon:texture:|run=/home} => unknown_texture", "{icon:clock|round} => icon_format" })
    void findsMistake(String line, String expectedKey) {
        List<InfoTextMistake> mistakes = InfoTextLine.read(line)
            .getMistakes();
        assertTrue(!mistakes.isEmpty(), "No mistake found in " + line);
        assertEquals(
            expectedKey,
            mistakes.get(0)
                .getKey());
    }

    @Test
    void lineEmptiedByIfIsHiddenButTypedEmptyLineStays() {
        assertNull(show("{if 1 > 2}a{end_if}"));
        assertNotNull(show(""));
    }

    @Test
    void tagIsOnlyAskedAgainWhenItsRefreshComesUp() {
        InfoTextLine line = InfoTextLine.read("{counter}");
        String first = line.getShown(false, 100)
            .getText();
        assertEquals(
            first,
            line.getShown(false, 119)
                .getText());
        assertEquals(
            String.valueOf(Integer.parseInt(first) + 1),
            line.getShown(false, 120)
                .getText());
    }
}
