package com.gtnewhorizons.dashboard.client;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * Undo and redo for one Info Text block: copies of its lines from before each change. Typing in one line counts as
 * one step until a space, another line or another kind of change.
 */
@SideOnly(Side.CLIENT)
final class InfoTextHistory {

    private static final int MAX_STEPS = 100;

    private final Deque<Step> undoSteps = new ArrayDeque<>();
    private final Deque<Step> redoSteps = new ArrayDeque<>();
    /** The line being typed in as one step, or -1 when the next typing starts a new step. */
    private int typingLine = -1;

    /** Before a change like adding, removing or moving a line. */
    void beforeChange(List<String> lines, int line) {
        remember(undoSteps, lines, line);
        redoSteps.clear();
        typingLine = -1;
    }

    /** Before typed text changes the line. A space ends the step, so undo goes back a word at a time. */
    void beforeTyping(List<String> lines, int line, boolean endsWord) {
        if (line != typingLine) {
            remember(undoSteps, lines, line);
            redoSteps.clear();
        }
        typingLine = endsWord ? -1 : line;
    }

    /** The lines to go back to, or null when there is nothing to undo. */
    Step undo(List<String> lines, int line) {
        return move(undoSteps, redoSteps, lines, line);
    }

    /** The lines to go forward to again, or null when there is nothing to redo. */
    Step redo(List<String> lines, int line) {
        return move(redoSteps, undoSteps, lines, line);
    }

    private Step move(Deque<Step> from, Deque<Step> to, List<String> lines, int line) {
        typingLine = -1;
        if (from.isEmpty()) {
            return null;
        }
        remember(to, lines, line);
        return from.pop();
    }

    private static void remember(Deque<Step> steps, List<String> lines, int line) {
        steps.push(new Step(lines, line));
        if (steps.size() > MAX_STEPS) {
            steps.removeLast();
        }
    }

    /** The block's lines at one point, and the line that was being changed. */
    static final class Step {

        final List<String> lines;
        final int line;

        private Step(List<String> lines, int line) {
            this.lines = new ArrayList<>(lines);
            this.line = line;
        }
    }
}
