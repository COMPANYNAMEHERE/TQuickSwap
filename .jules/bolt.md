# Bolt's Journal

## 2024-05-22 - [Object Allocation in Serialization]
**Learning:** `ItemStack.copy()` is a defensive operation that allocates new objects and deep-copies NBT/Components. Using it purely for serialization (which is read-only) is wasteful, especially in loops.
**Action:** When serializing collections of objects (like inventories) on the main thread where concurrency isn't an issue, pass the original objects directly to the serializer instead of copying them first.
