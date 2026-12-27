#!/usr/bin/env python3
"""Buat ulang keystore debug stabil (PKCS12) tanpa membutuhkan Java/keytool.

Kenapa ada berkas ini: APK debug yang dibagikan lewat artefak CI harus punya
tanda tangan yang SAMA di setiap build, supaya bisa dipasang sebagai pembaruan
(lihat Iterasi 35 dan 43). Bila keystore dibuat acak oleh Gradle di setiap
runner, tanda tangan berubah dan pengguna harus mencopot APK lama.

Keystore debug BUKAN rahasia (Android memakai sandi "android" untuk semua
keystore debug bawaan). Keystore RILIS tetap tidak boleh masuk Git — itu diatur
oleh `.gitignore` (`*.jks`, `*.keystore`), sedangkan berkas ini memakai akhiran
`.p12` dan hanya untuk build debug.

Jalankan: python3 tools/make_debug_keystore.py
Hasil   : debug-keystore.p12 (alias `androiddebugkey`, sandi `android`)
Butuh   : `cryptography` (pip install cryptography)
"""
from __future__ import annotations

import datetime as dt
from pathlib import Path

from cryptography import x509
from cryptography.hazmat.primitives import hashes, serialization
from cryptography.hazmat.primitives.asymmetric import rsa
from cryptography.hazmat.primitives.serialization import pkcs12
from cryptography.x509.oid import NameOID

OUT = Path(__file__).resolve().parent.parent / "debug-keystore.p12"
ALIAS = "androiddebugkey"
PASSWORD = b"android"


def main() -> None:
    key = rsa.generate_private_key(public_exponent=65537, key_size=2048)
    name = x509.Name([
        x509.NameAttribute(NameOID.COMMON_NAME, "Android Debug"),
        x509.NameAttribute(NameOID.ORGANIZATION_NAME, "Android"),
        x509.NameAttribute(NameOID.COUNTRY_NAME, "US"),
    ])
    now = dt.datetime.now(dt.timezone.utc)
    cert = (
        x509.CertificateBuilder()
        .subject_name(name)
        .issuer_name(name)
        .public_key(key.public_key())
        .serial_number(x509.random_serial_number())
        .not_valid_before(now - dt.timedelta(days=1))
        .not_valid_after(now + dt.timedelta(days=365 * 30))
        .add_extension(x509.BasicConstraints(ca=True, path_length=None), critical=True)
        .sign(key, hashes.SHA256())
    )
    blob = pkcs12.serialize_key_and_certificates(
        name=ALIAS.encode(),
        key=key,
        cert=cert,
        cas=None,
        encryption_algorithm=serialization.BestAvailableEncryption(PASSWORD),
    )
    OUT.write_bytes(blob)
    print(f"Keystore debug ditulis: {OUT.name} ({len(blob)} byte)")
    print(f"  alias   : {ALIAS}")
    print(f"  sandi   : {PASSWORD.decode()} (store & key)")
    print(f"  sidik jari SHA-256: {cert.fingerprint(hashes.SHA256()).hex()}")


if __name__ == "__main__":
    main()
