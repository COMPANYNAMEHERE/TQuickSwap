## 2024-05-24 - Streaming NBT I/O and Checksums
**Learning:** `NbtIo` closes the underlying stream, which complicates calculating a checksum of the *entire* file during the same pass.
**Action:** Use `CloseShieldInputStream` to protect the `DigestInputStream` and manually drain the stream after `NbtIo` returns to ensure the digest covers the full file content (including GZIP trailers).

## 2024-05-24 - Common Module Testing
**Learning:** The `common` module lacks a test harness, making it hard to verify logic dependent on Minecraft classes (`NbtIo`).
**Action:** Use standalone Java scripts with mocked streams (e.g. `GZIPInputStream` simulating `NbtIo`) to verify logic like checksum correctness before integrating.
