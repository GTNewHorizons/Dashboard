package com.gtnewhorizons.dashboard.client.infotext;

import java.io.IOException;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.function.Function;
import java.util.regex.Pattern;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityClientPlayerMP;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.ResourceLocation;

import cpw.mods.fml.common.registry.GameData;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * One Info Text line, read once into pieces: plain text, and the parts in { } that are filled in when drawn. A
 * backslash before a brace keeps it as text.
 */
@SideOnly(Side.CLIENT)
final class InfoTextLine {

    static final String BROKEN = "{?}";
    /** Also as §R, which |uppercase makes of it. */
    private static final Pattern RESET = Pattern.compile("§[rR]");
    private static final Pattern FORMATTING = Pattern.compile("§.");
    private static final String EFFECT_PREFIX = "effect:";
    private static final String TEXTURE_PREFIX = "texture:";
    /** Every effect on you, side by side. */
    private static final String LIVE_EFFECTS = "effects";
    /** One effect on you by its place, like effect_1. */
    private static final String LIVE_EFFECT_NUMBER = "effect_[1-9]\\d?";
    private static final String LIVE_PING = "ping";

    private final List<Piece> pieces;
    private final List<InfoTextMistake> mistakes;
    /** Lines with an if are hidden while it leaves them empty. Lines typed empty stay, as spacers. */
    private final boolean hasIf;
    private final Shown[] kept = new Shown[2];
    private final int[] keptTicks = new int[2];
    private final boolean[] isKept = new boolean[2];

    private InfoTextLine(List<Piece> pieces, List<InfoTextMistake> mistakes, boolean hasIf) {
        this.pieces = pieces;
        this.mistakes = mistakes;
        this.hasIf = hasIf;
    }

    static InfoTextLine read(String line) {
        List<Piece> pieces = new ArrayList<>();
        List<InfoTextMistake> mistakes = new ArrayList<>();
        Deque<IfPiece> openIfs = new ArrayDeque<>();
        boolean hasIf = false;
        StringBuilder text = new StringBuilder();
        int index = 0;
        while (index < line.length()) {
            char current = line.charAt(index);
            if (current == '\\' && index + 1 < line.length() && isBrace(line.charAt(index + 1))) {
                text.append(line.charAt(index + 1));
                index += 2;
            } else if (current == '{') {
                List<Piece> target = openIfs.isEmpty() ? pieces : openIfs.peek().current;
                addText(target, text);
                int end = findPartEnd(line, index);
                String part = end < 0 ? null
                    : line.substring(index + 1, end)
                        .trim();
                index = end < 0 ? line.length() : end + 1;
                if (part != null && startsWithWord(part, "if")) {
                    IfPiece block = new IfPiece();
                    block.addBranch(part.substring(2), mistakes);
                    target.add(block);
                    openIfs.push(block);
                    hasIf = true;
                } else if (part != null && (startsWithWord(part, "else_if") || "else".equals(part))) {
                    String mistake = openIfs.isEmpty() ? "else_without_if"
                        : openIfs.peek().otherwise != null ? "after_else" : null;
                    if (mistake != null) {
                        target.add(brokenPiece(mistakes, mistake));
                    } else if ("else".equals(part)) {
                        openIfs.peek()
                            .startOtherwise();
                    } else {
                        openIfs.peek()
                            .addBranch(part.substring(7), mistakes);
                    }
                } else if ("end_if".equals(part)) {
                    if (openIfs.isEmpty()) {
                        target.add(brokenPiece(mistakes, "end_if_without_if"));
                    } else {
                        openIfs.pop();
                    }
                } else if (part != null && part.startsWith("icon:")) {
                    target.add(
                        readIcon(
                            part.substring("icon:".length())
                                .trim(),
                            mistakes));
                } else {
                    target.add(readPart(part, mistakes));
                }
            } else {
                text.append(current);
                index++;
            }
        }
        addText(openIfs.isEmpty() ? pieces : openIfs.peek().current, text);
        if (!openIfs.isEmpty()) {
            mistakes.add(new InfoTextMistake("unclosed_if"));
        }
        for (IfPiece block : openIfs) {
            block.broken = true;
        }
        return new InfoTextLine(pieces, mistakes, hasIf);
    }

    /** Like "if y < 40": the word, then a space or the end. */
    static boolean startsWithWord(String part, String word) {
        return part.startsWith(word) && (part.length() == word.length() || part.charAt(word.length()) == ' ');
    }

