## 2024-05-22 - [Optimizing Serialization Ownership]
**Learning:** Defensive copying of large NBT structures (via `CompoundTag.copy()`) and collection items (via `ItemStack.copy()`) is a major source of allocation churn. If the serializer is synchronous or the async method takes ownership, these copies are redundant.
**Action:** Audit serialization pipelines to remove defensive copies where ownership can be safely transferred or shared.
