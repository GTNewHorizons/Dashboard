---
navigation:
  title: HUD 编辑器
  parent: /index.md
  icon: minecraft:item_frame
  position: 90
  keywords:
    - 编辑器菜单
    - 网格
    - 预览
    - 标签
    - 元素列表
    - 模组列表
---

# HUD 编辑器

你布置 HUD 的地方。每个元素都有自己的框，中间的菜单里有各种按钮。

还没打开过？先看[入门](/getting_started.md)。

## 框的颜色代表什么

- **绿色：** 该元素此刻正显示在屏幕上。
- **灰色：** 此刻没有显示，比如你在陆地上时的氧气气泡。
- **红色：** 你把它隐藏了。

框角落的小图标表示它的位置状态：已锁定、附着到另一个元素，或正在为某个元素让位。

把鼠标悬停在一个框上，可查看它的名称、大小以及所属模组。

## 菜单按钮

<table width="340" widths="80,260" cellpadding="4">
  <tr>
    <th>按钮</th>
    <th>作用</th>
  </tr>
  <tr>
    <td>完成</td>
    <td>保存并关闭编辑器。按 <Color color="#FFAA00">Esc</Color> 也会保存。</td>
  </tr>
  <tr>
    <td>重置</td>
    <td><Color color="#FFAA00">按住</Color>直到进度填满，即可把编辑器中所有元素恢复为最初状态，已锁定的元素除外。</td>
  </tr>
  <tr>
    <td>自定义</td>
    <td>更改 HUD 的外观，如状态条和准星。</td>
  </tr>
  <tr>
    <td>信息文本</td>
    <td>在 HUD 上添加自己的文本，如坐标或 FPS。</td>
  </tr>
  <tr>
    <td>元素</td>
    <td>所有元素的列表，带搜索框。<Color color="#FFAA00">点击</Color>一行拾取对应元素，<Color color="#FFAA00">右键点击</Color>显示或隐藏元素。</td>
  </tr>
  <tr>
    <td>模组</td>
    <td>选择哪些模组的元素会显示在编辑器中。未勾选的模组仍会在游戏中显示。</td>
  </tr>
  <tr>
    <td>网格</td>
    <td>显示网格，并让元素对齐到网格上。</td>
  </tr>
  <tr>
    <td>预览</td>
    <td>为当前未显示的元素显示示例内容，方便你知道自己在移动什么。</td>
  </tr>
  <tr>
    <td>标签</td>
    <td>显示每个元素的名称。</td>
  </tr>
  <tr>
    <td>位置</td>
    <td>显示每个元素距离屏幕中央有多远。</td>
  </tr>
</table>

> [!TIP]
> 菜单太碍事？把它<Color color="#FFAA00">拖</Color>到别处，或按 <Color color="#FFAA00"><KeyBind id="key.dashboard.hide_menu" /></Color> 隐藏，再按一次恢复显示。

> [!TIP]
> 只想把某一个元素放回原处？把鼠标悬停在它上面，按 <Color color="#FFAA00"><KeyBind id="key.dashboard.reset" /></Color>，而不是使用**重置**按钮。

这里显示的按键是你当前的设置。可在**选项 > 控制**的 **Dashboard 编辑器**分类下修改。

## 了解更多

<SubPages />
