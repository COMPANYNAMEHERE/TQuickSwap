# Bolt's Journal

## 2026-01-01 - Testing in Multi-Loader Environment
**Learning:** The `net.neoforged.moddev` plugin strictly isolates the Minecraft classpath in the `common` module, making it difficult to run standard JUnit tests that rely on game classes (like `ItemStack`) without extensive configuration (e.g., exposing the `junit` run type).
**Action:** When unable to run integrated tests due to classpath issues, pivot to creating standalone benchmarks with mocked objects to verify logic and performance, rather than fighting the build toolchain indefinitely.
