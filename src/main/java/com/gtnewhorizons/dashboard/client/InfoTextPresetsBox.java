package com.gtnewhorizons.dashboard.client;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;

import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;

import com.gtnewhorizons.dashboard.client.infotext.InfoText;
import com.gtnewhorizons.dashboard.client.infotext.InfoTextIcon;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** The Info Text editor's ready-made lines, in groups, one per row, to click into the block. */
@SideOnly(Side.CLIENT)
final class InfoTextPresetsBox extends InfoTextListBox<InfoTextPresetsBox.Row> {

    private static final int TEXT_PADDING = 3;
    /** The half size icon plus a gap. */
    private static final int ICON_WIDTH = 10;

    // A group's heading, then its lines: the icon, then the text after it
    private static final Preset[] PRESETS = {
        // spotless:off
        Preset.heading("position"),
            Preset.line("compass", "X: {x}  Y: {y}  Z: {z}"),
            Preset.line("compass", "X: {exact_x|decimals=1}  Y: {exact_y|decimals=1}  Z: {exact_z|decimals=1}"),
            Preset.line("map", "Chunk: {chunk_x}, {chunk_z}"),
            Preset.line("map", "In chunk: {in_chunk_x}, {in_chunk_z}"),
            Preset.line("compass", "Facing: {facing}"),
            Preset.line("compass", "Yaw: {yaw|decimals=1}  Pitch: {pitch|decimals=1}"),
            Preset.line("feather", "Speed: {speed|decimals=1} blocks/s"),
        Preset.heading("world"),
            Preset.line("grass", "Biome: {biome}"),
            Preset.line("grass", "Biome: {biome} ({biome_id})"),
            Preset.line("obsidian", "Dimension: {dimension}"),
            Preset.line("obsidian", "Dimension: {dimension} ({dimension_id})"),
            Preset.line("iron_sword", "Difficulty: {difficulty}"),
            Preset.line("torch", "Light: {light}{if light < 8} (mobs can spawn at night){end_if}"),
            Preset.line("daylight_detector", "Sky light: {sky_light}"),
            Preset.line("water_bucket", "Weather: {weather}"),
            Preset.line("ender_pearl", "Moon: {moon_name}"),
            Preset.line("snowball", "Temperature: {temperature}"),
            Preset.line("water_bucket", "Rainfall: {rainfall}"),
            Preset.line("snowball", "{if can_snow}Snow falls here{end_if}"),
            Preset.line("slime_ball", "{if slime_chunk}Slime chunk{end_if}"),
        Preset.heading("look"),
            Preset.line("ender_eye", "Looking at: {look_block}"),
            Preset.line("ender_eye", "{if look_block != \"\"}{look_block} ({look_distance|decimals=1} blocks){end_if}"),
            Preset.line("torch", "{if look_block != \"\"}Light there: {look_light}{end_if}"),
            Preset.line("look_block", "{gray}Looking at: {if look_block != \"\"}{icon:look_block} {white}{look_block|copy} {dark_gray}/ {gray}ID: {white}{look_block_id|copy} {dark_gray}/ {gray}NrID: {white}{look_number_id|copy} {dark_gray}/ {gray}M: {white}{look_meta|copy}{else}{white}nothing{end_if}"),
        Preset.heading("time"),
            Preset.line("clock", "Day {day}, {time_24}"),
            Preset.line("book", "Year {year}, day {day % 365 + 1}"),
            Preset.line("clock", "Time: {time_12}"),
            Preset.line("clock", "{if is_day}Day{else}Night{end_if} ({day_time} ticks)"),
            Preset.line("bed", "{if is_night}Night, beds work{end_if}"),
            Preset.line("clock", "Clock: {real_time}"),
            Preset.line("paper", "{real_day_of_week}, {real_date}"),
            Preset.line("clock", "Playing for {play_time|time}"),
        Preset.heading("player"),
            Preset.line("golden_apple", "Health: {health|round} / {max_health|round}"),
            Preset.line("golden_apple:1", "{if absorption > 0}Absorption: {absorption|round}{end_if}"),
            Preset.line("cooked_beef", "Food: {food}  Saturation: {saturation|decimals=1}"),
            Preset.line("potion", "{if air < 10}Air: {air} / 10{end_if}"),
            Preset.line("iron_chestplate", "Armor: {armor}"),
            Preset.line("experience_bottle", "Level {xp_level} ({xp_total} XP)"),
            Preset.line("experience_bottle", "Level {xp_level}, {xp_progress|percent|round} to the next"),
            Preset.line("skull:3", "Player: {username}"),
        Preset.heading("movement"),
            Preset.line("leather_boots", "{if flying}Flying{else_if sprinting}Sprinting{else_if sneaking}Sneaking{end_if}"),
            Preset.line("saddle", "{if riding}Riding{end_if}"),
            Preset.line("saddle", "{if riding}Riding: {mount_name}{end_if}"),
            Preset.line("saddle", "{if mount_health > 0}Mount: {mount_health|round} / {mount_max_health|round}{end_if}"),
            Preset.line("water_bucket", "{if in_water}Swimming{end_if}"),
        Preset.heading("held"),
            Preset.line("held", "Holding: {held_name}"),
            Preset.line("held", "Holding: {held_count} ({held_total} in total)"),
            Preset.line("held", "Durability: {held_durability} / {held_max_durability}"),
            Preset.line("held", "Durability: {held_durability / held_max_durability|percent|round}"),
            Preset.line("held", "{gray}Holding: {if held_count > 0}{icon:held} {white}{held_name|copy} {dark_gray}/ {gray}ID: {white}{held_id|copy} {dark_gray}/ {gray}NrID: {white}{held_number_id|copy} {dark_gray}/ {gray}M: {white}{held_meta|copy}{else}{white}nothing{end_if}"),
        Preset.heading("armor"),
            Preset.line("helmet", "Helmet: {helmet_durability} / {helmet_max_durability}"),
            Preset.line("chestplate", "Chestplate: {chestplate_durability} / {chestplate_max_durability}"),
            Preset.line("leggings", "Leggings: {leggings_durability} / {leggings_max_durability}"),
            Preset.line("boots", "Boots: {boots_durability} / {boots_max_durability}"),
            Preset.line("helmet", "Helmet: {helmet_durability / helmet_max_durability|percent|round}"),
        Preset.heading("inventory"),
            Preset.line("chest", "Free slots: {free_slots}"),
            Preset.line("chest", "{if free_slots == 0}Inventory full!{end_if}"),
            Preset.line("held", "Slot: {hotbar_slot}"),
        Preset.heading("potions"),
            Preset.line("glass_bottle", "Effects ({potion_count}): {potions}"),
            Preset.line("glass_bottle", "Effects: {icon:effects}"),
            Preset.line("effect:speed", "{if speed_time > 0}Speed {speed_level}: {speed_time|time}{end_if}"),
            Preset.line("effect:night_vision", "{if night_vision_time > 0}Night vision: {night_vision_time|time}{end_if}"),
        Preset.heading("debug"),
            Preset.line("redstone", "FPS: {fps}"),
            Preset.line("redstone", "FPS: {fps}  Chunk updates: {chunk_updates}"),
            Preset.line("command_block", "Memory: {memory_used} / {memory_max} MB ({memory_used / memory_max|percent|round})"),
            Preset.line("spawn_egg:90", "Entities: {entities}"),
        Preset.heading("server"),
            Preset.line("skull:3", "Server: {server_name}"),
            Preset.line("skull:3", "{if server_address != \"\"}{server_name} ({server_address}){end_if}"),
            Preset.line("redstone_torch", "Ping: {ping} ms"),
            Preset.line("skull:3", "Players: {players}"),
            Preset.line("ender_eye", "View distance: {view_distance} chunks") };
        // spotless:on

