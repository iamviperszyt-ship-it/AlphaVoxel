package com.alphavoxel.world;

import com.jme3.asset.AssetManager;
import com.jme3.material.Material;
import com.jme3.math.ColorRGBA;
import com.jme3.math.Vector3f;
import com.jme3.scene.Geometry;
import com.jme3.scene.Mesh;
import com.jme3.scene.Node;
import com.jme3.scene.Spatial;
import com.jme3.scene.VertexBuffer;
import com.jme3.texture.Texture;
import com.jme3.util.BufferUtils;

import java.util.*;

public class World {

    private static final int S = Chunk.SIZE;
    private int renderDistance = 4;

    private static final int[] DX = {1, -1, 0, 0, 0, 0};
    private static final int[] DY = {0, 0, 1, -1, 0, 0};
    private static final int[] DZ = {0, 0, 0, 0, 1, -1};

    private static final float[][][] V = {
        {{.5f, -.5f, -.5f}, {.5f, .5f, -.5f}, {.5f, .5f, .5f}, {.5f, -.5f, .5f}},
        {{-.5f, -.5f, .5f}, {-.5f, .5f, .5f}, {-.5f, .5f, -.5f}, {-.5f, -.5f, -.5f}},
        {{-.5f, .5f, -.5f}, {-.5f, .5f, .5f}, {.5f, .5f, .5f}, {.5f, .5f, -.5f}},
        {{-.5f, -.5f, .5f}, {-.5f, -.5f, -.5f}, {.5f, -.5f, -.5f}, {.5f, -.5f, .5f}},
        {{-.5f, -.5f, .5f}, {.5f, -.5f, .5f}, {.5f, .5f, .5f}, {-.5f, .5f, .5f}},
        {{.5f, -.5f, -.5f}, {-.5f, -.5f, -.5f}, {-.5f, .5f, -.5f}, {.5f, .5f, -.5f}}
    };

    private static final float[][] N = {
        {1, 0, 0}, {-1, 0, 0}, {0, 1, 0},
        {0, -1, 0}, {0, 0, 1}, {0, 0, -1}
    };

    private final Node root;
    private final ChunkManager chunks = new ChunkManager();

    private final Map<Long, Node> chunkNodes = new HashMap<>();
    private final Map<Geometry, List<int[]>> faceOwners = new IdentityHashMap<>();
    private final Map<String, Material> mats = new HashMap<>();

    private boolean batchUpdating = false;
    private final Set<Long> dirtyChunks = new HashSet<>();

    private final TerrainGenerator terrain;
    private final long seed;

    private int worldSize;
    private int lastX = Integer.MIN_VALUE;
    private int lastZ = Integer.MIN_VALUE;

    public World(Node root, AssetManager assets, long seed) {
        this.root = root;
        this.seed = seed;
        terrain = new TerrainGenerator(seed);

        mats.put("grassTop", mat(assets, "grass_block_top.png", false));
        mats.put("grassSide", mat(assets, "grass_block_side.png", true));
        mats.put("dirt", mat(assets, "dirt.png", false));
        mats.put("stone", mat(assets, "stone.png", false));
        mats.put("bedrock", mat(assets, "bedrock.png", false));
        mats.put("bricks", mat(assets, "bricks.png", false));
        mats.put("sand", mat(assets, "sand.png", false));
        mats.put("water", waterMat(assets));
        mats.put("gravel", mat(assets, "gravel.png", false));
        mats.put("woodSide", mat(assets, "oak_log.png", false));
        mats.put("woodTop", mat(assets, "oak_log_top.png", false));
        mats.put("leaves", mat(assets, "oak_leaves.png", true));
        mats.put("cobblestone", mat(assets, "cobblestone.png", false));
        mats.put("oakPlanks", mat(assets, "oak_planks.png", false));
        mats.put("mossyCobblestone", mat(assets, "mossy_cobblestone.png", false));
        mats.put("sandstone", mat(assets, "sandstone.png", false));
        mats.put("obsidian", mat(assets, "obsidian.png", false));
        mats.put("coalOre", mat(assets, "coal_ore.png", false));
        mats.put("ironOre", mat(assets, "iron_ore.png", false));
        mats.put("goldOre", mat(assets, "gold_ore.png", false));
        mats.put("diamondOre", mat(assets, "diamond_ore.png", false));
        mats.put("emeraldOre", mat(assets, "emerald_ore.png", false));
        mats.put("whiteWool", mat(assets, "white_wool.png", false));
        mats.put("orangeWool", mat(assets, "orange_wool.png", false));
        mats.put("magentaWool", mat(assets, "magenta_wool.png", false));
        mats.put("lightBlueWool", mat(assets, "light_blue_wool.png", false));
        mats.put("yellowWool", mat(assets, "yellow_wool.png", false));
        mats.put("limeWool", mat(assets, "lime_wool.png", false));
        mats.put("pinkWool", mat(assets, "pink_wool.png", false));
        mats.put("grayWool", mat(assets, "gray_wool.png", false));
        mats.put("lightGrayWool", mat(assets, "light_gray_wool.png", false));
        mats.put("cyanWool", mat(assets, "cyan_wool.png", false));
        mats.put("purpleWool", mat(assets, "purple_wool.png", false));
        mats.put("blueWool", mat(assets, "blue_wool.png", false));
        mats.put("brownWool", mat(assets, "brown_wool.png", false));
        mats.put("greenWool", mat(assets, "green_wool.png", false));
        mats.put("redWool", mat(assets, "red_wool.png", false));
        mats.put("blackWool", mat(assets, "black_wool.png", false));
        mats.put("glass", mat(assets, "glass.png", true));

    }

