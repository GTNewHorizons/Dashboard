package com.gtnewhorizons.dashboard.client.infotext;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;

/** Files that work in InGame Info XML must read the same here, and files that could harm the game must not read. */
class IgiFileTest {

    private static IgiFile readSample() throws IOException {
        try (InputStream input = IgiFileTest.class.getResourceAsStream("/igi_sample.xml")) {
            return IgiFile.read(input);
        }
    }

    private static IgiFile read(String xml) throws IOException {
        return IgiFile.read(new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8)));
    }

    @Test
    void readsAreasLikeIgi() throws IOException {
        IgiFile file = readSample();
        assertEquals(
            Arrays.asList(IgiFile.Area.TOP_LEFT, IgiFile.Area.MIDDLE_CENTER, IgiFile.Area.BOTTOM_RIGHT),
            Arrays.asList(
                file.areas.keySet()
                    .toArray()));
        assertEquals(
            "kept",
            file.areas.get(IgiFile.Area.BOTTOM_RIGHT)
                .get(0)
                .get(0).text);
    }

    @Test
    void readsValuesInAnyLetterCaseAndOtherNames() throws IOException {
        List<List<IgiFile.Value>> lines = readSample().areas.get(IgiFile.Area.TOP_LEFT);
        IgiFile.Value written = lines.get(0)
            .get(1);
        assertEquals("str", written.type);
        assertEquals(" world", written.text);
        IgiFile.Value percent = lines.get(1)
            .get(0);
        assertEquals("pct", percent.type);
        assertEquals(2, percent.values.size());
    }

    @Test
    void brokenFileTellsTheLine() {
        IOException e = assertThrows(IOException.class, () -> read("<config>\n<lines at=\"topleft\">\n</config>"));
        assertTrue(
            e.getMessage()
                .startsWith("Line 3"),
            e.getMessage());
    }

    @Test
    void fileCanNotOpenOtherFiles() {
        assertThrows(
            IOException.class,
            () -> read("<!DOCTYPE config [<!ENTITY x SYSTEM \"file:///etc/hosts\">]><config>&x;</config>"));
    }
}
