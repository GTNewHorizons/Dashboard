---
navigation:
  title: Info Text
  parent: /index.md
  icon: minecraft:writable_book
  position: 70
  keywords:
    - info text
    - own text
    - coordinates
    - FPS
    - tags
    - InGame Info XML
---

# Info Text

Put your own text on the screen: your position, FPS, the biome, a warning when your health is low, or just a note to
yourself.

## Your first block

A **block** is a group of lines that belong together. Each block is an element, so you can move, resize, and hide it like
any other.

1. Open the HUD editor and click **Info Text** in the menu.
2. <Color color="#FFAA00">Click</Color> **Add new block**, then **Add a line**.
3. Type something, for example:

```text
X: {x}  Y: {y}  Z: {z}
```

The preview below shows right away what it looks like: the parts in braces turn into your real position. Go back to the
HUD editor to put the block where you want it.

> [!TIP]
> Don't feel like typing? Open **Preset Lines** and <Color color="#FFAA00">click</Color> a ready-made line to add it.

## Around the editor

- **Tags:** everything you can put in braces, with a search box. Hold your mouse over one to see what it does,
  <Color color="#FFAA00">click</Color> it to add it where you are typing.
- **Preset Lines:** ready-made lines, also with a search box.
- **Colored squares, B, I, U and R:** add a color, bold, italic, underline, or go back to normal.
- **Arrows and cross next to a line:** move the line up or down, or remove it.
- **Align:** lines up the text on the left, in the center, or on the right.
- **Expanded view:** splits long lines with ifs over several rows, so they are easier to read.
- **Copy from layout:** copies a block from one of your other [layouts](/hud_editor/layouts.md). Each layout has its own
  blocks.
- **Remove block:** <Color color="#FFAA00">hold</Color> it until it fills up to remove the block and all its lines. You
  can't undo this.

A line with a red frame has a mistake in it. Hold your mouse over it to see what is wrong.

## Handy while typing

<table width="340" widths="130,210" cellpadding="4">
  <tr>
    <th>Do this</th>
    <th>To</th>
  </tr>
  <tr>
    <td><Color color="#FFAA00">Ctrl + Z</Color></td>
    <td>Undo, also for removed lines</td>
  </tr>
  <tr>
    <td><Color color="#FFAA00">Ctrl + Y</Color></td>
    <td>Redo</td>
  </tr>
  <tr>
    <td><Color color="#FFAA00">Double-click</Color></td>
    <td>Select a word, or everything between two braces</td>
  </tr>
  <tr>
    <td><Color color="#FFAA00">Shift + scroll</Color></td>
    <td>Move a long line sideways</td>
  </tr>
  <tr>
    <td><Color color="#FFAA00">Shift + click</Color></td>
    <td>Copy a tag or a preset line instead of adding it</td>
  </tr>
</table>

## Learn more

<SubPages />
