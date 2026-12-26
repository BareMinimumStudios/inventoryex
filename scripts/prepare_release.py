"""Build optionally, then verify and stage InventoryEX releases."""
import argparse
import hashlib
import os
from pathlib import Path
import shutil
import subprocess

from release_notes import extract_release, read_version
from verify_artifacts import verify_jar, verify_neoforge

ROOT = Path(__file__).resolve().parents[1]
JAVA = {"1.20.1": 17, "1.21.1": 21, "26.3": 25, "26.4": 25, "26.4.1": 25}


def build(targets, clean, offline):
    wrapper = ROOT / ("gradlew.bat" if os.name == "nt" else "gradlew")
    tasks = ["clean"] if clean else []
    tasks.extend(["build", "--console=plain"])
    if offline:
        tasks.append("--offline")
    legacy = [mc for mc in targets if JAVA[mc] < 25]
    if legacy:
        legacy_tasks = tasks.copy()
        if len(legacy) == 1:
            jars = {
                "1.20.1": ["1201IncludeJar"],
                "1.21.1": ["1211IncludeJar", "neoforge1211IncludeJar"],
            }
            index = legacy_tasks.index("build")
            legacy_tasks[index:index + 1] = jars[legacy[0]]
        subprocess.run([wrapper, *legacy_tasks], cwd=ROOT, check=True)
    modern_tasks = tasks.copy()
    for mc in targets:
        if JAVA[mc] == 25:
            subprocess.run([wrapper, "-p", "modern", f"-PminecraftTarget={mc}", *modern_tasks],
                           cwd=ROOT, check=True)
            # Modern targets share one output directory.
            modern_tasks = [task for task in modern_tasks if task != "clean"]


def stage(mc, version, notes):
    icon = (ROOT / "src/main/resources/assets/invex/icon.png").read_bytes()
    modern = JAVA[mc] == 25
    libs = (ROOT / "modern" if modern else ROOT) / "build/libs"
    prefix = f"invex-{version}-"
    fabric = libs / f"{prefix}{'fabric-' if modern else ''}{mc}.jar"
    verify_jar(fabric, version, mc, JAVA[mc], icon, "ModernFabric" if modern else "InvEx")
    jars = {"fabric": fabric}
    if mc != "1.20.1":
        jars["neoforge"] = libs / f"{prefix}neoforge-{mc}.jar"
        verify_neoforge(jars["neoforge"], version, icon)

    dest = ROOT / "build/release" / mc / version
    if dest.resolve() != dest:
        raise ValueError("Refusing to stage through a symlink or junction")
    if dest.exists():
        shutil.rmtree(dest)
    dest.mkdir(parents=True)
    for loader, jar in jars.items():
        shutil.copyfile(jar, dest / f"InventoryEX-{version}-{loader}-{mc}.jar")
    (dest / "RELEASE_NOTES.md").write_text(notes, encoding="utf-8", newline="\n")
    checksums = [f"{hashlib.sha256(p.read_bytes()).hexdigest()}  {p.name}\n"
                 for p in sorted(dest.iterdir())]
    (dest / "SHA256SUMS.txt").write_text("".join(checksums), encoding="ascii", newline="\n")
    print(f"Staged {dest}")


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--minecraft", choices=[*JAVA, "all"], default="all")
    parser.add_argument("--build", action="store_true")
    parser.add_argument("--clean", action="store_true")
    parser.add_argument("--offline", action="store_true")
    args = parser.parse_args()
    version = read_version(ROOT)
    notes = extract_release((ROOT / "CHANGELOG.md").read_text(encoding="utf-8"), version)
    targets = list(JAVA) if args.minecraft == "all" else [args.minecraft]
    if args.build:
        build(targets, args.clean, args.offline)
    for mc in targets:
        stage(mc, version, notes)


if __name__ == "__main__":
    main()
