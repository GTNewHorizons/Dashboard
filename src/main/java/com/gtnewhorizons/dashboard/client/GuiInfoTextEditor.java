package com.gtnewhorizons.dashboard.client;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Consumer;

import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;

import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

import com.gtnewhorizons.dashboard.api.HudBounds;
import com.gtnewhorizons.dashboard.client.infotext.IgiImport;
import com.gtnewhorizons.dashboard.client.infotext.InfoText;
import com.gtnewhorizons.dashboard.client.infotext.InfoTextBlock;
import com.gtnewhorizons.dashboard.client.infotext.InfoTextRows;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * Writes the active layout's Info Text: blocks on the left, the chosen block's lines on the right, its preview below.
 */
@SideOnly(Side.CLIENT)
public class GuiInfoTextEditor extends GuiScreen {

    private static final int BUTTON_DONE = 0;
    private static final int BUTTON_NEW_BLOCK = 1;
    private static final int BUTTON_REMOVE_BLOCK = 2;
    private static final int BUTTON_ALIGN = 3;
    private static final int BUTTON_ADD_LINE = 4;
    private static final int BUTTON_RENAME = 5;
    private static final int BUTTON_VIEW = 6;
    private static final int BUTTON_PREVIEW = 7;
    private static final int BUTTON_SYNTAX = 8;
    private static final int BUTTON_IMPORT = 9;
    private static final int BUTTON_COPY = 10;
    private static final int BUTTON_LAYOUT = 11;
    /** Plus the panel's place in {@link Panel}. */
    private static final int BUTTON_PANEL = 50;
    /** Plus the block's place in the list. */
    private static final int BUTTON_BLOCK = 100;
    /** Plus the line's index times 3, plus one of the line actions. */
    private static final int BUTTON_LINE = 1000;
    private static final int LINE_UP = 0;
    private static final int LINE_DOWN = 1;
    private static final int LINE_REMOVE = 2;
    private static final int TITLE_Y = 8;
    private static final int TOP = 28;
    private static final int MARGIN = 10;
    private static final int GAP = 6;
    private static final int ROW_HEIGHT = GuiHelpers.BUTTON_HEIGHT + 3;
    private static final int BLOCK_LIST_WIDTH = 110;
    private static final int ALIGN_WIDTH = 80;
    private static final int SMALL_BUTTON = 20;
    private static final int PREVIEW_PADDING = 4;
    private static final int BOTTOM_HEIGHT = 30;
    private static final int BOTTOM_BUTTON_WIDTH = 100;
    /** Per if a row sits inside, in the Expanded view. */
    private static final int INDENT = 12;
    // Limits
    private static final int MAX_LENGTH = 10000;
    private static final int MAX_NAME_LENGTH = 32;
    private static final int MAX_LINES = 100;
    private static final int MAX_BLOCKS = 20;
    private static final Panel[] PANELS = Panel.values();

    private static boolean expandedView;
    private static boolean previewShown = true;
    private static boolean syntaxHighlight = true;

    private final GuiScreen parent;
    private final List<RowField> rowFields = new ArrayList<>();
    private final List<List<String>> lineRows = new ArrayList<>();
    private final Map<String, InfoTextHistory> histories = new HashMap<>();
    /** Kept through rebuilds, since the click that starts the hold causes one. */
    private final HoldButton removeBlockButton = new HoldButton(
        BUTTON_REMOVE_BLOCK,
        BLOCK_LIST_WIDTH,
        translate("remove_block"),
        this::removeBlock);
    private boolean typedSinceSplit;
    private Map<String, InfoTextBlock> blocks;
    private List<String> blockIds = new ArrayList<>();
    private String selectedId;
    /** Only while renaming, in place of the block's title. */
    private GuiTextField nameField;
    private boolean renaming;
    private String shownTitle;
    private final Scrollbar blocksScrollbar = new Scrollbar();
    private final Scrollbar linesScrollbar = new Scrollbar();
    private int shownFirstBlock;
    private int shownFirstRow;
    private int shownFirstLine;
    private boolean showSelectedBlock;
    private int rightX;
    private int rightWidth;
    private int separatorX;
    private int viewSeparatorX;
    private int previewTop;
    private int previewLines;
    private int previewWidth;
    /** Null while closed, then the preview takes the whole width. */
    private Panel openPanel = Panel.TAGS;
    private InfoTextTagsBox tagsBox;
    private InfoTextPresetsBox presetsBox;
    private InfoTextColorGrid colorGrid;
    private boolean colorGridShown;
    private int focusLine = -1;
    private boolean rebuildNeeded;
    private List<CopySource> copySources;
    private String message;
    private boolean messageFailed;
    private String shownMessage;
    private HudBounds messageBounds;

    public GuiInfoTextEditor(GuiScreen parent) {
        this.parent = parent;
    }

