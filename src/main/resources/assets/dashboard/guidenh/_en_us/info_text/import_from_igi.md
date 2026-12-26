---
navigation:
  title: Import from IGI
  parent: ./info_text.md
  icon: minecraft:hopper
  position: 10
  keywords:
    - InGame Info XML
    - IGI
    - import
---

# Import from IGI

Did you use the mod **InGame Info XML**, or IGI for short? You don't have to start over. Dashboard can turn your lines
into Info Text blocks.

1. Open the HUD editor and click **Info Text**.
2. <Color color="#FFAA00">Click</Color> **Import IGI**.

That's it. You get one block for each part of the screen that had lines, with about the same place and size as before.
The blocks you already have stay as they are.

## What it needs

Only the files from IGI, the mod itself doesn't have to be installed:

- Your lines, in the folder `config/InGameInfoXML`. Only `.xml` files work.
- Its settings, `config/InGameInfoXML.cfg`. This file says which lines to use, and where they go. Without it, Dashboard
  looks for `InGameInfo.xml`.

Do you also have an `InGameInfo2.xml`? It goes into your next [layout](/hud_editor/layouts.md), so you can still switch
between the two.

## Check the result

Almost everything is converted: values, colors, ifs, maths and icons. What can't be converted becomes `{igi:...}`, and
that line gets a red frame. Hold your mouse over it to see what is wrong.

> [!NOTE]
> Is IGI still installed? Hide its text, or you see everything twice.
