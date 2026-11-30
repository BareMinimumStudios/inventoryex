<p align="center">
  <img src="docs/assets/inventory-ex-banner.png" alt="Inventory EX pixel-art banner" width="1080" />
</p>

<p align="center">
  <a href="LICENSE"><img alt="BML 1.1 License" src="https://img.shields.io/badge/LICENSE-BML%201.1-FFFFFF?style=for-the-badge&labelColor=1A1A1A" /></a>
  <a href="https://github.com/BareMinimumStudios/invex/issues"><img alt="GitHub issues" src="https://img.shields.io/github/issues/BareMinimumStudios/invex?style=for-the-badge&logo=github&labelColor=1A1A1A&color=FFFFFF" /></a>
</p>

<p align="center">
  <a href="https://www.curseforge.com/minecraft/mc-mods/inventoryex"><img alt="Available on CurseForge" src="https://cdn.jsdelivr.net/npm/@intergrav/devins-badges@3/assets/cozy/available/curseforge_vector.svg" /></a>
  <a href="https://modrinth.com/mod/inventoryex"><img alt="Available on Modrinth" src="https://cdn.jsdelivr.net/npm/@intergrav/devins-badges@3/assets/cozy/available/modrinth_vector.svg" /></a>
  <img alt="Fabric" src="https://cdn.jsdelivr.net/npm/@intergrav/devins-badges@3/assets/cozy/supported/fabric_vector.svg" />
</p>

<p align="center"><strong>Fabric 1.20.1 / 1.21.1 / 26.3 · NeoForge 1.21.1 / 26.3 · Server-side</strong></p>

# Inventory EX

Inventory EX gives server staff a clear view of player inventories and Ender Chests, with permission-controlled editing and support for saved offline players. Optional Trinkets and Accessories integration brings equipment slots into the same workflow.

Install it on your Fabric or NeoForge server. Players do not need Inventory EX on their clients.

## Features

- Inspect a player's main inventory, hotbar, armor, and offhand.
- Open Ender Chests without asking the player to log in.
- View saved inventories for offline players who have existing world data.
- Keep viewing and editing permissions separate for each command.
- Inspect operators too; operator status does not grant immunity.
- On Fabric, switch between available inventory and equipment menus using the menu buttons.
- On Fabric, inspect Trinkets or Accessories when those mods are installed.

## Installation

1. Download the Inventory EX file for your server's Minecraft version.
2. On Fabric, install Fabric API and Fabric Language Kotlin. On NeoForge, install Kotlin for Forge for your Minecraft version (5.11.0 for 1.21.1 or 6.5.0 for 26.3).
3. Put the Inventory EX JAR in the server's `mods` folder and restart it.
4. Grant staff the appropriate operator level or permission nodes, then use `/invsee <name>`.

### Supported versions

| Minecraft | Java | Server loader |
| --- | --- | --- |
| 1.20.1 | 17 or newer | Fabric with Fabric API 0.92.12 or newer |
| 1.21.1 | 21 or newer | Fabric with Fabric API 0.116.18 or newer, or NeoForge 21.1.26 or newer |
| 26.3 | 25 or newer | Fabric with Fabric API and Fabric Language Kotlin for 26.3, or NeoForge with Kotlin for Forge 6.5.0 |

The 1.20.1 and 1.21.1 Fabric builds use Fabric Loader 0.20.1 and requires Fabric Language Kotlin 1.13.7+kotlin.2.2.21 or newer. Use dependency files matching your Minecraft version. The Fabric JARs bundle SGUI and Fabric Permissions API.

Trinkets and Accessories are optional on Fabric 1.20.1 and 1.21.1. The 26.3 builds provide the two core commands. Install them only if your server uses their equipment systems; Inventory EX does not add those systems itself.

## Commands

| Command | Opens | Availability |
| --- | --- | --- |
| `/invsee <name>` | Main inventory, hotbar, armor, and offhand | Fabric and NeoForge |
| `/endsee <name>` | Ender Chest | Fabric and NeoForge |
| `/trinketsee <name>` | Trinkets equipment | Fabric 1.20.1 or 1.21.1 with Trinkets installed and its Accessories compatibility layer inactive |
| `/accsee <name>` | Accessories equipment | Fabric 1.20.1 or 1.21.1 with Accessories installed |

Run commands in-game as a player and select exactly one target. Fabric menus include navigation buttons for the inventory types you have permission to open.

On NeoForge, `/invsee` and `/endsee` use standard chest screens. Inventory EX has no client-side installation requirement. Read-only menus block item interactions while open. Your own inventory is read-only in `/invsee`. An offline player can have only one inspection menu open at a time.

