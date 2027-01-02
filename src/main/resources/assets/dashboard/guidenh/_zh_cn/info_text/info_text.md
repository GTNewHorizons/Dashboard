---
navigation:
  title: 信息文本
  parent: /index.md
  icon: minecraft:writable_book
  position: 70
  keywords:
    - 信息文本
    - 自定义文本
    - 坐标
    - FPS
    - 标签
    - InGame Info XML
---

# 信息文本

在屏幕上放上自己的文本：你的坐标、FPS、生物群系、低生命值时的警告，或者只是给自己留个便条。

## 你的第一个文本块

**文本块**是一组归在一起的文本行。每个文本块都是一个元素，可以像其他元素一样移动、缩放和隐藏。

1. 打开 HUD 编辑器，点击菜单中的**信息文本**。
2. <Color color="#FFAA00">点击</Color>**添加新文本块**，再点击**添加文本行**。
3. 输入内容，例如：

```text
X: {x}  Y: {y}  Z: {z}
```

下方的预览会立即显示效果：花括号中的部分会变成你的真实坐标。回到 HUD 编辑器，把文本块放到想要的位置。

> [!TIP]
> 不想自己写？打开**预设文本行**，<Color color="#FFAA00">点击</Color>一条现成的文本行即可添加。

## 编辑区周围的控件

- **标签：** 所有可放进花括号的内容，带搜索框。鼠标悬停可查看作用，<Color color="#FFAA00">点击</Color>即可插入到当前光标处。
- **预设文本行：** 现成的文本行，同样带搜索框。
- **彩色方块、B、I、U 和 R：** 添加颜色、粗体、斜体、下划线，或恢复普通样式。
- **文本行旁的箭头和叉号：** 上移、下移或删除该行。
- **对齐：** 让文字左对齐、居中或右对齐。
- **展开视图：** 把带条件判断的长行拆成多行，便于阅读。
- **从其他布局复制：** 从你的其他[布局](/hud_editor/layouts.md)复制一个文本块。每个布局各有自己的文本块。
- **删除文本块：** <Color color="#FFAA00">按住</Color>直到进度填满，即可删除该文本块及其所有行。此操作无法撤销。

带红框的文本行表示其中有错误。把鼠标悬停在上面可查看具体问题。

## 输入时的实用操作

<table width="340" widths="130,210" cellpadding="4">
  <tr>
    <th>操作</th>
    <th>效果</th>
  </tr>
  <tr>
    <td><Color color="#FFAA00">Ctrl + Z</Color></td>
    <td>撤销，也适用于已删除的行</td>
  </tr>
  <tr>
    <td><Color color="#FFAA00">Ctrl + Y</Color></td>
    <td>重做</td>
  </tr>
  <tr>
    <td><Color color="#FFAA00">双击</Color></td>
    <td>选中一个词，或一对花括号之间的全部内容</td>
  </tr>
  <tr>
    <td><Color color="#FFAA00">Shift + 滚轮</Color></td>
    <td>左右滚动长行</td>
  </tr>
  <tr>
    <td><Color color="#FFAA00">Shift + 点击</Color></td>
    <td>复制某个标签或预设行，而不是直接添加</td>
  </tr>
</table>

## 了解更多

<SubPages />
