# Building and publishing InventoryEX

## Build locally

Use Python 3.11+ and JDKs 17, 21 and 25. Run from the repository root.

```powershell
.\scripts\build.ps1 -Minecraft 1.21.1
.\scripts\build.ps1 -Minecraft all -Clean
```

```bash
MINECRAFT_TARGET=26.3 bash scripts/build.sh
MINECRAFT_TARGET=all bash scripts/build.sh clean
```

Both scripts default to 1.21.1. Use `-Offline` or `--offline` with a populated Gradle cache. A single version builds only its supported loader JARs. A clean legacy build clears the root build directory, including previously staged releases.

| Minecraft | Java | Loaders |
| --- | --- | --- |
| 1.20.1 | 17 | Fabric |
| 1.21.1 | 21 | Fabric, NeoForge |
| 26.3, 26.4, 26.4.1 | 25 | Fabric, NeoForge |

Check `build/release/<minecraft>/<version>/` for the JARs, `SHA256SUMS.txt` and `RELEASE_NOTES.md`. The notes come from the dated section matching the Gradle version in [CHANGELOG.md](CHANGELOG.md). Run `python scripts/prepare_release.py` to recheck and stage all nine existing JARs without rebuilding.

## Prepare or publish

Pushes, tags and pull requests verify all five Minecraft versions. Manual **Build and verify** runs default to 1.21.1 and also offer an `all` option. For a release, check the version and changelog on the intended branch and test the JARs on a server. Run **Actions > Prepare or publish** or use the authenticated GitHub CLI helper below. The helper dispatches the remote `main` branch, so local edits are excluded.

```powershell
.\scripts\publish.ps1 -Minecraft 1.21.1 -Target prepare
.\scripts\publish.ps1 -Minecraft 26.3 -Target modrinth -Loader fabric -Channel beta -Upload
.\scripts\publish.ps1 -Minecraft 1.21.1 -Target all -Channel release -Upload
```

- **Target** defaults to `prepare`, which builds only the selected Minecraft version without publishing. Choose `github`, `modrinth`, `curseforge` or `all` to publish. The helper requires `-Upload` for those choices.
- **Minecraft** selects one version per publishing run. Different versions can run in parallel. Only uploads for the same Minecraft version share a queue.
- **Loader** selects `fabric`, `neoforge` or `all` for storefronts. GitHub includes every supported loader for that Minecraft version.
- **Channel** defaults to `release`. Both `alpha` and `beta` create GitHub prereleases.

Storefront releases use names such as `1.3.0+26.4-fabric`. GitHub tags use `v1.3.0+26.4`. MC Publish checks the selected files after workflow checksum verification. If a run partially succeeds, retry only the missing destination and loader.

Configure repository secrets `MODRINTH_TOKEN` for project `g1ph7wAM` and `CURSEFORGE_TOKEN` for project `1584857`. GitHub Releases uses the workflow token with contents write access.

## Listing artwork and copy

Run `./docs/branding/render.ps1` in Windows PowerShell with Node.js and npm available. It draws the icon and title, exports the [icon](docs/assets/inventory-ex-icon.webp) and [banner](docs/assets/inventory-ex-banner.webp) as transparent WebP files, and creates the matching PNG for the mod loaders.

[Use the shared description](docs/MOD-PAGE.md) on Modrinth and CurseForge. Its banner URL points to the main branch. Publish the assets there before updating the listings. MC Publish uploads releases and notes. Update listing text and images manually.