    public void setRenderDistance(int distance) {
        renderDistance = Math.max(2, Math.min(distance, 12));
        refresh(lastX, lastZ);
    }

    public int getRenderDistance() {
        return renderDistance;
    }

    private Material mat(AssetManager a, String file, boolean alpha) {
        Material m = new Material(a, "Common/MatDefs/Light/Lighting.j3md");

        m.setBoolean("UseMaterialColors", true);
        m.setColor("Diffuse", ColorRGBA.White);
        m.setColor("Ambient", ColorRGBA.White);

        Texture t = a.loadTexture("Textures/Block/" + file);
        t.setMagFilter(Texture.MagFilter.Nearest);
        t.setMinFilter(Texture.MinFilter.NearestNoMipMaps);

        m.setTexture("DiffuseMap", t);

        if (alpha) {
            m.setFloat("AlphaDiscardThreshold", 0.1f);
        }

        return m;
    }

    private Material waterMat(AssetManager a) {
        Material m = new Material(a, "Common/MatDefs/Misc/Unshaded.j3md");

        Texture t = a.loadTexture("Textures/Block/water_still_opaque.png");
        t.setMagFilter(Texture.MagFilter.Nearest);
        t.setMinFilter(Texture.MinFilter.NearestNoMipMaps);

        m.setTexture("ColorMap", t);
        m.setColor("Color", new ColorRGBA(0.7f, 0.85f, 1f, 0.8f));

        m.getAdditionalRenderState().setBlendMode(
                com.jme3.material.RenderState.BlendMode.Alpha);
        m.getAdditionalRenderState().setDepthWrite(false);

        m.setTransparent(true);

        return m;
    }

    public void generate(int size) {
        worldSize = Math.max(S, size);

        int c = Math.floorDiv(worldSize / 2, S);

        lastX = c;
        lastZ = c;

        refresh(c, c);
    }

    public Collection<Chunk> getLoadedChunks() {
        return chunks.getLoadedChunks();
    }

    public boolean update(Vector3f p) {
        if (p == null || worldSize == 0) {
            return false;
        }

        int x = Math.floorDiv((int) Math.floor(p.x), S);
        int z = Math.floorDiv((int) Math.floor(p.z), S);

        if (x == lastX && z == lastZ) {
            return false;
        }

        lastX = x;
        lastZ = z;

        refresh(x, z);
        return true;
    }

    private long key(int x, int z) {
        return (((long) x) << 32) ^ (z & 0xffffffffL);
    }

    private void addNeighbors(Set<Long> set, int x, int z) {
        set.add(key(x, z));
        set.add(key(x + 1, z));
        set.add(key(x - 1, z));
        set.add(key(x, z + 1));
        set.add(key(x, z - 1));
    }

