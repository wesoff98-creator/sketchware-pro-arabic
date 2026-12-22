#!/usr/bin/env python3
"""Decrypt (or encrypt) a Sketchware project file: AES/CBC/PKCS5, key and IV both 'sketchwaresecure'."""
import sys
from cryptography.hazmat.primitives.ciphers import Cipher, algorithms, modes

KEY = b"sketchwaresecure"

def decrypt(data: bytes) -> bytes:
    c = Cipher(algorithms.AES(KEY), modes.CBC(KEY)).decryptor()
    out = c.update(data) + c.finalize()
    if out:
        pad = out[-1]
        if 0 < pad <= 16:
            out = out[:-pad]
    return out

def encrypt(data: bytes) -> bytes:
    pad = 16 - (len(data) % 16)
    data = data + bytes([pad]) * pad
    c = Cipher(algorithms.AES(KEY), modes.CBC(KEY)).encryptor()
    return c.update(data) + c.finalize()

if __name__ == "__main__":
    mode, path = sys.argv[1], sys.argv[2]
    raw = open(path, "rb").read()
    result = decrypt(raw) if mode == "d" else encrypt(raw)
    sys.stdout.buffer.write(result)