    /**
     * The first mistake inside one closed part, like "if y < 40" or "x|round", read the same way as in a line. Null
     * when
     * it reads fine. Mistakes between parts, like an {else} without an {if}, are left out.
     */
    static InfoTextMistake findMistake(String part) {
        List<InfoTextMistake> mistakes = new ArrayList<>();
        if (startsWithWord(part, "if")) {
            new IfPiece().addBranch(part.substring(2), mistakes);
        } else if (startsWithWord(part, "else_if")) {
            new IfPiece().addBranch(part.substring(7), mistakes);
        } else if (part.startsWith("icon:")) {
            readIcon(
                part.substring("icon:".length())
                    .trim(),
                mistakes);
        } else if (!"else".equals(part) && !"end_if".equals(part)) {
            readPart(part, mistakes);
        }
        return mistakes.isEmpty() ? null : mistakes.get(0);
    }

    private static Piece brokenPiece(List<InfoTextMistake> mistakes, InfoTextMistake mistake) {
        mistakes.add(mistake);
        return (out, tick, markMistakes) -> out.appendBroken(markMistakes);
    }

    private static Piece brokenPiece(List<InfoTextMistake> mistakes, String key) {
        return brokenPiece(mistakes, new InfoTextMistake(key));
    }

    static boolean isBrace(char character) {
        return character == '{' || character == '}';
    }

    /**
     * Where the part starting at this { ends. A } inside "quotes" does not count, unless the quote is never closed,
     * like while it is still being typed. -1 when the part has no end.
     */
    static int findPartEnd(String text, int open) {
        boolean inText = false;
        for (int i = open + 1; i < text.length(); i++) {
            char character = text.charAt(i);
            if (character == '"') {
                inText = !inText;
            } else if (character == '}' && !inText) {
                return i;
            }
        }
        return text.indexOf('}', open + 1);
    }

    private static void addText(List<Piece> pieces, StringBuilder text) {
        if (text.length() > 0) {
            String finished = text.toString();
            pieces.add((out, tick, markMistakes) -> out.text.append(finished));
            text.setLength(0);
        }
    }

    /**
     * Null when the part was never closed. A color or plain tag goes straight to its value, anything else is maths or a
     * check.
     */
    private static Piece readPart(String part, List<InfoTextMistake> mistakes) {
        if (part == null) {
            return brokenPiece(mistakes, "unclosed_part");
        }
        InfoTextColors.Code color = InfoTextColors.read(part);
        if (color != null) {
            if (color.isBroken()) {
                return brokenPiece(mistakes, color.getMistake());
            }
            if (color.getWarning() != null) {
                mistakes.add(color.getWarning());
            }
            return (out, tick, markMistakes) -> out.addFormatting(color);
        }
        InfoTextFormat format = InfoTextFormat.PLAIN;
        int formatStart = InfoTextFormat.findStart(part);
        if (formatStart >= 0) {
            format = InfoTextFormat.read(part.substring(formatStart + 1));
            if (format.isBroken()) {
                return brokenPiece(mistakes, format.getMistake());
            }
            part = part.substring(0, formatStart)
                .trim();
        }
        InfoTextFormat shownAs = format;
        InfoTag tag = InfoTags.find(part);
        if (tag != null) {
            return (out, tick, markMistakes) -> appendValue(out, tag.getValue(tick), shownAs);
        }
        InfoTextExpression expression = InfoTextExpression.read(part);
        if (expression.isBroken()) {
            return brokenPiece(mistakes, expression.getMistake());
        }
        return (out, tick, markMistakes) -> appendValue(out, expression.evaluate(tick), shownAs);
    }

    /** A reset inside the value goes back to the line's own color. */
    private static void appendValue(Shown out, Object value, InfoTextFormat format) {
        String text = format.apply(value);
        if (text == null) {
            out.text.append(BROKEN);
            return;
        }
        int start = out.text.length();
        out.text.append(
            RESET.matcher(text)
                .replaceAll("$0" + out.formatting));
        if ((format.isCopyable() || format.getCommand() != null) && hasVisibleText(text)) {
            out.clickPlaces.add(new ClickPlace(start, out.text.length(), format.getCommand()));
        }
    }

