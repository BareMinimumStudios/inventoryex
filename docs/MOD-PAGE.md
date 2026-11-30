<p align="center" style="text-align: center;">
<img src="https://raw.githubusercontent.com/BareMinimumStudios/invex/main/docs/assets/inventory-ex-banner.png" alt="Inventory EX pixel-art banner" width="1080">
</p>

<p align="center" style="text-align: center;">
<a href="https://modrinth.com/mod/inventoryex"><img src="https://img.shields.io/badge/Modrinth-202020?logo=modrinth&amp;logoColor=F4F1E9&amp;style=for-the-badge" alt="Modrinth" height="28"></a>
<a href="https://www.curseforge.com/minecraft/mc-mods/inventoryex"><img src="https://img.shields.io/badge/CurseForge-303030?logo=curseforge&amp;logoColor=F4F1E9&amp;style=for-the-badge" alt="CurseForge" height="28"></a>
<a href="https://github.com/BareMinimumStudios/invex"><img src="https://img.shields.io/badge/Source-242424?logo=github&amp;logoColor=F5F1E7&amp;style=for-the-badge" alt="GitHub source" height="28"></a>
<a href="https://github.com/BareMinimumStudios/invex/issues"><img src="https://img.shields.io/github/issues/BareMinimumStudios/invex?style=for-the-badge&amp;labelColor=242424&amp;color=525252" alt="Report an issue" height="28"></a>
<a href="https://github.com/BareMinimumStudios/invex/forks"><img src="https://img.shields.io/github/forks/BareMinimumStudios/invex?style=for-the-badge&amp;labelColor=242424&amp;color=525252" alt="Forks" height="28"></a>
<a href="https://github.com/BareMinimumStudios/invex/stargazers"><img src="https://img.shields.io/github/stars/BareMinimumStudios/invex?style=for-the-badge&amp;labelColor=242424&amp;color=525252" alt="Stars" height="28"></a>
</p>

<p align="center" style="text-align: center;"><strong>Fabric 1.20.1 / 1.21.1 / 26.3 · NeoForge 1.21.1 / 26.3 · Server-side</strong></p>

# Inventory EX

Inventory EX lets server staff inspect player inventories and Ender Chests in-game, even when the target is offline. Give moderators read-only access or let trusted staff edit items. Trinkets and Accessories slots are available when those mods are installed.

Install Inventory EX on the server using the build for your loader. Players can join with their usual clients.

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

## Authors and support

Maintained by **Bare Minimum Studios**. Authors: [naomieow](https://github.com/naomieow) and [pokesmells](https://github.com/pokesmells).

- [CurseForge](https://www.curseforge.com/minecraft/mc-mods/inventoryex)
- [Modrinth](https://modrinth.com/mod/inventoryex)
- [Source](https://github.com/BareMinimumStudios/invex)
- [Report an issue](https://github.com/BareMinimumStudios/invex/issues)
- [Discord](https://discord.gg/pcRw79hwey)

When reporting a problem, include your Minecraft and Inventory EX versions, the relevant command, your permissions setup, and whether the target was online or offline.

## License

Inventory EX is licensed under the **Bare Minimum License v1.1**. See the [license](https://github.com/BareMinimumStudios/invex/blob/main/LICENSE).

## Sponsor

<p align="center" style="text-align: center;">
<a href="https://bisecthosting.com/bareminimum"><img src="https://www.bisecthosting.com/partners/custom-banners/db76a74a-a111-4660-98b7-5a75c15a5951.png" alt="BisectHosting sponsor banner" width="1080"></a>
</p>

Use code **`bareminimum`** to get **25% off your first month**!
