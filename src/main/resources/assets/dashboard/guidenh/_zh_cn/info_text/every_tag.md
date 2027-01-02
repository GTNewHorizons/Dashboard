---
navigation:
  title: 全部标签
  parent: ./info_text.md
  icon: minecraft:name_tag
  position: 20
  keywords:
    - 标签
    - 标签列表
    - TPS
    - 服务端标签
    - 世界种子
    - 史莱姆区块
---

# 全部标签

所有可通过[信息文本](./info_text.md)显示的值。把它们写进花括号，例如 `biome` 写成 `{biome}`。

> [!TIP]
> 只想找某一个？编辑器中的**标签**列表带搜索框。<Color color="#FFAA00">点击</Color>其中一个标签，
> 即可把它添加到当前文本行。

值为 `true` 或 `false` 的标签用于 if 条件，如 `{if raining}`。见[编写文本行](./writing_lines.md)。

## 位置

<table width="340" widths="155,185" cellpadding="4">
  <tr>
    <th>标签</th>
    <th>值</th>
  </tr>
  <tr>
    <td><code>x</code> <code>y</code> <code>z</code></td>
    <td>你的坐标，单位为整格</td>
  </tr>
  <tr>
    <td><code>exact_x</code> <code>exact_y</code> <code>exact_z</code></td>
    <td>你的精确坐标，如 12.37</td>
  </tr>
  <tr>
    <td><code>eye_y</code></td>
    <td>你眼睛的精确高度</td>
  </tr>
  <tr>
    <td><code>chunk_x</code> <code>chunk_z</code></td>
    <td>你所在的区块</td>
  </tr>
  <tr>
    <td><code>in_chunk_x</code> <code>in_chunk_z</code></td>
    <td>你在区块内的位置，0 到 15</td>
  </tr>
  <tr>
    <td><code>facing_name</code></td>
    <td>你面朝的方向，如 北</td>
  </tr>
  <tr>
    <td><code>fine_facing_name</code></td>
    <td>同上，八方向版本，如 西北</td>
  </tr>
  <tr>
    <td><code>facing_short</code> <code>fine_facing_short</code></td>
    <td>同上，缩写形式，如 N 或 NW</td>
  </tr>
  <tr>
    <td><code>facing</code> <code>fine_facing</code></td>
    <td>同上，用于 if 条件，如 north 或 north_west</td>
  </tr>
  <tr>
    <td><code>compass</code></td>
    <td>小型罗盘，你面朝的方向显示为红色</td>
  </tr>
  <tr>
    <td><code>yaw</code></td>
    <td>你面朝的角度，-180 到 180。0 为南，90 为西。</td>
  </tr>
  <tr>
    <td><code>pitch</code></td>
    <td>视线的俯仰角，-90（上）到 90（下）</td>
  </tr>
  <tr>
    <td><code>speed</code></td>
    <td>你的移动速度，单位为格/秒</td>
  </tr>
  <tr>
    <td><code>horizontal_speed</code></td>
    <td>你水平移动的速度</td>
  </tr>
  <tr>
    <td><code>speed_x</code> <code>speed_y</code> <code>speed_z</code></td>
    <td>你在某一轴向上的移动速度</td>
  </tr>
</table>

## 世界

