---
navigation:
  title: Every Tag
  parent: ./info_text.md
  icon: minecraft:name_tag
  position: 20
  keywords:
    - tags
    - list of tags
    - TPS
    - server tags
    - seed
    - slime chunk
---

# Every Tag

All the values you can show with [Info Text](./info_text.md). Write them in braces, so `biome` becomes `{biome}`.

> [!TIP]
> Looking for just one? The **Tags** list in the editor has a search box. <Color color="#FFAA00">Click</Color> a tag
> there to add it to your line.

Tags that are `true` or `false` are made for if statements, like `{if raining}`. See [Writing Lines](./writing_lines.md).

## Position

<table width="340" widths="155,185" cellpadding="4">
  <tr>
    <th>Tag</th>
    <th>Value</th>
  </tr>
  <tr>
    <td><code>x</code> <code>y</code> <code>z</code></td>
    <td>Your position, in whole blocks</td>
  </tr>
  <tr>
    <td><code>exact_x</code> <code>exact_y</code> <code>exact_z</code></td>
    <td>Your exact position, like 12.37</td>
  </tr>
  <tr>
    <td><code>eye_y</code></td>
    <td>The exact height of your eyes</td>
  </tr>
  <tr>
    <td><code>chunk_x</code> <code>chunk_z</code></td>
    <td>The chunk you are in</td>
  </tr>
  <tr>
    <td><code>in_chunk_x</code> <code>in_chunk_z</code></td>
    <td>Where you are inside your chunk, 0 to 15</td>
  </tr>
  <tr>
    <td><code>facing_name</code></td>
    <td>The direction you are facing, like North</td>
  </tr>
  <tr>
    <td><code>fine_facing_name</code></td>
    <td>The same in 8 directions, like North-West</td>
  </tr>
  <tr>
    <td><code>facing_short</code> <code>fine_facing_short</code></td>
    <td>The same in short, like N or NW</td>
  </tr>
  <tr>
    <td><code>facing</code> <code>fine_facing</code></td>
    <td>The same to use in ifs, like north or north_west</td>
  </tr>
  <tr>
    <td><code>compass</code></td>
    <td>A small compass, with the way you look in red</td>
  </tr>
  <tr>
    <td><code>yaw</code></td>
    <td>The way you look, -180 to 180. 0 is south, 90 is west.</td>
  </tr>
  <tr>
    <td><code>pitch</code></td>
    <td>How far up or down you look, -90 (up) to 90 (down)</td>
  </tr>
  <tr>
    <td><code>speed</code></td>
    <td>How fast you move, in blocks per second</td>
  </tr>
  <tr>
    <td><code>horizontal_speed</code></td>
    <td>The same without falling and jumping</td>
  </tr>
  <tr>
    <td><code>speed_x</code> <code>speed_y</code> <code>speed_z</code></td>
    <td>How fast you move in one direction</td>
  </tr>
</table>

## World

