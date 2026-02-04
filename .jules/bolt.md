## 2024-12-16 - Handling Close-Happy Libraries in Streaming I/O
**Learning:** Minecraft's `NbtIo` library aggressively closes the underlying stream upon completion. This breaks streaming checksum calculations (`DigestInputStream`) if the stream is closed before we can drain trailing bytes or verify the digest.
**Action:** When passing a stream to `NbtIo` (or similar libraries) that needs to be kept open or inspected afterwards, always wrap it in a `CloseShieldInputStream` (a `FilterInputStream` with a no-op `close()` method).
