## 2024-05-22 - Optimizing DualStore.save
**Learning:** `CompoundTag` deep copies are expensive. In `DualStore.save`, we were copying the entire NBT tag on the main thread before passing it to the async executor. However, callers (`ProfileOps.capture`) typically create a fresh tag specifically for saving.
**Action:** Removed the defensive copy in `DualStore.save` and documented that the method takes ownership of the tag. This relies on callers transferring ownership, which is the case for all current usages. Future usages must respect this contract.