    @Override
    public void initGui() {
        Keyboard.enableRepeatEvents(true);
        RowField focused = getFocusedField();
        int keptLine = focusLine >= 0 ? focusLine : focused != null ? focused.line : -1;
        int keptRow = focusLine < 0 && focused != null ? focused.row : 0;
        // Counted in the whole line, since its rows can be cut differently after the rebuild
        int keptCursor = -1;
        int keptSelection = -1;
        if (focusLine < 0 && focused != null) {
            int rowStart = getRowStart(focused.line, focused.row);
            keptCursor = rowStart + focused.box.getCursorPosition();
            keptSelection = rowStart + focused.box.getSelectionEnd();
        }
        String typedName = nameField != null ? nameField.getText() : null;
        buttonList.clear();
        rowFields.clear();
        nameField = null;
        colorGridShown = false;
        blocks = HudLayout.getInfoTextBlocks();
        if (selectedId == null || !blocks.containsKey(selectedId)) {
            selectedId = blocks.isEmpty() ? null
                : blocks.keySet()
                    .iterator()
                    .next();
        }

        // The block buttons stay at the bottom, the list grows down towards them, then scrolls
        int removeBlockY = height - BOTTOM_HEIGHT - GuiHelpers.BUTTON_HEIGHT;
        int newBlockY = removeBlockY - ROW_HEIGHT;
        int importY = newBlockY - ROW_HEIGHT;
        int copyY = importY - ROW_HEIGHT;
        int roomForBlocks = copyY - GAP - TOP + ROW_HEIGHT - GuiHelpers.BUTTON_HEIGHT;
        boolean copying = copySources != null;
        int listSize = copying ? copySources.size() : blocks.size();
        int visibleBlocks = Math.min(listSize, Math.max(1, roomForBlocks / ROW_HEIGHT));
        blocksScrollbar.place(
            MARGIN + BLOCK_LIST_WIDTH - Scrollbar.WIDTH,
            TOP,
            visibleBlocks * ROW_HEIGHT - (ROW_HEIGHT - GuiHelpers.BUTTON_HEIGHT),
            listSize,
            visibleBlocks);
        blockIds = new ArrayList<>(blocks.keySet());
        if (showSelectedBlock) {
            blocksScrollbar.scrollTo(blockIds.indexOf(selectedId));
            showSelectedBlock = false;
        }
        shownFirstBlock = blocksScrollbar.getFirst();
        int blockWidth = BLOCK_LIST_WIDTH - (blocksScrollbar.isNeeded() ? Scrollbar.WIDTH + 2 : 0);
        int y = TOP;
        for (int index = shownFirstBlock; index < shownFirstBlock + visibleBlocks; index++) {
            String id = copying ? null : blockIds.get(index);
            GuiButton button = GuiHelpers.button(BUTTON_BLOCK + index, MARGIN, blockWidth, getListName(index));
            button.yPosition = y;
            button.enabled = copying || !id.equals(selectedId);
            buttonList.add(button);
            y += ROW_HEIGHT;
        }
        addButton(
            BUTTON_LAYOUT,
            MARGIN,
            (TOP - GuiHelpers.BUTTON_HEIGHT) / 2,
            BLOCK_LIST_WIDTH,
            StatCollector.translateToLocalFormatted(
                "dashboard.info_text.layout",
                HudLayout.getActiveLayout(),
                HudLayout.LAYOUT_COUNT));
        boolean hasRoom = blocks.size() < MAX_BLOCKS;
        addButton(
            BUTTON_COPY,
            MARGIN,
            copyY,
            BLOCK_LIST_WIDTH,
            translate(copying ? "copy.cancel" : "copy")).enabled = copying || hasRoom;
        addButton(BUTTON_IMPORT, MARGIN, importY, BLOCK_LIST_WIDTH, translate("import")).enabled = hasRoom && !copying;
        addButton(BUTTON_NEW_BLOCK, MARGIN, newBlockY, BLOCK_LIST_WIDTH, translate("new_block")).enabled = hasRoom
            && !copying;
        removeBlockButton.xPosition = MARGIN;
        removeBlockButton.yPosition = removeBlockY;
        removeBlockButton.enabled = selectedId != null && !copying;
        buttonList.add(removeBlockButton);
        String done = StatCollector.translateToLocal("dashboard.editor.button.done");
        int doneWidth = ButtonFit.getWidth(done, BOTTOM_BUTTON_WIDTH);
        addButton(
            BUTTON_DONE,
            width / 2 - doneWidth / 2,
            height - BOTTOM_HEIGHT + (BOTTOM_HEIGHT - GuiHelpers.BUTTON_HEIGHT) / 2,
            doneWidth,
            done);
        int messageWidth = width / 2 - doneWidth / 2 - GAP - MARGIN;
        messageBounds = new HudBounds(MARGIN, height - BOTTOM_HEIGHT, messageWidth, BOTTOM_HEIGHT);
        shownMessage = message != null ? GuiHelpers.fitToWidth(fontRendererObj, message, messageWidth) : null;

        rightX = MARGIN + BLOCK_LIST_WIDTH + GAP * 2;
        rightWidth = width - rightX - MARGIN;
        InfoTextBlock block = getSelected();
        if (block == null) {
            renaming = false;
            linesScrollbar.place(0, 0, 0, 0, 0);
            shownFirstRow = 0;
            shownFirstLine = 0;
            return;
        }
        int addLineX = rightX + rightWidth - SMALL_BUTTON;
        separatorX = addLineX - GAP - 1;
        int syntaxX = separatorX - GAP - SMALL_BUTTON;
        int viewX = syntaxX - 2 - SMALL_BUTTON;
        int previewX = viewX - 2 - SMALL_BUTTON;
        viewSeparatorX = previewX - GAP - 1;
        int alignWidth = ButtonFit.getWidth(
            ALIGN_WIDTH,
            Arrays.stream(InfoTextBlock.Alignment.values())
                .map(GuiInfoTextEditor::getAlignLabel)
                .toArray(String[]::new));
        int alignX = viewSeparatorX - GAP - alignWidth;
        int renameX = alignX - 2 - SMALL_BUTTON;
        int titleWidth = renameX - GAP - rightX;
        shownTitle = GuiHelpers.fitToWidth(fontRendererObj, getBlockName(selectedId), titleWidth);
        if (renaming) {
            nameField = withText(
                new GuiTextField(fontRendererObj, rightX, TOP, titleWidth, GuiHelpers.BUTTON_HEIGHT),
                typedName != null ? typedName : InfoText.getName(selectedId, block));
            nameField.setMaxStringLength(MAX_NAME_LENGTH);
            nameField.setFocused(true);
        }
        addIconButton(BUTTON_RENAME, renameX, TOP, Icons.RENAME);
        addToggle(BUTTON_PREVIEW, previewX, Icons.PREVIEW_VIEW, previewShown);
        addToggle(BUTTON_VIEW, viewX, Icons.EXPANDED_VIEW, expandedView);
        addToggle(BUTTON_SYNTAX, syntaxX, Icons.SYNTAX_VIEW, syntaxHighlight);
        addButton(BUTTON_ALIGN, alignX, TOP, alignWidth, getAlignLabel(block.alignment));
        addIconButton(BUTTON_ADD_LINE, addLineX, TOP, Icons.ADD_LINE).enabled = canAddLine(block);

        // The editing half on top. Below, the preview, sharing the width with the open panel. The preview starts at
        // the same line, so one scrollbar moves both
        int linesBottom = previewShown ? TOP + (height - BOTTOM_HEIGHT - TOP) / 2 : height - BOTTOM_HEIGHT;
        int linesTop = TOP + ROW_HEIGHT + GAP;
        int roomForRows = linesBottom - linesTop + ROW_HEIGHT - GuiHelpers.BUTTON_HEIGHT;
        List<RowPlace> rows = splitLines(block);
        int visibleRows = Math.min(rows.size(), Math.max(1, roomForRows / ROW_HEIGHT));
        if (tagsBox == null) {
            tagsBox = new InfoTextTagsBox(fontRendererObj, this::insertTag);
            presetsBox = new InfoTextPresetsBox(fontRendererObj, this::insertPreset);
            colorGrid = new InfoTextColorGrid(this::insertTag);
        }
        if (previewShown) {
            int panelRowY = linesBottom + GAP;
            int gridX = addPanelTabs(panelRowY) - GAP - InfoTextColorGrid.WIDTH;
            colorGridShown = gridX >= rightX + fontRendererObj.getStringWidth(translate("preview")) + GAP;
            colorGrid.place(gridX, panelRowY);
            previewTop = panelRowY + ROW_HEIGHT;
            previewWidth = openPanel == null ? rightWidth : (rightWidth - GAP) / 2;
            InfoTextListBox<?> box = getOpenBox();
            if (box != null) {
                int panelX = getPanelX();
                box.place(panelX, previewTop, rightX + rightWidth - panelX, height - BOTTOM_HEIGHT - previewTop);
            }
            int roomForPreview = height - BOTTOM_HEIGHT - previewTop - PREVIEW_PADDING * 2 + 1;
            previewLines = Math.max(1, roomForPreview / InfoText.LINE_HEIGHT);
        }
        linesScrollbar.place(
            rightX + rightWidth - Scrollbar.WIDTH,
            linesTop,
            visibleRows * ROW_HEIGHT - (ROW_HEIGHT - GuiHelpers.BUTTON_HEIGHT),
            rows.size(),
            visibleRows);
        if (focusLine >= 0) {
            linesScrollbar.scrollTo(getFirstRowOf(rows, focusLine));
        }
        shownFirstRow = linesScrollbar.getFirst();
        shownFirstLine = rows.isEmpty() ? 0 : rows.get(shownFirstRow).line;
        if (keptLine >= 0 && keptLine < lineRows.size()) {
            keptRow = keptCursor >= 0 ? getRowAt(keptLine, keptCursor, keptRow)
                : Math.min(
                    keptRow,
                    lineRows.get(keptLine)
                        .size() - 1);
        }

        int fieldWidth = rightWidth - (SMALL_BUTTON + 2) * 3 - (linesScrollbar.isNeeded() ? Scrollbar.WIDTH + 2 : 0);
        y = linesTop;
        for (int index = shownFirstRow; index < shownFirstRow + visibleRows; index++) {
            RowPlace place = rows.get(index);
            int indent = Math.min((place.indent + (place.row > 0 ? 1 : 0)) * INDENT, fieldWidth - SMALL_BUTTON);
            HudBounds bounds = new HudBounds(
                rightX + indent,
                y,
                Math.max(SMALL_BUTTON, fieldWidth - indent),
                GuiHelpers.BUTTON_HEIGHT);
            String rowText = lineRows.get(place.line)
                .get(place.row);
            InfoTextField rowBox = withText(
                new InfoTextField(
                    fontRendererObj,
                    bounds.x,
                    y,
                    bounds.width,
                    GuiHelpers.BUTTON_HEIGHT,
                    syntaxHighlight),
                rowText);
            rowBox.setMaxStringLength(
                MAX_LENGTH - block.lines.get(place.line)
                    .length() + rowText.length());
            if (place.line == keptLine && place.row == keptRow) {
                rowBox.setFocused(true);
                if (keptCursor >= 0) {
                    int rowStart = getRowStart(place.line, place.row);
                    int length = rowBox.getText()
                        .length();
                    rowBox.setCursorPosition(Math.max(0, Math.min(keptCursor - rowStart, length)));
                    rowBox.setSelectionPos(Math.max(0, Math.min(keptSelection - rowStart, length)));
                    rowBox.takeMouseState(focused.box);
                }
            }
            rowFields.add(new RowField(rowBox, place.line, place.row, bounds));
            // The line's buttons only on its first row
            if (place.row == 0) {
                int line = place.line;
                int buttonX = rightX + fieldWidth + 2;
                int lineId = BUTTON_LINE + line * 3;
                addIconButton(lineId + LINE_UP, buttonX, y, Icons.ARROW_UP).enabled = line > 0;
                addIconButton(lineId + LINE_DOWN, buttonX + SMALL_BUTTON + 2, y, Icons.ARROW_DOWN).enabled = line
                    < block.lines.size() - 1;
                addIconButton(lineId + LINE_REMOVE, buttonX + (SMALL_BUTTON + 2) * 2, y, Icons.REMOVE);
            }
            y += ROW_HEIGHT;
        }
        focusLine = -1;
    }

