# Inventory Buttons

[![Build](https://github.com/YOUR_USERNAME/invbuttons/actions/workflows/build.yml/badge.svg)](https://github.com/YOUR_USERNAME/invbuttons/actions/workflows/build.yml)
![Minecraft](https://img.shields.io/badge/Minecraft-1.21.11-brightgreen)
![Loader](https://img.shields.io/badge/Fabric-client--side-blue)
![License](https://img.shields.io/badge/License-MIT-yellow)

A client-side **Fabric** mod that adds clickable command buttons around your inventory.
One click runs a command like `/spawn`, `/home` or `/tpaccept`. Fully customizable, with a drag & drop editor.

Built for normal SMP / survival servers (works with any server where the commands exist). Inspired by the inventory buttons feature of NotEnoughFakepixel (1.8.9 Forge), rewritten from scratch for modern Fabric.

## Features

- **Command buttons** around the inventory (7 on top, 4 on the bottom by default): Spawn, Home, Back, Random TP, Warps, TPA Accept/Deny, Set Home, Kit, Shop, Sell
- Default commands are common Essentials-style ones. If your server uses different commands, edit them with `/ib` or `config/invbuttons.json`
- **Drag & drop editor**: move buttons anywhere, position is saved relative to the inventory panel (works with the recipe book open too)
- **Full editing**: move, rename, change command, icon, style and size of any button without recreating it
- **Settings GUI** via `/invbutton` with global and per-button ON/OFF toggles
- **Held item as icon**: hold an item and run `/ib add <command>`
- **5 styles**: Vanilla, Dark, Transparent, Outline, Accent
- **Adjustable size** per button (10 to 32 px)
- **Containers support**: optionally show the buttons in chests, furnaces, etc.
- **Tooltips** showing the button name and its command
- **No resource pack needed**: styles are drawn by code
- **JSON config**: `config/invbuttons.json`, easy to edit or share

## In-game editor

Run `/ib`, then press **Edit** next to a button or **+ New Button**. You can change the name, command, style and size, and pick the icon from a searchable list of every Minecraft item.

## Installation

1. Install [Fabric Loader](https://fabricmc.net/use/) for Minecraft 1.21.11
2. Install [Fabric API](https://modrinth.com/mod/fabric-api)
3. Download the jar from [Releases](https://github.com/YOUR_USERNAME/invbuttons/releases) and put it in your `mods` folder

## Usage

Run `/invbutton` (aliases: `/invbuttons`, `/ib`) to open the settings GUI.

### Commands

| Command | Description |
|---|---|
| `/ib` | Open the settings GUI |
| `/ib add <command>` | Add a button, the held item becomes the icon |
| `/ib list` | List all buttons with their numbers |
| `/ib remove <n>` | Remove a button |
| `/ib icon <n>` | Set the icon to the held item |
| `/ib command <n> <cmd>` | Change the command of a button |
| `/ib name <n> <text>` | Rename a button (shown in the tooltip) |
| `/ib style <n> <0-4>` | Change style (0 Vanilla, 1 Dark, 2 Transparent, 3 Outline, 4 Accent) |
| `/ib size <n> <10-32>` | Change size in pixels |
| `/ib edit` | Toggle drag mode |
| `/ib toggle` | Enable or disable the whole mod |
| `/ib containers` | Toggle buttons in chests and other containers |
| `/ib reset` | Restore default buttons |
| `/ib help` | Show command help |

### Moving buttons

1. Run `/ib edit`
2. Open your inventory
3. Hold left mouse on a button and drag it
4. Release to save, then run `/ib edit` again to turn edit mode off

### Config example

```json
{
  "enabled": true,
  "showInContainers": false,
  "buttons": [
    {
      "name": "Home",
      "command": "home",
      "item": "minecraft:red_bed",
      "x": 3,
      "y": -20,
      "size": 18,
      "style": 0,
      "enabled": true
    }
  ]
}
```

`x` and `y` are relative to the top-left corner of the inventory panel.

## Building

Requirements: JDK 21.

```bash
./gradlew build
```

The jar is created in `build/libs/`. For a dev client use `./gradlew runClient`.

> First time? Generate the wrapper once with `gradle wrapper` (or copy `gradlew`,
> `gradlew.bat` and `gradle/wrapper` from the [Fabric template](https://fabricmc.net/develop/template/)),
> then commit those files.

## CI

The GitHub Actions workflow builds with the versions in `gradle.properties`.
You can also start a build manually from the **Actions** tab (Run workflow).

## Releasing

Push a tag and GitHub Actions builds and publishes the jar automatically:

```bash
git tag v1.0.0
git push origin v1.0.0
```

## Contributing

Issues and pull requests are welcome.

## License

[MIT](LICENSE)
