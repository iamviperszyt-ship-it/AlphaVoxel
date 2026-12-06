package com.alphavoxel.inventory;

import com.alphavoxel.world.Block;
import com.jme3.asset.AssetManager;
import com.jme3.font.BitmapText;
import com.jme3.font.BitmapFont;
import com.jme3.input.InputManager;
import com.jme3.input.KeyInput;
import com.jme3.input.MouseInput;
import com.jme3.input.controls.ActionListener;
import com.jme3.input.controls.AnalogListener;
import com.jme3.input.controls.KeyTrigger;
import com.jme3.input.controls.MouseAxisTrigger;
import com.jme3.material.Material;
import com.jme3.material.RenderState;
import com.jme3.math.ColorRGBA;
import com.jme3.renderer.Camera;
import com.jme3.scene.Geometry;
import com.jme3.scene.Node;
import com.jme3.scene.shape.Quad;

public class Hotbar implements ActionListener, AnalogListener {

    private static final int SLOT_COUNT = 9;
    private static final float SLOT_SIZE = 48;
    private static final float GAP = 4;

    private final Block[] slots = {
        Block.GRASS, Block.DIRT, Block.STONE,
        Block.WOOD, Block.SAND, Block.GRAVEL,
        Block.LEAVES, Block.BEDROCK, Block.BRICKS
    };

    private final InputManager input;
    private final Node guiNode;
    private final AssetManager assets;
    private final Node[] icons = new Node[SLOT_COUNT];
    private final Geometry[] backgrounds = new Geometry[SLOT_COUNT];
    private final BitmapText[] numbers = new BitmapText[SLOT_COUNT];
    private final Geometry selection;
    private int selected = 0;
    private float startX;
    private float baseY;

    public Hotbar(AssetManager assets, InputManager input,
                  Node guiNode, BitmapFont font, Camera camera) {

        this.input = input;
        this.assets = assets;
        this.guiNode = guiNode;

        float totalWidth = SLOT_COUNT * SLOT_SIZE
            + (SLOT_COUNT - 1) * GAP;

        startX = (camera.getWidth() - totalWidth) / 2f;
        baseY = 22f;

        // Selected slot border
        selection = new Geometry(
            "HotbarSelection",
            new Quad(SLOT_SIZE + 6, SLOT_SIZE + 6)
        );

        Material selectedMaterial = new Material(
            assets, "Common/MatDefs/Misc/Unshaded.j3md"
        );
        selectedMaterial.setColor("Color", new ColorRGBA(1f, 0.8f, 0.2f, 1f));
        selection.setMaterial(selectedMaterial);
        guiNode.attachChild(selection);

        for (int i = 0; i < SLOT_COUNT; i++) {
            float x = startX + i * (SLOT_SIZE + GAP);

            Geometry background = new Geometry(
                "HotbarSlot_" + i, new Quad(SLOT_SIZE, SLOT_SIZE)
            );
            Material backgroundMaterial = new Material(
                assets, "Common/MatDefs/Misc/Unshaded.j3md"
            );
            backgroundMaterial.setColor(
                "Color", new ColorRGBA(0.08f, 0.08f, 0.08f, 0.9f)
            );
            backgroundMaterial.getAdditionalRenderState()
                .setBlendMode(RenderState.BlendMode.Alpha);
            background.setMaterial(backgroundMaterial);
            background.setLocalTranslation(x, baseY, 1);
            backgrounds[i] = background;
            guiNode.attachChild(background);

            Node icon = createIcon(slots[i], x + 24, baseY + 24, 25f);
            icons[i] = icon;
            guiNode.attachChild(icon);

            // Slot number
            BitmapText number = new BitmapText(font);
            number.setText(String.valueOf(i + 1));
            number.setSize(10);
            number.setColor(ColorRGBA.White);
            number.setLocalTranslation(x + 3, baseY + SLOT_SIZE - 3, 3);
            numbers[i] = number;
            guiNode.attachChild(number);
        }

        updateLayout(camera.getWidth(), camera.getHeight());

        // Number keys
        int[] keys = {
            KeyInput.KEY_1, KeyInput.KEY_2, KeyInput.KEY_3,
            KeyInput.KEY_4, KeyInput.KEY_5, KeyInput.KEY_6,
            KeyInput.KEY_7, KeyInput.KEY_8, KeyInput.KEY_9
        };

        String[] mappings = new String[SLOT_COUNT];

        for (int i = 0; i < SLOT_COUNT; i++) {
            mappings[i] = "HotbarSlot" + (i + 1);
            input.addMapping(mappings[i], new KeyTrigger(keys[i]));
        }

        input.addListener(this, mappings);

        // Mouse wheel
        input.addMapping(
            "HotbarScrollUp",
            new MouseAxisTrigger(MouseInput.AXIS_WHEEL, false)
        );
        input.addMapping(
            "HotbarScrollDown",
            new MouseAxisTrigger(MouseInput.AXIS_WHEEL, true)
        );

        input.addListener(this, "HotbarScrollUp", "HotbarScrollDown");
    }

    @Override
    public void onAction(String name, boolean pressed, float tpf) {
        if (!pressed || !name.startsWith("HotbarSlot")) return;

        int number = Integer.parseInt(name.substring(10));
        setSelected(number - 1);
    }

    @Override
    public void onAnalog(String name, float value, float tpf) {
        if (name.equals("HotbarScrollUp")) {
            setSelected((selected + SLOT_COUNT - 1) % SLOT_COUNT);
        } else if (name.equals("HotbarScrollDown")) {
            setSelected((selected + 1) % SLOT_COUNT);
        }
    }

    private void setSelected(int index) {
        selected = index;
        updateSelection();
    }

    public void updateLayout(int screenWidth, int screenHeight) {
        float totalWidth = SLOT_COUNT * SLOT_SIZE
            + (SLOT_COUNT - 1) * GAP;

        startX = (screenWidth - totalWidth) / 2f;
        baseY = 22f;

        for (int i = 0; i < SLOT_COUNT; i++) {
            float x = startX + i * (SLOT_SIZE + GAP);

            backgrounds[i].setLocalTranslation(x, baseY, 1);
            icons[i].setLocalTranslation(x + 24, baseY + 24, 5);
            numbers[i].setLocalTranslation(
                x + 3, baseY + SLOT_SIZE - 3, 3
            );
        }

        updateSelection();
    }

    private void updateSelection() {
        float x = startX + selected * (SLOT_SIZE + GAP);
        selection.setLocalTranslation(x - 3, baseY - 3, 0);
    }

    private Node createIcon(Block block, float x, float y, float size) {
        Node icon = BlockPreview.create(assets, block);
        icon.setLocalScale(size);
        icon.setLocalTranslation(x, y, 5);
        return icon;
    }

    public void setSelectedBlock(Block block, String texture) {
        slots[selected] = block;
        guiNode.detachChild(icons[selected]);

        float x = startX + selected * (SLOT_SIZE + GAP) + 24;
        icons[selected] = createIcon(block, x, baseY + 24, 25f);
        guiNode.attachChild(icons[selected]);
    }

    public Block getSelectedBlock() {
        return slots[selected];
    }

    public int getSelectedSlot() {
        return selected;
    }
}
