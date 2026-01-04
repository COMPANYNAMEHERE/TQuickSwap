## 2026-01-04 - [Missing Test Dependencies in Common]
**Learning:** The `common` module uses `net.neoforged.moddev` which isolates Minecraft dependencies, making unit testing with `ItemStack` difficult without a full test loader or mock ecosystem.
**Action:** When working in `common`, rely on static analysis, integration tests in loader modules if available, or request to add Mockito/JUnit if strictly necessary.
