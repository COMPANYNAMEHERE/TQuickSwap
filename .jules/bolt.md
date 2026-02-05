## 2024-05-22 - [Optimizing NBT I/O with Streaming]
**Learning:** `NbtIo.readCompressed` closes the underlying stream, which complicates calculating a checksum on the full file content (including trailing bytes). A `CloseShieldInputStream` (or `FilterInputStream` ignoring close) is required to keep the stream open for draining.
**Action:** When combining streaming parsing with full-file checksums, always shield the stream from the parser's close signal and manually drain the remaining bytes.
