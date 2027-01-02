---
navigation:
  title: 移动与缩放
  parent: ./hud_editor.md
  icon: minecraft:piston
  position: 40
  keywords:
    - 缩放
    - 比例
    - 隐藏
    - 锁定
    - 半透明
    - 透明
    - 不透明度
    - 重置
---

# 移动与缩放

本页的所有操作，都需要先把鼠标悬停在一个元素上。

这里显示的按键是你当前的设置。可在**选项 > 控制**的 **Dashboard 编辑器**分类下修改。

## 移动

<Color color="#FFAA00">拖动</Color>元素到想要的位置。靠近屏幕边缘或中央时会自动对齐。拖动时按住 <Color color="#FFAA00"><KeyBind id="key.dashboard.free_move_modifier" /></Color> 可以关闭自动对齐。

使用<Color color="#FFAA00">方向键</Color>来进行最后的微调。每按一次移动 1 个像素。

## 隐藏

<Color color="#FFAA00">右键点击</Color>元素即可隐藏，再右键点击一次重新显示。隐藏的元素在编辑器中仍保留红色框，随时可以找回。

## 缩放

按住 <Color color="#FFAA00"><KeyBind id="key.dashboard.size_modifier" /></Color> 并<Color color="#FFAA00">滚动滚轮</Color>。

元素最多可以放大或缩小 5 档。它按整档变化，因此会始终保持清晰、不会模糊。最低档位取决于视频设置中的 **GUI 缩放**。

## 透明背景

按住 <Color color="#FFAA00"><KeyBind id="key.dashboard.opacity_modifier" /></Color> 并<Color color="#FFAA00">滚动滚轮</Color>。这只对自身带背景的元素有效，例如物品栏元素。

## 锁定

对某个元素满意了？按 <Color color="#FFAA00"><KeyBind id="key.dashboard.lock" /></Color> 锁定它，避免误改。再按一次解锁。

使用菜单中的**重置**时，已锁定的元素不会被重置。

## 放回原处

<table width="340" widths="140,200" cellpadding="4">
  <tr>
    <th>按</th>
    <th>重置</th>
  </tr>
  <tr>
    <td><Color color="#FFAA00"><KeyBind id="key.dashboard.reset" /></Color></td>
    <td>元素位置</td>
  </tr>
  <tr>
    <td><Color color="#FFAA00"><KeyBind id="key.dashboard.size_modifier" /> + <KeyBind id="key.dashboard.reset" /></Color></td>
    <td>元素大小</td>
  </tr>
  <tr>
    <td><Color color="#FFAA00"><KeyBind id="key.dashboard.opacity_modifier" /> + <KeyBind id="key.dashboard.reset" /></Color></td>
    <td>元素的透明背景</td>
  </tr>
</table>

> [!NOTE]
> 部分模组对自己元素的位置有独立设置。一旦在这里移动了它，该设置会被忽略，直到你重置位置。
