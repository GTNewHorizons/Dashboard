---
navigation:
  title: 编写文本行
  parent: ./info_text.md
  icon: minecraft:paper
  position: 50
  keywords:
    - 标签
    - 颜色
    - if
    - 数学
    - 渐变
    - 彩虹
---

# 编写文本行

普通文字按你写的内容原样显示。`{` 与 `}` 之间的内容则另有含义。

## 标签

**标签**是写在花括号里的名字。在游戏中，它会被替换为对应的值，并实时更新：

```text
Biome: {biome}
```

例如会显示为 "Biome: Plains"。

编辑器中的**标签**列表收录了全部标签，[全部标签](./every_tag.md)页面也是如此。如果某个值当前未知，会显示 `{?}`。

> [!NOTE]
> 想在文字里写真正的花括号？用 `\{` 或 `\}`。

## 颜色与样式

颜色会作用于它之后的所有内容，直到下一个颜色为止：

```text
{gold}Biome: {white}{biome}
```

可以使用 16 种聊天颜色：black、<Color color="#0000AA">dark_blue</Color>、<Color color="#00AA00">dark_green</Color>、<Color color="#00AAAA">dark_aqua</Color>、<Color color="#AA0000">dark_red</Color>、<Color color="#AA00AA">dark_purple</Color>、<Color color="#FFAA00">gold</Color>、<Color color="#AAAAAA">gray</Color>、<Color color="#555555">dark_gray</Color>、<Color color="#5555FF">blue</Color>、<Color color="#55FF55">green</Color>、<Color color="#55FFFF">aqua</Color>、<Color color="#FF5555">red</Color>、<Color color="#FF55FF">light_purple</Color>、<Color color="#FFFF55">yellow</Color> 和 <Color color="#FFFFFF">white</Color>。

样式有 `{bold}`、`{italic}`、`{underline}`、`{strikethrough}` 和 `{obfuscated}`。用 `{reset}` 可恢复默认白色文字。

颜色也会结束它之前的样式。所以先写颜色，再写样式：`{red}{bold}Danger`。

### 搭配 Angelica 的更多效果

以下效果需要安装 Angelica 模组，并开启其字体渲染器：

<table width="340" widths="170,170" cellpadding="4">
  <tr>
    <th>写法</th>
    <th>其后的文字效果</th>
  </tr>
  <tr>
    <td><code>{#FF8800}</code></td>
    <td>用十六进制代码指定任意颜色</td>
  </tr>
  <tr>
    <td><code>{gradient #FF0000 #00FF00}</code></td>
    <td>从一种颜色渐变到另一种</td>
  </tr>
  <tr>
    <td><code>{rainbow}</code></td>
    <td>循环变换所有颜色</td>
  </tr>
  <tr>
    <td><code>{wave}</code></td>
    <td>上下波动</td>
  </tr>
  <tr>
    <td><code>{upside_down}</code></td>
    <td>上下颠倒</td>
  </tr>
  <tr>
    <td><code>{shadow #FF0000}</code></td>
    <td>带上指定颜色的阴影</td>
  </tr>
</table>

## 按条件显示

用 **if** 可以让一行中的某部分仅在条件成立时显示：

```text
{if health < 10}{red}Low health!{end_if}
```

每个 if 以 `{if ...}` 开头、以 `{end_if}` 结尾。配合 `{else_if ...}` 和 `{else}` 可以改为显示其他内容：

```text
{if light < 8}Dark{else_if light < 12}Dim{else}Bright{end_if}
```

当一行中没有任何内容可显示时，整行会隐藏，下面的行随之上移。

可用的比较运算符：

- `<` 小于、`>` 大于、`<=` 小于等于、`>=` 大于等于
- `==` 相等、`!=` 不相等。同样适用于文本，需用引号括起来：`{if biome == "Plains"}`
- `and`、`or` 和 `not` 用于组合条件：`{if health < 10 and not flying}`

有些标签本身就是 `true` 或 `false`，如 `is_night` 或 `sneaking`。对它们直接写 `{if is_night}` 即可。

## 数学运算

可以在花括号里用标签和数字做运算。这里的标签不要再加自己的花括号：

```text
Hearts: {health / 2}
```

可用的内容：

- `+`、`-`、`*`、`/` 用于加、减、乘、除
- `%` 用于取除法运算后的余数
- `( )` 用于指定优先计算的部分
- `max(a, b)` 和 `min(a, b)` 取最大值或最小值
- `round(a)` 四舍五入取整，`round(a, 2)` 保留 2 位小数
