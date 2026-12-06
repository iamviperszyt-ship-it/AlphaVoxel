package com.alphavoxel.world;

public enum Block {
    AIR(false, true, false), WATER(false, true, true),
    GRASS(true, false, false), DIRT(true, false, false),
    STONE(true, false, false), BEDROCK(true, false, false),
    SAND(true, false, false), GRAVEL(true, false, false),
    WOOD(true, false, false), LEAVES(true, true, false),
    BRICKS(true, false, false), COBBLESTONE(true, false, false),
    OAK_PLANKS(true, false, false),
    MOSSY_COBBLESTONE(true, false, false),
    SANDSTONE(true, false, false), OBSIDIAN(true, false, false),
    COAL_ORE(true, false, false), IRON_ORE(true, false, false),
    GOLD_ORE(true, false, false), DIAMOND_ORE(true, false, false),
    WHITE_WOOL(true, false, false), ORANGE_WOOL(true, false, false),
    MAGENTA_WOOL(true, false, false), LIGHT_BLUE_WOOL(true, false, false),
    YELLOW_WOOL(true, false, false), LIME_WOOL(true, false, false),
    PINK_WOOL(true, false, false), GRAY_WOOL(true, false, false),
    LIGHT_GRAY_WOOL(true, false, false), CYAN_WOOL(true, false, false),
    PURPLE_WOOL(true, false, false), BLUE_WOOL(true, false, false),
    BROWN_WOOL(true, false, false), GREEN_WOOL(true, false, false),
    RED_WOOL(true, false, false), BLACK_WOOL(true, false, false),
    GLASS(true, true, false),
    EMERALD_ORE(true, false, false);

    private final boolean solid;
    private final boolean transparent;
    private final boolean liquid;

    Block(boolean solid, boolean transparent, boolean liquid) {
        this.solid = solid;
        this.transparent = transparent;
        this.liquid = liquid;
    }

    public boolean isSolid() {
        return solid;
    }

    public boolean isTransparent() {
        return transparent;
    }

    public boolean isLiquid() {
        return liquid;
    }
}
