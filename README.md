<p align="center" style="text-align: center;">
<img src="docs/assets/inventory-ex-banner.webp" alt="InventoryEX" width="1080">
</p>

<p align="center" style="text-align: center;">
<a href="https://modrinth.com/mod/inventoryex"><img src="https://img.shields.io/badge/Modrinth-202020?logo=modrinth&amp;logoColor=F4F1E9&amp;style=for-the-badge" alt="Modrinth" height="28"></a>
<a href="https://www.curseforge.com/minecraft/mc-mods/inventoryex"><img src="https://img.shields.io/badge/CurseForge-303030?logo=curseforge&amp;logoColor=F4F1E9&amp;style=for-the-badge" alt="CurseForge" height="28"></a>
<a href="https://github.com/BareMinimumStudios/inventoryex"><img src="https://img.shields.io/badge/Source-242424?logo=github&amp;logoColor=F5F1E7&amp;style=for-the-badge" alt="GitHub source" height="28"></a>
<a href="https://github.com/BareMinimumStudios/inventoryex/issues"><img src="https://img.shields.io/github/issues/BareMinimumStudios/inventoryex?style=for-the-badge&amp;labelColor=242424&amp;color=525252" alt="Report an issue" height="28"></a>
<a href="https://github.com/BareMinimumStudios/inventoryex/forks"><img src="https://img.shields.io/github/forks/BareMinimumStudios/inventoryex?style=for-the-badge&amp;labelColor=242424&amp;color=525252" alt="Forks" height="28"></a>
<a href="https://github.com/BareMinimumStudios/inventoryex/stargazers"><img src="https://img.shields.io/github/stars/BareMinimumStudios/inventoryex?style=for-the-badge&amp;labelColor=242424&amp;color=525252" alt="Stars" height="28"></a>
</p>

<p align="center" style="text-align: center;"><strong>Server-side | Fabric + NeoForge | Minecraft 1.20.1, 1.21.1, 26.3, 26.4 and 26.4.1</strong></p>

# InventoryEX

A player logged out with the team’s pickaxe? Run `/invsee Alex` to check their inventory or `/endsee Alex` to look in their Ender Chest. You can look without moving anything, or give trusted staff permission to put the pickaxe back.

Install InventoryEX on the **server only**. Players do not need InventoryEX. Optional equipment mods may have their own client requirements.

## Pick your file

| Minecraft | Java | Loader |
| --- | --- | --- |
| 1.20.1 | 17 | Fabric |
| 1.21.1 | 21 | Fabric or NeoForge |
| 26.3 | 25 | Fabric or NeoForge |
| 26.4 and 26.4.1 | 25 | Fabric or NeoForge |

Choose the file for your exact game version and loader. Put it in the server’s `mods` folder with **Fabric API and Fabric Language Kotlin** on Fabric, or **Kotlin for Forge** on NeoForge. Restart the server.

## Check a player

| Command | What you see |
| --- | --- |
| `/invsee Alex` | Inventory, hotbar, armor and offhand |
| `/endsee Alex` | Ender Chest |
| `/trinketsee Alex` | Trinkets Updated on Fabric 26.4 or 26.4.1, or Trinkets on Fabric 1.20.1 or 1.21.1 |
| `/curiosee Alex` | Curios on NeoForge 26.4 or 26.4.1 |
| `/accsee Alex` | Accessories on Fabric 1.20.1 or 1.21.1 |

Run these commands in-game. If another mod uses the same shortcut, try `/invex invsee Alex` or `/invex endsee Alex`. With NeoEssentials installed, use the longer inventory command.

**Offline players** need saved data in this world. Only one person can inspect an offline player at a time. Edits save as slots change, and the session ends when the player joins. If a name is missing from autocomplete, type it in full.

**Equipment** commands appear only with the matching mod installed. On 26.4 and 26.4.1, use ordinary clicks to move equipment. These menus support up to 54 regular slots. Older Fabric equipment menus support 45 slots. The Accessories compatibility layer hides duplicate Trinkets access.

## Give staff access

By default, operator level 2 can look and level 3 can edit. Operators can be inspected too. To edit an inventory, grant both permissions in its row.

| Menu | View | Edit |
| --- | --- | --- |
| Inventory | `invex.invsee.command` | `invex.invsee.modify` |
| Ender Chest | `invex.endsee.command` | `invex.endsee.modify` |
| Trinkets | `invex.trinketsee.command` | `invex.trinketsee.modify` |
| Curios | `invex.curiosee.command` | `invex.curiosee.modify` |
| Accessories | `invex.accsee.command` | `invex.accsee.modify` |

With **LuckPerms**, give an existing moderator group read-only inventory access and let admins make changes. Replace the group names with yours.

```text
/lp group moderator permission set invex.invsee.command true
/lp group moderator permission set invex.invsee.modify false
/lp group admin permission set invex.invsee.command true
/lp group admin permission set invex.invsee.modify true
```

To protect a player, give them `invex.immune.modify` to block edits or `invex.immune.view` to block inspection. Both are off by default. A wildcard such as `invex.*` can grant immunity too.

## Build locally

Use Python 3.11+ and JDKs 17, 21 and 25. Set `JDK17`, `JDK21` and `JDK25` if Gradle cannot find them.

```powershell
.\scripts\build.ps1 -Minecraft all
```

```bash
MINECRAFT_TARGET=all bash scripts/build.sh
```

Find verified JARs, checksums and release notes in `build/release/<minecraft>/<version>/`. See the [release guide](PUBLISHING.md) and [shared mod page](docs/MOD-PAGE.md).

## Support

By [pokesmells](https://github.com/pokesmells) and [naomieow](https://github.com/naomieow) at Bare Minimum Studios. [Report an issue](https://github.com/BareMinimumStudios/inventoryex/issues) with your game version, loader, command and whether the player was online.

[Bare Minimum License v1.1](https://github.com/BareMinimumStudios/inventoryex/blob/main/LICENSE)

## Sponsor

<p align="center" style="text-align: center;">
<a href="https://bisecthosting.com/bareminimum"><img src="https://www.bisecthosting.com/partners/custom-banners/db76a74a-a111-4660-98b7-5a75c15a5951.png" alt="BisectHosting sponsor banner" width="1080"></a>
</p>

Use code **`bareminimum`** to get **25% off your first month**!
