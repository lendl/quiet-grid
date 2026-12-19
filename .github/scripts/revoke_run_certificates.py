import base64
import json
import os
import subprocess
import sys
import time
import urllib.error
import urllib.request

API = "https://api.appstoreconnect.apple.com/v1"
CERTIFICATE_NAME = "Apple Development: Created via API"


def b64url(data: bytes) -> str:
    return base64.urlsafe_b64encode(data).rstrip(b"=").decode("ascii")


def der_signature_to_raw(der: bytes) -> bytes:
    if der[0] != 0x30 or der[1] & 0x80:
        raise ValueError("signature is not a short DER sequence")
    index = 2
    parts = []
    for _ in range(2):
        if der[index] != 0x02:
            raise ValueError("signature part is not a DER integer")
        length = der[index + 1]
        value = der[index + 2:index + 2 + length].lstrip(b"\x00")
        if len(value) > 32:
            raise ValueError("signature part is longer than 32 bytes")
        parts.append(value.rjust(32, b"\x00"))
        index += 2 + length
    return b"".join(parts)


def pem_certificates(text: str) -> list[bytes]:
    certificates = []
    for block in text.split("-----BEGIN CERTIFICATE-----")[1:]:
        body = block.split("-----END CERTIFICATE-----")[0]
        certificates.append(base64.b64decode("".join(body.split())))
    return certificates


def run_certificates(pem_text: str) -> list[bytes]:
    return [der for der in pem_certificates(pem_text) if CERTIFICATE_NAME.encode("utf-8") in der]


def matching_certificates(remote: list[dict], local: list[bytes]) -> list[dict]:
    wanted = set(local)
    matches = []
    for item in remote:
        content = item.get("attributes", {}).get("certificateContent")
        if content and base64.b64decode(content) in wanted:
            matches.append(item)
    return matches


def token(key_id: str, issuer_id: str, key_path: str) -> str:
    header = b64url(json.dumps({"alg": "ES256", "kid": key_id, "typ": "JWT"}).encode("utf-8"))
    now = int(time.time())
    claims = {"iss": issuer_id, "iat": now, "exp": now + 600, "aud": "appstoreconnect-v1"}
    payload = b64url(json.dumps(claims).encode("utf-8"))
    signing_input = f"{header}.{payload}".encode("ascii")
    der = subprocess.run(
        ["openssl", "dgst", "-sha256", "-sign", key_path],
        input=signing_input,
        capture_output=True,
        check=True,
    ).stdout
    return f"{header}.{payload}.{b64url(der_signature_to_raw(der))}"


def request(method: str, url: str, bearer: str) -> dict | None:
    call = urllib.request.Request(url, method=method, headers={"Authorization": f"Bearer {bearer}"})
    with urllib.request.urlopen(call, timeout=60) as response:
        body = response.read()
    return json.loads(body) if body else None


def remote_certificates(bearer: str) -> list[dict]:
    items = []
    url = f"{API}/certificates?limit=200"
    while url:
        page = request("GET", url, bearer)
        items.extend(page.get("data", []))
        url = page.get("links", {}).get("next")
    return items


def keychain_pem() -> str:
    result = subprocess.run(
        ["security", "find-certificate", "-a", "-p"],
        capture_output=True,
        text=True,
    )
    return result.stdout if result.returncode == 0 else ""


def main() -> int:
    local = run_certificates(keychain_pem())
    if not local:
        print(f"no '{CERTIFICATE_NAME}' certificate in the keychain, nothing to revoke")
        return 0
    try:
        bearer = token(
            os.environ["APP_STORE_CONNECT_KEY_ID"],
            os.environ["APP_STORE_CONNECT_ISSUER_ID"],
            os.environ["ASC_KEY_PATH"],
        )
        matches = matching_certificates(remote_certificates(bearer), local)
        if not matches:
            print(f"::warning::{len(local)} certificate(s) in the keychain, none found in the developer account")
            return 1
        for item in matches:
            attributes = item["attributes"]
            request("DELETE", f"{API}/certificates/{item['id']}", bearer)
            print(f"revoked {attributes.get('name')} serial {attributes.get('serialNumber')}")
    except urllib.error.HTTPError as error:
        print(f"::warning::App Store Connect answered {error.code}: {error.read().decode('utf-8', 'replace')}")
        return 1
    return 0


if __name__ == "__main__":
    sys.exit(main())