<table width="340" widths="155,185" cellpadding="4">
  <tr>
    <th>标签</th>
    <th>值</th>
  </tr>
  <tr>
    <td><code>biome</code> <code>biome_id</code></td>
    <td>你所在的生物群系及其 ID</td>
  </tr>
  <tr>
    <td><code>dimension</code> <code>dimension_id</code></td>
    <td>你所在的维度及其 ID</td>
  </tr>
  <tr>
    <td><code>difficulty</code> <code>difficulty_id</code></td>
    <td>peaceful、easy、normal 或 hard，及其对应的 0 到 3</td>
  </tr>
  <tr>
    <td><code>hardcore</code></td>
    <td>极限模式世界中为 <code>true</code></td>
  </tr>
  <tr>
    <td><code>light</code></td>
    <td>脚下来自火把等的方块亮度，0 到 15</td>
  </tr>
  <tr>
    <td><code>sky_light</code></td>
    <td>脚下的天空光照，0 到 15。夜晚和下雨不会改变该值。</td>
  </tr>
  <tr>
    <td><code>sun_light</code></td>
    <td>脚下当前的天空光照，夜晚和下雨时会更低</td>
  </tr>
  <tr>
    <td><code>total_light</code></td>
    <td>脚下方块亮度与天空光照中的较大值。数值较低时会生成怪物。</td>
  </tr>
  <tr>
    <td><code>head_light</code> <code>head_sun_light</code> <code>head_total_light</code></td>
    <td>同上，取头部位置</td>
  </tr>
  <tr>
    <td><code>weather</code></td>
    <td>clear、rain 或 thunder</td>
  </tr>
  <tr>
    <td><code>raining</code></td>
    <td>你所在位置正在降雨时为 <code>true</code>，不含降雪，也不含沙漠</td>
  </tr>
  <tr>
    <td><code>snowing</code></td>
    <td>你所在位置正在降雪时为 <code>true</code></td>
  </tr>
  <tr>
    <td><code>thundering</code></td>
    <td>你所在位置正在雷暴时为 <code>true</code>，沙漠中除外</td>
  </tr>
  <tr>
    <td><code>moon_name</code> <code>moon_phase</code></td>
    <td>月相名称，如 满月，及其对应的 0 到 7</td>
  </tr>
  <tr>
    <td><code>temperature</code></td>
    <td>你所在位置的温度。低于 0.15 时会降雪。</td>
  </tr>
  <tr>
    <td><code>biome_temperature</code></td>
    <td>该生物群系本身的温度，不含高处的降温</td>
  </tr>
  <tr>
    <td><code>rainfall</code></td>
    <td>该生物群系的降雨量，0 到 1</td>
  </tr>
  <tr>
    <td><code>can_snow</code></td>
    <td>若当前位置降雪而非降雨，则为 <code>true</code></td>
  </tr>
</table>

## 你注视的目标

<table width="340" widths="155,185" cellpadding="4">
  <tr>
    <th>标签</th>
    <th>值</th>
  </tr>
  <tr>
    <td><code>look_block</code></td>
    <td>方块的名称，没有则为空</td>
  </tr>
  <tr>
    <td><code>look_block_id</code></td>
    <td>方块的 ID，可用于图标</td>
  </tr>
  <tr>
    <td><code>look_name</code> <code>look_id</code></td>
    <td>方块或生物的名称和 ID</td>
  </tr>
  <tr>
    <td><code>look_number_id</code></td>
    <td>方块或生物的数字 ID，没有时为 0。不同世界可能不同。</td>
  </tr>
  <tr>
    <td><code>look_meta</code></td>
    <td>方块的变体编号（meta）</td>
  </tr>
  <tr>
    <td><code>look_distance</code></td>
    <td>距离方块有多远，单位为格</td>
  </tr>
  <tr>
    <td><code>look_light</code> <code>look_sky_light</code></td>
    <td>你所注视那一面的方块亮度和天空光照</td>
  </tr>
  <tr>
    <td><code>look_power</code></td>
    <td>方块接收到的红石信号强度，0 到 15</td>
  </tr>
  <tr>
    <td><code>look_strong_power</code></td>
    <td>方块接收到的强充能红石信号强度，能穿透固体方块的那种</td>
  </tr>
  <tr>
    <td><code>look_power_out</code></td>
    <td>方块发出的强充能红石信号强度，如开启的拉杆为 15</td>
  </tr>
</table>

不计入比较器输出的信号强度，因为服务端不会将其同步给客户端。

## 时间

<table width="340" widths="155,185" cellpadding="4">
  <tr>
    <th>标签</th>
    <th>值</th>
  </tr>
  <tr>
    <td><code>day</code> <code>year</code></td>
    <td>世界的天数和年数。一年为 365 天。</td>
  </tr>
  <tr>
    <td><code>time_24</code> <code>time_12</code></td>
    <td>世界的当天时间，如 18:30 或 06:30 PM</td>
  </tr>
  <tr>
    <td><code>hour</code> <code>minute</code></td>
    <td>上述时间中的小时或分钟数</td>
  </tr>
  <tr>
    <td><code>day_time</code></td>
    <td>当天时间（刻），0 到 23999。0 为日出</td>
  </tr>
  <tr>
    <td><code>is_day</code> <code>is_night</code></td>
    <td>白天或夜晚时为 <code>true</code>。床在夜晚才可使用。</td>
  </tr>
  <tr>
    <td><code>world_age</code></td>
    <td>此世界累计运行的秒数</td>
  </tr>
  <tr>
    <td><code>play_time</code></td>
    <td>自你加入以来的秒数</td>
  </tr>
  <tr>
    <td><code>real_time</code> <code>real_time_12</code></td>
    <td>系统当前时间，如 18:30 或 06:30 PM</td>
  </tr>
  <tr>
    <td><code>real_date</code> <code>real_day_of_week</code></td>
    <td>系统当前日期，如 2026-12-31，以及星期，如 Monday</td>
  </tr>
