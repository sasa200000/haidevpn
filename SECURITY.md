# Security

Found a way to see someone's traffic, get at their keys, or make Carbon run something it should not?

Please **do not open a public issue**. Use [Report a vulnerability](https://github.com/sinamp00/Carbon/security/advisories/new), which only the maintainer can read. Say which version, which phone and Android version, and the steps. English and Persian are both fine.

Only the [latest release](https://github.com/sinamp00/Carbon/releases/latest) gets fixes.

## Checking a download

Download only from the [official GitHub releases](https://github.com/sinamp00/Carbon/releases). Releases include a SHA-256 manifest (`SHA256SUMS.txt` or `SHA256SUMS-android.txt`). Compare the APK's SHA-256 with the entry for its exact filename.

The expected **original Carbon APK signing certificate** SHA-256 (hex, without separators) is:

```text
e2ffd12eb64cc3a23fc6fd0ed5880b91184097f40f28d92f51a992fb1ebb4ba7
```

This full fingerprint was extracted from the official v4.2.1 ARM64 APK whose bytes matched the published SHA-256. It is the existing update-compatible certificate, **not** a new signing key. Android refuses updates with an incompatible signature. For the APK itself, use Android SDK Build Tools:

```sh
sha256sum carbon-VERSION-arm64-v8a-release.apk
apksigner verify --print-certs --min-sdk-version 24 carbon-VERSION-arm64-v8a-release.apk
```

With every APK and the checksum manifest downloaded into one directory, you can run the included verifier:

```sh
python3 tools/verify_release.py /path/to/downloads --apksigner /path/to/apksigner
```

The **Verify published Android releases** GitHub Actions workflow runs on new releases and can also be started manually for a published tag. It verifies all downloaded APK hashes, APK signatures and the original signing certificate; it does not build or publish APKs. Published binaries signed using another key are not accepted by this check.

## Build supply chain

- The Gradle Wrapper distribution SHA-256 is pinned to the official Gradle release checksum. The **Supply-chain checks** workflow validates the checked-in wrapper JAR against Gradle's official fingerprints and tests the APK verifier without building the app.
- Core engine versions are listed in [tools/cores.txt](tools/cores.txt); the existing build script checks native downloads against their upstream checksum manifests. Such manifests are publisher-provided, not an independent audit.
- Native dependencies and reproducibility remain areas for more work. These checks do **not** establish that the released APK is reproducible from source, that dependencies are vulnerability-free, or that Carbon has undergone an independent security audit.

<div dir="rtl">

**فارسی:** مشکل امنیتی را عمومی ننویسید. از [این صفحهٔ خصوصی](https://github.com/sinamp00/Carbon/security/advisories/new) بفرستید که فقط سازنده می‌بیند.

</div>
