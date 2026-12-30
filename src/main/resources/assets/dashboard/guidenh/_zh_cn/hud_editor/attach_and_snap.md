---
navigation:
  title: 附着与对齐
  parent: ./hud_editor.md
  icon: minecraft:lead
  position: 30
  keywords:
    - 附着
    - 解除附着
    - 对齐
    - 排齐
---

# 附着与对齐

两种保持界面整洁的方式。**对齐**帮助你在拖动时对齐元素。**附着**让一个元素跟随另一个元素。

这里显示的按键是你当前的设置。可在**选项 > 控制**的 **Dashboard 编辑器**分类下修改。

## 对齐

拖动时按住 <Color color="#FFAA00"><KeyBind id="key.dashboard.snap" /></Color>，会自动对齐到周围元素的中心或边缘。会有一条线标示对齐到了哪里。

对齐只是帮你摆放元素，不会让它一直绑定在参照物上。移动参照物后，原元素仍会留在原处。

## 附着

附着后的元素会与它所附着的元素一起移动。

1. 把鼠标悬停在一个元素上。
2. 按 <Color color="#FFAA00"><KeyBind id="key.dashboard.attach" /></Color>。
3. <Color color="#FFAA00">点击</Color>它应当跟随的元素。

它会留在原位，但从此始终跟随另一个元素。你仍然可以拖动它，来改变两者之间的距离。

把鼠标悬停在两者之一上，可以看到连接它们的黄线。

要解除附着，把鼠标悬停在该元素上，再按一次 <Color color="#FFAA00"><KeyBind id="key.dashboard.attach" /></Color>。

> [!TIP]
> 可以两者配合：先对齐到另一个元素旁边，再附着上去，这样它们就会一起移动。

## 默认附着

有些元素一开始就已附着。例如，经验等级数字会跟随经验条。

想把它放到别处？按 <Color color="#FFAA00"><KeyBind id="key.dashboard.attach" /></Color> 解除附着。用 <Color color="#FFAA00"><KeyBind id="key.dashboard.reset" /></Color> 重置它的位置后，会重新附着回去。
