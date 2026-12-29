<p align="center" style="text-align: center;">
<img src="https://raw.githubusercontent.com/BareMinimumStudios/inventoryex/HEAD/docs/assets/inventory-ex-banner.webp" alt="InventoryEx" width="100%">
</p>

<div align="center" style="display: block; width: 100%; text-align: center;">
<a style="display: inline-block; float: none;" href="https://modrinth.com/mod/inventoryex"><img src="https://img.shields.io/badge/Modrinth-191917?logo=modrinth&amp;logoColor=FAF6F0&amp;style=for-the-badge" alt="Modrinth" height="30"></a>
<a style="display: inline-block; float: none;" href="https://www.curseforge.com/minecraft/mc-mods/inventoryex"><img src="https://img.shields.io/badge/CurseForge-272624?logo=curseforge&amp;logoColor=F1EDE6&amp;style=for-the-badge" alt="CurseForge" height="30"></a>
<a style="display: inline-block; float: none;" href="https://github.com/BareMinimumStudios/inventoryex#give-staff-access"><img src="https://img.shields.io/badge/Guide-191917?style=for-the-badge" alt="Guide" height="30"></a>
<a style="display: inline-block; float: none;" href="https://github.com/BareMinimumStudios/inventoryex"><img src="https://img.shields.io/badge/Source-191917?logo=github&amp;logoColor=FAF6F0&amp;style=for-the-badge" alt="GitHub source" height="30"></a>
</div>

<div align="center" style="display: block; width: 100%; text-align: center;">
<a style="display: inline-block; float: none;" href="https://github.com/BareMinimumStudios/inventoryex/issues"><img src="https://img.shields.io/github/issues/BareMinimumStudios/inventoryex?style=for-the-badge&amp;labelColor=191917&amp;color=F1EDE6" alt="Report an issue" height="30"></a>
<a style="display: inline-block; float: none;" href="https://github.com/BareMinimumStudios/inventoryex/forks"><img src="https://img.shields.io/github/forks/BareMinimumStudios/inventoryex?style=for-the-badge&amp;labelColor=191917&amp;color=F1EDE6" alt="Forks" height="30"></a>
<a style="display: inline-block; float: none;" href="https://github.com/BareMinimumStudios/inventoryex/stargazers"><img src="https://img.shields.io/github/stars/BareMinimumStudios/inventoryex?style=for-the-badge&amp;labelColor=191917&amp;color=F1EDE6" alt="Stars" height="30"></a>
</div>

<p align="center" style="text-align: center;"><strong>1.20.1 · Fabric<br>1.21.1, 26.3, 26.4 and 26.4.1 · Fabric + NeoForge</strong></p>

**InventoryEX** lets server staff check a player's inventory and Ender Chest even after they log out. If Alex logged out with the team's pickaxe, use `/invsee Alex` to find it. Staff with edit access can move it back.

## Check a player

Run these commands in-game. Replace `Alex` with the player's name.

- **Inventory** — `/invsee Alex` shows the main inventory, hotbar, armor and offhand.
- **Ender Chest** — `/endsee Alex` opens the player's Ender Chest.
- **Trinkets** — `/trinketsee Alex` works with Trinkets Updated on Fabric 26.4 and 26.4.1, or Trinkets on Fabric 1.20.1 and 1.21.1.
- **Curios** — `/curiosee Alex` works with Curios on NeoForge 26.4 and 26.4.1.
- **Accessories** — `/accsee Alex` works with Accessories on Fabric 1.20.1 and 1.21.1.

If another mod uses the same shortcut, try `/invex invsee Alex` or `/invex endsee Alex`. With NeoEssentials installed, use the longer inventory command.

**Offline players** need saved data in this world. Only one person can inspect an offline player at a time. Edits save as slots change, and the session ends when the player joins. If a name is missing from autocomplete, type it in full.

**Equipment** commands appear only with the matching mod installed. On 26.4 and 26.4.1, use ordinary clicks to move equipment. These menus support up to 54 regular slots. Older Fabric equipment menus support 45 slots. The Accessories compatibility layer hides duplicate Trinkets access.

## Install

Install InventoryEX on the **server only**. Players don't need InventoryEX. Optional equipment mods may have their own client requirements.

- **Minecraft 1.20.1** uses Java 17 and Fabric.
- **Minecraft 1.21.1** uses Java 21 and Fabric or NeoForge.
- **Minecraft 26.3, 26.4 and 26.4.1** use Java 25 and Fabric or NeoForge.

Choose the file for your exact game version and loader. Put it in the server's `mods` folder with **Fabric API and Fabric Language Kotlin** on Fabric, or **Kotlin for Forge** on NeoForge. Restart the server.

## Give staff access

By default, operator level 2 can view inventories and level 3 can edit them. Operators can be inspected too. Grant the first permission to view a menu and both permissions to edit it.

- **Inventory** — `invex.invsee.command` and `invex.invsee.modify`
- **Ender Chest** — `invex.endsee.command` and `invex.endsee.modify`
- **Trinkets** — `invex.trinketsee.command` and `invex.trinketsee.modify`
- **Curios** — `invex.curiosee.command` and `invex.curiosee.modify`
- **Accessories** — `invex.accsee.command` and `invex.accsee.modify`

With **LuckPerms**, give an existing moderator group read-only inventory access and let admins make changes. Replace the group names with yours.

- `/lp group moderator permission set invex.invsee.command true`
- `/lp group moderator permission set invex.invsee.modify false`
- `/lp group admin permission set invex.invsee.command true`
- `/lp group admin permission set invex.invsee.modify true`

To protect a player, give them `invex.immune.modify` to block edits or `invex.immune.view` to block inspection. Both are off by default. A wildcard such as `invex.*` can grant immunity too.

## Support

By [pokesmells](https://github.com/pokesmells) and [naomieow](https://github.com/naomieow) at Bare Minimum Studios. [Report an issue](https://github.com/BareMinimumStudios/inventoryex/issues) with your game version, loader, command and whether the player was online.

[Bare Minimum License v1.1](https://github.com/BareMinimumStudios/inventoryex/blob/main/LICENSE)

## Sponsor

<p align="center" style="text-align: center;">
<a href="https://bisecthosting.com/bareminimum"><img src="https://www.bisecthosting.com/partners/custom-banners/db76a74a-a111-4660-98b7-5a75c15a5951.png" alt="BisectHosting sponsor banner" width="100%"></a>
</p>

<p align="center" style="text-align: center;">Use code <strong><code>bareminimum</code></strong> to get <strong>25% off your first month</strong>!</p>
