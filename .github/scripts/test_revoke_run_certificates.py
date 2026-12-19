import base64
import sys
import unittest
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))

import revoke_run_certificates as revoker


def pem(der: bytes) -> str:
    body = base64.b64encode(der).decode("ascii")
    lines = [body[i:i + 64] for i in range(0, len(body), 64)]
    return "-----BEGIN CERTIFICATE-----\n" + "\n".join(lines) + "\n-----END CERTIFICATE-----\n"


def remote(item_id: str, der: bytes | None) -> dict:
    attributes = {"name": "Apple Development: Created via API"}
    if der is not None:
        attributes["certificateContent"] = base64.b64encode(der).decode("ascii")
    return {"id": item_id, "attributes": attributes}


RUN_CERTIFICATE = b"\x30\x82" + b"Apple Development: Created via API (ABCDE12345)" + bytes(range(100))
OTHER_CERTIFICATE = b"\x30\x82" + b"Apple Development: Jane Doe (ABCDE12345)" + bytes(range(100))


class RevokeRunCertificatesTest(unittest.TestCase):
    def test_signature_with_padded_and_short_parts_becomes_64_raw_bytes(self):
        r = b"\x80" + bytes(31)
        s = bytes(range(1, 31))
        der = b"\x30" + bytes([4 + 33 + 30]) + b"\x02\x21\x00" + r + b"\x02\x1e" + s
        self.assertEqual(revoker.der_signature_to_raw(der), r + b"\x00\x00" + s)

    def test_signature_that_is_not_a_sequence_is_refused(self):
        with self.assertRaises(ValueError):
            revoker.der_signature_to_raw(b"\x02\x01\x01")

    def test_wrapped_pem_blocks_decode_to_der(self):
        text = pem(RUN_CERTIFICATE) + pem(OTHER_CERTIFICATE)
        self.assertEqual(revoker.pem_certificates(text), [RUN_CERTIFICATE, OTHER_CERTIFICATE])

    def test_only_certificates_created_via_api_are_kept(self):
        text = pem(OTHER_CERTIFICATE) + pem(RUN_CERTIFICATE)
        self.assertEqual(revoker.run_certificates(text), [RUN_CERTIFICATE])

    def test_empty_keychain_output_has_no_certificates(self):
        self.assertEqual(revoker.run_certificates(""), [])

    def test_only_remote_certificates_with_the_same_content_match(self):
        items = [remote("other", OTHER_CERTIFICATE), remote("run", RUN_CERTIFICATE), remote("empty", None)]
        matches = revoker.matching_certificates(items, [RUN_CERTIFICATE])
        self.assertEqual([item["id"] for item in matches], ["run"])


if __name__ == "__main__":
    unittest.main()
