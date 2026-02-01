## 2025-02-01 - NBT Streaming & Checksums
**Learning:** `NbtIo.readCompressed` closes the underlying stream and may not consume the entire file (e.g. GZIP footers), which breaks full-file checksum verification.
**Action:** Always use `CloseShieldInputStream` and manually drain the stream (`while(read()!=-1)`) after NBT parsing when calculating on-the-fly checksums.
