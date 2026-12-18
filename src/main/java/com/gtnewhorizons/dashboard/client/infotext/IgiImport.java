package com.gtnewhorizons.dashboard.client.infotext;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import net.minecraft.client.Minecraft;
import net.minecraft.util.StatCollector;
import net.minecraftforge.common.config.Configuration;

import com.gtnewhorizons.dashboard.client.HudLayout;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Turns the InGame Info XML file the player uses into Info Text blocks, one per screen area it draws at. */
@SideOnly(Side.CLIENT)
public final class IgiImport {

    private static final String DEFAULT_FILE_NAME = "InGameInfo.xml";

    private IgiImport() {}

    /**
     * Adds the blocks to the active layout and gives their ids. Throws with a message ready to show when nothing was
     * added.
     */
    public static List<String> importFile(int roomForBlocks) throws Failure {
        String fileName = readFileName();
        if (!fileName.toLowerCase(Locale.ROOT)
            .endsWith(".xml")) {
            throw new Failure("not_xml", fileName);
        }
        File file = findFile(fileName);
        if (file == null) {
            throw new Failure("no_file", "config/InGameInfoXML/" + fileName);
        }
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
        if (areas.size() > roomForBlocks) {
            throw new Failure("no_room", areas.size());
        }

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
            block.lines.addAll(entry.getValue());
            HudLayout.pinInfoTextBlock(id, area.getAnchorX(), area.getAnchorY());
            ids.add(id);
        }
        return ids;
    }

    /** The name set in its config, which players can change. */
    private static String readFileName() {
        File config = new File(getConfigFolder(), "InGameInfoXML.cfg");
        if (!config.isFile()) {
            return DEFAULT_FILE_NAME;
        }
        String name = new Configuration(config).get(Configuration.CATEGORY_GENERAL, "filename", DEFAULT_FILE_NAME)
            .getString()
            .trim();
        return name.isEmpty() ? DEFAULT_FILE_NAME : name;
    }

    /**
     * Like InGame Info XML: the file for the game's language first, like InGameInfo_de_DE.xml. Null when neither is
     * there.
     */
    private static File findFile(String fileName) {
        File folder = new File(getConfigFolder(), "InGameInfoXML");
        String language = Minecraft.getMinecraft()
            .getLanguageManager()
            .getCurrentLanguage()
            .getLanguageCode();
        String[] parts = fileName.split("\\.", 2);
        File local = new File(folder, parts[0] + "_" + language + (parts.length > 1 ? "." + parts[1] : ""));
        if (local.isFile()) {
            return local;
        }
        File plain = new File(folder, fileName);
        return plain.isFile() ? plain : null;
    }

    private static File getConfigFolder() {
        return new File(Minecraft.getMinecraft().mcDataDir, "config");
    }

    /** Why nothing was imported, translated. */
    public static final class Failure extends Exception {

        private Failure(String key, Object... values) {
            super(StatCollector.translateToLocalFormatted("dashboard.info_text.import." + key, values));
        }
    }
}