<table width="340" widths="155,185" cellpadding="4">
  <tr>
    <th>Tag</th>
    <th>Value</th>
  </tr>
  <tr>
    <td><code>biome</code> <code>biome_id</code></td>
    <td>The biome you are in, and its id</td>
  </tr>
  <tr>
    <td><code>dimension</code> <code>dimension_id</code></td>
    <td>The dimension you are in, and its id</td>
  </tr>
  <tr>
    <td><code>difficulty</code> <code>difficulty_id</code></td>
    <td>peaceful, easy, normal, or hard and the same as 0 to 3</td>
  </tr>
  <tr>
    <td><code>hardcore</code></td>
    <td><code>true</code> in a hardcore world</td>
  </tr>
  <tr>
    <td><code>light</code></td>
    <td>Light from blocks like torches at your feet, 0 to 15</td>
  </tr>
  <tr>
    <td><code>sky_light</code></td>
    <td>Light from the sky at your feet, 0 to 15. Night and rain don't change it.</td>
  </tr>
  <tr>
    <td><code>sun_light</code></td>
    <td>Light from the sky right now, lower at night and in rain</td>
  </tr>
  <tr>
    <td><code>total_light</code></td>
    <td>How bright it is, from blocks or sky. Mobs can spawn when it is low.</td>
  </tr>
  <tr>
    <td><code>head_light</code> <code>head_sun_light</code> <code>head_total_light</code></td>
    <td>The same at your head</td>
  </tr>
  <tr>
    <td><code>weather</code></td>
    <td>clear, rain, or thunder</td>
  </tr>
  <tr>
    <td><code>raining</code></td>
    <td><code>true</code> while rain falls where you are, so not in deserts or snow</td>
  </tr>
  <tr>
    <td><code>snowing</code></td>
    <td><code>true</code> while snow falls where you are</td>
  </tr>
  <tr>
    <td><code>thundering</code></td>
    <td><code>true</code> during a thunderstorm, but not in deserts</td>
  </tr>
  <tr>
    <td><code>moon_name</code> <code>moon_phase</code></td>
    <td>The moon phase, like Full Moon, and the same as 0 to 7</td>
  </tr>
  <tr>
    <td><code>temperature</code></td>
    <td>The temperature where you stand. Below 0.15 it snows.</td>
  </tr>
  <tr>
    <td><code>biome_temperature</code></td>
    <td>The biome's own temperature, without the cold of high places</td>
  </tr>
  <tr>
    <td><code>rainfall</code></td>
    <td>How rainy the biome is, 0 to 1</td>
  </tr>
  <tr>
    <td><code>can_snow</code></td>
    <td><code>true</code> where rain falls as snow</td>
  </tr>
</table>

## What you look at

<table width="340" widths="155,185" cellpadding="4">
  <tr>
    <th>Tag</th>
    <th>Value</th>
  </tr>
  <tr>
    <td><code>look_block</code></td>
    <td>The name of the block, empty when none</td>
  </tr>
  <tr>
    <td><code>look_block_id</code></td>
    <td>Its id, to use in icons</td>
  </tr>
  <tr>
    <td><code>look_name</code> <code>look_id</code></td>
    <td>The name and id of the block or mob</td>
  </tr>
  <tr>
    <td><code>look_number_id</code></td>
    <td>Its number id, 0 when none. It can differ between worlds.</td>
  </tr>
  <tr>
    <td><code>look_meta</code></td>
    <td>The block's variant number (meta)</td>
  </tr>
  <tr>
    <td><code>look_distance</code></td>
    <td>How far away it is, in blocks</td>
  </tr>
  <tr>
    <td><code>look_light</code> <code>look_sky_light</code></td>
    <td>Block light and sun light on the side you look at</td>
  </tr>
  <tr>
    <td><code>look_power</code></td>
    <td>Redstone power reaching the block, 0 to 15</td>
  </tr>
  <tr>
    <td><code>look_strong_power</code></td>
    <td>Only the strong power, which goes through solid blocks</td>
  </tr>
  <tr>
    <td><code>look_power_out</code></td>
    <td>Strong power the block gives off, like 15 for a lever that is on</td>
  </tr>
</table>

Power from comparators is not counted, since the server keeps it to itself.

## Time

<table width="340" widths="155,185" cellpadding="4">
  <tr>
    <th>Tag</th>
    <th>Value</th>
  </tr>
  <tr>
    <td><code>day</code> <code>year</code></td>
    <td>The world's day and year. A year has 365 days.</td>
  </tr>
  <tr>
    <td><code>time_24</code> <code>time_12</code></td>
    <td>The time in the world, like 18:30 or 06:30 PM</td>
  </tr>
  <tr>
    <td><code>hour</code> <code>minute</code></td>
    <td>Only the hour or the minute of that time</td>
  </tr>
  <tr>
    <td><code>day_time</code></td>
    <td>The time of day in ticks, 0 to 23999. 0 is sunrise.</td>
  </tr>
  <tr>
    <td><code>is_day</code> <code>is_night</code></td>
    <td><code>true</code> during the day or the night. Beds work at night.</td>
  </tr>
  <tr>
    <td><code>world_age</code></td>
    <td>Seconds this world has been running in total</td>
  </tr>
  <tr>
    <td><code>play_time</code></td>
    <td>Seconds since you joined</td>
  </tr>
  <tr>
    <td><code>real_time</code> <code>real_time_12</code></td>
    <td>Your computer's clock, like 18:30 or 06:30 PM</td>
  </tr>
  <tr>
    <td><code>real_date</code> <code>real_day_of_week</code></td>
    <td>Your computer's date, like 2026-12-31, and the day, like Monday</td>
  </tr>