## Permissions

With vanilla operator permissions, **level 2 can view** and **level 3 can edit**. Authorized staff can inspect operators; becoming an operator does not make a player immune.

Configure viewing and editing separately through Fabric Permissions API or a NeoForge permission provider:

| Inventory type | View permission | Edit permission |
| --- | --- | --- |
| Inventory | `invex.invsee.command` | `invex.invsee.modify` |
| Ender Chest | `invex.endsee.command` | `invex.endsee.modify` |
| Trinkets | `invex.trinketsee.command` | `invex.trinketsee.modify` |
| Accessories | `invex.accsee.command` | `invex.accsee.modify` |

Grant the view permission to open a menu and the matching edit permission to change its contents. Viewing access alone blocks direct item moves, shift-click transfers, dragging, and double-click collection involving the target inventory.

### Optional immunity

| Target permission | Effect |
| --- | --- |
| `invex.immune.view` | Prevents the target's inventories from being opened |
| `invex.immune.modify` | Allows viewing but prevents editing |

Immunity is opt-in through your permissions provider. Wildcard grants can include these nodes; explicitly set them to `false` if those staff accounts should remain inspectable.

## Offline players and saving

Offline inventories are loaded from the world's saved player data. A player who has never joined that world has no saved inventory to inspect. Name suggestions include online players and saved offline players whose profiles Minecraft has cached.

Changes to a saved offline inventory are written back when an editable menu closes. Close the menu after editing before checking the saved result. Keep your normal world backups when managing player data.

## Equipment integration

Trinkets and Accessories commands appear only when the corresponding mod is installed. The Trinkets command is hidden when its Accessories compatibility layer is active, avoiding duplicate access to the same equipment system.

Fabric equipment menus support up to **45 target slots**. Equipment layouts with more than 45 slots cannot be opened; there is no paginated equipment view in this version.

## Common questions

### Do players need the mod installed

No. Inventory EX is installed on the server and uses ordinary inventory menus. Other mods on your server may have their own client requirements.

### Why can I view an inventory but not edit it

Viewing and editing are separate permissions. Check the matching `.modify` node, your operator level, and whether the target has `invex.immune.modify`.

### Why is an operator still protected

Check explicit immunity permissions and wildcard grants in your permissions provider. Operator status alone does not enable immunity.

### Why is an offline name missing

The world must contain saved data for that player, and name suggestions depend on Minecraft's cached profiles. Inventory EX does not create an inventory for a player who has never joined.

For copy-ready platform descriptions, use the [shared mod listing](docs/MOD-PAGE.md).

## Building and publishing

The current source version is **1.2.0**. The project uses **Gradle 9.9.2**, Kotlin, and Cloche, and builds the three legacy targets together. The separate 26.3 build uses Java 25.

```sh
./gradlew build
./gradlew -p modern build
```

On Windows, use `gradlew.bat build` and `gradlew.bat -p modern build`. Set `JDK25` if Gradle cannot discover Java 25. Install Java 17 and 21; set `JDK17` and `JDK21` to their installation directories if Gradle cannot discover them.

Run `python scripts/verify-release.py` to validate the release JARs. GitHub Actions builds pushes and pull requests; **MC Publish** uploads matching version tags to CurseForge, Modrinth, and GitHub Releases. Mod-page releases use names such as `1.2.0+26.3-fabric`; GitHub collects all five JARs in one versioned release. Manual workflow runs build by default and upload only when **Publish** is selected. See [PUBLISHING.md](PUBLISHING.md) for the release procedure and required repository secrets.

## Authors and support

Maintained by **Bare Minimum Studios**. Authors: [naomieow](https://github.com/naomieow) and [pokesmells](https://github.com/pokesmells).

- [CurseForge](https://www.curseforge.com/minecraft/mc-mods/inventoryex)
- [Modrinth](https://modrinth.com/mod/inventoryex)
- [Source](https://github.com/BareMinimumStudios/invex)
- [Report an issue](https://github.com/BareMinimumStudios/invex/issues)
- [Discord](https://discord.gg/pcRw79hwey)

When reporting a problem, include your Minecraft and Inventory EX versions, the relevant command, your permissions setup, and whether the target was online or offline.

## Sponsor

[BisectHosting](https://bisecthosting.com/bareminimum) supports Bare Minimum Studios. Use code **`bareminimum`** for **25% off your first month**.

## License

Inventory EX is licensed under the **Bare Minimum License v1.1**. See the [license](https://github.com/BareMinimumStudios/invex/blob/main/LICENSE).
