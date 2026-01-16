## 2026-01-16 - Zero-Copy Async Handoffs
**Learning:** Defensive copying in synchronous methods that queue async tasks (like `DualStore.save`) creates hidden O(N) bottlenecks. When the caller passes a fresh object, this copy is redundant.
**Action:** Identify "snapshot then queue" patterns. If the caller transfers ownership (creates fresh object), remove the defensive copy and document the ownership transfer.
