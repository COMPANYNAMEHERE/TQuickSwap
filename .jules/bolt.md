## 2025-10-21 - [Stream NBT I/O]
**Learning:** `NbtIo.readCompressed` closes the underlying stream, preventing full-file checksums on the raw stream unless shielded. Also, GZIP streams may stop reading before the file ends (footer), requiring manual draining of the raw stream to match file-based checksums.
**Action:** Always wrap streams in `CloseShieldInputStream` when passing to libraries that auto-close, and explicitly drain `DigestInputStream` if full-file hashing is required.
