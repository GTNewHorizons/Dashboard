package com.gtnewhorizons.dashboard.client.infotext;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

import net.minecraft.client.Minecraft;
import net.minecraft.util.MathHelper;
import net.minecraft.util.StatCollector;
import net.minecraftforge.common.config.Configuration;

import com.gtnewhorizons.dashboard.client.HudLayout;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Turns the InGame Info XML file the player uses into Info Text blocks, one per screen area it draws at. */
@SideOnly(Side.CLIENT)
public final class IgiImport {

    private static final String DEFAULT_FILE_NAME = "InGameInfo.xml";
    private static final int DEFAULT_SCALE = 10;
    private static final Pattern OFFSET = Pattern.compile("-?\\d{1,6} -?\\d{1,6}");

    private IgiImport() {}

    /**
     * Adds the blocks to the active layout. Its second file, which its toggle key switches to, goes into the next
     * layout, so the layout key switches between them the same way. Throws with a message ready to show when nothing
     * was added.
     */
    public static Result importFiles(int maxBlocks) throws Failure {
        Configuration config = readConfig();
        String fileName = readFileName(config);
        if (!fileName.toLowerCase(Locale.ROOT)
            .endsWith(".xml")) {
            throw new Failure("not_xml", fileName);
        }
        File file = findFile(fileName);
        if (file == null) {
            throw new Failure("no_file", "config/InGameInfoXML/" + fileName);
        }
        List<String> ids = importFile(file, config, maxBlocks);
        File second = findFile(getSecondName(fileName));
        if (second == null) {
            return new Result(
                ids,
                StatCollector.translateToLocalFormatted("dashboard.info_text.import.done", ids.size(), file.getName()));
        }
        int active = HudLayout.getActiveLayout();
        int layout = active % HudLayout.LAYOUT_COUNT + 1;
        HudLayout.loadLayout(layout);
        try {
            int added = importFile(second, config, maxBlocks).size();
            return new Result(
                ids,
                StatCollector.translateToLocalFormatted(
                    "dashboard.info_text.import.done_second",
                    ids.size(),
                    file.getName(),
                    added,
                    second.getName(),
                    layout));
        } catch (Failure e) {
            return new Result(
                ids,
                StatCollector.translateToLocalFormatted(
                    "dashboard.info_text.import.second_failed",
                    ids.size(),
                    file.getName(),
                    second.getName(),
                    layout,
                    e.getMessage()));
        } finally {
            HudLayout.loadLayout(active);
        }
    }

    /** Adds one file's blocks to the active layout and gives their ids. */
    private static List<String> importFile(File file, Configuration config, int maxBlocks) throws Failure {
        IgiFile read;
        try {
            read = IgiFile.read(file);
        } catch (IOException e) {
            throw new Failure("unreadable", file.getName(), e.getMessage());
        }

        Map<IgiFile.Area, List<String>> areas = new EnumMap<>(IgiFile.Area.class);
        for (Map.Entry<IgiFile.Area, List<List<IgiFile.Value>>> entry : read.areas.entrySet()) {
            List<String> lines = new ArrayList<>();
            for (List<IgiFile.Value> line : entry.getValue()) {
                String converted = IgiConverter.convertLine(line);
                // It hides empty lines, so ones that can never show are left out
                if (!converted.isEmpty()) {
                    lines.add(converted);
                }
            }
            if (!lines.isEmpty()) {
                areas.put(entry.getKey(), lines);
            }
        }
        if (areas.isEmpty()) {
            throw new Failure("no_lines", file.getName());
        }
        if (areas.size() > maxBlocks - HudLayout.getInfoTextBlocks()
            .size()) {
            throw new Failure("no_room", areas.size());
        }

        int guiScale = HudLayout.getGameGuiScale();
        int sizeStep = toSizeStep(guiScale, readScale(config));
        float scale = Math.max(1, guiScale + sizeStep) / (float) guiScale;

        List<String> ids = new ArrayList<>();
        for (Map.Entry<IgiFile.Area, List<String>> entry : areas.entrySet()) {
            IgiFile.Area area = entry.getKey();
            String id = HudLayout.addInfoTextBlock();
            InfoTextBlock block = HudLayout.getInfoTextBlocks()
                .get(id);
            block.name = StatCollector.translateToLocal(
                "dashboard.info_text.import.area." + area.name()
                    .toLowerCase(Locale.ROOT));
            block.alignment = area.alignment;
            List<String> lines = entry.getValue();
            if (area.getAnchorY() == 1) {
                Collections.reverse(lines);
            }
            block.lines.addAll(lines);

            int height = area.getAnchorY() == 0.5F ? InfoText.measure(block, 0, 0).height : 0;
            int[] offset = toOffset(area, readOffset(config, area), scale, height);
            HudLayout.pinInfoTextBlock(id, area.getAnchorX(), area.getAnchorY(), offset[0], offset[1], sizeStep);
            ids.add(id);
        }
        return ids;
    }

