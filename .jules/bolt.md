## 2024-05-22 - NBT I/O Streaming & Checksums
**Learning:** `NbtIo.readCompressed` closes the underlying stream, which complicates calculating checksums of the *entire* file if you wrap the stream (like with `DigestInputStream`).
**Action:** Use a `CloseShieldInputStream` (or equivalent wrapper that ignores `close()`) when you need to read the rest of the stream after `NbtIo` finishes (e.g. for checksum verification of the file trailer/padding).
