---
navigation:
  title: Example Lines
  parent: ./info_text.md
  icon: minecraft:enchanted_book
  position: 30
  keywords:
    - examples
    - presets
    - ideas
---

# Example Lines

Lines to copy and change to your taste. Click the copy button at the top right of a line, then paste it into a line in
the editor with <Color color="#FFAA00">Ctrl + V</Color>.

You find many more under **Preset Lines** in the editor.

## Where am I?

```text
{icon:compass} {x}, {y}, {z} facing {facing_name}
```

## Day and time

```text
{gold}Day {day}{gray}, {time_24}{if is_night} {red}(night){end_if}
```

## Low health

Only shows when your health is low:

```text
{if health < 8}{red}{bold}Low health: {health|round}{end_if}
```

## FPS in color

Red when it is bad, yellow when it is okay, green when it is good:

```text
FPS: {if fps < 30}{red}{else_if fps < 60}{yellow}{else}{green}{end_if}{fps}
```

## The item in your hand

With how many you have in total:

```text
{icon:held} {held_name} x{held_count} ({held_total} in total)
```

## Light

Red when it is dark enough for mobs at night:

```text
{if light < 8}{red}{else}{green}{end_if}Light: {light}
```

## Speed effect

Only shows while you have it, with the time left:

```text
{if speed_time > 0}{icon:effect:speed} Speed {speed_level}: {speed_time|time}{end_if}
```

## Full inventory

```text
{if free_slots == 0}{red}Inventory full!{end_if}
```
