## 2024-05-21 - Streaming Checksums for NBT
**Learning:** `NbtIo` reads/writes compressed streams. To avoid loading large files into memory just for checksumming, `DigestInputStream`/`DigestOutputStream` can be wrapped around the file streams. This calculates the checksum of the *compressed* data on the fly.
**Action:** When handling large NBT files with checksums, always prefer streaming the digest calculation to minimize heap allocation.