    /** Fills {@link #lineRows} from the lines, and gives every row in order. */
    private List<RowPlace> splitLines(InfoTextBlock block) {
        lineRows.clear();
        typedSinceSplit = false;
        List<RowPlace> rows = new ArrayList<>();
        for (int line = 0; line < block.lines.size(); line++) {
            String text = block.lines.get(line);
            List<String> texts = new ArrayList<>();
            if (expandedView) {
                for (InfoTextRows.Row row : InfoTextRows.split(text)) {
                    rows.add(new RowPlace(line, texts.size(), row.indent));
                    texts.add(row.text);
                }
            } else {
                rows.add(new RowPlace(line, 0, 0));
                texts.add(text);
            }
            lineRows.add(texts);
        }
        return rows;
    }

    /** Where the row starts in its whole line. */
    private int getRowStart(int line, int row) {
        int start = 0;
        for (String text : lineRows.get(line)
            .subList(0, row)) {
            start += text.length();
        }
        return start;
    }

    /** The row holding that place in the line. A place between two rows stays in the preferred row when it can. */
    private int getRowAt(int line, int place, int preferredRow) {
        List<String> texts = lineRows.get(line);
        if (preferredRow < texts.size()) {
            int start = getRowStart(line, preferredRow);
            if (place >= start && place <= start + texts.get(preferredRow)
                .length()) {
                return preferredRow;
            }
        }
        int end = 0;
        for (int row = 0; row < texts.size(); row++) {
            end += texts.get(row)
                .length();
            if (place <= end) {
                return row;
            }
        }
        return texts.size() - 1;
    }

