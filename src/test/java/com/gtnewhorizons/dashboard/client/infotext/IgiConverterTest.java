package com.gtnewhorizons.dashboard.client.infotext;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mockStatic;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

/** An imported line must show what it showed in InGame Info XML, so players can switch without rewriting it. */
class IgiConverterTest {

    private static MockedStatic<InfoTextLine> icons;

    @BeforeAll
    static void setUp() {
        icons = mockStatic(InfoTextLine.class, Mockito.CALLS_REAL_METHODS);
        icons.when(() -> InfoTextLine.findIcon(anyString()))
            .thenAnswer(
                call -> call.<String>getArgument(0)
                    .contains("missing") ? null : (InfoTextIcon) (x, y) -> {});
    }

    @AfterAll
    static void tearDown() {
        icons.close();
    }

    /** One line written the way its files write it. */
    private static String convert(String line) throws IOException {
        String xml = "<config><lines at=\"topleft\"><line>" + line + "</line></lines></config>";
        IgiFile file = IgiFile.read(new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8)));
        return IgiConverter.convertLine(
            file.areas.get(IgiFile.Area.TOP_LEFT)
                .get(0));
    }

    @ParameterizedTest
    @CsvSource(
        delimiterString = " => ",
        value = { "<str>{gold}Hi $cthere</str> => {gold}Hi {red}there", "<var>fps</var> => {fps}",
            "<var>nextrain</var> => {next_rain}", "<var>bmlp</var> => {bloodmagic:lp|separators}",
            "<var>bmmaxlpNum</var> => {bloodmagic:max_lp}", "<var>gtnewore</var> => {gregtech:new_ore_gen}",
            "<var>tcwarpperm</var> => {thaumcraft:warp_permanent}",
            "<div><var>equippeddamage</var><num>2</num></div> => {(held_max_durability - held_durability) / 2}",
            "<var>bootsquantity</var> => {min(1, boots_number_id)}",
            "<var>mouseoverpowerstrong</var> => {look_power_out}",
            "<var>mctimeh</var> => {if hour < 10}0{end_if}{hour}",
            "<str>{potionduration0}</str> => {effect_1_time|time}",
            "<var>potioneffect0</var> => {effect_1_name}{if effect_1_level > 1} {effect_1_level|roman}{end_if}",
            "<var>pingicon</var><str>x</str> => {icon:ping} x",
            "<if><var>raining</var><str>wet</str><str>dry</str></if> => {if raining}wet{else}dry{end_if}",
            "<if><str>switched off</str></if> => ''",
            "<op><str>ge</str><var>fps</var><num>60</num><num>30</num><str>{green}</str><str>{yellow}</str>"
                + "<str>{red}</str></op> => {if fps >= 60}{green}{else_if fps >= 30}{yellow}{else}{red}{end_if}",
            "<max><var>fps</var><num>30</num><str>fast</str><str>slow</str></max> => {if fps > 30}fast{else}slow{end_if}",
            "<max><var>fps</var><num>30</num></max> => {max(fps, 30)}",
            "<round><var>fps</var><num>1</num></round> => {fps|decimals=1}",
            "<pct><var>health</var><num>20</num></pct> => {health / 20 * 100}",
            "<icon><str>minecraft:clock</str></icon> => {icon:minecraft:clock}",
            "<icon><str>thaumcraft:textures/aspects/aqua.png</str></icon> => {icon:texture:thaumcraft:textures/aspects/aqua.png}",
            "<icon><str>nomod:missing</str></icon> => ''", "<file><str>a.txt</str></file> => {igi:file}",
            "<trans/> => {igi:trans}" })
    void convertsLine(String line, String expected) throws IOException {
        assertEquals(expected, convert(line));
    }
}
