"""Inspect the actual APK file and enforce an ARM64 release size budget."""
import argparse
from collections import defaultdict
import hashlib
from pathlib import Path
import zipfile


def category(name):
    if name.startswith("lib/"):
        if name.endswith("/libflutter.so"):
            return "Flutter engine"
        if name.endswith("/libapp.so"):
            return "Dart AOT application"
        return "Other native libraries"
    if name.startswith("assets/flutter_assets/"):
        if name.startswith("assets/flutter_assets/packages/"):
            return "Flutter package assets"
        return "Flutter app assets"
    if name.startswith("assets/"):
        return "Other assets"
    if name.startswith("classes") and name.endswith(".dex"):
        return "Android DEX"
    if name.startswith("res/") or name == "resources.arsc":
        return "Android resources"
    return "Manifest / metadata / other"


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("apk", type=Path)
    parser.add_argument("--max-bytes", type=int, required=True)
    args = parser.parse_args()
    total = args.apk.stat().st_size
    groups = defaultdict(lambda: [0, 0])
    with zipfile.ZipFile(args.apk) as archive:
        entries = [entry for entry in archive.infolist() if not entry.is_dir()]
        abis = {entry.filename.split("/")[1] for entry in entries
                if entry.filename.startswith("lib/") and entry.filename.endswith(".so")}
        names = {entry.filename for entry in entries}
        for entry in entries:
            sizes = groups[category(entry.filename)]
            sizes[0] += entry.compress_size
            sizes[1] += entry.file_size
    failures = []
    if abis != {"arm64-v8a"}:
        failures.append("Expected exactly arm64-v8a native libraries")
    for library in ("libflutter.so", "libapp.so"):
        if f"lib/arm64-v8a/{library}" not in names:
            failures.append(f"Missing ARM64 {library}")
    if "assets/flutter_assets/kernel_blob.bin" in names:
        failures.append("Unexpected debug/JIT kernel blob")
    if total > args.max_bytes:
        failures.append("APK exceeds size budget")
    print("# APK size report")
    print(f"- APK: {args.apk.name}")
    print(f"- APK file size: {total:,} bytes ({total / 1_000_000:.2f} MB; {total / 2**20:.2f} MiB)")
    print(f"- Budget: {args.max_bytes:,} bytes")
    print(f"- Native ABIs: {', '.join(sorted(abis)) or 'none'}")
    print(f"- SHA-256: {hashlib.sha256(args.apk.read_bytes()).hexdigest()}")
    print(f"- Result: {'FAIL — ' + '; '.join(failures) if failures else 'PASS'}")
    print("\n| Category | Compressed bytes | Uncompressed bytes |")
    print("|---|---:|---:|")
    for name, (compressed, uncompressed) in sorted(groups.items(), key=lambda item: -item[1][0]):
        print(f"| {name} | {compressed:,} | {uncompressed:,} |")
    print(f"| ZIP headers, padding, signing and other overhead | {total - sum(entry.compress_size for entry in entries):,} | — |")
    print("\n## Largest APK entries (compressed bytes)")
    print("| APK entry | Compressed bytes | Uncompressed bytes |")
    print("|---|---:|---:|")
    for entry in sorted(entries, key=lambda e: -e.compress_size)[:20]:
        print(f"| {entry.filename} | {entry.compress_size:,} | {entry.file_size:,} |")
    print("\nCompressed entry sizes account for archive payload; the APK file itself also contains alignment/signing overhead. Installed app size and GitHub artifact ZIP size are separate measurements.")
    return int(bool(failures))


if __name__ == "__main__":
    raise SystemExit(main())