    private static int getFirstRowOf(List<RowPlace> rows, int line) {
        for (int index = 0; index < rows.size(); index++) {
            if (rows.get(index).line == line) {
                return index;
            }
        }
        return 0;
    }

    /** Places the tabs right-aligned in a row, the open one greyed. Gives the left edge of the first tab. */
    private int addPanelTabs(int y) {
        int x = rightX + rightWidth;
        for (int i = PANELS.length - 1; i >= 0; i--) {
            String label = PANELS[i].getLabel();
            int tabWidth = ButtonFit.getWidth(label, 0);
            x -= tabWidth;
            ToggleButton tab = new ToggleButton(BUTTON_PANEL + i, tabWidth, label);
            tab.xPosition = x;
            tab.yPosition = y;
            tab.setOn(PANELS[i] != openPanel);
            buttonList.add(tab);
            x -= 2;
        }
        return x + 2;
    }

    /** Null while no row is being typed in. */
    private RowField getFocusedField() {
        for (RowField field : rowFields) {
            if (field.box.isFocused()) {
                return field;
            }
        }
        return null;
    }

    private int getFocusedLine() {
        RowField focused = getFocusedField();
        return focused != null ? focused.line : -1;
    }

    /**
     * Saves the row's text into its line, which joins all of the line's rows again. Only when the text changed, and
     * then first lets the history remember the line as it was.
     */
    private void saveRow(InfoTextBlock block, RowField field, Consumer<InfoTextHistory> remember) {
        List<String> texts = lineRows.get(field.line);
        texts.set(field.row, field.box.getText());
        String joined = InfoTextRows.join(texts);
        if (joined.equals(block.lines.get(field.line))) {
            return;
        }
        remember.accept(getHistory());
        block.lines.set(field.line, joined);
        typedSinceSplit = true;
        HudLayout.markChanged();
    }

    private IconButton addIconButton(int id, int x, int y, int icon) {
        IconButton button = GuiHelpers.iconButton(id, x, SMALL_BUTTON, icon);
        button.yPosition = y;
        buttonList.add(button);
        return button;
    }

    private void addToggle(int id, int x, int icon, boolean on) {
        buttonList.add(new IconToggleButton(id, x, TOP, SMALL_BUTTON, icon, on));
    }

    private GuiButton addButton(int id, int x, int y, int buttonWidth, String label) {
        GuiButton button = GuiHelpers.button(id, x, buttonWidth, label);
        button.yPosition = y;
        buttonList.add(button);
        return button;
    }

    private static <T extends GuiTextField> T withText(T field, String text) {
        field.setMaxStringLength(MAX_LENGTH);
        field.setText(text);
        return field;
    }

    private String getBlockName(String id) {
        return InfoText.getName(id, blocks.get(id));
    }

    /** A block of this layout, or while copying one of another layout's, after its layout's number. */
    private String getListName(int index) {
        if (copySources == null) {
            return getBlockName(blockIds.get(index));
        }
        CopySource source = copySources.get(index);
        return StatCollector.translateToLocalFormatted("dashboard.info_text.copy.entry", source.layout, source.name);
    }

    private static boolean canAddLine(InfoTextBlock block) {
        return block.lines.size() < MAX_LINES;
    }

    private InfoTextBlock getSelected() {
        return selectedId != null ? blocks.get(selectedId) : null;
    }

    private static String translate(String key) {
        return StatCollector.translateToLocal("dashboard.info_text." + key);
    }

    private static String getAlignLabel(InfoTextBlock.Alignment alignment) {
        return translate("align") + ": "
            + translate(
                "align." + alignment.name()
                    .toLowerCase(Locale.ROOT));
    }