    /** An icon's name, and maybe the command a click on it runs, like clock|run=/time set day. */
    private static Piece readIcon(String typed, List<InfoTextMistake> mistakes) {
        int formatStart = InfoTextFormat.findStart(typed);
        if (formatStart < 0) {
            return readIconName(typed, mistakes);
        }
        String formats = typed.substring(formatStart + 1);
        if (formats.indexOf('|') >= 0 || !formats.replace(" ", "")
            .startsWith("run=")) {
            return brokenPiece(mistakes, "icon_format");
        }
        InfoTextFormat format = InfoTextFormat.read(formats);
        if (format.isBroken()) {
            return brokenPiece(mistakes, format.getMistake());
        }
        Piece icon = readIconName(
            typed.substring(0, formatStart)
                .trim(),
            mistakes);
        return (out, tick, markMistakes) -> {
            int start = out.text.length();
            int iconsBefore = out.getIconCount();
            icon.appendTo(out, tick, markMistakes);
            if (out.getIconCount() > iconsBefore) {
                out.clickPlaces.add(new ClickPlace(start, out.text.length(), format.getCommand()));
            }
        };
    }

    /**
     * One of your own items, like held or hotbar_1, the block you look at, the effects on you, all or one by its place
     * like effect_1, or your ping bars, which change as they do. Otherwise an item by its id, like minecraft:clock,
     * with its meta after another colon, like minecraft:wool:14, or an effect by its name or id, like effect:speed.
     */
    private static Piece readIconName(String name, List<InfoTextMistake> mistakes) {
        if (LIVE_EFFECTS.equals(name)) {
            return (out, tick, markMistakes) -> {
                EntityPlayer player = Minecraft.getMinecraft().thePlayer;
                if (player != null) {
                    for (PotionEffect effect : PotionInfoTags.getEffects(player)) {
                        out.addIcon(getEffectIcon(effect));
                    }
                }
            };
        }
        if (name.matches(LIVE_EFFECT_NUMBER)) {
            int number = Integer.parseInt(name.substring(name.indexOf('_') + 1));
            return (out, tick, markMistakes) -> {
                EntityPlayer player = Minecraft.getMinecraft().thePlayer;
                PotionEffect effect = player != null ? PotionInfoTags.getEffectAt(player, number) : null;
                if (effect != null) {
                    out.addIcon(getEffectIcon(effect));
                }
            };
        }
        if (LIVE_PING.equals(name)) {
            return (out, tick, markMistakes) -> {
                EntityClientPlayerMP player = Minecraft.getMinecraft().thePlayer;
                Integer ping = player != null ? VanillaInfoTags.getPing(player) : null;
                if (ping != null) {
                    out.addIcon((x, y) -> InfoText.drawPingIcon(ping, x, y));
                }
            };
        }
        Function<EntityPlayer, ItemStack> live = findLiveIcon(name);
        if (live != null) {
            return (out, tick, markMistakes) -> {
                EntityPlayer player = Minecraft.getMinecraft().thePlayer;
                ItemStack stack = player != null ? live.apply(player) : null;
                if (stack != null) {
                    out.addIcon(getItemIcon(stack));
                }
            };
        }
        InfoTextIcon icon = findFixedIcon(name);
        if (icon == null) {
            InfoTextMistake mistake;
            if (name.startsWith(EFFECT_PREFIX)) {
                mistake = new InfoTextMistake("unknown_effect", name.substring(EFFECT_PREFIX.length()));
            } else if (name.startsWith(TEXTURE_PREFIX)) {
                mistake = new InfoTextMistake("unknown_texture", name.substring(TEXTURE_PREFIX.length()));
            } else {
                mistake = new InfoTextMistake("unknown_item", name);
            }
            return brokenPiece(mistakes, mistake);
        }
        return (out, tick, markMistakes) -> out.addIcon(icon);
    }

    /** What {icon:name} shows right now. Null for an unknown name or an empty slot. */
    static InfoTextIcon findIcon(String name) {
        Function<EntityPlayer, ItemStack> live = findLiveIcon(name);
        if (live == null) {
            return findFixedIcon(name);
        }
        EntityPlayer player = Minecraft.getMinecraft().thePlayer;
        ItemStack stack = player != null ? live.apply(player) : null;
        return stack != null ? getItemIcon(stack) : null;
    }

    /** An item by its id, an effect by its name or id, or a picture by its path. Null when there is none. */
    private static InfoTextIcon findFixedIcon(String name) {
        if (name.startsWith(EFFECT_PREFIX)) {
            Potion potion = PotionInfoTags.findEffect(name.substring(EFFECT_PREFIX.length()));
            return potion != null ? getEffectIcon(new PotionEffect(potion.id, 0)) : null;
        }
        if (name.startsWith(TEXTURE_PREFIX)) {
            ResourceLocation texture = findTexture(name.substring(TEXTURE_PREFIX.length()));
            return texture != null ? (x, y) -> InfoText.drawTextureIcon(texture, x, y) : null;
        }
        ItemStack stack = findItem(name);
        return stack != null ? getItemIcon(stack) : null;
    }

