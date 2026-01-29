## 2024-05-21 - NbtIo Stream Behavior
**Learning:** `NbtIo.readCompressed` closes the provided `InputStream`, which prevents `DigestInputStream` from being drained for full-file checksum verification if passed directly.
**Action:** Always wrap `DigestInputStream` in a close-shielding `FilterInputStream` when passing to `NbtIo` if you need to continue reading the underlying stream (e.g. for checksums).