    @Override
    protected void actionPerformed(GuiButton button) {
        InfoTextBlock block = getSelected();
        // Saved first, so Done keeps the name and switching blocks mid-rename can not rename the next block
        boolean wasRenaming = renaming;
        finishRename(true);
        if (button.id == BUTTON_DONE) {
            close();
            return;
        }
        if (button.id == BUTTON_RENAME) {
            renaming = !wasRenaming;
        } else if (button.id == BUTTON_VIEW) {
            expandedView = !expandedView;
        } else if (button.id == BUTTON_PREVIEW) {
            previewShown = !previewShown;
        } else if (button.id == BUTTON_SYNTAX) {
            syntaxHighlight = !syntaxHighlight;
        } else if (getPanel(button) != null) {
            Panel clicked = getPanel(button);
            openPanel = clicked == openPanel ? null : clicked;
        } else if (button.id == BUTTON_NEW_BLOCK && blocks.size() < MAX_BLOCKS) {
            selectedId = HudLayout.addInfoTextBlock();
            showSelectedBlock = true;
            InfoTextBlock added = HudLayout.getInfoTextBlocks()
                .get(selectedId);
            added.name = StatCollector.translateToLocalFormatted(
                "dashboard.info_text.block_name",
                selectedId.substring(InfoText.ID_PREFIX.length()));
            linesScrollbar.scrollToTop();
        } else if (button.id == BUTTON_REMOVE_BLOCK) {
            removeBlockButton.startHold();
        } else if (button.id >= BUTTON_LINE && block != null) {
            int line = (button.id - BUTTON_LINE) / 3;
            getHistory().beforeChange(block.lines, line);
            switch ((button.id - BUTTON_LINE) % 3) {
                case LINE_UP -> Collections.swap(block.lines, line, line - 1);
                case LINE_DOWN -> Collections.swap(block.lines, line, line + 1);
                default -> block.lines.remove(line);
            }
            HudLayout.markChanged();
        } else if (button.id >= BUTTON_BLOCK && copySources != null) {
            copyBlock(copySources.get(button.id - BUTTON_BLOCK));
        } else if (button.id >= BUTTON_BLOCK) {
            selectedId = blockIds.get(button.id - BUTTON_BLOCK);
            linesScrollbar.scrollToTop();
        } else if (button.id == BUTTON_ALIGN && block != null) {
            InfoTextBlock.Alignment[] alignments = InfoTextBlock.Alignment.values();
            block.alignment = alignments[GuiHelpers
                .wrap(block.alignment.ordinal() + GuiHelpers.getClickStep(), alignments.length)];
            HudLayout.markChanged();
        } else if (button.id == BUTTON_ADD_LINE && block != null) {
            addLine(block, block.lines.size(), "");
        } else if (button.id == BUTTON_IMPORT) {
            importIgi();
        } else if (button.id == BUTTON_COPY) {
            toggleCopying();
        } else if (button.id == BUTTON_LAYOUT) {
            switchLayout();
        }
        // Rebuilt on the next frame, since the clicked button list is still being looped over
        rebuildNeeded = true;
    }

    private void removeBlock() {
        // A later block can get the same id
        histories.remove(selectedId);
        HudLayout.removeInfoTextBlock(selectedId);
        selectedId = null;
        rebuildNeeded = true;
    }

    /** Adds the blocks and shows the first one, or tells why nothing was added. */
    private void importIgi() {
        try {
            IgiImport.Result result = IgiImport.importFiles(MAX_BLOCKS);
            showBlock(result.ids.get(0));
            showMessage(result.message, false);
        } catch (IgiImport.Failure e) {
            showMessage(e.getMessage(), true);
        }
    }

    /** Shows the next layout's blocks from the first. */
    private void switchLayout() {
        HudLayout.switchLayout(GuiHelpers.getClickStep());
        histories.clear();
        copySources = null;
        selectedId = null;
        message = null;
        blocksScrollbar.scrollToTop();
        linesScrollbar.scrollToTop();
    }

    /** Lists the other layouts' blocks to pick one, or goes back to this layout's. */
    private void toggleCopying() {
        if (copySources != null) {
            copySources = null;
            return;
        }
        List<CopySource> sources = new ArrayList<>();
        for (int layout = 1; layout <= HudLayout.LAYOUT_COUNT; layout++) {
            if (layout == HudLayout.getActiveLayout()) {
                continue;
            }
            for (Map.Entry<String, InfoTextBlock> entry : HudLayout.getInfoTextBlocks(layout)
                .entrySet()) {
                sources.add(new CopySource(layout, entry.getKey(), InfoText.getName(entry.getKey(), entry.getValue())));
            }
        }
        if (sources.isEmpty()) {
            showMessage(translate("copy.none"), true);
            return;
        }
        copySources = sources;
        blocksScrollbar.scrollToTop();
    }

    private void copyBlock(CopySource source) {
        copySources = null;
        String id = HudLayout.copyInfoTextBlock(source.layout, source.id);
        if (id == null) {
            return;
        }
        showBlock(id);
        showMessage(
            StatCollector.translateToLocalFormatted("dashboard.info_text.copy.done", source.name, source.layout),
            false);
    }

    private void showBlock(String id) {
        selectedId = id;
        showSelectedBlock = true;
        linesScrollbar.scrollToTop();
    }

    /** At the bottom left, in red when something could not be done. */
    private void showMessage(String text, boolean failed) {
        message = text;
        messageFailed = failed;
    }

    /** Ends renaming, keeping the typed name or going back to the old one. */
    private void finishRename(boolean keep) {
        if (!renaming) {
            return;
        }
        InfoTextBlock block = getSelected();
        if (keep && block != null && nameField != null) {
            block.name = nameField.getText();
            HudLayout.markChanged();
        }
        renaming = false;
        rebuildNeeded = true;
    }

