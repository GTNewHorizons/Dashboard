---
navigation:
  title: 避免重叠
  parent: ./hud_editor.md
  icon: minecraft:minecart
  position: 20
  keywords:
    - 重叠
    - 让位
    - 让开
    - 遮挡
---

# 避免重叠

元素可以互相让位。当两个元素即将重叠时，其中一个会移到一边，直到另一个消失。

例如，Boss 在附近时，屏幕顶部的 WAILA 信息框会自动移到 Boss 血条下方。

这里显示的按键是你当前的设置。可在**选项 > 控制**的 **Dashboard 编辑器**分类下修改。

## 开启

避免重叠默认关闭。在编辑器中点击**自定义**，打开**摆放**：

- **避免重叠：** 仅允许已设置此功能的元素发生移动，由模组或你自己设定。
- **所有元素：** 每个元素都可以移动。后出现的元素会让出位置；如果两者同时出现，则较小的元素让位。

开启**所有元素**时，Minecraft 自身的元素会留在原位，其他元素则绕开它们。

## 自行设置

1. 把鼠标悬停在应当让开的元素上。
2. 按 <Color color="#FFAA00"><KeyBind id="key.dashboard.avoid" /></Color>。
3. <Color color="#FFAA00">点击</Color>它应当为其让位的元素。

再对它按一次 <Color color="#FFAA00"><KeyBind id="key.dashboard.avoid" /></Color> 即可取消。

## 选择方向

Dashboard 会自行寻找空位。要指定方向，把鼠标悬停在元素上，按 <Color color="#FFAA00"><KeyBind id="key.dashboard.avoid_direction" /></Color>。每按一次会切换到下一个方向：下、上、右、左，再回到自动。

如果指定方向没有空间，它会尝试其他方向。

## 预览效果

在编辑器中不会真的有元素让位，方便你安心摆放。把鼠标悬停在一个元素上，可以看到指向它让位目标的蓝线，以及它会移到的位置的淡色轮廓。

> [!NOTE]
> 已锁定的元素永远不会让位。