    /**
     * Null when no mod or resource pack has a file there, so a typo shows as a mistake instead of Minecraft's missing
     * texture. Paths without a mod, like textures/items/apple.png, are Minecraft's.
     */
    private static ResourceLocation findTexture(String path) {
        if (path.isEmpty()) {
            return null;
        }
        ResourceLocation texture = new ResourceLocation(path);
        try {
            // Opening it is the only way to ask, so it is closed right away
            Minecraft.getMinecraft()
                .getResourceManager()
                .getResource(texture)
                .getInputStream()
                .close();
            return texture;
        } catch (IOException e) {
            return null;
        }
    }

    private static InfoTextIcon getItemIcon(ItemStack stack) {
        return (x, y) -> InfoText.drawItemIcon(stack, x, y);
    }

    private static InfoTextIcon getEffectIcon(PotionEffect effect) {
        Potion potion = Potion.potionTypes[effect.getPotionID()];
        return (x, y) -> InfoText.drawEffectIcon(potion, effect, x, y);
    }

    /** Null when the name is not a live item. Empty slots give null, which draws nothing. */
    private static Function<EntityPlayer, ItemStack> findLiveIcon(String name) {
        if (name.matches("hotbar_[1-9]")) {
            int slot = name.charAt(name.length() - 1) - '1';
            return player -> player.inventory.getStackInSlot(slot);
        }
        return switch (name) {
            case "held" -> EntityPlayer::getHeldItem;
            case "look_block" -> VanillaInfoTags::getLookedBlock;
            // Minecraft counts armor from the feet up
            case "helmet" -> player -> player.getCurrentArmor(3);
            case "chestplate" -> player -> player.getCurrentArmor(2);
            case "leggings" -> player -> player.getCurrentArmor(1);
            case "boots" -> player -> player.getCurrentArmor(0);
            default -> null;
        };
    }

    /** Null when no item has that id. Ids without a mod, like clock, are Minecraft's. */
    private static ItemStack findItem(String name) {
        String id = name;
        int meta = 0;
        int lastColon = name.lastIndexOf(':');
        if (lastColon > 0 && lastColon < name.length() - 1
            && name.substring(lastColon + 1)
                .chars()
                .allMatch(Character::isDigit)) {
            try {
                meta = Integer.parseInt(name.substring(lastColon + 1));
            } catch (NumberFormatException e) {
                return null;
            }
            id = name.substring(0, lastColon);
        }
        if (id.indexOf(':') < 0) {
            id = "minecraft:" + id;
        }
        Item item = GameData.getItemRegistry()
            .getObject(id);
        return item != null ? new ItemStack(item, 1, meta) : null;
    }

    /**
     * The line as it is drawn right now, or null while an if leaves it empty. Marking makes the {?} of mistakes red.
     */
    Shown getShown(boolean markMistakes) {
        return getShown(markMistakes, InfoTags.getTick());
    }

    Shown getShown(boolean markMistakes, int tick) {
        int slot = markMistakes ? 1 : 0;
        if (isKept[slot] && keptTicks[slot] == tick) {
            return kept[slot];
        }
        Shown out = new Shown();
        appendAll(pieces, out, tick, markMistakes);
        kept[slot] = hasIf && out.icons.isEmpty() && !hasVisibleText(out.text) ? null : out;
        keptTicks[slot] = tick;
        isKept[slot] = true;
        return kept[slot];
    }

    /** Anything but § codes. Minecraft's own check misses Angelica's codes, like the six digits of a hex color. */
    private static boolean hasVisibleText(CharSequence text) {
        for (int i = 0; i < text.length(); i++) {
            if (text.charAt(i) == '§') {
                i++;
            } else {
                return true;
            }
        }
        return false;
    }

    List<InfoTextMistake> getMistakes() {
        return mistakes;
    }

    private static void appendAll(List<Piece> pieces, Shown out, int tick, boolean markMistakes) {
        for (Piece piece : pieces) {
            piece.appendTo(out, tick, markMistakes);
        }
    }

    /** A line as drawn: its text, with room left at each icon's place. */
    static final class Shown {

        private final StringBuilder text = new StringBuilder();
        private final List<InfoTextIcon> icons = new ArrayList<>(0);
        private final List<Integer> iconPlaces = new ArrayList<>(0);
        private final List<ClickPlace> clickPlaces = new ArrayList<>(0);
        private final StringBuilder formatting = new StringBuilder();
        private String finished;
        private int width = -1;
        private int[] iconXs;
        private boolean clickPlacesMeasured;