    /** Before each click and key. */
    private void rebuildIfNeeded() {
        if (rebuildNeeded || blocksScrollbar.getFirst() != shownFirstBlock
            || linesScrollbar.getFirst() != shownFirstRow) {
            rebuildNeeded = false;
            initGui();
        }
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) {
        rebuildIfNeeded();
        InfoTextListBox<?> box = getOpenBox();
        if (box != null && box.click(mouseX, mouseY, mouseButton)
            || colorGridShown && colorGrid.click(mouseX, mouseY, mouseButton)) {
            return;
        }
        if (mouseButton == 0) {
            for (Scrollbar scrollbar : new Scrollbar[] { blocksScrollbar, linesScrollbar }) {
                if (scrollbar.contains(mouseX, mouseY)) {
                    scrollbar.grab(mouseX, mouseY);
                    return;
                }
            }
        }
        super.mouseClicked(mouseX, mouseY, mouseButton);
        if (renaming && nameField != null) {
            nameField.mouseClicked(mouseX, mouseY, mouseButton);
            if (!nameField.isFocused()) {
                finishRename(true);
            }
        }
        for (RowField field : rowFields) {
            field.box.mouseClicked(mouseX, mouseY, mouseButton);
        }
        // Clicking away from a typed row cuts its line into rows again, as it now reads
        if (expandedView && typedSinceSplit) {
            rebuildNeeded = true;
        }
    }

    @Override
    protected void mouseClickMove(int mouseX, int mouseY, int mouseButton, long timeSinceClick) {
        super.mouseClickMove(mouseX, mouseY, mouseButton, timeSinceClick);
        if (mouseButton == 0) {
            for (RowField field : rowFields) {
                field.box.mouseDragged(mouseX);
            }
        }
    }

    /** When a mouse button is let go, with that button. */
    @Override
    protected void mouseMovedOrUp(int mouseX, int mouseY, int state) {
        super.mouseMovedOrUp(mouseX, mouseY, state);
        if (state == 0) {
            for (RowField field : rowFields) {
                field.box.mouseReleased();
            }
        }
    }

    @Override
    protected void keyTyped(char typedChar, int keyCode) {
        rebuildIfNeeded();
        if (renaming && nameField != null) {
            if (keyCode == Keyboard.KEY_ESCAPE) {
                finishRename(false);
            } else if (keyCode == Keyboard.KEY_RETURN || keyCode == Keyboard.KEY_NUMPADENTER) {
                finishRename(true);
            } else {
                nameField.textboxKeyTyped(typedChar, keyCode);
            }
            return;
        }
        InfoTextListBox<?> box = getOpenBox();
        if (box != null && box.isSearching()) {
            if (keyCode == Keyboard.KEY_ESCAPE) {
                box.stopSearching();
            } else {
                box.keyTyped(typedChar, keyCode);
            }
            return;
        }
        if (keyCode == Keyboard.KEY_ESCAPE) {
            close();
            return;
        }
        InfoTextBlock block = getSelected();
        if (block == null) {
            return;
        }
        if (GuiScreen.isCtrlKeyDown() && (keyCode == Keyboard.KEY_Z || keyCode == Keyboard.KEY_Y)) {
            undoOrRedo(block, keyCode == Keyboard.KEY_Y || GuiScreen.isShiftKeyDown());
            return;
        }
        RowField field = getFocusedField();
        if (field == null) {
            return;
        }
        // Enter starts a new line below, like in a text editor
        if (keyCode == Keyboard.KEY_RETURN || keyCode == Keyboard.KEY_NUMPADENTER) {
            addLine(block, field.line + 1, "");
        } else if (field.box.textboxKeyTyped(typedChar, keyCode)) {
            saveRow(block, field, history -> history.beforeTyping(block.lines, field.line, typedChar == ' '));
        }
    }

    private InfoTextHistory getHistory() {
        return histories.computeIfAbsent(selectedId, id -> new InfoTextHistory());
    }

    /** Puts the block's lines back as they were, and goes to the line that changed. */
    private void undoOrRedo(InfoTextBlock block, boolean redo) {
        InfoTextHistory history = getHistory();
        int line = getFocusedLine();
        InfoTextHistory.Step step = redo ? history.redo(block.lines, line) : history.undo(block.lines, line);
        if (step == null) {
            return;
        }
        block.lines.clear();
        block.lines.addAll(step.lines);
        focusLine = Math.min(step.line, block.lines.size() - 1);
        HudLayout.markChanged();
        rebuildNeeded = true;
    }

    /** Null when the button is not a panel tab. */
    private static Panel getPanel(GuiButton button) {
        int index = button.id - BUTTON_PANEL;
        return index >= 0 && index < PANELS.length ? PANELS[index] : null;
    }

    private static boolean isBlockButton(GuiButton button) {
        return button.id >= BUTTON_BLOCK && button.id < BUTTON_LINE;
    }

    @Override
    public void handleMouseInput() {
        super.handleMouseInput();
        int wheel = Mouse.getEventDWheel();
        if (wheel == 0) {
            return;
        }
        int steps = wheel > 0 ? -1 : 1;
        int mouseX = GuiHelpers.getEventMouseX(width);
        int mouseY = GuiHelpers.getEventMouseY(height);
        if (isShiftKeyDown()) {
            for (RowField field : rowFields) {
                if (field.bounds.contains(mouseX, mouseY)) {
                    field.box.scroll(steps);
                    return;
                }
            }
        }
        InfoTextListBox<?> box = getOpenBox();
        if (mouseX < rightX - GAP) {
            blocksScrollbar.scroll(steps);
        } else if (box != null && box.contains(mouseX, mouseY)) {
            box.scroll(steps);
        } else {
            linesScrollbar.scroll(steps);
        }
    }

