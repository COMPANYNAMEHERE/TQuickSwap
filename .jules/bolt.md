## 2024-05-23 - [NBT Deep Copy Overhead]
**Learning:** `CompoundTag.copy()` is a recursive deep copy operation. In a hot path (like player profile saving), performing this on the main thread before offloading IO can cause significant frame time spikes, especially for large player data.
**Action:** When implementing async IO for NBT data, verify if the caller can transfer ownership of the tag (i.e., it won't be modified after the call). If so, remove the defensive copy in the async handler or pass the reference directly. Always document this ownership transfer clearly in the code.

## 2024-05-23 - [Container Serialization Allocations]
**Learning:** `ContainerHelper.saveAllItems` iterates over a list of ItemStacks and writes them to NBT without modifying the stacks.
**Action:** When preparing a list of ItemStacks for serialization on the main thread (where concurrency is not an issue for inventory access), avoid creating defensive copies of the ItemStacks (`stack.copy()`). Use the references directly to save allocation overhead.
