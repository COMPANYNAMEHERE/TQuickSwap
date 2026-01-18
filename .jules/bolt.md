## 2024-05-23 - [Remove Global I/O Lock in DualStore]
**Learning:** `DualStore` was using a `ConcurrentMap<Path, CompletableFuture>` keyed by the base directory to manage async I/O. This effectively serialized all player saves and loads into a single global chain, causing one player's load to block on unrelated players' saves.
**Action:** Changed the locking mechanism to key by `UUID` instead of the base directory. This isolates player I/O, allowing concurrent operations for different players while maintaining safety for individual player data.
