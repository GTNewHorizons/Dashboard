---
navigation:
  title: Attach and Snap
  parent: ./hud_editor.md
  icon: minecraft:lead
  position: 30
  keywords:
    - attach
    - detach
    - snap
    - align
    - line up
---

# Attach and Snap

Two ways to keep things tidy. **Snap** helps you line elements up while you drag. **Attach** makes one element follow
another.

The keys shown here are your current ones. Change them in **Options > Controls**, under **Dashboard Editor**.

## Snap

Hold <Color color="#FFAA00"><KeyBind id="key.dashboard.snap" /></Color> while dragging to automatically align to the
center or edges of elements around it. A line shows what something is snapped to.

Snapping only helps you place an element. It does not stay attached to its reference points. Move them, and the original
element stays where it is.

## Attach

An attached element moves together with the one it is attached to.

1. Hover your mouse over an element.
2. Press <Color color="#FFAA00"><KeyBind id="key.dashboard.attach" /></Color>.
3. <Color color="#FFAA00">Click</Color> the element it should follow.

It stays where it is, but now it always follows the other one. You can still drag it to change the distance between
them.

Hold your mouse over either of the two to see a yellow line between them.

To detach an element, move your mouse over it and press
<Color color="#FFAA00"><KeyBind id="key.dashboard.attach" /></Color> again.

> [!TIP]
> Use both together: snap an element next to another one, then attach it. Now they move as one.

## Already attached

Some elements are attached from the start. For example, the Experience Level number follows the Experience Bar.

Want it somewhere else? Press <Color color="#FFAA00"><KeyBind id="key.dashboard.attach" /></Color> to detach it.
Resetting its position with <Color color="#FFAA00"><KeyBind id="key.dashboard.reset" /></Color> attaches it again.
