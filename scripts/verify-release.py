"""Validate MC Publish release files using only the Python standard library."""
import hashlib
import json
import tomllib
from pathlib import Path
import zipfile

from release_notes import extract_release, read_version


def require(condition, message):
    if not condition:
        raise ValueError(message)


def verify_jar(jar, version, minecraft, java, icon, entrypoint="InvEx"):
    with zipfile.ZipFile(jar) as archive:
        require(archive.testzip() is None, f"Corrupt archive: {jar}")
        metadata = json.loads(archive.read("fabric.mod.json"))
        for key, expected in (("id", "invex"), ("version", version), ("environment", "server")):
            require(metadata.get(key) == expected, f"{jar.name}: expected {key}={expected}")
        for key, expected in (("minecraft", ">=26.3 <26.3.1" if minecraft == "26.3" else f"~{minecraft}"), ("java", f">={java}")):
            require(metadata.get("depends", {}).get(key) == expected, f"{jar.name}: invalid {key} requirement")
        authors = {author if isinstance(author, str) else author["name"] for author in metadata.get("authors", [])}
        require({"pokesmells", "naomieow"} <= authors, f"{jar.name}: missing author credits")
        require(archive.read(metadata["icon"]) == icon, f"{jar.name}: stale bundled icon")
        libraries = metadata.get("jars", [])
        require(libraries, f"{jar.name}: no bundled libraries")
        for nested in libraries:
            require(nested["file"] in archive.namelist(), f"{jar.name}: missing {nested['file']}")
        require(any("sgui-" in item["file"] for item in libraries), f"{jar.name}: SGUI missing")
        require(any("fabric-permissions-api-" in item["file"] for item in libraries), f"{jar.name}: permissions API missing")
        entrypoint_class = archive.read(f"xyz/naomieow/invex/{entrypoint}.class")
        major = int.from_bytes(entrypoint_class[6:8], "big")
        require(major <= java + 44, f"{jar.name}: compiled for a newer Java than declared")
    print(f"Verified {jar.name} - SHA-256 {hashlib.sha256(jar.read_bytes()).hexdigest()}")


def verify_neoforge(jar, version, icon):
    with zipfile.ZipFile(jar) as archive:
        require(archive.testzip() is None, f"Corrupt archive: {jar}")
        meta = tomllib.loads(archive.read("META-INF/neoforge.mods.toml").decode("utf-8"))
        mod = next(entry for entry in meta["mods"] if entry["modId"] == "invex")
        require(mod["version"] == version, f"{jar.name}: invalid version")
        require(meta["modLoader"] == "kotlinforforge", f"{jar.name}: invalid language loader")
        require(archive.read("assets/invex/icon.png") == icon, f"{jar.name}: stale icon")
        require(archive.read("LICENSE"), f"{jar.name}: missing license")
        classes = archive.namelist()
        require("xyz/naomieow/invex/NeoInventoryEx.class" in classes, f"{jar.name}: missing entrypoint")
        require("fabric.mod.json" not in classes and
                "xyz/naomieow/invex/InvEx.class" not in classes, f"{jar.name}: contains Fabric entrypoint")
    print(f"Verified {jar.name} - SHA-256 {hashlib.sha256(jar.read_bytes()).hexdigest()}")


def main():
    root = Path(__file__).resolve().parents[1]
    version = read_version(root)
    extract_release((root / "CHANGELOG.md").read_text(encoding="utf-8"), version)
    icon = (root / "src/main/resources/assets/invex/icon.png").read_bytes()
    for minecraft, java in (("1.20.1", 17), ("1.21.1", 21)):
        jar = root / "build/libs" / f"invex-{version}-{minecraft}.jar"
        verify_jar(jar, version, minecraft, java, icon)
    verify_neoforge(root / "build/libs" / f"invex-{version}-neoforge-1.21.1.jar", version, icon)
    modern = root / "modern/build/libs"
    verify_jar(modern / f"invex-{version}-fabric-26.3.jar", version, "26.3", 25, icon, "ModernFabric")
    verify_neoforge(modern / f"invex-{version}-neoforge-26.3.jar", version, icon)


if __name__ == "__main__":
    main()