</table>

可对秒数使用时间格式，例如 `{play_time|time}` 显示为 1:02:05。

## 玩家

<table width="340" widths="155,185" cellpadding="4">
  <tr>
    <th>标签</th>
    <th>值</th>
  </tr>
  <tr>
    <td><code>health</code> <code>max_health</code></td>
    <td>你的生命值和最大生命值，每颗心为 2</td>
  </tr>
  <tr>
    <td><code>absorption</code></td>
    <td>你额外的金心，每颗心为 2</td>
  </tr>
  <tr>
    <td><code>food</code></td>
    <td>你的饥饿值，0 到 20</td>
  </tr>
  <tr>
    <td><code>saturation</code></td>
    <td>你的饱和度，会先于饥饿值消耗</td>
  </tr>
  <tr>
    <td><code>exhaustion</code></td>
    <td>该值积满时会消耗饱和度。需要 AppleCore。</td>
  </tr>
  <tr>
    <td><code>air</code> <code>air_ticks</code></td>
    <td>你的氧气气泡，满时为 10；氧气的精确值，满值为 300</td>
  </tr>
  <tr>
    <td><code>armor</code></td>
    <td>你的护甲值，0 到 20</td>
  </tr>
  <tr>
    <td><code>xp_level</code></td>
    <td>你的经验等级</td>
  </tr>
  <tr>
    <td><code>xp_progress</code></td>
    <td>你距离下一级的进度，0 到 1</td>
  </tr>
  <tr>
    <td><code>xp_this_level</code></td>
    <td>你自上次升级以来获得的经验</td>
  </tr>
  <tr>
    <td><code>xp_until_next</code></td>
    <td>你升到下一级还需要的经验</td>
  </tr>
  <tr>
    <td><code>xp_cap</code></td>
    <td>当前等级从开始到结束所需的经验</td>
  </tr>
  <tr>
    <td><code>xp_total</code></td>
    <td>你收集的总经验，已消耗的等级仍会计入</td>
  </tr>
  <tr>
    <td><code>score</code></td>
    <td>你死亡界面中显示的分数</td>
  </tr>
  <tr>
    <td><code>gamemode</code> <code>gamemode_id</code></td>
    <td>Survival、Creative、Adventure 或 Spectator，及其对应的 0 到 3。Spectator 需要 Et Futurum Requiem。</td>
  </tr>
  <tr>
    <td><code>username</code></td>
    <td>你的玩家名</td>
  </tr>
  <tr>
    <td><code>burning</code></td>
    <td>你着火时为 <code>true</code></td>
  </tr>
  <tr>
    <td><code>wet</code></td>
    <td>你在水中或雨中时为 <code>true</code></td>
  </tr>
  <tr>
    <td><code>eating</code></td>
    <td>你正在进食或饮用时为 <code>true</code></td>
  </tr>
  <tr>
    <td><code>invisible</code></td>
    <td>你处于隐形状态时为 <code>true</code></td>
  </tr>
  <tr>
    <td><code>invulnerable</code></td>
    <td>没有任何东西能伤害你时为 <code>true</code>，例如创造模式</td>
  </tr>
  <tr>
    <td><code>alive</code></td>
    <td>除非你处于死亡界面，否则为 <code>true</code></td>
  </tr>
</table>

## 移动

<table width="340" widths="155,185" cellpadding="4">
  <tr>
    <th>标签</th>
    <th>值</th>
  </tr>
  <tr>
    <td><code>sneaking</code> <code>sprinting</code> <code>flying</code></td>
    <td>潜行、疾跑或飞行时为 <code>true</code></td>
  </tr>
  <tr>
    <td><code>on_ground</code> <code>in_water</code></td>
    <td>站在方块上或处于水中时为 <code>true</code></td>
  </tr>
  <tr>
    <td><code>riding</code> <code>riding_horse</code></td>
    <td>骑乘马、驴、骡或其他坐骑时为 <code>true</code></td>
  </tr>
  <tr>
    <td><code>mount_name</code></td>
    <td>你骑乘实体的名称，步行时为空</td>
  </tr>
  <tr>
    <td><code>mount_health</code> <code>mount_max_health</code></td>
    <td>你骑乘实体的生命值和最大生命值，每颗心为 2</td>
  </tr>
  <tr>
    <td><code>mount_speed</code></td>
    <td>你的马奔跑的速度，单位为格/秒</td>
  </tr>
  <tr>
    <td><code>mount_jump</code></td>
    <td>你的马跳跃的高度，单位为格</td>
  </tr>