        /** Like Minecraft, a color also ends the styles before it. */
        private void addFormatting(InfoTextColors.Code added) {
            String code = added.get();
            text.append(code);
            if (added.startsOver()) {
                formatting.setLength(0);
            }
            formatting.append(code);
        }

        private void appendBroken(boolean markMistakes) {
            if (markMistakes) {
                text.append(EnumChatFormatting.RED)
                    .append(BROKEN)
                    .append(EnumChatFormatting.RESET)
                    .append(formatting);
            } else {
                text.append(BROKEN);
            }
        }

        private void addIcon(InfoTextIcon icon) {
            icons.add(icon);
            iconPlaces.add(text.length());
            appendIconRoom();
        }

        /** Spaces at least as wide as an icon. */
        private void appendIconRoom() {
            int spaceWidth = Math.max(1, Minecraft.getMinecraft().fontRenderer.getCharWidth(' '));
            for (int room = 0; room < InfoText.ITEM_ICON_SIZE; room += spaceWidth) {
                text.append(' ');
            }
        }

        String getText() {
            if (finished == null) {
                finished = text.toString();
            }
            return finished;
        }

        /** Measured once, since the same line is measured and drawn many times a tick. */
        int getWidth(FontRenderer font) {
            if (width < 0) {
                width = font.getStringWidth(getText());
            }
            return width;
        }

        int getIconCount() {
            return icons.size();
        }

        InfoTextIcon getIcon(int index) {
            return icons.get(index);
        }

        /** From the line's left edge. */
        int getIconX(int index, FontRenderer font) {
            if (iconXs == null) {
                iconXs = new int[icons.size()];
                for (int i = 0; i < iconXs.length; i++) {
                    iconXs[i] = font.getStringWidth(getText().substring(0, iconPlaces.get(i)));
                }
            }
            return iconXs[index];
        }

        /** Each value with |copy or |run=, measured. */
        List<ClickPlace> getClickPlaces(FontRenderer font) {
            if (!clickPlacesMeasured) {
                for (ClickPlace place : clickPlaces) {
                    place.left = font.getStringWidth(getText().substring(0, place.start));
                    place.right = font.getStringWidth(getText().substring(0, place.end));
                }
                clickPlacesMeasured = true;
            }
            return clickPlaces;
        }

        /** The value without colors. */
        String getPlainText(ClickPlace place) {
            return removeFormatting(getText().substring(place.start, place.end));
        }

        /** The whole line without colors, and without the room its icons take up. */
        String getPlainText() {
            return removeFormatting(getText()).replaceAll(" {2,}", " ")
                .trim();
        }

        private static String removeFormatting(String text) {
            return FORMATTING.matcher(text)
                .replaceAll("");
        }
    }

    /** A value you can click while chat is open. */
    static final class ClickPlace {

        private final int start;
        private final int end;
        /** Null when a click copies the value. */
        final String command;
        int left;
        int right;

        private ClickPlace(int start, int end, String command) {
            this.start = start;
            this.end = end;
            this.command = command;
        }
    }

    private interface Piece {

        void appendTo(Shown out, int tick, boolean markMistakes);
    }

    /** An {if} block with its {else_if} and {else} parts. Shows the first part whose check is true. */
    private static final class IfPiece implements Piece {

        private final List<InfoTextExpression> checks = new ArrayList<>();
        private final List<List<Piece>> branches = new ArrayList<>();
        private List<Piece> otherwise;
        private List<Piece> current;
        private boolean broken;

        private void addBranch(String check, List<InfoTextMistake> mistakes) {
            InfoTextExpression expression = InfoTextExpression.read(check);
            if (expression.isBroken()) {
                mistakes.add(expression.getMistake());
                broken = true;
            } else if (!expression.canBeCheck()) {
                mistakes.add(new InfoTextMistake("not_a_check", check.trim()));
                broken = true;
            }
            checks.add(expression);
            current = new ArrayList<>();
            branches.add(current);
        }

        private void startOtherwise() {
            otherwise = new ArrayList<>();
            current = otherwise;
        }

        @Override
        public void appendTo(Shown out, int tick, boolean markMistakes) {
            if (broken) {
                out.appendBroken(markMistakes);
                return;
            }
            for (int i = 0; i < checks.size(); i++) {
                Object result = checks.get(i)
                    .evaluate(tick);
                if (!(result instanceof Boolean)) {
                    out.appendBroken(markMistakes && result != null);
                    return;
                }
                if ((Boolean) result) {
                    appendAll(branches.get(i), out, tick, markMistakes);
                    return;
                }
            }
            if (otherwise != null) {
                appendAll(otherwise, out, tick, markMistakes);
            }
        }
    }
}
