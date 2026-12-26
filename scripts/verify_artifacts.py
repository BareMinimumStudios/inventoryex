"""Validate MC Publish release files using only the Python standard library."""
import hashlib
import json
import tomllib
from pathlib import Path
import zipfile


def require(condition, message):
    if not condition:
        raise ValueError(message)


def verify_contents(archive, jar):
    for helper in ("InspectionKt", "InspectionCommandsKt"):
        require(f"xyz/naomieow/invex/{helper}.class" in archive.namelist(), f"{jar.name}: missing {helper}")
    require(archive.testzip() is None, f"Corrupt archive: {jar}")
    if "-26.4" in jar.name:
        adapter = "CuriosKt" if "neoforge" in jar.name else "TrinketsKt"
        require(f"xyz/naomieow/invex/{adapter}.class" in archive.namelist(), f"{jar.name}: missing {adapter}")


def verify_jar(jar, version, minecraft, java, icon, entrypoint="InvEx"):
    with zipfile.ZipFile(jar) as archive:
        verify_contents(archive, jar)
        metadata = json.loads(archive.read("fabric.mod.json"))
        for key, expected in (("id", "invex"), ("version", version), ("environment", "server")):
            require(metadata.get(key) == expected, f"{jar.name}: expected {key}={expected}")
        upper = "26.4.2" if minecraft == "26.4.1" else f"{minecraft}.1"
        game_range = f">={minecraft} <{upper}" if java == 25 else f"~{minecraft}"
        for key, expected in (("minecraft", game_range), ("java", f">={java}")):
            require(metadata.get("depends", {}).get(key) == expected, f"{jar.name}: invalid {key} requirement")
        authors = {author if isinstance(author, str) else author["name"] for author in metadata.get("authors", [])}
        require({"pokesmells", "naomieow"} <= authors, f"{jar.name}: missing author credits")
        require(archive.read(metadata["icon"]) == icon, f"{jar.name}: stale bundled icon")
        libraries = metadata.get("jars", [])
        require(libraries, f"{jar.name}: no bundled libraries")
        for nested in libraries:
            require(nested["file"] in archive.namelist(), f"{jar.name}: missing {nested['file']}")
        require(any("sgui-" in item["file"] for item in libraries), f"{jar.name}: SGUI missing")
        bundled = any("fabric-permissions-api-" in item["file"] for item in libraries)
        require(bundled == (minecraft not in ("26.4", "26.4.1")), f"{jar.name}: incorrect permissions library")
        entrypoint_class = archive.read(f"xyz/naomieow/invex/{entrypoint}.class")
        major = int.from_bytes(entrypoint_class[6:8], "big")
        require(major <= java + 44, f"{jar.name}: compiled for a newer Java than declared")
    print(f"Verified {jar.name} - SHA-256 {hashlib.sha256(jar.read_bytes()).hexdigest()}")


def verify_neoforge(jar, version, icon):
    with zipfile.ZipFile(jar) as archive:
        verify_contents(archive, jar)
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