    @Override
    public void updateScreen() {
        removeBlockButton.update();
        if (renaming && nameField != null) {
            nameField.updateCursorCounter();
        }
        for (RowField field : rowFields) {
            field.box.updateCursorCounter();
        }
        InfoTextListBox<?> box = getOpenBox();
        if (box != null) {
            box.updateCursor();
        }
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        blocksScrollbar.updateDrag(mouseY);
        linesScrollbar.updateDrag(mouseY);
        rebuildIfNeeded();
        drawDefaultBackground();
        drawCenteredString(fontRendererObj, translate("title"), width / 2, TITLE_Y, ColorUtils.text.getColor());
        int dividerX = rightX - GAP;
        Gui.drawRect(dividerX, TOP, dividerX + 1, height - BOTTOM_HEIGHT, ColorUtils.sectionHeader.getColor());
        blocksScrollbar.draw(mouseX, mouseY);

        InfoTextBlock block = getSelected();
        if (block == null) {
            drawCenteredString(
                fontRendererObj,
                translate("empty"),
                rightX + rightWidth / 2,
                height / 2,
                ColorUtils.textState.getColor());
        } else {
            if (renaming && nameField != null) {
                nameField.drawTextBox();
            } else {
                fontRendererObj.drawString(
                    shownTitle,
                    rightX,
                    GuiHelpers.getTextY(fontRendererObj, TOP),
                    ColorUtils.text.getColor());
            }
            for (int x : new int[] { viewSeparatorX, separatorX }) {
                Gui.drawRect(x, TOP, x + 1, TOP + GuiHelpers.BUTTON_HEIGHT, ColorUtils.sectionHeader.getColor());
            }
            for (RowField field : rowFields) {
                field.box.drawTextBox();
                if (InfoText.hasMistakes(block.lines.get(field.line))) {
                    GuiHudEditor.drawOutline(field.bounds, ColorUtils.mistakeBorder.getColor());
                }
            }
            linesScrollbar.draw(mouseX, mouseY);
            if (previewShown) {
                drawPreview(block);
                drawPanel(mouseX, mouseY);
            }
            if (colorGridShown) {
                colorGrid.draw(fontRendererObj, mouseX, mouseY);
            }
        }
        if (shownMessage != null) {
            fontRendererObj.drawString(
                shownMessage,
                messageBounds.x,
                GuiHelpers.getTextY(fontRendererObj, messageBounds.y + (BOTTOM_HEIGHT - GuiHelpers.BUTTON_HEIGHT) / 2),
                (messageFailed ? ColorUtils.textUnknown : ColorUtils.text).getColor());
        }
        super.drawScreen(mouseX, mouseY, partialTicks);
        List<String> tooltip = getButtonTooltip();
        if (tooltip == null && shownMessage != null && messageBounds.contains(mouseX, mouseY)) {
            tooltip = GuiHelpers.getCutTooltip(shownMessage, message);
        }
        if (tooltip == null && block != null) {
            tooltip = getMistakesTooltip(block, mouseX, mouseY);
        }
        InfoTextListBox<?> box = getOpenBox();
        if (tooltip == null && box != null) {
            tooltip = box.getTooltip(mouseX, mouseY);
        }
        if (tooltip == null && colorGridShown) {
            tooltip = colorGrid.getTooltip(mouseX, mouseY);
        }
        if (tooltip != null) {
            List<String> lines = new ArrayList<>(tooltip);
            GuiHelpers.wrapTooltip(lines, fontRendererObj, mouseX, width);
            drawHoveringText(lines, mouseX, mouseY, fontRendererObj);
        }
    }

    /** Null when the hovered button has no tooltip. Uses the hover vanilla saved while drawing the buttons. */
    private List<String> getButtonTooltip() {
        for (Object object : buttonList) {
            GuiButton button = (GuiButton) object;
            if (!button.func_146115_a()) {
                continue;
            }
            if (isBlockButton(button)) {
                return GuiHelpers.getCutTooltip(button.displayString, getListName(button.id - BUTTON_BLOCK));
            }
            if (button.id == BUTTON_RENAME) {
                return GuiHelpers.getTooltip("dashboard.info_text.rename");
            }
            if (button.id == BUTTON_ADD_LINE) {
                return GuiHelpers.getTooltip("dashboard.info_text.add_line");
            }
            // Not while held, since it would cover the button filling up
            if (button.id == BUTTON_REMOVE_BLOCK && !removeBlockButton.isHeld()) {
                return getTooltip("remove_block");
            }
            if (button.id == BUTTON_IMPORT) {
                return getTooltip("import");
            }
            if (button.id == BUTTON_COPY && copySources == null) {
                return getTooltip("copy");
            }
            if (button.id == BUTTON_LAYOUT) {
                return getTooltip("layout");
            }
            if (button.id == BUTTON_VIEW) {
                return getToggleTooltip("view", expandedView);
            }
            if (button.id == BUTTON_PREVIEW) {
                return getToggleTooltip("preview", previewShown);
            }
            if (button.id == BUTTON_SYNTAX) {
                return getToggleTooltip("syntax", syntaxHighlight);
            }
            if (getPanel(button) != null) {
                return getTooltip(getPanel(button).getKey());
            }
            if (button.id >= BUTTON_LINE) {
                return GuiHelpers.getTooltip(switch ((button.id - BUTTON_LINE) % 3) {
                    case LINE_UP -> "dashboard.info_text.line_up";
                    case LINE_DOWN -> "dashboard.info_text.line_down";
                    default -> "dashboard.info_text.line_remove";
                });
            }
        }
        return null;
    }

    /** Its key's tooltip title, then its content. */
    private static List<String> getTooltip(String key) {
        List<String> lines = new ArrayList<>();
        lines.add(translate(key + ".tooltip"));
        GuiHelpers.addGrayLines(lines, translate(key + ".tooltip.content"));
        return lines;
    }

    private static List<String> getToggleTooltip(String key, boolean on) {
        List<String> lines = new ArrayList<>();
        lines.add(translate(key) + ": " + GuiHelpers.getOnOff(on));
        GuiHelpers.addGrayLines(lines, translate(key + ".tooltip.content"));
        return lines;
    }

