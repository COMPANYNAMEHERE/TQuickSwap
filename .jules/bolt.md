## 2024-05-22 - DualStore Streaming Optimization
**Learning:** `NbtIo.readCompressed` and `NbtIo.writeCompressed` handle GZIP internally but can be composed with `DigestInputStream`/`DigestOutputStream` to calculate checksums on the compressed stream without buffering the entire file in memory.
**Action:** Use streaming I/O with digest streams for all NBT file operations to reduce memory allocation from O(N) to O(1) buffer size.
