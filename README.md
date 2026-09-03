# PlainCraft Exploration Map No-Stall

Fabric 1.21.1 compatibility patch for exploration maps.

The vanilla biome-preview pass performs 16,384 biome lookups while an exploration map is finalized. Async Locator completes its structure search off-thread, but invokes that preview pass from its server-thread completion callback. In large biome stacks this can block the integrated server for seconds.

This patch skips only the initial biome preview. The map center, scale, target decoration, custom name, and normal terrain fill while exploring remain unchanged.
