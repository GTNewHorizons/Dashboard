---
navigation:
  title: 状态效果
  parent: ./customize.md
  icon: minecraft:potion
  position: 20
  keywords:
    - 药水效果
    - 效果时间
    - 效果等级
---

# 状态效果

Dashboard 会在屏幕上显示你的药水效果，不用打开物品栏也能看到剩余时间。和其他元素一样，你可以在 HUD 编辑器中移动、缩放或隐藏它们。

要改变外观，打开**自定义**，再打开**状态效果**。本分区末尾的示例会立即展示每项改动的效果。

## 显示内容

<table width="340" widths="110,230" cellpadding="4">
  <tr>
    <th>设置</th>
    <th>作用</th>
  </tr>
  <tr>
    <td>背景、图标、名称、时间</td>
    <td>分别开关每一部分。图标、名称或时间至少要保留一项。</td>
  </tr>
  <tr>
    <td>永久</td>
    <td><strong>隐藏</strong>会排除无限时长或持续补给的药水效果，例如信标或盔甲带来的效果。</td>
  </tr>
  <tr>
    <td>闪烁</td>
    <td>效果快结束时让它闪烁。你可以设定提前多少秒开始闪烁，或关闭此功能。</td>
  </tr>
</table>

## 顺序与布局

<table width="340" widths="110,230" cellpadding="4">
  <tr>
    <th>设置</th>
    <th>作用</th>
  </tr>
  <tr>
    <td>排列方向</td>
    <td>上下排列，或左右排列</td>
  </tr>
  <tr>
    <td>间距</td>
    <td>两个效果之间的距离。小于 0 时会互相重叠。</td>
  </tr>
  <tr>
    <td>正面优先</td>
    <td>把正面效果排在负面效果之前</td>
  </tr>
  <tr>
    <td>排序</td>
    <td>按获得顺序、剩余时间或等级排序</td>
  </tr>
  <tr>
    <td>文本间距、文本描边、文本大小</td>
    <td>名称和时间的样式，以及它们与图标的距离</td>
  </tr>
</table>

## 等级

等级就是“力量 II”里的 II。

<table width="340" widths="110,230" cellpadding="4">
  <tr>
    <th>设置</th>
    <th>作用</th>
  </tr>
  <tr>
    <td>等级</td>
    <td>显示在名称后、图标上，或者不显示</td>
  </tr>
  <tr>
    <td>数字</td>
    <td><strong>罗马数字</strong>为 II，<strong>普通</strong>为 2</td>
  </tr>
  <tr>
    <td>等级 I</td>
    <td>显示 1 级，而 Minecraft 原版会省略它</td>
  </tr>
  <tr>
    <td>位置、大小、等级描边</td>
    <td>仅当等级显示在图标上时有效：位置、大小以及黑色描边</td>
  </tr>
</table>

> [!TIP]
> 追求精简外观？关闭**背景**、**名称**和**时间**，再把**等级**设为**在图标上**。
