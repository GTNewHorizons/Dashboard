---
navigation:
  title: Avoid Overlap
  parent: ./hud_editor.md
  icon: minecraft:minecart
  position: 20
  keywords:
    - overlap
    - make room
    - move aside
    - cover
---

# Avoid Overlap

Elements can make room for each other. When two of them would overlap, one moves aside until the
other is gone.

For example, WAILA's box at the top of the screen could automatically move below the boss bar while a boss is near.

The keys shown here are your current ones. Change them in **Options > Controls**, under **Dashboard Editor**.

## Turn it on

Avoid Overlap is off by default. In the editor, click **Customize** and open **Placement**:

- **Avoid Overlap:** only elements that are set up for it move, by their mod or by you.
- **All Elements:** every element can move. The one that shows up last makes room. If both show up together, then the
  smaller one does.

With **All Elements**, Minecraft's own elements stay where they are, and the others move around them.

## Set it up yourself

1. Move your mouse over the element that should move aside.
2. Press <Color color="#FFAA00"><KeyBind id="key.dashboard.avoid" /></Color>.
3. <Color color="#FFAA00">Click</Color> the element it should make room for.

Press <Color color="#FFAA00"><KeyBind id="key.dashboard.avoid" /></Color> on it again to stop it.

## Pick a direction

Dashboard picks a free spot by itself. To choose the direction, move your mouse over the element and press
<Color color="#FFAA00"><KeyBind id="key.dashboard.avoid_direction" /></Color>. Each press goes to the next one: down, up,
right, left, and back to automatic.

If there is no room on that side, it tries the others.

## See what will happen

Nothing moves aside while you are in the editor, so you can arrange everything in peace. Hold your mouse over an element
to see a blue line to the one it makes room for, and a faint outline where it would move.

> [!NOTE]
> A locked element never moves aside.
