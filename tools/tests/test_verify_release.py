import hashlib
from pathlib import Path
import unittest
from unittest.mock import patch, Mock

from verify_release import (
    SIGNER_SHA256, parse_manifest, validate_signer_output, verify_signature,
    verify_digest, validate_file_set,
)


class ReleaseVerificationTests(unittest.TestCase):
    def test_hash_manifest_formats(self):
        digest = "a" * 64
        result = parse_manifest(f"{digest} *one.apk\n{digest}  two.apk\n{digest} *source.zip\n")
        self.assertEqual(result, {"one.apk": digest, "two.apk": digest})

    def test_malformed_manifest(self):
        with self.assertRaises(ValueError):
            parse_manifest("not a digest *app.apk")
        with self.assertRaises(ValueError):
            parse_manifest(f"{'a' * 64} *../app.apk")
        with self.assertRaises(ValueError):
            parse_manifest(f"{'a' * 64} *app.apk\n{'a' * 64} *app.apk")

    def test_pinned_cert_and_multiple_signers(self):
        line = f"Signer #1 certificate SHA-256 digest: {SIGNER_SHA256}\n"
        validate_signer_output(line + "Signer #1 certificate DN: CN=Android Debug\n")
        with self.assertRaises(ValueError):
            validate_signer_output(line + f"Signer #2 certificate SHA-256 digest: {SIGNER_SHA256}\n")
        with self.assertRaises(ValueError):
            validate_signer_output("Signer #1 certificate SHA-256 digest: " + "b" * 64)

    def test_android_newer_signer_formats(self):
        for label in (
            "Signer (minSdkVersion=24, maxSdkVersion=32)",
            "V2 Signer:",
            "V1 Signer:",
            "V2 Signer #1:",
            "V3.0 Signer:",
            "V3.0 Signer: (minSdkVersion=28, maxSdkVersion=2147483647)",
            "V3.1 Signer: (minSdkVersion=33 (dev release=true), maxSdkVersion=2147483647)",
        ):
            with self.subTest(label=label):
                validate_signer_output(f"{label} certificate SHA-256 digest: {SIGNER_SHA256}\n")

    def test_does_not_accept_stamp_or_public_key_digest(self):
        stamp = f"Source Stamp Signer: certificate SHA-256 digest: {SIGNER_SHA256}\n"
        key = f"V3.0 Signer: public key SHA-256 digest: {SIGNER_SHA256}\n"
        with self.assertRaises(ValueError):
            validate_signer_output(stamp + key)
        valid = f"V3.0 Signer: certificate SHA-256 digest: {SIGNER_SHA256}\n"
        validate_signer_output(valid + stamp + key)
        with self.assertRaises(ValueError):
            validate_signer_output(valid + f"V3.1 Signer: certificate SHA-256 digest: {'b' * 64}\n")
        with self.assertRaises(ValueError):
            validate_signer_output(valid + f"V3.2 Hybrid Classical Signer: certificate SHA-256 digest: {'b' * 64}\n")
        with self.assertRaises(ValueError):
            validate_signer_output(f"V2 Signer #2: certificate SHA-256 digest: {SIGNER_SHA256}\n")
        with self.assertRaises(ValueError):
            validate_signer_output(valid + f"V3.0 Signer: certificate SHA-256 digest: {SIGNER_SHA256}\n")

    def test_invalid_fingerprint_fails_closed(self):
        for fingerprint in ("a" * 64, "a" * 63, SIGNER_SHA256 + "a"):
            with self.subTest(fingerprint=fingerprint):
                with self.assertRaises(ValueError):
                    validate_signer_output(f"V2 Signer: certificate SHA-256 digest: {fingerprint}\n")

    @patch("verify_release.subprocess.run")
    def test_signature_calls_verifier(self, run):
        run.return_value = Mock(stdout=f"Signer #1 certificate SHA-256 digest: {SIGNER_SHA256}\n")
        verify_signature(Path("app.apk"), "apksigner")
        args, kwargs = run.call_args
        self.assertEqual(args[0][:5], ["apksigner", "verify", "--print-certs", "--min-sdk-version", "24"])
        self.assertTrue(kwargs["check"])

    @patch("verify_release.digest_file", return_value="b" * 64)
    def test_signature_not_used_to_hide_checksum_failure(self, _):
        with self.assertRaises(ValueError):
            verify_digest(Path("app.apk"), "a" * 64)

    def test_missing_or_unexpected_apks_fail(self):
        directory = Mock()
        item = Mock()
        item.name, item.suffix = "some.apk", ".apk"
        item.is_file.return_value = True
        directory.iterdir.return_value = [item]
        with self.assertRaises(ValueError):
            validate_file_set(directory, {"other.apk": "a" * 64})
        validate_file_set(directory, {"some.apk": "a" * 64})


if __name__ == "__main__":
    unittest.main()
