## 2025-02-18 - NbtIo Stream Management
**Learning:** `NbtIo` operations (read/write) close the underlying stream. To perform composite operations like on-the-fly checksumming using `DigestInputStream` where the stream must be drained *after* the NBT read (to capture file footers/trailers), a `CloseShieldInputStream` is required to prevent `NbtIo` from prematurely closing the channel.
**Action:** When wrapping Minecraft's I/O utilities, always inspect stream closure behavior and use shielding wrappers if post-processing of the stream is necessary.
