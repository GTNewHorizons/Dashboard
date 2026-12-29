# Info Text

Info Text puts your own text on the HUD: plain words, live values like your position, FPS, or health, colors, icons,
and lines that only show when something is true. Each block of text is a normal HUD element, so you can move, resize,
and hide it in the editor like any other.

- [Opening the editor](#opening-the-editor)
- [The editor](#the-editor)
- [Writing a line](#writing-a-line)
- [Colors and styles](#colors-and-styles)
- [Maths and checks](#maths-and-checks)
- [Ifs](#ifs)
- [Formats](#formats)
- [Icons](#icons)
- [Importing from InGame Info XML](#importing-from-ingame-info-xml)
- [On servers](#on-servers)
- [Every tag](#every-tag)
- [Example lines](#example-lines)

## Opening the editor

Open the HUD editor, then click **Info Text** in the editor menu. Click **Add new block** to make your first block.

Each block shows up in the HUD editor as **Info Text: name**. Drag it where you want it, resize it with **Alt +
scroll** and hide it with **right-click**, like every other element. Info Text is saved per layout, so each of your
three layouts can have its own blocks.

## The editor

The top half lists the lines of the picked block, one text box per line. The bottom half shows a live preview and the
**Tags** and **Preset Lines** boxes.

- **Blocks**: pick a block at the top, **Add new block** makes another (up to 20). Hold **Remove block** until it fills
  up to delete the block and all its lines, which can't be undone. Click the rename button to give it a name (up to 32
  characters). **Import IGI** brings in your InGame Info XML lines, see
  [Importing from InGame Info XML](#importing-from-ingame-info-xml). **Copy from layout** lists the blocks of your
  other layouts: click one to add a copy with the same place, size, and look (**Cancel** goes back). The **Layout**
  button at the top switches to your next layout like the layout key does, **Shift + click** goes back.
- **Lines**: **Add a line** adds one (up to 100 per block). The arrows next to each line move it up or down, the cross
  removes it.
- **Align**: lines in a block line up on the left, in the center, or on the right.
- **Preview box**: shows the lines exactly as they look in-game, with real values. Mistakes show here as a red `{?}`.
- **Tags**: every tag, color, format, and icon, in groups. Hover one to see what it does. **Click** it to add it where
  you are typing, **Shift + click** to copy it.
- **Preset Lines**: ready-made lines. **Click** one to add it below the line you are typing in, **Shift + click** to
  copy it.
- **Search**: the box at the top of Tags and Preset Lines. Type to find tags by their name, what they do, or their
  group, and preset lines by their text or group. **Right-click** it to empty it, **Esc** stops typing in it.
- **Color buttons**: the colored squares next to the Tags button add a color, and **B**, **I**, **U**, and **R** add
  bold, italic, underline, and reset. **Shift + click** copies them.
- **Expanded view**: lays out lines with ifs like code, each `{if}`, `{else_if}`, `{else}`, and `{end_if}` on its own
  row. It is only for reading and writing, the line is still saved as one line.
- **Syntax highlight**: colors tags, ifs, numbers, text, formats, and icons in the text boxes. Color names like `{red}`
  show in their own color. Broken parts turn red.
- **Preview button**: hides the preview, Tags, and Preset Lines, so the lines get the whole height.

Typing in a line:

| Action                           | How                                                  |
|----------------------------------|------------------------------------------------------|
| Undo, redo                       | **Ctrl + Z**, **Ctrl + Y** (or **Ctrl + Shift + Z**) |
| Select text                      | Click and drag                                       |
| Select a word or a whole `{tag}` | Double-click                                         |
| Grow the selection               | **Shift + click**                                    |
| Put braces around selected text  | Type `{`                                             |
| Scroll a long line sideways      | **Shift + scroll** over it                           |

Typing `{` also adds the `}` for you. Undo covers everything in the block: typing, adding, removing, and moving
lines, tags, and preset lines.

A line with a mistake gets a red frame. Hover it to see what is wrong.

## Writing a line

Everything outside `{ }` is shown as it is. Inside `{ }` you write a **tag**, which is replaced by its live value:

```
X: {x}  Y: {y}  Z: {z}
```

shows `X: 120  Y: 64  Z: -35`.

- Tags have a full name like `{minecraft:x}`. The short name `{x}` works too, as long as only one tag has that name.
- To show a `{` or `}` as text, write `\{` or `\}`.
- Something Info Text can not read, or a value that is not known right now, shows `{?}`. For example
  `{slime_chunk}` shows `{?}` on servers that keep the world's seed secret. An if that checks such a value shows
  `{?}` too.

## Colors and styles

A color or style changes the text after it, until the next color or `{reset}`:

```
{gold}Biome: {white}{biome}
```

| Kind   | Write                                                              |
|--------|--------------------------------------------------------------------|
| Colors | `{black}` `{dark_blue}` `{dark_green}` `{dark_aqua}` `{dark_red}` `{dark_purple}` `{gold}` `{gray}` `{dark_gray}` `{blue}` `{green}` `{aqua}` `{red}` `{light_purple}` `{yellow}` `{white}` |
| Styles | `{bold}` `{italic}` `{underline}` `{strikethrough}` `{obfuscated}` |
| Reset  | `{reset}`: back to default white text                              |

A color also ends styles, so write the style after the color: `{red}{bold}Danger`.

### With Angelica

With [Angelica](https://github.com/GTNewHorizons/Angelica) 2.2.53 or newer (and its font renderer turned on), these
work too:

| Write                        | Does                                                |
|------------------------------|-----------------------------------------------------|
| `{#FF8800}`                  | Any color by its hex code                           |
| `{gradient #FF0000 #00FF00}` | The text after it fades from one color to the other |
| `{rainbow}`                  | The text after it cycles through all colors         |
| `{wave}`                     | The text after it moves up and down                 |
| `{upside_down}`              | The text after it is drawn upside down              |
| `{shadow #FF0000}`           | Gives the text's shadow this color                  |

Without Angelica, hex colors and gradients use the closest Minecraft color, and the others are left out. The line
gets a red frame telling you so, but still shows.

## Maths and checks

Inside `{ }` you can also do maths with tags and numbers:

| Write      | Does                                                                        |
|------------|-----------------------------------------------------------------------------|
| `+ - * /`  | Add, subtract, multiply, divide                                             |
| `%`        | What is left after dividing: `{day % 365}`                                  |
| `( )`      | Do this part first: `{(x + 5) * 2}`                                         |
| `max( , )` | The biggest of two or more values: `{max(health, 10)}`                      |
| `min( , )` | The smallest of two or more values: `{min(food, 6)}`                        |
| `round( )` | Rounds inside maths: `{round(day / 365) + 1}`, `round(x, 2)` for 2 decimals |

Checks give `true` or `false`, mostly for [if statements](#ifs):

| Write            | Does                                                        |
|------------------|-------------------------------------------------------------|
| `< > <= >=`      | Smaller, bigger, smaller or same, bigger or same            |
| `== !=`          | Same, not the same. Works for text too: `biome == "Plains"` |
| `and` `or` `not` | Join checks: `health < 10 and not flying`                   |
| `"text"`         | Text, in quotes                                             |
| `true` `false`   | Yes and no                                                  |

Inside `{ }`, write tags without their own braces: `{day - 32}`, not `{{day} - 32}`. Dividing by zero shows `{?}`. `0 / 0` is not a number, and checks like `>` with it are false, so `{if helmet_durability / helmet_max_durability > 0.5}` is simply false with no helmet.

## Ifs

Show a part of a line only when a check is true:

```
{if health < 10}{red}Low health!{end_if}
{if light < 8}Dark{else_if light < 12}Dim{else}Bright{end_if}
```

- `{if check}` starts it, `{end_if}` ends it.
- `{else_if check}` is tried when the checks before it were false, `{else}` when all of them were.
- Ifs can be inside other ifs.
- A line that is left empty by its ifs is hidden, so the lines below move up.

## Formats

Write formats after a `|` inside the `{ }`. Join more than one with another `|`:

```
{speed|decimals=1}   {xp_progress|percent|round}
```

| Format       | Does                                     | Example                   |
|--------------|------------------------------------------|---------------------------|
| `round`      | Rounds to a whole number                 | 12.6 shows 13             |
| `floor`      | Rounds down to a whole number            | 12.9 shows 12             |
| `decimals=N` | Exactly N digits after the dot (0 to 10) | 20 shows 20.00 with N = 2 |
| `short`      | Shortens big numbers                     | 12345 shows 12.35K        |
| `separators` | Splits big numbers                       | 12345 shows 12,345        |
| `percent`    | As a percent                             | 0.25 shows 25%            |
| `time`       | Seconds as a time                        | 90 shows 1:30             |
| `roman`      | As a roman numeral                       | 2 shows II                |

Without a format, numbers show up to 2 digits after the dot, leaving out zeros at the end. With `short` or
`separators`, zeros at the end are left out too.

These change the letters of a text, like a name:

| Format       | Does                                     | Example                   |
|--------------|------------------------------------------|---------------------------|
| `lowercase`  | In small letters                         | Creative shows creative   |
| `uppercase`  | In capital letters                       | Creative shows CREATIVE   |
| `capitalize` | Starts with a capital letter             | rain shows Rain           |

Formats only change what is shown. Checks still use the tag's own text, so write `{if gamemode == "Creative"}` with the
capital.

`copy` marks a value you want to copy, like `{held_id|copy}`. Nothing changes while you play. Open chat and it gets an
underline: **click** it to copy it, without its colors. **Shift + click** copies the whole line. It works together with
other formats, like `{x|round|copy}`.

`run=` makes a button that runs a command, like `{"Home"|run=/home}`. Nothing changes while you play. Open chat and it
gets a green underline: hover it to see the command, **click** it to run it.

- The command runs as if you typed it in chat, so you can only use commands that you are allowed to use.
- It has to start with `/`. Spaces are fine, like `{"Day"|run=/time set day}`, but tags and `|` don't work inside it.
- A command longer than chat allows doesn't run.
- It works together with other formats, like `{"home"|uppercase|run=/home}`, but not with `copy`.
- Icons can be buttons too, see [Icons](#icons).

## Icons

`{icon:...}` draws a small item, effect, or picture icon in the line:

| Write                    | Draws                                                                  |
|--------------------------|------------------------------------------------------------------------|
| `{icon:minecraft:clock}` | Any item by its id. `{icon:clock}` works too for Minecraft's own items |
| `{icon:wool:14}`         | An item with a variant, after a second `:`                             |
| `{icon:held}`            | The item in your hand                                                  |
| `{icon:look_block}`      | The block you look at                                                  |
| `{icon:helmet}`          | The armor you wear: `helmet`, `chestplate`, `leggings`, `boots`        |
| `{icon:hotbar_1}`        | A hotbar slot, `hotbar_1` to `hotbar_9`                                |
| `{icon:effect:speed}`    | An effect's icon, by name or id, like `{icon:effect:1}`                |
| `{icon:effects}`         | The icons of all effects on you, side by side                          |
| `{icon:effect_1}`        | The icon of one effect on you by its place, `effect_1` to `effect_10`  |
| `{icon:ping}`            | Your signal bars from the Tab list, changing with your ping            |
| `{icon:texture:textures/items/apple.png}` | Any picture from the game's or a mod's files, by its path, with the mod first like `texture:thaumcraft:textures/aspects/aqua.png`. Drawn whole at icon size |

To find an item's id, hold it and show `{held_id}`, or look at a block and show `{look_block_id}`. Empty slots draw
nothing, and so does `{icon:look_block}` while you look at air or a mob.

Add `|run=` to run a command when you click the icon in chat, like `{icon:clock|run=/time set day}`. It is the only
format icons take, see [Formats](#formats). `{icon:effects|run=...}` is one button for all its icons, and an icon that
draws nothing can't be clicked.

## Importing from InGame Info XML

Click **Import IGI** in the editor to turn your InGame Info XML lines into Info Text blocks. InGame Info XML does not
need to be installed, only its files.

- **Which file**: the one named in `config/InGameInfoXML.cfg` (`InGameInfo.xml` when there is none), from
  `config/InGameInfoXML/`. The one for your game's language, like `InGameInfo_de_DE.xml`, comes first. When there is
  neither that nor the plain one, another language's is used, `InGameInfo_en_US.xml` first. Only `.xml` files can be
  imported, not its `.json` or `.txt` ones.
- **Blocks**: one block per screen area that has lines, named like **IGI Import - Top Left** and aligned like the
  area. Your own blocks stay as they are. Imported blocks keep all their lines, even past the usual 100.
- **Place and size**: each block is moved like the `alignment` settings in the cfg say, and sized like its `scale`, as
  close as Dashboard's size steps get.
- **Second file**: `InGameInfo2.xml`, which its toggle key switches to, goes into the next layout, so your layout key
  switches between the two.
- **What converts**: tags, colors and `$` codes, ifs, `op`, `max`, `min`, checks like `equal` and `greater`, maths,
  item icons, and picture icons (as `{icon:texture:...}`, at the usual icon size even when InGame Info XML drew them
  bigger). Lines that could never show are left out.
- **Mod tags**: Blood Magic's LP tags, GregTech's `{gtnewore}`, and Thaumcraft's warp tags become
  [their tags](#mod-tags).
- **What does not**: other parts it cannot convert, like icons cut
  out of a bigger picture or `<file>`, become `{igi:...}`. Hover a line with a red frame to see them.

## On servers

Info Text works on every server, Dashboard does not need to be installed there. A few tags only the server knows, like
`{tps}`, `{rain_time}`, or `{seed}`. They need Dashboard on the server too, and show `{?}` until it sends them. The
server only sends the ones your shown blocks use, at most once a second.

The server's owner picks what it sends in `config/dashboard/server.cfg`:

| Setting            | Default | What it does                                                      |
|--------------------|---------|-------------------------------------------------------------------|
| `serverTags`       | on      | Send server tags at all                                           |
| `debugTags`        | on      | Send the [server debug](#server-debug) tags, like `{tps}`         |
| `debugTagsOpsOnly` | off     | Send the debug tags only to ops                                   |
| `shareSeed`        | off     | Send the world seed to everyone, for `{seed}` and `{slime_chunk}` |

Whoever may type `/seed` always gets the seed: ops on servers, and everyone in singleplayer and LAN worlds. In
singleplayer, your world runs its own server with the same settings, in the Dashboard config under **Server**.

## Every tag

All tags below start with `minecraft:`, which you can leave out. Values that are `true` or `false` work well in if
statements.

### Position

| Tag                                | Value                                                           |
|------------------------------------|-----------------------------------------------------------------|
| `x` `y` `z`                        | Your position, in whole blocks (`y` is the height of your feet) |
| `exact_x` `exact_y` `exact_z`      | Your exact position, like 12.37                                 |
| `eye_y`                            | The exact height of your eyes, like 65.62                       |
| `chunk_x` `chunk_z`                | The chunk you are in                                            |
| `in_chunk_x` `in_chunk_z`          | Where you are inside your chunk, 0 to 15                        |
| `facing`                           | The direction you are facing: north, south, east, or west       |
| `fine_facing`                      | The same in 8 directions, like north_west                       |
| `facing_name` `fine_facing_name`   | The same to read, like North or North-West                      |
| `facing_short` `fine_facing_short` | The same in short, like N or NW                                 |
| `compass`                          | A small compass, like NW   N   NE, with the way you look in red |
| `yaw`                              | The way you look, -180 to 180 (0 is south, 90 is west)          |
| `pitch`                            | How far up or down you look, -90 (up) to 90 (down)              |
| `speed`                            | How fast you move, in blocks per second                         |
| `horizontal_speed`                 | The same, leaving out falling and jumping                       |
| `speed_x` `speed_y` `speed_z`      | How fast you move along one direction, in blocks per second     |

### World

| Tag                 | Value                                                                    |
|---------------------|--------------------------------------------------------------------------|
| `biome`             | The biome you are in                                                     |
| `biome_id`          | The biome's id                                                           |
| `dimension`         | The dimension you are in                                                 |
| `dimension_id`      | The dimension's id (0 is the Overworld)                                  |
| `difficulty`        | peaceful, easy, normal, or hard                                          |
| `difficulty_id`     | The difficulty as a number: 0 (peaceful) to 3 (hard)                     |
| `hardcore`          | `true` in a hardcore world                                               |
| `light`             | Block light at your feet, 0 to 15 (torches, not the sun)                 |
| `sky_light`         | Sky light at your feet, 0 to 15 (15 under open sky, even at night)       |
| `sun_light`         | Sky light at your feet right now, 0 to 15 (lower at night and in rain)   |
| `total_light`       | The brighter of `light` and `sun_light`, what mob spawning uses          |
| `head_light`        | Block light at your head, 0 to 15                                        |
| `head_sun_light`    | Sky light at your head right now, 0 to 15                                |
| `head_total_light`  | The brighter of `head_light` and `head_sun_light`                        |
| `weather`           | clear, rain, or thunder                                                  |
| `raining`           | `true` while rain falls where you are (not snow, not in deserts)         |
| `snowing`           | `true` while snow falls where you are                                    |
| `thundering`        | `true` during a thunderstorm where you are (not in deserts)              |
| `moon_phase`        | The moon phase, 0 (full moon) to 7                                       |
| `moon_name`         | The moon phase's name, like Full Moon                                    |
| `temperature`       | The temperature where you stand, like 0.8 (below 0.15 it snows)          |
| `biome_temperature` | The biome's own temperature, without the cooling higher up               |
| `rainfall`          | How rainy the biome is, 0 (dry) to 1 (wet)                               |
| `can_snow`          | `true` where rain falls as snow                                          |
| `slime_chunk`       | `true` in a slime chunk. On servers for ops, or with a shared seed *     |
| `seed`              | The world seed. On servers for ops, or when the server shares it *       |
| `rain_time`         | Seconds until rain starts, or stops when it rains. `{?}` in the Nether * |
| `thunder_time`      | Seconds until a thunderstorm starts or stops. `{?}` in the Nether *      |
| `next_rain`         | `rain_time` like InGame Info XML writes it: 45s, 12m, 2h, none, or ? *   |

\* Needs Dashboard on the server, see [On servers](#on-servers). The `time` format shows seconds as 1:02:05.

### Looked at

| Tag                 | Value                                                                          |
|---------------------|--------------------------------------------------------------------------------|
| `look_block`        | The name of the block you look at, empty when none                             |
| `look_block_id`     | Its id, to use in `{icon:...}`                                                 |
| `look_distance`     | How far away the spot you look at is, in blocks                                |
| `look_light`        | Block light on the side of the block you look at                               |
| `look_sky_light`    | Sun light on the side of the block you look at                                 |
| `look_name`         | The name of the block or mob you look at, empty when none                      |
| `look_id`           | Its internal name, like `minecraft:stone` or `Zombie`                          |
| `look_number_id`    | Its number id, 0 when none. Can differ between worlds, a mob's is only its own |
| `look_meta`         | The block's variant number (meta). For redstone dust, how strong its signal is |
| `look_power`        | Redstone power reaching the block, 0 to 15. What turns on lamps and machines * |
| `look_strong_power` | Only the strong power, which goes through solid blocks, like from a repeater * |
| `look_power_out`    | Strong power the block itself gives off, like 15 for a lever that is on *      |

\* Power from comparators is not counted, since the server keeps it to itself.

### Time

| Tag                 | Value                                                                                                     |
|---------------------|-----------------------------------------------------------------------------------------------------------|
| `day`               | The world's day number                                                                                    |
| `year`              | The world's year, 365 days each, starting at 1                                                            |
| `day_time`          | The time of day in ticks, 0 to 23999 (0 is sunrise)                                                       |
| `time_24`           | The time of day, like 18:30                                                                               |
| `time_12`           | The time of day, like 06:30 PM                                                                            |
| `hour` `minute`     | The time of day in parts, 0 to 23 and 0 to 59                                                             |
| `world_age`         | Seconds this world has been running in total. The `time` format shows it as 1:02:05                       |
| `is_day` `is_night` | `true` during the day or night, like Minecraft decides it (beds work at night, rain makes it dark sooner) |
| `real_time`         | Your computer's clock, like 18:30                                                                         |
| `real_time_12`      | Your computer's clock, like 06:30 PM                                                                      |
| `real_date`         | Your computer's date, like 2026-12-31                                                                     |
| `real_day_of_week`  | Your computer's day of the week, like Monday                                                              |
| `play_time`         | Seconds since you joined this world or server. The `time` format shows it as 1:02:05                      |

### Player

| Tag                   | Value                                                      |
|-----------------------|------------------------------------------------------------|
| `health` `max_health` | Your health and most health, 2 per heart                   |
| `absorption`          | Your extra golden hearts, 2 per heart                      |
| `food`                | Your food, 0 to 20                                         |
| `saturation`          | Your saturation, used up before food                       |
| `exhaustion`          | Uses up saturation as it fills. Needs AppleCore            |
| `air`                 | Your air bubbles, 10 when full                             |
| `air_ticks`           | Your air counted exactly, 300 when full                    |
| `armor`               | Your armor points, 0 to 20                                 |
| `xp_level`            | Your experience level                                      |
| `xp_total`            | All the experience you collected, spent levels still count |
| `xp_progress`         | How far you are to the next level, 0 to 1                  |
| `xp_this_level`       | Experience you have since your last level                  |
| `xp_until_next`       | Experience you still need for the next level               |
| `xp_cap`              | Experience this level takes from start to end              |
| `score`               | Your score, the one shown when you die                     |
| `gamemode`            | Survival, Creative, Adventure, or Spectator *              |
| `gamemode_id`         | 0 (Survival), 1 (Creative), 2 (Adventure), 3 (Spectator) * |
| `username`            | Your player name                                           |
| `alive`               | `true` unless you are on the death screen                  |
| `burning`             | `true` while you are on fire                               |
| `wet`                 | `true` while you are in water or out in the rain           |
| `eating`              | `true` while you eat or drink                              |
| `invisible`           | `true` while you are invisible                             |
| `invulnerable`        | `true` while nothing can hurt you, like in creative        |

\* Spectator needs Et Futurum Requiem, which adds that mode.

### Movement

| Tag                               | Value                                                       |
|-----------------------------------|-------------------------------------------------------------|
| `sneaking` `sprinting` `flying`   | `true` while you do that                                    |
| `on_ground`                       | `true` while you stand on a block                           |
| `in_water`                        | `true` while you are in water                               |
| `riding`                          | `true` while you ride something, like a horse or a minecart |
| `mount_name`                      | The name of what you ride, empty when on foot               |
| `mount_health` `mount_max_health` | Its health, 2 per heart. 0 on foot or in a minecart or boat |
| `riding_horse`                    | `true` while you ride a horse, donkey, or mule              |
| `mount_speed`                     | How fast your horse can run, in blocks per second, or 0     |
| `mount_jump`                      | How high your horse can jump, in blocks, or 0               |

### Held item

| Tag                   | Value                                                      |
|-----------------------|------------------------------------------------------------|
| `held_name`           | The name of the item in your hand, empty when none         |
| `held_id`             | Its id, to use in `{icon:...}`                             |
| `held_number_id`      | Its number id, 0 when none. It can differ between worlds   |
| `held_meta`           | Its variant number (meta), or how much a tool is used      |
| `held_count`          | How many items are in your hand, 0 when none               |
| `held_total`          | How many of the held item you have in your whole inventory |
| `held_durability`     | Uses left on the tool in your hand, 0 when none            |
| `held_max_durability` | Uses the tool has when new, 0 when none                    |

### Armor

Each piece has the same tags, starting with `helmet`, `chestplate`, `leggings`, or `boots`:

| Tag                     | Value                                                     |
|-------------------------|-----------------------------------------------------------|
| `helmet_name`           | Its name, empty when none                                 |
| `helmet_id`             | Its id, to use in `{icon:...}`                            |
| `helmet_number_id`      | Its number id, 0 when none. It can differ between worlds  |
| `helmet_meta`           | Its variant number (meta), or how much the armor is used  |
| `helmet_durability`     | Uses left, 0 when none                                    |
| `helmet_max_durability` | Uses it has when new, 0 when none                         |

### Inventory

| Tag           | Value                                             |
|---------------|---------------------------------------------------|
| `free_slots`  | Empty slots in your inventory and hotbar, 0 to 36 |
| `hotbar_slot` | The currently active hotbar slot, 1 to 9          |

### Debug

| Tag                        | Value                                                          |
|----------------------------|----------------------------------------------------------------|
| `fps`                      | Frames per second                                              |
| `chunk_updates`            | Chunks drawn again in the last second, from the F3 screen      |
| `memory_used` `memory_max` | Memory the game uses right now, and the most it may use, in MB |
| `memory_allocated`         | Memory the game has set aside so far, in MB                    |
| `resource_pack`            | The name of your top resource pack                             |
| `entities`                 | Entities loaded around you: mobs, items, players...            |
| `entities_rendered`        | Entities drawn on screen right now                             |
| `loaded_chunks`            | Chunks your game has loaded                                    |

### Server

| Tag              | Value                                                                      |
|------------------|----------------------------------------------------------------------------|
| `server_name`    | The server's name from your server list. In singleplayer, the world's name |
| `server_address` | The server's address, empty in singleplayer                                |
| `server_ip`      | The IP address you are connected to, empty in singleplayer                 |
| `server_port`    | The port you are connected to, like 25565. Empty in singleplayer           |
| `ping`           | Your ping to the server in ms, from the Tab list                           |
| `players`        | How many players are online                                                |
| `view_distance`  | The server's view distance, in chunks                                      |

### Server debug

These need Dashboard on the server, which can turn them off or give them only to ops, see [On servers](#on-servers).

| Tag                                      | Value                                                             |
|------------------------------------------|-------------------------------------------------------------------|
| `tps`                                    | The server's ticks per second, 20 at most. Lower means it lags    |
| `mspt`                                   | How long a server tick takes in ms. Over 50 means it lags         |
| `dimension_tps` `dimension_mspt`         | The same for the dimension you are in                             |
| `server_chunks`                          | Chunks the server has loaded in your dimension                    |
| `server_entities`                        | Entities the server has loaded in your dimension                  |
| `server_tile_entities`                   | Tile entities, like machines and chests, in your dimension        |
| `server_memory_used` `server_memory_max` | The server's memory right now, and the most it may use, in MB     |
| `server_uptime`                          | Seconds since the server started. The `time` format shows 1:02:05 |

### Potions

| Tag                                      | Value                                                          |
|------------------------------------------|----------------------------------------------------------------|
| `potions`                                | Your effects, like Speed II 1:30, Haste 0:45                   |
| `potion_count`                           | How many effects are on you                                    |
| `potion_ids`                             | Your effects with their ids, like Speed (1), Haste (3)         |
| `<name>_time`, like `speed_time`         | Seconds left of an effect, 0 when not on you                   |
| `<name>_level`, like `speed_level`       | The effect's level (Speed II is 2), 0 when not on you          |
| `potion_<id>_time`, like `potion_1_time` | The same by the effect's id                                    |
| `potion_<id>_level`                      | The same by the effect's id                                    |
| `effect_1_name` to `effect_10_name`      | The name of the 1st to 10th effect on you, empty when none     |
| `effect_1_level` to `effect_10_level`    | Its level, 0 when none                                         |
| `effect_1_time` to `effect_10_time`      | Its seconds left, 0 when none                                  |
| `effect_1_bad` to `effect_10_bad`        | `true` when it is a bad effect, like Poison                    |

The numbered effects are in the same order as `{potions}` and `{icon:effects}`, so `effect_1` is always the first one
there.

Minecraft's effects use these names: `speed`, `slowness`, `haste`, `mining_fatigue`, `strength`, `instant_health`,
`instant_damage`, `jump_boost`, `nausea`, `regeneration`, `resistance`, `fire_resistance`, `water_breathing`,
`invisibility`, `blindness`, `night_vision`, `hunger`, `weakness`, `poison`, `wither`, `health_boost`, `absorption`,
and `saturation`.

Effects from other mods use the name their mod gives them inside, which can differ from the one you see in-game. For
example, Thaumcraft's Warp Ward is `{warpward_time}`, Flux Flu is `{visexhaust_time}`, and Unnatural Hunger is
`{unhunger_time}`. If you don't know the name, use the id from `{potion_ids}`.

### Nearby players

| Tag                                                       | Value                                                    |
|-----------------------------------------------------------|----------------------------------------------------------|
| `nearby_player_count`                                     | How many other players your game can see near you        |
| `nearby_player_1_name` to `nearby_player_10_name`         | The name of the closest to 10th closest player, or empty |
| `nearby_player_1_distance` to `nearby_player_10_distance` | Blocks to that player, 0 when none                       |

Sneaking players are left out, the same as their name tags hide. Use `{nearby_player_1_distance|round}` for whole
blocks.

## Mod tags

Other mods can add their own tags, listed in the Tags box under the mod's name. They start with the mod's id, which you
can leave out while no other tag has the same name. They need a version of the mod that adds them.

### Blood Magic

| Tag                             | Value                                                                   |
|---------------------------------|-------------------------------------------------------------------------|
| `bloodmagic:lp`                 | Life Points (LP) in your Soul Network                                   |
| `bloodmagic:max_lp`             | The most LP your Soul Network can hold, from your best Blood Orb        |
| `bloodmagic:incense`            | Your incense, up to 3500. Every 10 gives 1% more LP when you sacrifice  |
| `bloodmagic:reagent`            | The reagent powering your Omega armor, like `aquasalus`, or empty       |
| `bloodmagic:reagent_amount`     | How much reagent your Omega armor has left                              |
| `bloodmagic:max_reagent_amount` | How much reagent your Omega armor started with                          |
| `bloodmagic:extra_health`       | The extra health your Omega armor gives you right now                   |
| `bloodmagic:max_extra_health`   | The most extra health your Omega armor can give you                     |

Use `{bloodmagic:lp|separators}` for 12,345 instead of 12345, and `{bloodmagic:incense / 1000|percent}` for the LP bonus
from your incense, like 40%.

### GregTech

| Tag                    | Value                                                                               |
|------------------------|-------------------------------------------------------------------------------------|
| `gregtech:ore_chunk`   | `true` in a chunk where GregTech places an ore vein. `{?}` until known              |
| `gregtech:new_ore_gen` | `true` for evenly spaced ore veins, `false` for the older layout. `{?}` until known |

Use `{if gregtech:ore_chunk}Ore vein here{end_if}` to see when you stand in an ore vein chunk.

### Thaumcraft

| Tag                         | Value                                                         |
|-----------------------------|---------------------------------------------------------------|
| `thaumcraft:warp_total`     | All your warp: permanent, sticky, and temporary               |
| `thaumcraft:warp_permanent` | Your permanent warp, which never goes away                    |
| `thaumcraft:warp_sticky`    | Your sticky warp, which Sanitizing Soap can remove            |
| `thaumcraft:warp_temporary` | Your temporary warp, which goes away over time                |
| `thaumcraft:warp_equipped`  | Warp from the item in your hand, your armor, and your Baubles |

## Example lines

```
{icon:compass} {x}, {y}, {z} facing {facing}
{gold}Day {day}{gray}, {time_24}{if is_night} {red}(night){end_if}
{if health < 8}{red}{bold}Low health: {health|round}{end_if}
{icon:held} {held_name} x{held_count} ({held_total} in total)
{if light < 8}{red}{else}{green}{end_if}Light: {light}
{if speed_time > 0}{icon:effect:speed} Speed {speed_level}: {speed_time|time}{end_if}
FPS: {if fps < 30}{red}{else_if fps < 60}{yellow}{else}{green}{end_if}{fps}
{if free_slots == 0}{red}Inventory full!{end_if}
```
