package com.alphavoxel.world;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

public class ChunkManager {

    private final Map<Long, Chunk> chunks = new HashMap<>();

    private long key(int x, int z) {
        return (((long) x) << 32) ^ (z & 0xffffffffL);
    }

    public Chunk getChunk(int x, int z) {
        return chunks.get(key(x, z));
    }

    public Chunk createChunk(int x, int z) {
        return chunks.computeIfAbsent(key(x, z), k -> new Chunk(x, z));
    }

    public void unloadChunk(int x, int z) {
        chunks.remove(key(x, z));
    }

    public Collection<Chunk> getLoadedChunks() {
        return new ArrayList<>(chunks.values());
    }

    public Block getBlock(int x, int y, int z) {
        if (y < 0 || y >= Chunk.HEIGHT) {
            return Block.AIR;
        }
        Chunk c = getChunk(Math.floorDiv(x, Chunk.SIZE), Math.floorDiv(z, Chunk.SIZE));
        return c == null ? Block.AIR : c.getBlock(Math.floorMod(x, Chunk.SIZE), y, Math.floorMod(z, Chunk.SIZE));
    }

    public void setBlock(int x, int y, int z, Block b) {
        if (y < 0 || y >= Chunk.HEIGHT) {
            return;
        }
        Chunk c = getChunk(Math.floorDiv(x, Chunk.SIZE), Math.floorDiv(z, Chunk.SIZE));
        if (c != null) {
            c.setBlock(Math.floorMod(x, Chunk.SIZE), y, Math.floorMod(z, Chunk.SIZE), b);
        }
    }

    public int getLoadedChunkCount() {
        return chunks.size();
    }
}
