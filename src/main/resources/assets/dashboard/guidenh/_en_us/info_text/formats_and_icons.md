---
navigation:
  title: Formats and Icons
  parent: ./info_text.md
  icon: minecraft:clock
  position: 40
  keywords:
    - format
    - round
    - decimals
    - percent
    - icon
    - copy
    - command button
    - run
---

# Formats and Icons

Change how a value is written, make it clickable, or put a small picture in your text.

## Formats

Write a format after the tag, with a `|` in between. You can use more than one:

```text
{speed|decimals=1}   {xp_progress|percent|round}
```

These are all the formats:

<table width="340" widths="90,130,120" cellpadding="4">
  <tr>
    <th>Format</th>
    <th>What it does</th>
    <th>Example</th>
  </tr>
  <tr>
    <td><code>round</code></td>
    <td>Rounds to a whole number</td>
    <td>12.6 shows 13</td>
  </tr>
  <tr>
    <td><code>floor</code></td>
    <td>Rounds down</td>
    <td>12.9 shows 12</td>
  </tr>
  <tr>
    <td><code>decimals=2</code></td>
    <td>Always this many decimals, 0 to 10</td>
    <td>20 shows 20.00</td>
  </tr>
  <tr>
    <td><code>short</code></td>
    <td>Shortens big numbers</td>
    <td>12345 shows 12.35K</td>
  </tr>
  <tr>
    <td><code>separators</code></td>
    <td>Splits big numbers</td>
    <td>12345 shows 12,345</td>
  </tr>
  <tr>
    <td><code>percent</code></td>
    <td>As a percent</td>
    <td>0.25 shows 25%</td>
  </tr>
  <tr>
    <td><code>time</code></td>
    <td>Seconds as a time</td>
    <td>90 shows 1:30</td>
  </tr>
  <tr>
    <td><code>roman</code></td>
    <td>As a roman numeral</td>
    <td>2 shows II</td>
  </tr>
  <tr>
    <td><code>lowercase</code></td>
    <td>In small letters</td>
    <td>Rain shows rain</td>
  </tr>
  <tr>
    <td><code>uppercase</code></td>
    <td>In capital letters</td>
    <td>Rain shows RAIN</td>
  </tr>
  <tr>
    <td><code>capitalize</code></td>
    <td>Starts with a capital letter</td>
    <td>rain shows Rain</td>
  </tr>
</table>

## Click to copy

Add `|copy` to a value you want to copy:

```text
{x|copy} {y|copy} {z|copy}
```

It looks normal while you play. Open the chat and it gets an underline: <Color color="#FFAA00">click</Color> it to copy
it, or <Color color="#FFAA00">Shift + click</Color> to copy the whole line.

## Click to run a command

Add `|run=` and a command to make a button:

```text
{"Home"|run=/home}
```

Open the chat and it gets a green underline. Hold your mouse over it to see the command, and
<Color color="#FFAA00">click</Color> to run it.

It works as if you typed the command yourself, so it only works for commands that you are allowed to use.

## Icons

An icon is a small picture in your line. The easiest one is an item, by its id:

```text
{icon:clock} {time_24}
```

There are more kinds of icons:

<table width="340" widths="150,190" cellpadding="4">
  <tr>
    <th>Write</th>
    <th>Shows</th>
  </tr>
  <tr>
    <td><code>{icon:minecraft:clock}</code></td>
    <td>An item. For items from other mods, start with the mod's name.</td>
  </tr>
  <tr>
    <td><code>{icon:wool:14}</code></td>
    <td>A variant of an item, here red wool</td>
  </tr>
  <tr>
    <td><code>{icon:held}</code></td>
    <td>The item in your hand</td>
  </tr>
  <tr>
    <td><code>{icon:look_block}</code></td>
    <td>The block you look at</td>
  </tr>
  <tr>
    <td><code>{icon:helmet}</code></td>
    <td>The armor you wear, also chestplate, leggings, and boots</td>
  </tr>
  <tr>
    <td><code>{icon:hotbar_1}</code></td>
    <td>The item in a hotbar slot, 1 to 9</td>
  </tr>
  <tr>
    <td><code>{icon:effect:speed}</code></td>
    <td>The icon of a potion effect</td>
  </tr>
  <tr>
    <td><code>{icon:effects}</code></td>
    <td>All effects you have right now</td>
  </tr>
  <tr>
    <td><code>{icon:ping}</code></td>
    <td>Your connection bars</td>
  </tr>
</table>

Icons can be buttons too: `{icon:clock|run=/time set day}`.

> [!TIP]
> Don't know the id of an item? Hold it and show `{held_id}`. For a block, look at it and show `{look_block_id}`.