    private final List<Row> rows = new ArrayList<>();

    /** onPick gets the clicked line. */
    InfoTextPresetsBox(FontRenderer font, Consumer<String> onPick) {
        super(font, onPick);
    }

    /** Each group whose heading matches the search, or only its lines that do. Groups without any are left out. */
    @Override
    void buildRows() {
        rows.clear();
        String query = getQuery();
        int textWidth = getRowsRight() - bounds.x - PADDING - TEXT_PADDING * 2 - ICON_WIDTH;
        Row heading = null;
        boolean headingMatches = false;
        for (Preset preset : PRESETS) {
            if (preset.isHeading()) {
                heading = new Row(preset, translate("group." + preset.group), null);
                headingMatches = query.isEmpty() || matches(heading.text, query);
                continue;
            }
            if (!headingMatches && !matches(preset.line, query)) {
                continue;
            }
            if (heading != null) {
                rows.add(heading);
                heading = null;
            }
            rows.add(
                new Row(preset, GuiHelpers.fitToWidth(font, preset.text, textWidth), InfoText.findIcon(preset.icon)));
        }
    }

    @Override
    int getRowCount() {
        return rows.size();
    }

    @Override
    void drawRow(int index, int rowY, Row hovered) {
        Row row = rows.get(index);
        if (row.preset.isHeading()) {
            drawHeading(row.text, rowY);
            return;
        }
        int left = bounds.x + PADDING;
        Gui.drawRect(left, rowY, getRowsRight(), rowY + ROW_HEIGHT - 1, ColorUtils.sectionHeader.getColor());
        if (row.icon != null) {
            row.icon.draw(left + TEXT_PADDING, rowY + 1);
        }
        font.drawStringWithShadow(
            row.text,
            left + TEXT_PADDING + ICON_WIDTH,
            rowY + 2,
            (row == hovered ? ColorUtils.buttonTextHovered : ColorUtils.buttonText).getColor());
    }

