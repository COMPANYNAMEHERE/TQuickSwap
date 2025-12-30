## 2024-05-23 - Performance Optimization
**Learning:** `DualStore` was using a global `ConcurrentMap<Path, CompletableFuture>` keyed by `baseDir` to synchronize file I/O. Since `baseDir` is shared across all players, this effectively serialized all player saves/loads, causing blocking on the main thread for unrelated players during concurrent usage.
**Action:** Refactored `DualStore` to key the `PENDING` map by `UUID` (player ID). This scopes the synchronization to the individual player, allowing concurrent operations for different players while maintaining safety for the same player.
