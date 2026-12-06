package com.alphavoxel.world;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Set;

public class LiquidPhysics {

    private final World world;

    private final ArrayDeque<int[]> queue = new ArrayDeque<>();
    private final Set<String> queued = new HashSet<>();
    private final Set<Chunk> seededChunks = new HashSet<>();

    private float timer = 0f;

    private static final float UPDATE_DELAY = 0.45f;
    private static final int MAX_SPREAD = 16;

    public LiquidPhysics(World world) {
        this.world = world;
    }

    private String key(int x, int y, int z) {
        return x + "," + y + "," + z;
    }

    private void enqueue(int x, int y, int z, int distance) {
        if (world.getBlock(x, y, z).isLiquid()
                && queued.add(key(x, y, z))) {
            queue.add(new int[]{x, y, z, distance});
        }
    }

    public void addSource(int x, int y, int z) {
        enqueue(x, y, z, 0);
    }

    // Wake up liquids next to a block that was removed.
    public void activateAround(int x, int y, int z) {
        enqueue(x + 1, y, z, 0);
        enqueue(x - 1, y, z, 0);
        enqueue(x, y + 1, z, 0);
        enqueue(x, y - 1, z, 0);
        enqueue(x, y, z + 1, 0);
        enqueue(x, y, z - 1, 0);
    }

    // Register naturally generated liquids in loaded chunks.
    public void seedLoadedLiquids() {
        Set<Chunk> loaded = new HashSet<>(world.getLoadedChunks());

        // Forget chunks that have been unloaded.
        seededChunks.retainAll(loaded);

        for (Chunk chunk : loaded) {
            if (!seededChunks.add(chunk)) {
                continue;
            }

            int startX = chunk.getChunkX() * Chunk.SIZE;
            int startZ = chunk.getChunkZ() * Chunk.SIZE;

            for (int x = 0; x < Chunk.SIZE; x++) {
                for (int y = 0; y < Chunk.HEIGHT; y++) {
                    for (int z = 0; z < Chunk.SIZE; z++) {
                        Block block = chunk.getBlock(x, y, z);

                        if (block != null && block.isLiquid()) {
                            enqueue(startX + x, y, startZ + z, 0);
                        }
                    }
                }
            }
        }
    }

    public void update(float tpf) {
        timer += tpf;

        if (timer < UPDATE_DELAY || queue.isEmpty()) {
            return;
        }

        timer = 0f;

        // Process a larger batch, rebuilding affected chunks only once.
        world.beginBatchUpdate();

        try {
            for (int i = 0; i < 1 && !queue.isEmpty(); i++) {
                processLiquid();
            }
        } finally {
            world.endBatchUpdate();
        }
    }

    private void processLiquid() {
        int[] position = queue.poll();

        int x = position[0];
        int y = position[1];
        int z = position[2];
        int distance = position[3];

        queued.remove(key(x, y, z));

        Block liquid = world.getBlock(x, y, z);

        if (liquid == null || !liquid.isLiquid()) {
            return;
        }

        // First priority: spread downward.
        if (y > 0 && world.getBlock(x, y - 1, z) == Block.AIR) {
            world.addBlock(x, y - 1, z, liquid);

            if (world.getBlock(x, y - 1, z) == liquid) {
                enqueue(x, y - 1, z, distance);
            }

            return;
        }

        // Second priority: spread horizontally.
        if (distance >= MAX_SPREAD) {
            return;
        }

        int[][] directions = {
            {1, 0},
            {-1, 0},
            {0, 1},
            {0, -1}
        };

        for (int[] direction : directions) {
            int nx = x + direction[0];
            int nz = z + direction[1];

            if (world.getBlock(nx, y, nz) == Block.AIR) {
                world.addBlock(nx, y, nz, liquid);

                if (world.getBlock(nx, y, nz) == liquid) {
                    enqueue(nx, y, nz, distance + 1);
                }
            }
        }
    }
}
