---
navigation:
  title: Writing Lines
  parent: ./info_text.md
  icon: minecraft:paper
  position: 50
  keywords:
    - tags
    - colors
    - if
    - maths
    - gradient
    - rainbow
---

# Writing Lines

Normal text shows just like you write it. Everything between `{` and `}` is special.

## Tags

A **tag** is a name in braces. In game, it is replaced by its value, and it stays up to date:

```text
Biome: {biome}
```

shows for example "Biome: Plains".

The **Tags** list in the editor has all of them, and so does [Every Tag](./every_tag.md). If a value is not known right now, it shows `{?}`.

> [!NOTE]
> Want a real brace in your text? Write `\{` or `\}`.

## Colors and styles

A color changes everything after it, until the next color:

```text
{gold}Biome: {white}{biome}
```

You can use the 16 chat colors: black, <Color color="#0000AA">dark_blue</Color>,
<Color color="#00AA00">dark_green</Color>, <Color color="#00AAAA">dark_aqua</Color>,
<Color color="#AA0000">dark_red</Color>, <Color color="#AA00AA">dark_purple</Color>,
<Color color="#FFAA00">gold</Color>, <Color color="#AAAAAA">gray</Color>, <Color color="#555555">dark_gray</Color>,
<Color color="#5555FF">blue</Color>, <Color color="#55FF55">green</Color>, <Color color="#55FFFF">aqua</Color>,
<Color color="#FF5555">red</Color>, <Color color="#FF55FF">light_purple</Color>,
<Color color="#FFFF55">yellow</Color> and <Color color="#FFFFFF">white</Color>.

The styles are `{bold}`, `{italic}`, `{underline}`, `{strikethrough}` and `{obfuscated}`. With `{reset}` you go back to
default white text.

A color also ends the styles before it. So write the color first, then the style: `{red}{bold}Danger`.

### More with Angelica

These need the Angelica mod, with its font renderer turned on:

<table width="340" widths="170,170" cellpadding="4">
  <tr>
    <th>Write</th>
    <th>The text after it</th>
  </tr>
  <tr>
    <td><code>{#FF8800}</code></td>
    <td>Gets any color you like, by its hex code</td>
  </tr>
  <tr>
    <td><code>{gradient #FF0000 #00FF00}</code></td>
    <td>Fades from one color to the other</td>
  </tr>
  <tr>
    <td><code>{rainbow}</code></td>
    <td>Goes through all colors</td>
  </tr>
  <tr>
    <td><code>{wave}</code></td>
    <td>Moves up and down</td>
  </tr>
  <tr>
    <td><code>{upside_down}</code></td>
    <td>Is upside down</td>
  </tr>
  <tr>
    <td><code>{shadow #FF0000}</code></td>
    <td>Gets a shadow in this color</td>
  </tr>
</table>

## Show it only sometimes

With an **if**, a part of the line only shows when something is true:

```text
{if health < 10}{red}Low health!{end_if}
```

Every if starts with `{if ...}` and ends with `{end_if}`. With `{else_if ...}` and `{else}` you can show something else
instead:

```text
{if light < 8}Dark{else_if light < 12}Dim{else}Bright{end_if}
```

When nothing is left to show in a line, the whole line is hidden and the ones below move up.

These are the comparison operators that you can use:

- `<` smaller, `>` bigger, `<=` smaller or the same, `>=` bigger or the same
- `==` the same, `!=` not the same. This works for text too, in quotes: `{if biome == "Plains"}`
- `and`, `or` and `not` to combine them: `{if health < 10 and not flying}`

Some tags are already true or false, like `is_night` or `sneaking`. For those, `{if is_night}` is enough.

## Maths

You can do maths in braces, with tags and numbers. Write the tags without their own braces here:

```text
Hearts: {health / 2}
```

This is what you can use:

- `+`, `-`, `*` and `/` to add, subtract, multiply and divide
- `%` for what is left after dividing
- `( )` for the part that goes first
- `max(a, b)` and `min(a, b)` for the biggest or the smallest
- `round(a)` for a whole number, `round(a, 2)` for 2 decimals
