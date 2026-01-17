## 2024-05-23 - Avoiding Defensive Copies in Hot Paths
**Learning:** In Minecraft modding, standard helper methods like `ContainerHelper.saveAllItems` are often read-only. Defensive copying (`ItemStack.copy()`) before calling them is a common anti-pattern that generates significant garbage on the main thread.
**Action:** Always verify if a target method modifies its input. If not, pass direct references to live objects to save allocations, especially in high-frequency operations like profile swapping.