</table>

Use the time format for seconds, so `{play_time|time}` shows 1:02:05.

## Player

<table width="340" widths="155,185" cellpadding="4">
  <tr>
    <th>Tag</th>
    <th>Value</th>
  </tr>
  <tr>
    <td><code>health</code> <code>max_health</code></td>
    <td>Your health and the most you can have, 2 per heart</td>
  </tr>
  <tr>
    <td><code>absorption</code></td>
    <td>Your extra golden hearts, 2 per heart</td>
  </tr>
  <tr>
    <td><code>food</code></td>
    <td>Your food, 0 to 20</td>
  </tr>
  <tr>
    <td><code>saturation</code></td>
    <td>Your saturation, used up before food</td>
  </tr>
  <tr>
    <td><code>exhaustion</code></td>
    <td>Uses up saturation as it fills. Needs AppleCore.</td>
  </tr>
  <tr>
    <td><code>air</code> <code>air_ticks</code></td>
    <td>Your air bubbles, 10 when full, and the exact air, 300 when full</td>
  </tr>
  <tr>
    <td><code>armor</code></td>
    <td>Your armor points, 0 to 20</td>
  </tr>
  <tr>
    <td><code>xp_level</code></td>
    <td>Your experience level</td>
  </tr>
  <tr>
    <td><code>xp_progress</code></td>
    <td>How far you are to the next level, 0 to 1</td>
  </tr>
  <tr>
    <td><code>xp_this_level</code></td>
    <td>Experience you collected in this level so far</td>
  </tr>
  <tr>
    <td><code>xp_until_next</code></td>
    <td>Experience you still need for the next level</td>
  </tr>
  <tr>
    <td><code>xp_cap</code></td>
    <td>Experience this level takes from start to end</td>
  </tr>
  <tr>
    <td><code>xp_total</code></td>
    <td>All the experience you collected, spent levels too</td>
  </tr>
  <tr>
    <td><code>score</code></td>
    <td>The score you see when you die</td>
  </tr>
  <tr>
    <td><code>gamemode</code> <code>gamemode_id</code></td>
    <td>Survival, Creative, Adventure, or Spectator and the same as 0 to 3. Spectator needs Et Futurum Requiem.</td>
  </tr>
  <tr>
    <td><code>username</code></td>
    <td>Your player name</td>
  </tr>
  <tr>
    <td><code>burning</code></td>
    <td><code>true</code> while you are on fire</td>
  </tr>
  <tr>
    <td><code>wet</code></td>
    <td><code>true</code> while you are in water or out in the rain</td>
  </tr>
  <tr>
    <td><code>eating</code></td>
    <td><code>true</code> while you eat or drink</td>
  </tr>
  <tr>
    <td><code>invisible</code></td>
    <td><code>true</code> while you are invisible</td>
  </tr>
  <tr>
    <td><code>invulnerable</code></td>
    <td><code>true</code> while nothing can hurt you, like in creative</td>
  </tr>
  <tr>
    <td><code>alive</code></td>
    <td><code>true</code> unless you are on the death screen</td>
  </tr>
</table>

## Movement

