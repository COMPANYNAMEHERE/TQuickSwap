## 2024-05-22 - Optimizing DualStore I/O and Allocations
**Learning:** `NbtIo.writeCompressed` can be combined with `DigestOutputStream` to stream data directly to disk while calculating checksums. This avoids allocating a large `ByteArrayOutputStream` (and the subsequent `toByteArray()` copy) which significantly reduces memory pressure during player swaps.
**Action:** When implementing file-based serialization with checksums, always look for streaming solutions that wrap the output stream rather than buffering the entire file in memory.

## 2024-05-22 - Zero-Copy Serialization in ProfileOps
**Learning:** `ContainerHelper.saveAllItems` only reads from the provided list. When capturing player state on the main thread, we can pass a list of live `ItemStack` references instead of deep copying them, as the serialization happens synchronously and no concurrent modification occurs during the call.
**Action:** Verify if serialization helpers modify their input. If not, and thread safety is guaranteed, skip defensive copies to save allocations.
