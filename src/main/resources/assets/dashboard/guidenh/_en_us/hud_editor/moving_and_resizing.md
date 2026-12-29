---
navigation:
  title: Moving and Resizing
  parent: ./hud_editor.md
  icon: minecraft:piston
  position: 40
  keywords:
    - resize
    - scale
    - hide
    - lock
    - see-through
    - transparent
    - opacity
    - reset
---

# Moving and Resizing

For everything on this page, move your mouse over an element first.

The keys shown here are your current ones. Change them in **Options > Controls**, under **Dashboard Editor**.

## Move

<Color color="#FFAA00">Drag</Color> the element where you want it. It snaps to the edges and the middle of the screen
when you get close. Hold <Color color="#FFAA00"><KeyBind id="key.dashboard.free_move_modifier" /></Color> while dragging
to stop that.

For the last few pixels, use the <Color color="#FFAA00">arrow keys</Color>. Each press moves it by 1 pixel.

## Hide

<Color color="#FFAA00">Right-click</Color> an element to hide it, right-click it again to show it. Hidden elements keep
their red box in the editor, so you can always get them back.

## Resize

Hold <Color color="#FFAA00"><KeyBind id="key.dashboard.size_modifier" /></Color> and
<Color color="#FFAA00">scroll</Color>.

An element can get up to 5 steps bigger or smaller. It changes in whole steps, so it always stays sharp and never gets
blurry. How small it can get depends on your **GUI Scale** in the video settings.

## Transparent Background

Hold <Color color="#FFAA00"><KeyBind id="key.dashboard.opacity_modifier" /></Color> and
<Color color="#FFAA00">scroll</Color>. This only works for elements with a background of their own, like the Inventory
element.

## Lock

Happy with an element? Press <Color color="#FFAA00"><KeyBind id="key.dashboard.lock" /></Color> to lock it, so you can't
change it by accident. Press it again to unlock it.

A locked element also stays the same when you click **Reset** in the menu.

## Put it back

<table width="340" widths="140,200" cellpadding="4">
  <tr>
    <th>Press</th>
    <th>To reset</th>
  </tr>
  <tr>
    <td><Color color="#FFAA00"><KeyBind id="key.dashboard.reset" /></Color></td>
    <td>Its position</td>
  </tr>
  <tr>
    <td><Color color="#FFAA00"><KeyBind id="key.dashboard.size_modifier" /> + <KeyBind id="key.dashboard.reset" /></Color></td>
    <td>Its size</td>
  </tr>
  <tr>
    <td><Color color="#FFAA00"><KeyBind id="key.dashboard.opacity_modifier" /> + <KeyBind id="key.dashboard.reset" /></Color></td>
    <td>Its transparent background</td>
  </tr>
</table>

> [!NOTE]
> Some mods have their own setting for where their element goes. Once you move it here, that setting is ignored until you
> reset the position.