<table width="340" widths="155,185" cellpadding="4">
  <tr>
    <th>Tag</th>
    <th>Value</th>
  </tr>
  <tr>
    <td><code>sneaking</code> <code>sprinting</code> <code>flying</code></td>
    <td><code>true</code> while you sneak, sprint, or fly</td>
  </tr>
  <tr>
    <td><code>on_ground</code> <code>in_water</code></td>
    <td><code>true</code> while you stand on a block, or are in water</td>
  </tr>
  <tr>
    <td><code>riding</code> <code>riding_horse</code></td>
    <td><code>true</code> while you ride a horse, donkey, mule, or anything else</td>
  </tr>
  <tr>
    <td><code>mount_name</code></td>
    <td>The name of what you ride, empty when on foot</td>
  </tr>
  <tr>
    <td><code>mount_health</code> <code>mount_max_health</code></td>
    <td>Its health and the most it can have, 2 per heart</td>
  </tr>
  <tr>
    <td><code>mount_speed</code></td>
    <td>How fast your horse can run, in blocks per second</td>
  </tr>
  <tr>
    <td><code>mount_jump</code></td>
    <td>How high your horse can jump, in blocks</td>
  </tr>
</table>

## Held item

<table width="340" widths="155,185" cellpadding="4">
  <tr>
    <th>Tag</th>
    <th>Value</th>
  </tr>
  <tr>
    <td><code>held_name</code></td>
    <td>The name of the item in your hand, empty when none</td>
  </tr>
  <tr>
    <td><code>held_id</code></td>
    <td>Its id, to use in icons</td>
  </tr>
  <tr>
    <td><code>held_number_id</code></td>
    <td>Its number id, 0 when none. It can differ between worlds.</td>
  </tr>
  <tr>
    <td><code>held_meta</code></td>
    <td>Its variant number (meta), or how much a tool is used</td>
  </tr>
  <tr>
    <td><code>held_count</code> <code>held_total</code></td>
    <td>How many are in your hand, and in your whole inventory</td>
  </tr>
  <tr>
    <td><code>held_durability</code> <code>held_max_durability</code></td>
    <td>Uses left on your tool, and its original amount</td>
  </tr>
</table>

## Armor

These are for the helmet. For the other pieces, start with `chestplate`, `leggings` or `boots` instead, like
`boots_name`.

<table width="340" widths="155,185" cellpadding="4">
  <tr>
    <th>Tag</th>
    <th>Value</th>
  </tr>
  <tr>
    <td><code>helmet_name</code></td>
    <td>Its name, empty when none</td>
  </tr>
  <tr>
    <td><code>helmet_id</code></td>
    <td>Its id, to use in icons</td>
  </tr>
  <tr>
    <td><code>helmet_number_id</code></td>
    <td>Its number id, 0 when none. It can differ between worlds.</td>
  </tr>
  <tr>
    <td><code>helmet_meta</code></td>
    <td>Its variant number (meta), or how much it is used</td>
  </tr>
  <tr>
    <td><code>helmet_durability</code> <code>helmet_max_durability</code></td>
    <td>Uses left, and the uses it has when new</td>
  </tr>
</table>

## Inventory

<table width="340" widths="155,185" cellpadding="4">
  <tr>
    <th>Tag</th>
    <th>Value</th>
  </tr>
  <tr>
    <td><code>free_slots</code></td>
    <td>How many slots are empty in your inventory and hotbar together. 36 when you carry nothing, 0 when full.</td>
  </tr>
  <tr>
    <td><code>hotbar_slot</code></td>
    <td>The number of the currently active hotbar slot. Ranges from 1 to 9, left to right.</td>
  </tr>
</table>

## Potion effects

<table width="340" widths="155,185" cellpadding="4">
  <tr>
    <th>Tag</th>
    <th>Value</th>
  </tr>
  <tr>
    <td><code>potions</code></td>
    <td>All your effects, like Speed II 1:30, Haste 0:45</td>
  </tr>
  <tr>
    <td><code>potion_count</code></td>
    <td>How many effects you have</td>
  </tr>
  <tr>
    <td><code>potion_ids</code></td>
    <td>Your effects with their ids, like Speed (1), Haste (3)</td>
  </tr>
  <tr>
    <td><code>speed_time</code> <code>speed_level</code></td>
    <td>Seconds left and the level of one effect, by its name. 0 when you don't have it.</td>
  </tr>
  <tr>
    <td><code>potion_1_time</code> <code>potion_1_level</code></td>
    <td>The same by the effect's id</td>
  </tr>
  <tr>
    <td><code>effect_1_name</code> <code>effect_1_level</code> <code>effect_1_time</code></td>
    <td>The first effect you have. Up to effect_10 for the tenth.</td>
  </tr>
  <tr>
    <td><code>effect_1_bad</code></td>
    <td><code>true</code> when it is a bad effect, like Poison</td>
  </tr>
