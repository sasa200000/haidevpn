#!/usr/bin/env python3
"""Verify published Carbon APK checksums and Android signing certificate.

The certificate is pinned to the original Carbon key so a release accidentally
signed with a different key (including an uploader/test key) is reported.
This check does not attest that an APK was built from the published source.
"""

import argparse
import hashlib
from pathlib import Path
import re
import subprocess
import sys

# Extracted from the official v4.2.1 ARM64 APK; matches the historical
# certificate prefix documented in SECURITY.md. Key changes need explicit review.
SIGNER_SHA256 = "e2ffd12eb64cc3a23fc6fd0ed5880b91184097f40f28d92f51a992fb1ebb4ba7"
MANIFEST_NAMES = ("SHA256SUMS.txt", "SHA256SUMS-android.txt")
APK_NAME = re.compile(r"[A-Za-z0-9][A-Za-z0-9._+-]*\.apk", re.IGNORECASE)
# Older Android SDKs print "Signer #1"; newer apksigner versions also
# identify the verified signature scheme and, for v3, its SDK range.
# These formats come from Android's ApkSignerTool (studio-2026.3.2-alpha01):
# https://android.googlesource.com/platform/tools/apksig/+/refs/tags/studio-2026.3.2-alpha01/src/apksigner/java/com/android/apksigner/ApkSignerTool.java
CERT_MARKER = " certificate SHA-256 digest:"
SDK_RANGE = r"\(minSdkVersion=\d+(?: \(dev release=true\))?, maxSdkVersion=\d+\)"
CERT_LINE = re.compile(
    rf"(?P<label>Signer #\d+|Signer {SDK_RANGE}|V[12] Signer(?: #\d+)?:|V3\.[01] Signer:(?: {SDK_RANGE})?)"
    rf"{CERT_MARKER}[ \t]*(?P<digest>[0-9a-f]{{64}})[ \t]*",
    re.IGNORECASE,
)
SOURCE_STAMP_LINE = re.compile(
    rf"Source Stamp Signer:?{CERT_MARKER}[ \t]*[0-9a-f]{{64}}[ \t]*",
    re.IGNORECASE,
)


def parse_manifest(text):
    """Read GNU sha256sum files (text or binary marker), retaining APK entries."""
    entries = {}
    seen = set()
    for line in text.splitlines():
        if not line.strip():
            continue
        match = re.fullmatch(r"([0-9a-fA-F]{64}) [ *](.+)", line)
        if not match:
            raise ValueError(f"Malformed checksum entry: {line!r}")
        digest, name = match.groups()
        # Never interpret paths supplied by an online checksum manifest.
        if Path(name).name != name or "\\" in name or name in (".", ".."):
            raise ValueError(f"Unsafe name in checksum manifest: {name!r}")
        if name in seen:
            raise ValueError(f"Duplicate checksum entry: {name!r}")
        seen.add(name)
        if name.lower().endswith(".apk"):
            if not APK_NAME.fullmatch(name):
                raise ValueError(f"Unexpected APK name: {name!r}")
            entries[name] = digest.lower()
    return entries


def load_manifests(directory):
    entries = {}
    found = False
    for name in MANIFEST_NAMES:
        path = directory / name
        if not path.is_file():
            continue
        found = True
        for apk, digest in parse_manifest(path.read_text(encoding="utf-8")).items():
            if apk in entries and entries[apk] != digest:
                raise ValueError(f"Conflicting published checksums for {apk}")
            entries[apk] = digest
    if not found or not entries:
        raise ValueError("No APK checksums in SHA256SUMS.txt or SHA256SUMS-android.txt")
    return entries


def digest_file(path):
    digest = hashlib.sha256()
    with path.open("rb") as f:
        for chunk in iter(lambda: f.read(1024 * 1024), b""):
            digest.update(chunk)
    return digest.hexdigest()


def validate_file_set(directory, entries):
    actual = {p.name for p in directory.iterdir() if p.is_file() and p.suffix.lower() == ".apk"}
    expected = set(entries)
    if actual != expected:
        raise ValueError(f"APK set does not match the manifest; missing={sorted(expected - actual)}, unexpected={sorted(actual - expected)}")


def verify_digest(path, expected):
    digest = digest_file(path)
    if digest != expected:
        raise ValueError(f"SHA-256 mismatch: {path.name}")
    print(f"SHA-256 OK: {path.name} ({digest})")


def validate_signer_output(output):
    records = []
    for line in output.splitlines():
        # A source stamp authenticates distribution metadata, not the APK signer.
        if SOURCE_STAMP_LINE.fullmatch(line):
            continue
        if CERT_MARKER.lower() not in line.lower():
            continue
        match = CERT_LINE.fullmatch(line)
        if not match:
            # Do not log full apksigner stdout or certificate DNs. A short
            # sanitized digest label provides enough diagnostic information.
            label, _, value = line.lower().partition(CERT_MARKER.lower())
            label = re.sub(r"[^a-z0-9 #():=,._-]", "?", label)[:120]
            digest = value.strip()
            digest = digest if re.fullmatch(r"[0-9a-f]{64}", digest) else "<malformed>"
            raise ValueError(f"Unrecognized certificate digest format: label={label!r}, digest={digest}")
        records.append((match["label"], match["digest"].lower()))

    # Deliberately keep the existing one-signer policy. Key rotation and
    # multi-signer APKs require explicit review rather than silently accepting
    # an old pin alongside a new or unknown signer.
    if len(records) != 1 or records[0][1] != SIGNER_SHA256:
        raise ValueError(f"Expected exactly one pinned APK signing certificate; found {records!r}")
    label, fingerprint = records[0]
    number = re.search(r"#(\d+)", label)
    if number is not None and number.group(1) != "1":
        raise ValueError(f"Unexpected signer index in certificate output: {label!r}")
    print(f"Verified certificate fingerprint ({label}): {fingerprint}")


def verify_signature(path, apksigner):
    # apksigner verifies the APK's actual signatures, not just embedded cert bytes.
    proc = subprocess.run(
        [apksigner, "verify", "--print-certs", "--min-sdk-version", "24", str(path.resolve())],
        check=True,
        text=True,
        capture_output=True,
        timeout=120,
    )
    validate_signer_output(proc.stdout)
    print(f"Android signature and Carbon signer OK: {path.name}")


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("directory", type=Path, help="directory with every release APK and its checksum manifest")
    parser.add_argument("--apksigner", default="apksigner", help="Android SDK build-tools apksigner executable")
    args = parser.parse_args()
    try:
        entries = load_manifests(args.directory)
        validate_file_set(args.directory, entries)
        for name, digest in sorted(entries.items()):
            path = args.directory / name
            verify_digest(path, digest)
            verify_signature(path, args.apksigner)
    except (OSError, ValueError, subprocess.SubprocessError) as exc:
        print(f"Verification failed: {exc}", file=sys.stderr)
        return 1
    print(f"Verified {len(entries)} published APK(s); this is not a security audit or build-provenance attestation.")
    return 0


if __name__ == "__main__":
    sys.exit(main())