    /** Dashboard only sizes in whole GUI scales, so its scale becomes the closest one. */
    static int toSizeStep(int guiScale, float igiScale) {
        return MathHelper
            .clamp_int(Math.round(guiScale * igiScale) - guiScale, -HudLayout.MAX_SIZE_STEP, HudLayout.MAX_SIZE_STEP);
    }

    /**
     * Its move of the area as Dashboard's offset from the area's anchor, grown with the block's scale like it does
     * there. The height, unscaled, is only needed for middle areas.
     */
    static int[] toOffset(IgiFile.Area area, int[] igiOffset, float scale, int height) {
        float offsetY = igiOffset[1];
        if (area.getAnchorY() == 0.5F) {
            offsetY += height / 2F;
        } else if (area.getAnchorY() == 1) {
            offsetY -= 1;
        }
        return new int[] { Math.round(igiOffset[0] * scale), Math.round(offsetY * scale) };
    }

    /** Null when there is none. */
    private static Configuration readConfig() {
        File file = new File(getConfigFolder(), "InGameInfoXML.cfg");
        return file.isFile() ? new Configuration(file) : null;
    }

    /** The name set in its config, which players can change. */
    private static String readFileName(Configuration config) {
        if (config == null) {
            return DEFAULT_FILE_NAME;
        }
        String name = config.get(Configuration.CATEGORY_GENERAL, "filename", DEFAULT_FILE_NAME)
            .getString()
            .trim();
        return name.isEmpty() ? DEFAULT_FILE_NAME : name;
    }

    /** Its config keeps the scale in tenths, from 1 to 20. */
    private static float readScale(Configuration config) {
        int tenths = config != null ? config.get(Configuration.CATEGORY_GENERAL, "scale(new)", DEFAULT_SCALE)
            .getInt(DEFAULT_SCALE) : DEFAULT_SCALE;
        return MathHelper.clamp_int(tenths, 1, 20) / 10F;
    }

    /** How far it moves the area, x and y. Its default when the config has none or a broken one. */
    private static int[] readOffset(Configuration config, IgiFile.Area area) {
        String text = config != null ? config.get("alignment", area.getConfigName(), area.defaultOffset)
            .getString()
            .trim() : area.defaultOffset;
        if (!OFFSET.matcher(text)
            .matches()) {
            text = area.defaultOffset;
        }
        String[] parts = text.split(" ");
        return new int[] { Integer.parseInt(parts[0]), Integer.parseInt(parts[1]) };
    }

    /**
     * Like InGame Info XML: the file for the game's language first, like InGameInfo_de_DE.xml, then the plain one. When
     * only other languages have one, en_US or else the first by name. Null when there is none.
     */
    private static File findFile(String fileName) {
        File folder = new File(getConfigFolder(), "InGameInfoXML");
        String language = Minecraft.getMinecraft()
            .getLanguageManager()
            .getCurrentLanguage()
            .getLanguageCode();
        String[] parts = fileName.split("\\.", 2);
        String extension = parts.length > 1 ? "." + parts[1] : "";
        File local = new File(folder, parts[0] + "_" + language + extension);
        if (local.isFile()) {
            return local;
        }
        File plain = new File(folder, fileName);
        if (plain.isFile()) {
            return plain;
        }
        File english = new File(folder, parts[0] + "_en_US" + extension);
        if (english.isFile()) {
            return english;
        }
        Pattern otherLanguage = Pattern
            .compile(Pattern.quote(parts[0]) + "_[a-zA-Z]{2,3}_[a-zA-Z]{2}" + Pattern.quote(extension));
        File[] others = folder.listFiles(
            file -> file.isFile() && otherLanguage.matcher(file.getName())
                .matches());
        if (others == null || others.length == 0) {
            return null;
        }
        Arrays.sort(others);
        return others[0];
    }

    /** Like InGame Info XML: a 2 before the last dot, like InGameInfo2.xml. */
    private static String getSecondName(String fileName) {
        int dot = fileName.lastIndexOf('.');
        return fileName.substring(0, dot) + "2" + fileName.substring(dot);
    }

    private static File getConfigFolder() {
        return new File(Minecraft.getMinecraft().mcDataDir, "config");
    }

    /** The blocks added to the active layout, and what was done. */
    public static final class Result {

        public final List<String> ids;
        public final String message;

        private Result(List<String> ids, String message) {
            this.ids = ids;
            this.message = message;
        }
    }

    /** Why nothing was imported, translated. */
    public static final class Failure extends Exception {

        private Failure(String key, Object... values) {
            super(StatCollector.translateToLocalFormatted("dashboard.info_text.import." + key, values));
        }
    }
}
