package com.alphavoxel.world;
public class Chunk {
    public static final int SIZE = 16, HEIGHT = 64;
    private final Block[][][] blocks = new Block[SIZE][HEIGHT][SIZE];
    private final int chunkX, chunkZ;

    public Chunk(int x, int z) {
        chunkX = x;
        chunkZ = z;
        for (int a=0;a<SIZE;a++)
            for (int b=0;b<HEIGHT;b++)
                for (int c=0;c<SIZE;c++)
                    blocks[a][b][c]=Block.AIR;
    }

    public Block getBlock(int x,int y,int z) {
        if (!inside(x,y,z)) return Block.AIR;
        return blocks[x][y][z];
    }

    public void setBlock(int x,int y,int z,Block block) {
        if (inside(x,y,z)) blocks[x][y][z]=block;
    }

    private boolean inside(int x,int y,int z) {
        return x>=0&&x<SIZE&&y>=0&&y<HEIGHT&&z>=0&&z<SIZE;
    }

    public int getChunkX(){return chunkX;}
    public int getChunkZ(){return chunkZ;}
}
