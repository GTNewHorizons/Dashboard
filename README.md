# Dashboard

**One HUD config manager to rule them all.**

Dashboard lets you rearrange your whole HUD in an in-game editor: move, resize, and hide the parts of the screen you
see while playing, both from Minecraft and from other mods. It also lets you restyle bars, the crosshair, the hotbar,
and more.

> Dashboard is still a work in progress. Things may change, and more mods will be supported over time.

## Requirements

- Minecraft 1.7.10 with Forge
- [GTNHLib](https://github.com/GTNewHorizons/GTNHLib)

Every other mod listed below is optional. Dashboard only adds its features for a mod when that mod is installed.

Dashboard is optional on servers: players with it can join servers without it, and the other way around. Installed on
the server too, it sends a few values only the server knows, like TPS or the next rain, for
[Info Text](#info-text).

Want to read all of this in-game? Install [GuideNH](https://github.com/GTNewHorizons/GuideNH), press **G** (the default
key) and pick **Dashboard** in the list.

## The HUD Editor

To open the editor, press **Esc** while in a world and click **Open HUD Editor** at the bottom of the menu. You can also
bind a key to **Open Dashboard HUD Editor** in **Controls**, under **Dashboard** (it has no key by default). To hide the
button, turn off **Esc Menu Button** in the Dashboard config, under **Other**. The config has an **Open HUD Editor**
button too.

Every part of the HUD gets its own box, even when it is not showing right now, so you can always find and grab it.

Hover over an element, then:

| Action                         | How                                                      |
|--------------------------------|----------------------------------------------------------|
| Move it                        | Drag it (hold **Shift** to stop it snapping)             |
| Move it by 1 pixel             | **Arrow keys**                                           |
| Hide or show it                | **Right-click**                                          |
| Reset its position             | **R**                                                    |
| Resize it                      | **Alt + scroll**                                         |
| Reset its size                 | **Alt + R**                                              |
| Make its background transparent | **Ctrl + scroll** (some elements)                       |
| Reset the transparent background | **Ctrl + R**                                           |
| Lock it, so it can't be changed by accident | **L** (again to unlock)                     |
| Attach it to another element   | **A**, then click the other element (**A** again to detach) |
| Snap it to other elements      | Hold **S** while dragging                                |
| Make room for another element  | **V**, then click the other element (**V** again to stop) |
| Pick which way it makes room   | **B** (Down, Up, Right, Left, then back to automatic)    |
| Zoom into an image             | **Scroll**, **middle-drag** to move around, **middle-click** to reset |

The keys in bold are the defaults. Change them in **Controls**, under **Dashboard Editor**. Hover the **?** in the editor
menu to see the controls with your own keys.

Hover an element to see its name, its size, and which mod it belongs to. If that mod has its own position setting for
the element, the tooltip also tells you where to find it. Once you move the element in the editor, Dashboard's position
is used instead, until you reset it.

### Attaching elements

An attached element follows the one it is attached to, so you can keep a bar right above the hotbar wherever the
hotbar goes. Drag it to change how far from the other element it sits, it stays attached. Resetting its position
(**R**) also detaches it. Hover either element to see a line between them.

The XP level number is attached to the XP bar from the start. Detach it with **A** if you want to place it on its own,
**R** attaches it again.

### Snapping

While you drag an element, it snaps to the screen edges and the middle of the screen (hold **Shift** to stop that).
Hold **S** to also align it to the center or edges of other elements. A line shows what it is snapped to.

### Avoid Overlap

Elements can make room for each other: when two of them would overlap, one moves aside until the other is gone. For
example, a box at the top of the screen could automatically move below the boss bar while a boss is near. Turn it on in
**Customize**, under **Placement**:

- **Avoid Overlap**: only elements set up for it make room, by their mod or by you.
- **All Elements**: every element makes room. The one that shows up last moves, or the smaller one if both show up
  together. Minecraft's own and locked elements stay where they are.

In the editor, nothing moves, so you can arrange everything at its own spot. Hover an element and press **V**, then
click another element to make the first one make room for it, **V** again stops it. Press **B** to pick which way it
moves. Hover either element to see a line between them, and a faint outline where it would move. A locked element
never moves.

### Editor buttons

- **Grid**: shows a grid and snaps elements to it.
- **Preview**: shows sample content for elements that are not showing right now, so you can see what you are moving.
- **Labels**: shows each element's name inside its box.
- **Position**: shows each element's position next to its box.
- **Elements**: a list of every element in the editor, grouped by mod, with a search box. Hover over a row to light
  up its element, click it to pick the element up (click again to drop it), right-click it to hide or show it. Handy
  for elements that are tiny or covered by others.
- **Mods**: a list of mods with tick boxes. Only Minecraft and Dashboard are ticked at first, so the editor starts
  tidy. Tick a mod to arrange its elements too. Unticked mods still show in-game.
- **Reset**: hold it until it fills up to put every element shown in the editor back where it started. Locked elements
  stay as they are.
- **Customize**: opens the styling options below.
- **Done**: saves and closes the editor.

You can also drag the editor menu itself out of the way, or hide it with **D** to reach the elements under it.

### Layouts

Dashboard keeps three separate layouts. Each remembers its own
element positions, sizes, hidden elements, bar themes, and bar numbers. To switch, bind **Next HUD Layout** in
**Controls**, under **Dashboard**, then press it in-game. The editor always changes the layout you are on, and its **?**
tooltip tells you which one that is. The crosshair, hotbar, status effect, screen overlay, and held item settings from
Customize are shared by all three.

## Customize

- **Bars**: change how health, food, armor, air, XP, and other bars look, pick a theme, flip which way they fill, and
  add a number next to them (like `18/20` or a percent).
- **Crosshair**: choose a crosshair style and size. With Tinkers' Construct, you can keep its own crosshair for bows
  and other ranged weapons.
- **Hotbar**: show the slot number or bound key on each hotbar slot, and choose where, how big, and in which color.
- **Status Effects**: change how potion effects are shown: background, icon, name, time, layout, and sorting.
- **Screen Overlays**: turn down the pumpkin, portal, fire, and underwater overlays, the vignette, the sleep fade, the
  hurt shake, the nausea wobble, and the night vision flicker.
- **Rendering**: pick items that should look like an empty hand when held in first person.
- **Scoreboard**: show or hide the red score numbers. Without them, the scoreboard only fits the names.
- **Armor**: turn the armor slots' background, empty slot icons, and damage bars on or off, show the durability
  numbers of each piece, and choose how they are written.
- **Placement**: let elements make room for each other, see [Avoid Overlap](#avoid-overlap).

Dashboard also adds an **Inventory** element: your 27 inventory slots on a transparent background, so you can see
what you carry without opening the inventory. It uses the inventory screen's look, so resource packs change it too.
It is hidden by default, turn it on in the editor, and **Ctrl + scroll** over it to change how transparent it is.

There is also an **Item Pickups** element: the items you pick up show for a moment on the side of the screen, like
`+12 Cobblestone`, and more of the same item adds to its row. It works on servers too, and is hidden by default.

The **Armor** elements show the armor you wear, one slot per piece, in the hotbar's look. The four pieces follow the
helmet and sit in one joined strip next to the hotbar. Each piece can also show its durability above it, turned on in
**Customize**, under **Armor**. They are hidden by default.

With the slot background on, moved pieces can be joined again: hold **S** while dragging one next to another, and
their slots connect into one strip, in a row or a column. Attach them with **A** too, so they stay joined when you move
them.

## Info Text

Add your own text to the HUD: plain words, live values like your position, FPS, biome, or held item, colors, icons, and
lines that only show when something is true, like `{if health < 10}{red}Low health!{end_if}`. Click **Info Text** in
the editor menu to start. Each block of text is an element you can move, resize, and hide like any other, and comes
with a live preview, a list of every tag, and ready-made lines to click in. Coming from InGame Info XML? **Import IGI**
turns its file into Info Text blocks, placed and sized like before. Add `|copy` to a value, like `{held_id|copy}`, and
you can click it in chat to copy it. Add `|run=` to a word or an icon to make it a button that runs a command, like
`{"Home"|run=/home}`.

The [Info Text guide](docs/InfoText.md) explains how to write lines and lists every tag, including the server tags
and their [server settings](docs/InfoText.md#on-servers).

## Supported Mods

Besides Minecraft's own HUD, Dashboard can move the HUD of these mods:

- **Angelica**: hex colors, gradients, rainbow, wave, and upside down text, and shadow colors in Info Text (needs
  Angelica 2.2.53 or newer)
- **AppleCore**: saturation and exhaustion on the food bar
- **Extra Utilities**: the server TPS line from `/xu_tps` command
- **GraviSuite**: status text
- **Hunger Overhaul**: the health and hunger status text (like Hurt or Hungry)
- **IndustrialCraft 2**: the Nano and Quantum helmet HUD (armor charge and held item info)
- **JourneyMap**: the minimap (needs JourneyMap 5.2.24 or newer)
- **Overloaded Armor Bar**: its armor bar moves, resizes, and hides like the vanilla one
- **Thaumcraft**: wand vis dial, warp meter, runic shielding, hover harness, and research notifications. Dashboard also
  adds Info Text tags for your warp
- **Tinkers' Construct**: its crosshair setting, and its hearts move with the health bar. Dashboard also adds a
  **Belt Hotbar** that shows the items in your Traveller's Belt (hidden by default, turn it on in the editor)
- **Witchery**: vampire blood meter, the blood of the creature you look at, infusion energy and creature power bars,
  infused brew, and bark belt charges (the vampire power bar moves with the hotbar)

More mods are on the way.

### Mods using the Dashboard API

These mods add their own HUD or Info Text tags to Dashboard. This needs a recent version of both the mod and Dashboard.

#### Movable elements:

- **Adventure Backpack**: potion icons and tanks
- **Akashic Tome**: the book hint next to the crosshair
- **Backhand**: the off-hand slot, separate from the hotbar
- **Battlegear 2**: shield block bar and quiver slots
- **Bogosorter**: the usage ticker (the hotbar swap column moves with the hotbar)
- **Draconic Evolution**: the tool and block info box, the armor HUD, and the magnet icon
- **Dynamic Surroundings**: the potion HUD
- **EnderIO**: the Conduit Probe modes and the Yeta Wrench mode (its selector and its icons in the corner)
- **Et Futurum**: subtitles, the sound captions (when turned on in Et Futurum's config)
- **Galacticraft**: oxygen tanks, oxygen warning, launch countdown, lander warning, and rocket altitude
- **GalaxySpace**: the atmospheric pressure bar
- **GregTech**: the Power Goggles HUD
- **GTNHLib**: the text above the hotbar and titles, which other GTNH mods use
- **Hardcore Ender Expansion**: the notes in the bottom right and the energy cluster info
- **Infernal Mobs**: the elite mob health bar, with its name and modifiers
- **InGameInfoXML**: each text area (top left, top right, and so on)
- **LootGames**: the Minigames info in the top left
- **Nature's Compass**: the biome search text
- **Random Things**: the notification card
- **ServerUtilities**: its notifications, which move with the GTNHLib text above the hotbar
- **Tainted Magic**: Katana charge runes and Thaumic Disassembler mode text
- **TaskNH**: the pinned task list
- **Thaumic Tinkerer**: Dislocation focus box, Kami tool mode text, and soul hearts
- **Waila**: the block info box (also when drawn by ChromaticTooltips, with a recent ChromaticTooltipsCompat)
<!-- **Botania**: ??? -->

#### Info Text tags:

- **Blood Magic**: your LP, incense, and Omega armor
<!-- **GregTech**: ore vein chunks -->

## Settings

Everything you change in the editor and in the Dashboard Customize menu is saved automatically. Some options can also be found in the
Dashboard config, in the **Mods** menu of the main screen.

## Your Own Images

Put PNG pictures in `config/dashboard/images/` (the folder is made on the first start), then restart or press
**F3 + T**. Each picture becomes an element named after its file, which you can move, resize, and hide in the editor.
To hide or show all pictures at once, for example for screenshots, bind **Show/Hide Pictures** in **Controls**,
under **Dashboard**. While chat is open, you can also zoom into a picture: **scroll** to zoom, **drag** to move around in it, and
**middle-click** to see the whole picture again. Moving and resizing pictures stays in the editor.

To change a picture's starting size, transparency, or animation, add an `images.json` to the same folder, using
the file names without `.png`. It takes the same settings as pack images, see the
[Texture Guide](docs/TextureGuide.md).

## For Resource Pack Makers

A resource pack can change how Dashboard looks and add to it, all from `assets/dashboard/textures/gui/`:

- **Bar themes**: new looks for the health, food, armor, XP, and other bars, listed in `themes.json`. A theme can also
  give every 10 hearts their own color, which is a design choice of each theme. Players can turn it off.
- **Crosshairs**: extra crosshair styles in `crosshairs.png`.
- **Pack images**: pictures shown on the HUD, like a logo or a frame around the hotbar, listed in `images.json`. Each
  one is an element players can move, resize, and hide in the editor. Images can be transparent and animated.

The [Texture Guide](docs/TextureGuide.md) explains each one: file names,
sheet layouts, and every setting.

## For Mod Developers

Mods can make their own HUD movable, resizable, and hideable in the editor, without depending on Dashboard. The
[API guide](docs/API.md) explains how.

## Preview
https://www.youtube.com/watch?v=rp25bB1iAa8

## Credits

#### Bar themes:
- **Vanilla+** and **Neon Dreams** by [Embri](https://github.com/Graymare)
- **Lathe**, **Neonite** and **Neonite (alt)**, **Pressurized Gas** by [Ender Non](https://github.com/EnderNon)

## License

[![License](https://img.shields.io/badge/License-LGPL--3.0-yellow.svg?style=flat-square)](LICENSE)
