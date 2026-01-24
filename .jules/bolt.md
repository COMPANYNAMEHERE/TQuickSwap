## 2026-01-24 - GZIP Stream Checksums
**Learning:** `GZIPInputStream` stops reading from the underlying stream once the GZIP trailer is consumed. To calculate a checksum of the *entire* file (including potential trailing garbage), the underlying stream must be explicitly drained after the GZIP reader finishes.
**Action:** When implementing streaming checksums with compression, always ensure the input stream is read to EOF, even if the decompressor returns early.
