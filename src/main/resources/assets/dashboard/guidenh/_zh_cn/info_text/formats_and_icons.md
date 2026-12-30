---
navigation:
  title: 格式与图标
  parent: ./info_text.md
  icon: minecraft:clock
  position: 40
  keywords:
    - 格式
    - 取整
    - 小数位
    - 百分比
    - 图标
    - 复制
    - 命令按钮
    - 运行
---

# 格式与图标

改变数值的显示方式、让它可以点击，或在文字中放入小图片。

## 格式

在标签后写格式，中间用 `|` 分隔。可以同时使用多个：

```text
{speed|decimals=1}   {xp_progress|percent|round}
```

所有可用格式：

<table width="340" widths="90,130,120" cellpadding="4">
  <tr>
    <th>格式</th>
    <th>作用</th>
    <th>示例</th>
  </tr>
  <tr>
    <td><code>round</code></td>
    <td>取整</td>
    <td>12.6 显示为 13</td>
  </tr>
  <tr>
    <td><code>floor</code></td>
    <td>向下取整</td>
    <td>12.9 显示为 12</td>
  </tr>
  <tr>
    <td><code>decimals=2</code></td>
    <td>始终保留指定小数位，范围 0 到 10</td>
    <td>20 显示为 20.00</td>
  </tr>
  <tr>
    <td><code>short</code></td>
    <td>缩写大数字</td>
    <td>12345 显示为 12.35K</td>
  </tr>
  <tr>
    <td><code>separators</code></td>
    <td>为大数字添加分隔符</td>
    <td>12345 显示为 12,345</td>
  </tr>
  <tr>
    <td><code>percent</code></td>
    <td>显示为百分比</td>
    <td>0.25 显示为 25%</td>
  </tr>
  <tr>
    <td><code>time</code></td>
    <td>把秒数显示为时间</td>
    <td>90 显示为 1:30</td>
  </tr>
  <tr>
    <td><code>roman</code></td>
    <td>显示为罗马数字</td>
    <td>2 显示为 II</td>
  </tr>
  <tr>
    <td><code>lowercase</code></td>
    <td>显示为小写字母</td>
    <td>Rain 显示为 rain</td>
  </tr>
  <tr>
    <td><code>uppercase</code></td>
    <td>显示为大写字母</td>
    <td>Rain 显示为 RAIN</td>
  </tr>
  <tr>
    <td><code>capitalize</code></td>
    <td>首字母大写</td>
    <td>rain 显示为 Rain</td>
  </tr>
</table>

## 点击复制

给想复制的值加上 `|copy`：

```text
{x|copy} {y|copy} {z|copy}
```

游戏中它看起来和平时一样。打开聊天栏后会出现下划线：<Color color="#FFAA00">点击</Color>即可复制该值，或 <Color color="#FFAA00">Shift + 点击</Color> 复制整行。

## 点击运行命令

加上 `|run=` 和命令，就能做成按钮：

```text
{"Home"|run=/home}
```

打开聊天栏后会出现绿色下划线。鼠标悬停可看到命令，<Color color="#FFAA00">点击</Color>即可运行。

效果等同于你自己输入这条命令，因此只有你有权使用的命令才能运行。

## 图标

图标是文本中的小图片。最简单的是物品图标，用物品 ID 即可：

```text
{icon:clock} {time_24}
```

还有更多种类的图标：

<table width="340" widths="150,190" cellpadding="4">
  <tr>
    <th>写法</th>
    <th>显示内容</th>
  </tr>
  <tr>
    <td><code>{icon:minecraft:clock}</code></td>
    <td>一个物品。其他模组的物品需以模组名开头。</td>
  </tr>
  <tr>
    <td><code>{icon:wool:14}</code></td>
    <td>物品的某个变体，这里是红色羊毛</td>
  </tr>
  <tr>
    <td><code>{icon:held}</code></td>
    <td>你手中的物品</td>
  </tr>
  <tr>
    <td><code>{icon:look_block}</code></td>
    <td>你注视的方块</td>
  </tr>
  <tr>
    <td><code>{icon:helmet}</code></td>
    <td>你穿戴的盔甲，另有 chestplate、leggings 和 boots</td>
  </tr>
  <tr>
    <td><code>{icon:hotbar_1}</code></td>
    <td>快捷栏某个槽位中的物品，1 到 9</td>
  </tr>
  <tr>
    <td><code>{icon:effect:speed}</code></td>
    <td>某个药水效果的图标</td>
  </tr>
  <tr>
    <td><code>{icon:effects}</code></td>
    <td>你当前拥有的所有效果</td>
  </tr>
  <tr>
    <td><code>{icon:ping}</code></td>
    <td>你的网络连接信号格</td>
  </tr>
</table>

图标也可以做成按钮：`{icon:clock|run=/time set day}`。

> [!TIP]
> 不知道某个物品的 ID？手持它并显示 `{held_id}`。方块则注视它并显示 `{look_block_id}`。