</table>

## 手持物品

<table width="340" widths="155,185" cellpadding="4">
  <tr>
    <th>标签</th>
    <th>值</th>
  </tr>
  <tr>
    <td><code>held_name</code></td>
    <td>你手持物品的名称，没有则为空</td>
  </tr>
  <tr>
    <td><code>held_id</code></td>
    <td>你手持物品的 ID，可用于 {icon:...}</td>
  </tr>
  <tr>
    <td><code>held_number_id</code></td>
    <td>你手持物品的数字 ID，没有时为 0。不同世界的数字 ID 可能不同。</td>
  </tr>
  <tr>
    <td><code>held_meta</code></td>
    <td>你手持物品的变体编号（meta），对工具而言表示其损伤值</td>
  </tr>
  <tr>
    <td><code>held_count</code> <code>held_total</code></td>
    <td>你手持物品的数量，以及整个物品栏中该物品的总数</td>
  </tr>
  <tr>
    <td><code>held_durability</code> <code>held_max_durability</code></td>
    <td>工具的剩余耐久，以及全新时的耐久</td>
  </tr>
</table>

## 盔甲

以下以头盔为例。其他部件改用 `chestplate`、`leggings` 或 `boots` 开头，如
`boots_name`。

<table width="340" widths="155,185" cellpadding="4">
  <tr>
    <th>标签</th>
    <th>值</th>
  </tr>
  <tr>
    <td><code>helmet_name</code></td>
    <td>盔甲名称，没有则为空</td>
  </tr>
  <tr>
    <td><code>helmet_id</code></td>
    <td>盔甲的 ID，可用于 {icon:...}</td>
  </tr>
  <tr>
    <td><code>helmet_number_id</code></td>
    <td>盔甲的数字 ID，没有时为 0。不同世界的数字 ID 可能不同。</td>
  </tr>
  <tr>
    <td><code>helmet_meta</code></td>
    <td>盔甲的变体编号（meta），对大多数盔甲而言表示其损伤值</td>
  </tr>
  <tr>
    <td><code>helmet_durability</code> <code>helmet_max_durability</code></td>
    <td>剩余耐久，以及全新时的耐久</td>
  </tr>
</table>

## 物品栏

<table width="340" widths="155,185" cellpadding="4">
  <tr>
    <th>标签</th>
    <th>值</th>
  </tr>
  <tr>
    <td><code>free_slots</code></td>
    <td>物品栏和快捷栏中的空槽位数。全空时为 36，满时为 0。</td>
  </tr>
  <tr>
    <td><code>hotbar_slot</code></td>
    <td>你选中的快捷栏槽位编号，从左到右为 1 到 9</td>
  </tr>
</table>

## 药水效果

<table width="340" widths="155,185" cellpadding="4">
  <tr>
    <th>标签</th>
    <th>值</th>
  </tr>
  <tr>
    <td><code>potions</code></td>
    <td>你的所有状态效果，如 速度 II 1:30、急迫 0:45</td>
  </tr>
  <tr>
    <td><code>potion_count</code></td>
    <td>你拥有的状态效果数量</td>
  </tr>
  <tr>
    <td><code>potion_ids</code></td>
    <td>状态效果及其 ID，如 速度 (1)、急迫 (3)</td>
  </tr>
  <tr>
    <td><code>speed_time</code> <code>speed_level</code></td>
    <td>按名称获取某个状态效果的剩余秒数和等级。没有该效果时为 0。</td>
  </tr>
  <tr>
    <td><code>potion_1_time</code> <code>potion_1_level</code></td>
    <td>同上，按状态效果 ID 获取</td>
  </tr>
  <tr>
    <td><code>effect_1_name</code> <code>effect_1_level</code> <code>effect_1_time</code></td>
    <td>你拥有的第一个状态效果。最多到 effect_10，表示第十个。</td>
  </tr>
  <tr>
    <td><code>effect_1_bad</code></td>
    <td>状态效果是负面（如中毒）时为 <code>true</code></td>
  </tr>