    @Override
    boolean isHeading(int index) {
        return rows.get(index).preset.isHeading();
    }

    @Override
    Row getItemAt(int index, int mouseX) {
        Row row = rows.get(index);
        return !row.preset.isHeading() && mouseX >= bounds.x + PADDING && mouseX < getRowsRight() ? row : null;
    }

    @Override
    String getText(Row row) {
        return row.preset.line;
    }

    /** The full line, only when its text had to be cut. */
    @Override
    List<String> getTooltip(Row row) {
        return row.text.equals(row.preset.text) ? null : Collections.singletonList(row.preset.line);
    }

    /** A shown heading or line, with its text cut to fit and its icon looked up once per build. */
    static final class Row {

        private final Preset preset;
        private final String text;
        private final InfoTextIcon icon;

        private Row(Preset preset, String text, InfoTextIcon icon) {
            this.preset = preset;
            this.text = text;
            this.icon = icon;
        }
    }

    /** A group's heading, or a line to click. */
    static final class Preset {

        private final String group;
        private final String icon;
        private final String text;
        private final String line;

        private Preset(String group, String icon, String text) {
            this.group = group;
            this.icon = icon;
            this.text = text;
            this.line = text != null ? withIcon(icon, text) : null;
        }

        /**
         * In front of the text, or right after a starting {if}, so the icon hides with the rest of the line. Not when
         * the text already has it.
         */
        private static String withIcon(String icon, String text) {
            String iconTag = "{icon:" + icon + "} ";
            if (text.contains(iconTag)) {
                return text;
            }
            if (!text.startsWith("{if ")) {
                return iconTag + text;
            }
            int ifEnd = text.indexOf('}') + 1;
            return text.substring(0, ifEnd) + iconTag + text.substring(ifEnd);
        }

        private static Preset heading(String group) {
            return new Preset(group, null, null);
        }

        private static Preset line(String icon, String text) {
            return new Preset(null, icon, text);
        }

        private boolean isHeading() {
            return line == null;
        }
    }
}