</table>

Use any of these names instead of speed: slowness, haste, mining_fatigue, strength, instant_health, instant_damage,
jump_boost, nausea, regeneration, resistance, fire_resistance, water_breathing, invisibility, blindness, night_vision,
hunger, weakness, poison, wither, health_boost, absorption and saturation.

Effects from other mods work too. Their names in tags can differ from the ones you see in game. Some from Thaumcraft:

- **Warp Ward:** `{warpward_time}`
- **Flux Flu:** `{visexhaust_time}`
- **Unnatural Hunger:** `{unhunger_time}`

Don't know the name? Use the effect's id. Add a line with `{potion_ids}` and get the effect. If the line shows
"Warp Ward (70)", your tag is `{potion_70_time}`.

## Nearby players

<table width="340" widths="155,185" cellpadding="4">
  <tr>
    <th>Tag</th>
    <th>Value</th>
  </tr>
  <tr>
    <td><code>nearby_player_count</code></td>
    <td>How many other players are near you</td>
  </tr>
  <tr>
    <td><code>nearby_player_1_name</code></td>
    <td>The name of the closest player. Up to nearby_player_10 for the tenth closest.</td>
  </tr>
  <tr>
    <td><code>nearby_player_1_distance</code></td>
    <td>How far away that player is, in blocks</td>
  </tr>
</table>

Players who sneak are left out.

## Your game

<table width="340" widths="155,185" cellpadding="4">
  <tr>
    <th>Tag</th>
    <th>Value</th>
  </tr>
  <tr>
    <td><code>fps</code></td>
    <td>Frames per second</td>
  </tr>
  <tr>
    <td><code>memory_used</code> <code>memory_max</code></td>
    <td>Memory the game uses, and the most it may use, in MB</td>
  </tr>
  <tr>
    <td><code>memory_allocated</code></td>
    <td>Memory the game has set aside so far, in MB</td>
  </tr>
  <tr>
    <td><code>entities</code> <code>entities_rendered</code></td>
    <td>Mobs, items, and players around you, and how many of them are drawn</td>
  </tr>
  <tr>
    <td><code>loaded_chunks</code></td>
    <td>Chunks your game has loaded</td>
  </tr>
  <tr>
    <td><code>chunk_updates</code></td>
    <td>Chunks drawn again in the last second</td>
  </tr>
  <tr>
    <td><code>resource_pack</code></td>
    <td>The name of your top resource pack</td>
  </tr>
</table>

## Your server

These work on every server:

<table width="340" widths="155,185" cellpadding="4">
  <tr>
    <th>Tag</th>
    <th>Value</th>
  </tr>
  <tr>
    <td><code>server_name</code></td>
    <td>Its name in your server list. In singleplayer, the world's name.</td>
  </tr>
  <tr>
    <td><code>server_address</code></td>
    <td>Its address, empty in singleplayer</td>
  </tr>
  <tr>
    <td><code>server_ip</code> <code>server_port</code></td>
    <td>The IP address and port you are connected to, empty in singleplayer</td>
  </tr>
  <tr>
    <td><code>ping</code></td>
    <td>Your ping in ms</td>
  </tr>
  <tr>
    <td><code>players</code></td>
    <td>How many players are online</td>
  </tr>
  <tr>
    <td><code>view_distance</code></td>
    <td>The server's view distance, in chunks</td>
  </tr>
</table>

## Only with Dashboard on the server

Your game doesn't know these values, only the server does. They work in singleplayer. On a server, they need Dashboard
installed there too, and the owner can turn them off. If the server doesn't send a value, it shows `{?}`.

