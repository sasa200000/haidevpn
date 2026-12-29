#!/usr/bin/env python3
"""Fail when a built APK does not carry Carbon's own engines.

The built-in servers run libaether.so (Aether/Turbo/Gool/QUIC/WireGuard),
libxray.so (Serverless, SNI Spoof, DNS) and, on 64-bit ARM, liblantern.so
(Lantern and its countries). When one of them is absent the server list still
looks fine and only the connect fails, so a build that lost them has to be an
error rather than something found out on a phone.

    python3 tools/check-engines.py app/build/outputs/apk/debug/*.apk

x86 is skipped on purpose: upstream publishes no x86 engine APK and the ABI
splits never emit an x86 output either.
"""

import sys
import zipfile

# The ABIs the ABI splits emit; anything else in an APK (x86 in the universal
# one) carries no engine by design.
SPLIT_ABIS = ("arm64-v8a", "armeabi-v7a", "x86_64")
EVERY_ABI = ("libaether.so", "libxray.so")
ARM64_ONLY = ("liblantern.so",)


def missing_engines(apk):
    """Engine files [apk] lacks, as "abi/lib.so" strings."""
    with zipfile.ZipFile(apk) as z:
        names = set(z.namelist())
    abis = sorted({n.split("/")[1] for n in names if n.startswith("lib/")})
    missing = []
    for abi in abis:
        if abi not in SPLIT_ABIS:
            continue
        wanted = list(EVERY_ABI)
        if abi == "arm64-v8a":
            wanted += list(ARM64_ONLY)
        missing += [f"{abi}/{lib}" for lib in wanted if f"lib/{abi}/{lib}" not in names]
    return missing


def main(argv):
    if len(argv) < 2:
        print(__doc__.splitlines()[0], file=sys.stderr)
        return 2
    failed = False
    for apk in argv[1:]:
        missing = missing_engines(apk)
        if missing:
            failed = True
            print(f"::error::{apk} is missing {', '.join(missing)}; those built-in servers cannot connect")
        else:
            print(f"{apk}: every engine it should carry is in place")
    return 1 if failed else 0


if __name__ == "__main__":
    sys.exit(main(sys.argv))
