---
navigation:
  title: 从 IGI 导入
  parent: ./info_text.md
  icon: minecraft:hopper
  position: 10
  keywords:
    - InGame Info XML
    - IGI
    - 导入
---

# 从 IGI 导入

以前用过 **InGame Info XML**（简称 IGI）吗？不必从头再来。Dashboard 可以把你的文本行转换为信息文本块。

1. 打开 HUD 编辑器，点击**信息文本**。
2. <Color color="#FFAA00">点击</Color>**导入 IGI**。

就这么简单。屏幕上有文本的每个区域都会生成一个文本块，位置和大小大致与原来相同。你已有的文本块保持不变。

## 需要什么

只需要 IGI 的文件，不必安装该模组本身：

- 你的文本行，位于 `config/InGameInfoXML` 文件夹。只支持 `.xml` 文件。
- 它的设置 `config/InGameInfoXML.cfg`。该文件指明使用哪些文本行、放在哪里。没有它，Dashboard 会查找 `InGameInfo.xml`。

你还有个 `InGameInfo2.xml` ？它会导入到下一个[布局](/hud_editor/layouts.md)，这样你依然可以在两者之间切换。

## 检查结果

几乎所有内容都能转换：数值、颜色、条件判断、数学运算和图标。无法转换的部分会变成 `{igi:...}`，该行会带上红框。把鼠标悬停在上面可查看具体问题。

> [!NOTE]
> 还装着 IGI？请隐藏它的文本，否则所有内容会显示两遍。