</table>

可用下列名称代替上表中的 speed：slowness, haste, mining_fatigue, strength, instant_health, instant_damage,
jump_boost, nausea, regeneration, resistance, fire_resistance, water_breathing, invisibility, blindness, night_vision,
hunger, weakness, poison, wither, health_boost, absorption, saturation.

其他模组的效果也可用。它们在标签中的名称可能与游戏内显示的不同。以下是 Thaumcraft 的部分效果：

- **扭曲守护：** `{warpward_time}`
- **咒流：** `{visexhaust_time}`
- **反常之饥：** `{unhunger_time}`

不知道名称？可以用效果 ID。加一行 `{potion_ids}` 查看效果。如果显示
"扭曲守护 (70)"，对应的标签就是 `{potion_70_time}`。

## 附近玩家

<table width="340" widths="155,185" cellpadding="4">
  <tr>
    <th>标签</th>
    <th>值</th>
  </tr>
  <tr>
    <td><code>nearby_player_count</code></td>
    <td>你附近其他玩家的数量</td>
  </tr>
  <tr>
    <td><code>nearby_player_1_name</code></td>
    <td>离你最近的其他玩家的名称。最多到 nearby_player_10_name，表示第十近的玩家。</td>
  </tr>
  <tr>
    <td><code>nearby_player_1_distance</code></td>
    <td>到最近其他玩家的距离，单位为格</td>
  </tr>
</table>

不计入潜行中的玩家。

## 你的游戏

<table width="340" widths="155,185" cellpadding="4">
  <tr>
    <th>标签</th>
    <th>值</th>
  </tr>
  <tr>
    <td><code>fps</code></td>
    <td>每秒帧数</td>
  </tr>
  <tr>
    <td><code>memory_used</code> <code>memory_max</code></td>
    <td>游戏当前使用的内存和最多可使用的内存，单位 MB</td>
  </tr>
  <tr>
    <td><code>memory_allocated</code></td>
    <td>游戏目前已预留的内存，单位 MB</td>
  </tr>
  <tr>
    <td><code>entities</code> <code>entities_rendered</code></td>
    <td>你周围已加载的实体（生物、物品、玩家……）的数量，以及其中当前绘制的数量</td>
  </tr>
  <tr>
    <td><code>loaded_chunks</code></td>
    <td>游戏已加载的区块数量</td>
  </tr>
  <tr>
    <td><code>chunk_updates</code></td>
    <td>最近一秒内重绘的区块数</td>
  </tr>
  <tr>
    <td><code>resource_pack</code></td>
    <td>你置顶资源包的名称</td>
  </tr>
</table>

## 你的服务器

这些在所有服务器上都可用：

<table width="340" widths="155,185" cellpadding="4">
  <tr>
    <th>标签</th>
    <th>值</th>
  </tr>
  <tr>
    <td><code>server_name</code></td>
    <td>服务器列表中该服务器的名称。单人游戏中为世界名称。</td>
  </tr>
  <tr>
    <td><code>server_address</code></td>
    <td>服务器列表中该服务器的地址，单人游戏中为空</td>
  </tr>
  <tr>
    <td><code>server_ip</code> <code>server_port</code></td>
    <td>当前连接服务器的 IP 地址和端口，单人游戏中为空</td>
  </tr>
  <tr>
    <td><code>ping</code></td>
    <td>你到服务器的延迟（ms）</td>
  </tr>
  <tr>
    <td><code>players</code></td>
    <td>在线玩家数量</td>
  </tr>
  <tr>
    <td><code>view_distance</code></td>
    <td>服务器的视距，单位为区块</td>
  </tr>
</table>

## 仅当服务端安装 Dashboard 时

客户端无从得知这些值，只有服务端知道。单人游戏中可用。在服务器上需要服务端也安装 Dashboard，且服主可以关闭它们。如果服务端没有发送某个值，会显示 `{?}`。

