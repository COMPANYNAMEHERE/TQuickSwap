## 2026-01-21 - Streaming NBT I/O reduces memory pressure
**Learning:** In Minecraft mods, NBT data for player profiles can grow large. Loading the entire file into a byte array before parsing doubles the memory requirement (raw bytes + parsed objects) and causes GC pressure.
**Action:** Use `DigestInputStream` and `DigestOutputStream` to calculate checksums on the fly while streaming the data to/from disk, avoiding large intermediate byte arrays.
