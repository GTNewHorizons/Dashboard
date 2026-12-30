---
navigation:
  title: 示例文本行
  parent: ./info_text.md
  icon: minecraft:enchanted_book
  position: 30
  keywords:
    - 示例
    - 预设
    - 灵感
---

# 示例文本行

可以复制并按自己喜好修改的文本行。点击某一行右上角的复制按钮，然后在编辑器中用 <Color color="#FFAA00">Ctrl + V</Color> 粘贴到一行中。

编辑器中的**预设文本行**下还有更多示例。

## 我在哪？

```text
{icon:compass} {x}, {y}, {z} facing {facing_name}
```

## 日期与时间

```text
{gold}Day {day}{gray}, {time_24}{if is_night} {red}(night){end_if}
```

## 低生命值

仅在低生命值时显示：

```text
{if health < 8}{red}{bold}Low health: {health|round}{end_if}
```

## 带颜色的 FPS

较低时显示为红色，一般时显示为黄色，良好时显示为绿色：

```text
FPS: {if fps < 30}{red}{else_if fps < 60}{yellow}{else}{green}{end_if}{fps}
```

## 手中的物品

以及你总共持有的数量：

```text
{icon:held} {held_name} x{held_count} ({held_total} in total)
```

## 亮度

当亮度低到夜间足以生成怪物时，显示为红色：

```text
{if light < 8}{red}{else}{green}{end_if}Light: {light}
```

## 速度效果

仅在拥有该效果时显示，并带上剩余时间：

```text
{if speed_time > 0}{icon:effect:speed} Speed {speed_level}: {speed_time|time}{end_if}
```

## 物品栏已满

```text
{if free_slots == 0}{red}Inventory full!{end_if}
```