<table width="340" widths="155,185" cellpadding="4">
  <tr>
    <th>标签</th>
    <th>值</th>
  </tr>
  <tr>
    <td><code>tps</code></td>
    <td>服务器的每秒刻数（TPS），最高为 20。越低表示越卡顿。</td>
  </tr>
  <tr>
    <td><code>mspt</code></td>
    <td>服务器的每刻耗时（MSPT），单位 ms。超过 50 表示卡顿。</td>
  </tr>
  <tr>
    <td><code>dimension_tps</code> <code>dimension_mspt</code></td>
    <td>你所在维度的每秒刻数和每刻耗时</td>
  </tr>
  <tr>
    <td><code>server_chunks</code> <code>server_entities</code></td>
    <td>你所在维度已加载的区块数和实体数</td>
  </tr>
  <tr>
    <td><code>server_tile_entities</code></td>
    <td>你所在维度已加载的机器、箱子和其他复杂方块</td>
  </tr>
  <tr>
    <td><code>server_memory_used</code> <code>server_memory_max</code></td>
    <td>服务器当前使用的内存和最多可使用的内存，单位 MB</td>
  </tr>
  <tr>
    <td><code>server_uptime</code></td>
    <td>服务器自启动以来的秒数</td>
  </tr>
  <tr>
    <td><code>rain_time</code> <code>thunder_time</code></td>
    <td>距离降雨或雷暴开始或结束的秒数</td>
  </tr>
  <tr>
    <td><code>next_rain</code></td>
    <td>距离降雨开始或停止的时间，以文本表示：45s、12m 或 2h</td>
  </tr>
  <tr>
    <td><code>slime_chunk</code></td>
    <td>位于史莱姆区块时为 <code>true</code></td>
  </tr>
  <tr>
    <td><code>seed</code></td>
    <td>世界种子</td>
  </tr>
</table>

大多数服务器会保密种子。此时 `{seed}` 和 `{slime_chunk}` 仅对管理员有效。

## 来自其他模组

有些模组会添加自己的标签。只有安装了该模组且版本支持时才可用。

<table width="340" widths="175,165" cellpadding="4">
  <tr>
    <th>标签</th>
    <th>值</th>
  </tr>
  <tr>
    <td><code>bloodmagic:lp</code></td>
    <td>灵魂网络中的生命本质（LP）</td>
  </tr>
  <tr>
    <td><code>bloodmagic:max_lp</code></td>
    <td>灵魂网络最多能容纳的 LP，由你绑定过的最高级气血宝珠决定</td>
  </tr>
  <tr>
    <td><code>bloodmagic:incense</code></td>
    <td>你的熏香，最高 3500。每 10 点使你在献祭时多获得 1% 的 LP</td>
  </tr>
  <tr>
    <td><code>bloodmagic:reagent</code></td>
    <td>为欧米伽盔甲供能的试剂，如 aquasalus，没有时为空</td>
  </tr>
  <tr>
    <td><code>bloodmagic:reagent_amount</code></td>
    <td>欧米伽盔甲剩余的试剂量</td>
  </tr>
  <tr>
    <td><code>bloodmagic:max_reagent_amount</code></td>
    <td>欧米伽盔甲初始拥有的试剂量</td>
  </tr>
  <tr>
    <td><code>bloodmagic:extra_health</code></td>
    <td>欧米伽盔甲当前提供的额外生命值</td>
  </tr>
  <tr>
    <td><code>bloodmagic:max_extra_health</code></td>
    <td>欧米伽盔甲能提供的最大额外生命值</td>
  </tr>
  <tr>
    <td><code>gregtech:ore_chunk</code></td>
    <td>位于格雷科技生成矿脉的区块时为 <code>true</code></td>
  </tr>
  <tr>
    <td><code>gregtech:new_ore_gen</code></td>
    <td>当前世界以均匀间隔生成矿脉时为 <code>true</code>，使用旧布局时为 false</td>
  </tr>
  <tr>
    <td><code>thaumcraft:warp_total</code></td>
    <td>你的全部扭曲</td>
  </tr>
  <tr>
    <td><code>thaumcraft:warp_permanent</code></td>
    <td>永远不会消失的扭曲</td>
  </tr>
  <tr>
    <td><code>thaumcraft:warp_sticky</code></td>
    <td>可用祛邪肥皂去除的扭曲</td>
  </tr>
  <tr>
    <td><code>thaumcraft:warp_temporary</code></td>
    <td>会随时间逐渐消退的扭曲</td>
  </tr>
  <tr>
    <td><code>thaumcraft:warp_equipped</code></td>
    <td>来自你手持物品、盔甲和饰品的扭曲</td>
  </tr>
</table>
