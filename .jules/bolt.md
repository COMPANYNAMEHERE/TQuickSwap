## 2024-05-23 - [Optimizing Profile Capture]
**Learning:** `ItemStack.copy()` is a defensive copy often used before serialization, but `ContainerHelper.saveAllItems` is read-only.
**Action:** When serializing on the main thread where no concurrent modification risks exist, skip defensive copies to reduce allocation pressure.
**Constraint:** Unit testing `common` module code that depends on Minecraft classes is difficult due to classpath isolation; verify by compilation and static analysis when tests fail.