    private void refresh(int cx, int cz) {
        int max = Math.floorDiv(worldSize - 1, S);

        Set<Long> wanted = new HashSet<>();
        Set<Long> rebuild = new HashSet<>();

        for (int x = cx - renderDistance; x <= cx + renderDistance; x++) {
            for (int z = cz - renderDistance; z <= cz + renderDistance; z++) {
                if (x >= 0 && z >= 0 && x <= max && z <= max) {
                    wanted.add(key(x, z));
                }
            }
        }

        for (Chunk c : chunks.getLoadedChunks()) {
            int x = c.getChunkX();
            int z = c.getChunkZ();

            if (!wanted.contains(key(x, z))) {
                removeMesh(x, z);
                chunks.unloadChunk(x, z);
                addNeighbors(rebuild, x, z);
            }
        }

        for (long k : wanted) {
            int x = (int) (k >> 32);
            int z = (int) k;

            if (chunks.getChunk(x, z) == null) {
                generateChunk(x, z);
                addNeighbors(rebuild, x, z);
            }
        }

        for (long k : rebuild) {
            rebuildChunk((int) (k >> 32), (int) k);
        }
    }

    private void generateChunk(int cx, int cz) {
        Chunk c = chunks.createChunk(cx, cz);

        int sx = cx * S;
        int sz = cz * S;
        int ex = Math.min(sx + S, worldSize);
        int ez = Math.min(sz + S, worldSize);

        for (int x = sx; x < ex; x++) {
            for (int z = sz; z < ez; z++) {
                int h = Math.max(terrain.getHeight(x, z), 5);

                for (int y = 0; y <= h && y < Chunk.HEIGHT; y++) {
                    c.setBlock(x - sx, y, z - sz, terrain.getBlock(x, y, z));
                }
            }
        }

        // Deterministic trees, kept within their owning chunk.
        for (int x = Math.max(sx + 2, 2); x < Math.min(ex - 2, worldSize - 2); x++) {
            for (int z = Math.max(sz + 2, 2); z < Math.min(ez - 2, worldSize - 2); z++) {
                int ground = terrain.getHeight(x, z);

                if (terrain.getBlock(x, ground, z) != Block.GRASS) {
                    continue;
                }

                Random r = new Random(seed ^ (x * 341873128712L) ^ (z * 132897987541L));

                if (r.nextFloat() < 0.025f) {
                    tree(c, sx, sz, x, ground + 1, z, r);
                }
            }
        }
    }

