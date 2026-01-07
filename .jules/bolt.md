## 2025-05-22 - Global Lock on Player I/O
**Learning:** The `DualStore` implementation used a static map keyed by `baseDir` to track pending I/O operations. Since all players share the same `baseDir`, this effectively serialized I/O for the entire server on a single thread, causing potential lags when multiple players join/leave/swap simultaneously.
**Action:** Shard I/O queues by player UUID to allow concurrent I/O operations while maintaining sequential consistency per player.
