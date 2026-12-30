---
navigation:
  title: 自定义图片
  parent: index.md
  icon: minecraft:map
  position: 50
  keywords:
    - 图片
    - 图像
    - PNG
    - 缩放
---

# 自定义图片

把任意图片放到屏幕上：合成计划、地图、你养的猫的照片，等等。

## 添加图片

1. 打开游戏文件夹，进入 `config/dashboard/images` 目录。
2. 把图片放进去。必须是 PNG 文件。
3. 回到游戏，按 <Color color="#FFAA00">F3 + T</Color>，稍等片刻。

图片现在会出现在屏幕左上角。打开 HUD 编辑器，像其他元素一样移动、缩放或隐藏它。它的名称与文件名相同。

> [!NOTE]
> 每张新图片都会从那个角落开始。如果一次加了好几张，它们会叠在一起，拖开即可。

## 放大查看

大幅图片在屏幕上缩得很小时会不容易看清。打开聊天栏，把鼠标移到图片上：

<table width="340" widths="120,220" cellpadding="4">
  <tr>
    <th>操作</th>
    <th>效果</th>
  </tr>
  <tr>
    <td><Color color="#FFAA00">滚轮</Color></td>
    <td>放大或缩小</td>
  </tr>
  <tr>
    <td><Color color="#FFAA00">拖动</Color></td>
    <td>平移查看图片</td>
  </tr>
  <tr>
    <td><Color color="#FFAA00">中键点击</Color></td>
    <td>恢复显示整张图片</td>
  </tr>
</table>

这些操作在 HUD 编辑器里同样有效。不过在编辑器里要用中键拖动来平移查看图片，因为普通拖动会移动元素本身。

## 一次性隐藏全部

截图时很实用：在**选项 > 控制**的 **Dashboard** 分类下绑定**显示/隐藏图片**。它默认没有绑定按键。

## 更多设置

你还可以把图片变透明，或者让它动起来。这需要一个简单的设置文件，GitHub 上的[纹理指南](https://github.com/GTNewHorizons/Dashboard/blob/master/docs/TextureGuide.md)对此有详细说明。
