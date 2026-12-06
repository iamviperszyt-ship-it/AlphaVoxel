package com.alphavoxel;

import com.alphavoxel.inventory.Hotbar;
import com.alphavoxel.inventory.BlockPreview;
import com.alphavoxel.world.Block;
import com.jme3.asset.AssetManager;
import com.jme3.input.InputManager;
import com.jme3.input.MouseInput;
import com.jme3.input.controls.ActionListener;
import com.jme3.input.controls.MouseButtonTrigger;
import com.jme3.material.Material;
import com.jme3.material.RenderState;
import com.jme3.math.ColorRGBA;
import com.jme3.math.Vector2f;
import com.jme3.renderer.Camera;
import com.jme3.scene.Geometry;
import com.jme3.scene.Node;
import com.jme3.scene.Spatial;
import com.jme3.scene.shape.Quad;

public class BuildMenu implements ActionListener {

    private static final Block[] BLOCKS = {
        Block.GRASS, Block.DIRT, Block.STONE, Block.BEDROCK,
        Block.SAND, Block.GRAVEL, Block.WOOD, Block.LEAVES,
        Block.BRICKS, Block.COBBLESTONE, Block.OAK_PLANKS,
        Block.MOSSY_COBBLESTONE, Block.SANDSTONE, Block.OBSIDIAN,
        Block.COAL_ORE, Block.IRON_ORE, Block.GOLD_ORE,
        Block.DIAMOND_ORE,
        Block.WHITE_WOOL, Block.ORANGE_WOOL, Block.MAGENTA_WOOL,
        Block.LIGHT_BLUE_WOOL, Block.YELLOW_WOOL, Block.LIME_WOOL,
        Block.PINK_WOOL, Block.GRAY_WOOL, Block.LIGHT_GRAY_WOOL,
        Block.CYAN_WOOL, Block.PURPLE_WOOL, Block.BLUE_WOOL,
        Block.BROWN_WOOL, Block.GREEN_WOOL, Block.RED_WOOL,
        Block.BLACK_WOOL, Block.GLASS, Block.EMERALD_ORE
    };

    private static final String[] TEXTURES = {
        "grass_block_top.png", "dirt.png", "stone.png", "bedrock.png",
        "sand.png", "gravel.png", "oak_log.png", "oak_leaves.png",
        "bricks.png", "cobblestone.png", "oak_planks.png",
        "mossy_cobblestone.png", "sandstone.png", "obsidian.png",
        "coal_ore.png", "iron_ore.png", "gold_ore.png", "diamond_ore.png",
        "white_wool.png", "orange_wool.png", "magenta_wool.png",
        "light_blue_wool.png", "yellow_wool.png", "lime_wool.png",
        "pink_wool.png", "gray_wool.png", "light_gray_wool.png",
        "cyan_wool.png", "purple_wool.png", "blue_wool.png",
        "brown_wool.png", "green_wool.png", "red_wool.png",
        "black_wool.png", "glass.png", "emerald_ore.png"
    };

    private static final int COLUMNS = 6;
    private static final float ICON_SIZE = 40;
    private static final float CELL_SIZE = 72;

    private final Camera cam;
    private final Hotbar hotbar;
    private final InputManager input;
    private final Geometry panel;
    private final Node[] icons = new Node[BLOCKS.length];

    private boolean open = false;
    private Runnable onClose;
    private float panelX;
    private float panelY;

    public BuildMenu(AssetManager assets, InputManager input,
            Node guiNode, Camera cam, Hotbar hotbar) {
        this.cam = cam;
        this.hotbar = hotbar;
        this.input = input;

        panel = new Geometry("BuildMenuPanel", new Quad(500, 350));
        Material material = new Material(
                assets, "Common/MatDefs/Misc/Unshaded.j3md"
        );
        material.setColor("Color", new ColorRGBA(0.055f, 0.055f, 0.055f, 1f));
        panel.setMaterial(material);
        guiNode.attachChild(panel);
        panel.setLocalTranslation(-1000, -1000, 1);

        for (int i = 0; i < BLOCKS.length; i++) {
            Node icon = BlockPreview.create(assets, BLOCKS[i]);
            icon.setLocalScale(25f);
            guiNode.attachChild(icon);
            icons[i] = icon;
            icon.setLocalTranslation(-1000, -1000, 5);
        }

        input.addMapping(
                "BuildMenuClick",
                new MouseButtonTrigger(MouseInput.BUTTON_LEFT)
        );
        input.addListener(this, "BuildMenuClick");
    }

    public void toggle() {
        open = !open;

        if (open) {
            panelX = (cam.getWidth() - 500) / 2f;
            panelY = (cam.getHeight() - 350) / 2f;
            panel.setLocalTranslation(panelX, panelY, 1);

            for (int i = 0; i < icons.length; i++) {
                int column = i % COLUMNS;
                int row = i / COLUMNS;

                float x = panelX + 24 + column * CELL_SIZE;
                float y = panelY + 285 - row * 52;

                icons[i].setLocalTranslation(x + 20, y + 20, 5);
            }
        } else {
            hideIcons();
        }
    }

    private void hideIcons() {
        panel.setLocalTranslation(-1000, -1000, 1);
        for (Node icon : icons) {
            icon.setLocalTranslation(-1000, -1000, 5);
        }
    }

    @Override
    public void onAction(String name, boolean pressed, float tpf) {
        if (!pressed || !open || !name.equals("BuildMenuClick")) {
            return;
        }

        Vector2f cursor = input.getCursorPosition();

        for (int i = 0; i < icons.length; i++) {
            float x = panelX + 24 + (i % COLUMNS) * CELL_SIZE;
            float y = panelY + 285 - (i / COLUMNS) * 52;

            if (cursor.x >= x && cursor.x <= x + ICON_SIZE
                    && cursor.y >= y && cursor.y <= y + ICON_SIZE) {
                hotbar.setSelectedBlock(BLOCKS[i], "");
                toggle();
                if (onClose != null) {
                    onClose.run();
                }
                return;
            }
        }
    }

    public void setOnClose(Runnable callback) {
        onClose = callback;
    }

    public boolean isOpen() {
        return open;
    }
}
