## 2024-05-22 - DualStore Memory Buffering
**Learning:** `ByteArrayOutputStream` usage in `DualStore` caused double allocation for every save (buffer resizing + final byte array), which is expensive for large NBT data.
**Action:** Replaced with `DigestOutputStream` to stream data directly to disk while computing checksums, eliminating the intermediate memory buffers.