<table width="340" widths="155,185" cellpadding="4">
  <tr>
    <th>Tag</th>
    <th>Value</th>
  </tr>
  <tr>
    <td><code>tps</code></td>
    <td>The server's ticks per second. 20 is perfect, lower means it lags.</td>
  </tr>
  <tr>
    <td><code>mspt</code></td>
    <td>How long a tick takes, in ms. Over 50 means it lags.</td>
  </tr>
  <tr>
    <td><code>dimension_tps</code> <code>dimension_mspt</code></td>
    <td>The same for the dimension you are in</td>
  </tr>
  <tr>
    <td><code>server_chunks</code> <code>server_entities</code></td>
    <td>Chunks and entities the server has loaded in your dimension</td>
  </tr>
  <tr>
    <td><code>server_tile_entities</code></td>
    <td>Machines, chests, and other complex blocks in your dimension</td>
  </tr>
  <tr>
    <td><code>server_memory_used</code> <code>server_memory_max</code></td>
    <td>The server's memory, and the most it may use, in MB</td>
  </tr>
  <tr>
    <td><code>server_uptime</code></td>
    <td>Seconds since the server started</td>
  </tr>
  <tr>
    <td><code>rain_time</code> <code>thunder_time</code></td>
    <td>Seconds until rain or a thunderstorm starts or stops</td>
  </tr>
  <tr>
    <td><code>next_rain</code></td>
    <td>The same for rain, but short, like 45s, 12m or 2h</td>
  </tr>
  <tr>
    <td><code>slime_chunk</code></td>
    <td><code>true</code> in a slime chunk</td>
  </tr>
  <tr>
    <td><code>seed</code></td>
    <td>The world seed</td>
  </tr>
</table>

Most servers keep their seed secret. Then `{seed}` and `{slime_chunk}` only work for ops.

## From other mods

Some mods add tags of their own. They only work with that mod installed, in a version that has them.

<table width="340" widths="175,165" cellpadding="4">
  <tr>
    <th>Tag</th>
    <th>Value</th>
  </tr>
  <tr>
    <td><code>bloodmagic:lp</code></td>
    <td>Life Points (LP) in your Soul Network</td>
  </tr>
  <tr>
    <td><code>bloodmagic:max_lp</code></td>
    <td>The most LP it can hold, from your best Blood Orb</td>
  </tr>
  <tr>
    <td><code>bloodmagic:incense</code></td>
    <td>Your incense, up to 3500. Every 10 gives 1% more LP when you sacrifice</td>
  </tr>
  <tr>
    <td><code>bloodmagic:reagent</code></td>
    <td>The reagent powering your Omega armor, empty when none</td>
  </tr>
  <tr>
    <td><code>bloodmagic:reagent_amount</code></td>
    <td>How much reagent the armor has left</td>
  </tr>
  <tr>
    <td><code>bloodmagic:max_reagent_amount</code></td>
    <td>How much reagent the armor started with</td>
  </tr>
  <tr>
    <td><code>bloodmagic:extra_health</code></td>
    <td>The extra health the armor gives you right now</td>
  </tr>
  <tr>
    <td><code>bloodmagic:max_extra_health</code></td>
    <td>The most extra health the armor can give you</td>
  </tr>
  <tr>
    <td><code>gregtech:ore_chunk</code></td>
    <td><code>true</code> in a chunk where GregTech places an ore vein</td>
  </tr>
  <tr>
    <td><code>gregtech:new_ore_gen</code></td>
    <td><code>true</code> when ore veins are evenly spaced, false for the older layout</td>
  </tr>
  <tr>
    <td><code>thaumcraft:warp_total</code></td>
    <td>All your warp</td>
  </tr>
  <tr>
    <td><code>thaumcraft:warp_permanent</code></td>
    <td>Warp that never goes away</td>
  </tr>
  <tr>
    <td><code>thaumcraft:warp_sticky</code></td>
    <td>Warp that Sanitizing Soap can remove</td>
  </tr>
  <tr>
    <td><code>thaumcraft:warp_temporary</code></td>
    <td>Warp that goes away over time</td>
  </tr>
  <tr>
    <td><code>thaumcraft:warp_equipped</code></td>
    <td>Warp from the item in your hand, your armor, and your Baubles</td>
  </tr>
</table>
