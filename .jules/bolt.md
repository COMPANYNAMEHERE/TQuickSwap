## 2024-05-22 - [Stream Draining for Checksums]
**Learning:** When wrapping a GZIP stream (like in NbtIo) with a DigestInputStream, the digest might be incomplete if the consumer (NbtIo) stops reading before the underlying stream is fully exhausted (e.g., GZIP footer). NbtIo reads the GZIP data, but not necessarily the file trailer.
**Action:** Always manually drain the underlying InputStream after the high-level reader returns if you need to verify the checksum of the *entire* file.
