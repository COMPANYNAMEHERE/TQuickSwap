## 2024-12-16 - Streaming NBT Checksums
**Learning:** `GZIPInputStream` (and `NbtIo.readCompressed`) stops reading from the underlying stream once the GZIP footer is consumed. To compute a checksum of the *entire file* using `DigestInputStream` wrapping the file stream, one must manually drain the remaining bytes from the stream after the GZIP reader finishes.
**Action:** Always implement a drain loop (`while (read() != -1)`) when wrapping a partial reader with a full-stream processor (like hashing).

## 2024-12-16 - NbtIo Stream Closure
**Learning:** Minecraft's `NbtIo` methods often close the passed stream. To keep the underlying stream open (e.g., for further reading or digest computation), wrap it in a `CloseShieldFilterInputStream`.
**Action:** Use a close-shield wrapper when passing streams to `NbtIo` if post-processing is required.
