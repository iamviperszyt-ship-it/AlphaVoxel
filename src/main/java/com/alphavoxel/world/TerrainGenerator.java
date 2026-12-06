package com.alphavoxel.world;

import java.util.Random;

public class TerrainGenerator {

    private final long seed;

    public TerrainGenerator(long seed) {
        this.seed = seed;
    }

    public int getHeight(int x, int z) {
        double hills = noise(x / 13.0, z / 13.0) * 3
                     + noise(x / 4.0, z / 4.0) * 1.2;

        return Math.max(5, Math.min(40,
                20 + (int) Math.round(hills)));
    }

    public Block getBlock(int x, int y, int z) {
        if (y == 0) return Block.BEDROCK;

        int h = getHeight(x, z);
        double lakeDistance = getLakeDistance(x, z);

        if (lakeDistance >= 0 && lakeDistance < 1.0) {
            int floor = Math.max(1, h - 6);

            if (y > h - 4) return Block.AIR;
            if (y > floor) return Block.WATER;
            if (y == floor) return Block.SAND;
        }

        if (lakeDistance >= 1.0 && lakeDistance < 1.2 && y == h) {
            return Block.SAND;
        }

        if (y > h) return Block.AIR;
        if (y == h) return h <= 4 ? Block.SAND : Block.GRASS;
        if (y >= h - 3) return h <= 4 ? Block.SAND : Block.DIRT;

        return Block.STONE;
    }

    private double getLakeDistance(int x, int z) {
        int gridX = Math.floorDiv(x, 48);
        int gridZ = Math.floorDiv(z, 48);

        for (int gx = gridX - 1; gx <= gridX + 1; gx++) {
            for (int gz = gridZ - 1; gz <= gridZ + 1; gz++) {
                Random r = new Random(
                    seed ^ ((long) gx * 341873128712L)
                         ^ ((long) gz * 132897987541L)
                );

                int cx = gx * 48 + 24;
                int cz = gz * 48 + 24;
                int bestScore = Integer.MAX_VALUE;

                for (int i = 0; i < 6; i++) {
                    int testX = gx * 48 + 16 + r.nextInt(17);
                    int testZ = gz * 48 + 16 + r.nextInt(17);
                    int score = Math.abs(getHeight(testX, testZ) - 6);

                    if (score < bestScore) {
                        bestScore = score;
                        cx = testX;
                        cz = testZ;
                    }
                }

                int rx = 4 + r.nextInt(4);
                int rz = 4 + r.nextInt(4);

                double dx = (x - cx) / (double) rx;
                double dz = (z - cz) / (double) rz;
                double distance = Math.sqrt(dx * dx + dz * dz);

                double shapedDistance =
                    distance + noise(x / 2.0, z / 2.0) * 0.08;

                if (shapedDistance < 1.2) {
                    return Math.max(0, shapedDistance);
                }
            }
        }

        return -1;
    }

    private double noise(double x, double z) {
        int ix = (int) Math.floor(x);
        int iz = (int) Math.floor(z);

        double fx = fade(x - ix);
        double fz = fade(z - iz);

        double a = value(ix, iz);
        double b = value(ix + 1, iz);
        double c = value(ix, iz + 1);
        double d = value(ix + 1, iz + 1);

        return lerp(lerp(a, b, fx), lerp(c, d, fx), fz);
    }

    private double value(int x, int z) {
        long n = seed + x * 341873128712L + z * 132897987541L;
        n = (n ^ (n >>> 13)) * 1274126177L;
        n ^= n >>> 16;

        return ((n & 0x7fffffffL) / (double) 0x3fffffffL) - 1;
    }

    private double fade(double t) {
        return t * t * (3 - 2 * t);
    }

    private double lerp(double a, double b, double t) {
        return a + (b - a) * t;
    }
}