    /** Null unless the mouse is over a row of a line with mistakes. */
    private List<String> getMistakesTooltip(InfoTextBlock block, int mouseX, int mouseY) {
        for (RowField field : rowFields) {
            String line = block.lines.get(field.line);
            if (field.bounds.contains(mouseX, mouseY) && InfoText.hasMistakes(line)) {
                List<String> lines = new ArrayList<>();
                lines.add(EnumChatFormatting.RED + translate("mistakes"));
                for (String mistake : InfoText.getMistakes(line)) {
                    lines.add(EnumChatFormatting.GRAY + mistake);
                }
                return lines;
            }
        }
        return null;
    }

    /** Drawn by the same code as on the HUD, so it always looks the same. Shows the same lines as the text boxes. */
    private void drawPreview(InfoTextBlock block) {
        fontRendererObj.drawString(
            translate("preview"),
            rightX,
            GuiHelpers.getTextY(fontRendererObj, previewTop - ROW_HEIGHT),
            ColorUtils.textState.getColor());
        Gui.drawRect(
            rightX,
            previewTop,
            rightX + previewWidth,
            height - BOTTOM_HEIGHT,
            ColorUtils.barSettings.getColor());
        int textTop = previewTop + PREVIEW_PADDING;
        int linesAbove = InfoText.countShownLines(block, shownFirstLine, true);
        GuiHelpers.startClip(rightX, textTop, previewWidth, previewLines * InfoText.LINE_HEIGHT);
        try {
            InfoText.draw(
                block,
                InfoText.measure(block, rightX + PREVIEW_PADDING, textTop - linesAbove * InfoText.LINE_HEIGHT),
                true);
        } finally {
            GuiHelpers.endClip();
        }
    }

    private void drawPanel(int mouseX, int mouseY) {
        InfoTextListBox<?> box = getOpenBox();
        if (box == null) {
            return;
        }
        Gui.drawRect(
            getPanelX(),
            previewTop,
            rightX + rightWidth,
            height - BOTTOM_HEIGHT,
            ColorUtils.barSettings.getColor());
        box.draw(mouseX, mouseY);
    }

    private int getPanelX() {
        return rightX + previewWidth + GAP;
    }

    /** Null while no panel is open, the preview is hidden, or no block is chosen to write in. */
    private InfoTextListBox<?> getOpenBox() {
        if (!previewShown || openPanel == null || tagsBox == null || getSelected() == null) {
            return null;
        }
        return switch (openPanel) {
            case TAGS -> tagsBox;
            case PRESET_LINES -> presetsBox;
        };
    }

    /**
     * At the cursor of the line being typed in, or as a new line when none is. A format right after a } goes inside
     * it, so clicking {x} then |round gives {x|round}.
     */
    private void insertTag(String tag) {
        InfoTextBlock block = getSelected();
        RowField field = getFocusedField();
        if (field == null) {
            addLine(block, block.lines.size(), tag);
            return;
        }
        GuiTextField box = field.box;
        int cursor = box.getCursorPosition();
        if (tag.startsWith("|") && cursor > 0
            && box.getText()
                .charAt(cursor - 1) == '}') {
            box.setCursorPosition(cursor - 1);
            box.writeText(tag);
            box.setCursorPosition(cursor + tag.length());
        } else {
            box.writeText(tag);
        }
        saveRow(block, field, history -> history.beforeChange(block.lines, field.line));
    }

    /** Fills the line being typed in when it is empty, or goes below it, or at the end when none is typed in. */
    private void insertPreset(String preset) {
        InfoTextBlock block = getSelected();
        int line = getFocusedLine();
        if (line >= 0 && block.lines.get(line)
            .isEmpty()) {
            getHistory().beforeChange(block.lines, line);
            block.lines.set(line, preset);
            focusLine = line;
            HudLayout.markChanged();
            rebuildNeeded = true;
        } else {
            addLine(block, line >= 0 ? line + 1 : block.lines.size(), preset);
        }
    }

    private void addLine(InfoTextBlock block, int index, String text) {
        if (canAddLine(block)) {
            getHistory().beforeChange(block.lines, index);
            block.lines.add(index, text);
            focusLine = index;
            HudLayout.markChanged();
            rebuildNeeded = true;
        }
    }

    /** Which row of which line, and how many ifs deep it sits. */
    private static final class RowPlace {

        private final int line;
        private final int row;
        private final int indent;

        private RowPlace(int line, int row, int indent) {
            this.line = line;
            this.row = row;
            this.indent = indent;
        }
    }

    /** A block of another layout that can be copied. */
    private static final class CopySource {

        private final int layout;
        private final String id;
        private final String name;

        private CopySource(int layout, String id, String name) {
            this.layout = layout;
            this.id = id;
            this.name = name;
        }
    }

    /** A shown row's text box. */
    private static final class RowField {

        private final InfoTextField box;
        private final int line;
        private final int row;
        private final HudBounds bounds;

        private RowField(InfoTextField box, int line, int row, HudBounds bounds) {
            this.box = box;
            this.line = line;
            this.row = row;
            this.bounds = bounds;
        }
    }

    /** The boxes below the lines, one per tab, only one open at a time. */
    private enum Panel {

        TAGS,
        PRESET_LINES;

        private String getKey() {
            return "panel." + name().toLowerCase(Locale.ROOT);
        }

        private String getLabel() {
            return translate(getKey());
        }
    }

    private void close() {
        finishRename(true);
        HudLayout.save();
        mc.displayGuiScreen(parent);
    }

    @Override
    public void onGuiClosed() {
        Keyboard.enableRepeatEvents(false);
        finishRename(true);
        HudLayout.save();
    }

    @Override
    public boolean doesGuiPauseGame() {
        return parent.doesGuiPauseGame();
    }
}