    private void tree(Chunk c, int sx, int sz, int x, int y, int z, Random r) {
        int h = 3 + r.nextInt(3);

        for (int i = 0; i < h && y + i < Chunk.HEIGHT; i++) {
            c.setBlock(x - sx, y + i, z - sz, Block.WOOD);
        }

        int top = y + h;

        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                for (int dy = -1; dy <= 1; dy++) {
                    if (Math.abs(dx) + Math.abs(dz) > 3) {
                        continue;
                    }

                    int lx = x + dx - sx;
                    int lz = z + dz - sz;
                    int ly = top + dy;

                    if (lx >= 0 && lx < S && lz >= 0 && lz < S
                            && ly >= 0 && ly < Chunk.HEIGHT
                            && c.getBlock(lx, ly, lz) == Block.AIR) {
                        c.setBlock(lx, ly, lz, Block.LEAVES);
                    }
                }
            }
        }

        if (top + 2 < Chunk.HEIGHT) {
            c.setBlock(x - sx, top + 2, z - sz, Block.LEAVES);
        }
    }

    public void addBlock(int x, int y, int z, Block type) {
        if (type == null || type == Block.AIR
                || y < 0 || y >= Chunk.HEIGHT
                || getBlock(x, y, z) != Block.AIR) {
            return;
        }

        int cx = Math.floorDiv(x, S);
        int cz = Math.floorDiv(z, S);

        if (chunks.getChunk(cx, cz) == null) {
            return;
        }

        chunks.setBlock(x, y, z, type);
        rebuildAffected(x, z);
    }

    public void removeBlock(int x, int y, int z) {
        Block target = getBlock(x, y, z);

        if (target == Block.AIR || target == Block.BEDROCK || target.isLiquid()) {
            return;
        }

        chunks.setBlock(x, y, z, Block.AIR);
        rebuildAffected(x, z);
    }

    public void beginBatchUpdate() {
        batchUpdating = true;
    }

    public void endBatchUpdate() {
        batchUpdating = false;

        for (long chunkKey : dirtyChunks) {
            rebuildChunk((int) (chunkKey >> 32), (int) chunkKey);
        }

        dirtyChunks.clear();
    }

    private void requestChunkRebuild(int cx, int cz) {
        if (batchUpdating) {
            dirtyChunks.add(key(cx, cz));
        } else {
            rebuildChunk(cx, cz);
        }
    }

    private void rebuildAffected(int x, int z) {
        int cx = Math.floorDiv(x, S);
        int cz = Math.floorDiv(z, S);

        requestChunkRebuild(cx, cz);

        int lx = Math.floorMod(x, S);
        int lz = Math.floorMod(z, S);

        if (lx == 0) {
            requestChunkRebuild(cx - 1, cz);
        }
        if (lx == S - 1) {
            requestChunkRebuild(cx + 1, cz);
        }
        if (lz == 0) {
            requestChunkRebuild(cx, cz - 1);
        }
        if (lz == S - 1) {
            requestChunkRebuild(cx, cz + 1);
        }
    }

    private void removeMesh(int x, int z) {
        Node n = chunkNodes.remove(key(x, z));

        if (n == null) {
            return;
        }

        for (Spatial s : n.getChildren()) {
            if (s instanceof Geometry) {
                faceOwners.remove((Geometry) s);
            }
        }

        n.removeFromParent();
    }

    private void rebuildChunk(int cx, int cz) {
        Chunk c = chunks.getChunk(cx, cz);

        if (c == null) {
            removeMesh(cx, cz);
            return;
        }

        removeMesh(cx, cz);

        Node node = new Node("Chunk_" + cx + "_" + cz);
        node.setLocalTranslation(cx * S, 0, cz * S);

        Map<String, Builder> builders = new LinkedHashMap<>();

        // First: find all visible block faces.
        for (int x = 0; x < S; x++) {
            int wx = cx * S + x;

            if (wx >= worldSize) {
                continue;
            }

            for (int z = 0; z < S; z++) {
                int wz = cz * S + z;

                if (wz >= worldSize) {
                    continue;
                }

                for (int y = 0; y < Chunk.HEIGHT; y++) {
                    Block block = c.getBlock(x, y, z);

                    if (block == Block.AIR) {
                        continue;
                    }

                    for (int neighbor = 0; neighbor < 6; neighbor++) {
                        Block neighborBlock = getBlock(
                                wx + DX[neighbor],
                                y + DY[neighbor],
                                wz + DZ[neighbor]
                        );

                        // Show faces next to air or a different transparent block.
                        if (neighborBlock == Block.AIR
                                || (neighborBlock.isTransparent() && neighborBlock != block)) {

                            String material = materialFor(block, neighbor);

                            builders.computeIfAbsent(material, k -> new Builder())
                                    .face(x, y, z, neighbor);
                        }
                    }
                }
            }
        }

        // Second: turn the collected faces into meshes.
        for (Map.Entry<String, Builder> entry : builders.entrySet()) {
            Builder builder = entry.getValue();

            if (builder.pos.isEmpty()) {
                continue;
            }

            Mesh mesh = new Mesh();
            mesh.setMode(Mesh.Mode.Triangles);

            mesh.setBuffer(VertexBuffer.Type.Position, 3,
                    BufferUtils.createFloatBuffer(floats(builder.pos)));
            mesh.setBuffer(VertexBuffer.Type.Normal, 3,
                    BufferUtils.createFloatBuffer(floats(builder.norm)));
            mesh.setBuffer(VertexBuffer.Type.TexCoord, 2,
                    BufferUtils.createFloatBuffer(floats(builder.uv)));
            mesh.setBuffer(VertexBuffer.Type.Index, 3,
                    BufferUtils.createIntBuffer(ints(builder.idx)));

            mesh.updateCounts();
            mesh.updateBound();
            mesh.setStatic();

            Geometry geometry = new Geometry(
                    "ChunkMesh_" + cx + "_" + cz, mesh);

            geometry.setMaterial(mats.get(entry.getKey()));

            if (entry.getKey().equals("water")) {
                geometry.setQueueBucket(
                        com.jme3.renderer.queue.RenderQueue.Bucket.Transparent);
            }

            node.attachChild(geometry);
            faceOwners.put(geometry, builder.owners);
        }

        // Finally: attach the completed chunk to the world.
        root.attachChild(node);
        chunkNodes.put(key(cx, cz), node);
    }

    private String materialFor(Block b, int f) {
        switch (b) {
            case GRASS:
                if (f == 2) {
                    return "grassTop";
                }
                if (f == 3) {
                    return "dirt";
                }
                return "grassSide";

            case DIRT:
                return "dirt";
            case STONE:
                return "stone";
            case BEDROCK:
                return "bedrock";
            case BRICKS:
                return "bricks";
            case SAND:
                return "sand";
            case WATER:
                return "water";
            case GRAVEL:
                return "gravel";

            case WOOD:
                return (f == 2 || f == 3) ? "woodTop" : "woodSide";

            case LEAVES:
                return "leaves";
            case COBBLESTONE:
                return "cobblestone";
            case OAK_PLANKS:
                return "oakPlanks";
            case MOSSY_COBBLESTONE:
                return "mossyCobblestone";
            case SANDSTONE:
                return "sandstone";
            case OBSIDIAN:
                return "obsidian";

            case COAL_ORE:
                return "coalOre";
            case IRON_ORE:
                return "ironOre";
            case GOLD_ORE:
                return "goldOre";
            case DIAMOND_ORE:
                return "diamondOre";

            case WHITE_WOOL:
                return "whiteWool";
            case ORANGE_WOOL:
                return "orangeWool";
            case MAGENTA_WOOL:
                return "magentaWool";
            case LIGHT_BLUE_WOOL:
                return "lightBlueWool";
            case YELLOW_WOOL:
                return "yellowWool";
            case LIME_WOOL:
                return "limeWool";
            case PINK_WOOL:
                return "pinkWool";
            case GRAY_WOOL:
                return "grayWool";
            case LIGHT_GRAY_WOOL:
                return "lightGrayWool";
            case CYAN_WOOL:
                return "cyanWool";
            case PURPLE_WOOL:
                return "purpleWool";
            case BLUE_WOOL:
                return "blueWool";
            case BROWN_WOOL:
                return "brownWool";
            case GREEN_WOOL:
                return "greenWool";
            case RED_WOOL:
                return "redWool";
            case BLACK_WOOL:
                return "blackWool";

            case GLASS:
                return "glass";

            case EMERALD_ORE:
                return "emeraldOre";

            default:
                return "stone";
        }
    }

    public Vector3f getBlockPosition(Geometry g, int triangleIndex) {
        List<int[]> list = faceOwners.get(g);

        if (list == null || triangleIndex < 0) {
            return null;
        }

        int fi = triangleIndex / 2;

        if (fi >= list.size()) {
            return null;
        }

        int[] p = list.get(fi);
        Vector3f o = g.getParent().getWorldTranslation();

        return new Vector3f(
                Math.round(o.x) + p[0],
                p[1],
                Math.round(o.z) + p[2]
        );
    }

    public Block getBlock(int x, int y, int z) {
        return chunks.getBlock(x, y, z);
    }

    public int getLoadedChunkCount() {
        return chunks.getLoadedChunkCount();
    }

    private static float[] floats(List<Float> a) {
        float[] r = new float[a.size()];

        for (int i = 0; i < r.length; i++) {
            r[i] = a.get(i);
        }

        return r;
    }

    private static int[] ints(List<Integer> a) {
        int[] r = new int[a.size()];

        for (int i = 0; i < r.length; i++) {
            r[i] = a.get(i);
        }

        return r;
    }

    private static class Builder {

        final List<Float> pos = new ArrayList<>();
        final List<Float> norm = new ArrayList<>();
        final List<Float> uv = new ArrayList<>();
        final List<Integer> idx = new ArrayList<>();
        final List<int[]> owners = new ArrayList<>();

        void face(int x, int y, int z, int f) {
            int base = pos.size() / 3;

            for (float[] v : V[f]) {
                pos.add(x + v[0]);
                pos.add(y + v[1]);
                pos.add(z + v[2]);

                norm.add(N[f][0]);
                norm.add(N[f][1]);
                norm.add(N[f][2]);
            }

            float[][] faceUV = {
                {0, 0, 0, 1, 1, 1, 1, 0},
                {0, 0, 0, 1, 1, 1, 1, 0},
                {0, 0, 1, 0, 1, 1, 0, 1},
                {0, 0, 1, 0, 1, 1, 0, 1},
                {0, 0, 1, 0, 1, 1, 0, 1},
                {0, 0, 1, 0, 1, 1, 0, 1}
            };

            for (float q : faceUV[f]) {
                uv.add(q);
            }

            idx.add(base);
            idx.add(base + 1);
            idx.add(base + 2);
            idx.add(base);
            idx.add(base + 2);
            idx.add(base + 3);

            owners.add(new int[]{x, y, z});
        }
    }
}
