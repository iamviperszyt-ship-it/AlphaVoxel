package com.alphavoxel.inventory;

import com.alphavoxel.world.Block;
import com.jme3.asset.AssetManager;
import com.jme3.material.Material;
import com.jme3.material.RenderState;
import com.jme3.math.ColorRGBA;
import com.jme3.math.Quaternion;
import com.jme3.scene.Geometry;
import com.jme3.scene.Node;
import com.jme3.scene.shape.Quad;
import com.jme3.texture.Texture;

public final class BlockPreview {

    private BlockPreview() {
    }

    public static Node create(AssetManager assets, Block block) {
        Node cube = new Node("BlockPreview_" + block);

        String top = texture(block);
        String bottom = top;
        String side = top;

        if (block == Block.GRASS) {
            top = "grass_block_top.png";
            bottom = "dirt.png";
            side = "grass_block_side.png";
        } else if (block == Block.WOOD) {
            top = "oak_log_top.png";
            bottom = top;
            side = "oak_log.png";
        }

        addFace(cube, assets, side, 0, 0, 0.5f, 0, 0, 0);
        addFace(cube, assets, side, 0, 0, -0.5f, 0, (float) Math.PI, 0);
        addFace(cube, assets, side, 0.5f, 0, 0, 0, (float) Math.PI / 2, 0);
        addFace(cube, assets, side, -0.5f, 0, 0, 0, -(float) Math.PI / 2, 0);
        addFace(cube, assets, top, 0, 0.5f, 0, -(float) Math.PI / 2, 0, 0);

        cube.setLocalRotation(new Quaternion().fromAngles(0.45f, -0.65f, 0));
        return cube;
    }

    private static void addFace(Node cube, AssetManager assets, String texture,
            float x, float y, float z,
            float rx, float ry, float rz) {
        Geometry face = new Geometry("BlockFace", new Quad(1, 1));
        Material material = new Material(
                assets, "Common/MatDefs/Light/Lighting.j3md"
        );

        material.setBoolean("UseMaterialColors", true);
        material.setColor("Diffuse", ColorRGBA.White);
        material.setColor("Ambient", ColorRGBA.White);

        Texture blockTexture
                = assets.loadTexture("Textures/Block/" + texture);
        blockTexture.setMagFilter(Texture.MagFilter.Nearest);
        blockTexture.setMinFilter(Texture.MinFilter.NearestNoMipMaps);
        material.setTexture("DiffuseMap", blockTexture);

        if (texture.equals("oak_leaves.png")) {
            material.setFloat("AlphaDiscardThreshold", 0.1f);
        }
        material.getAdditionalRenderState().setFaceCullMode(RenderState.FaceCullMode.Off);
        face.setMaterial(material);
        Quaternion rotation = new Quaternion().fromAngles(rx, ry, rz);
        face.setLocalRotation(rotation);

        com.jme3.math.Vector3f offset
                = rotation.mult(new com.jme3.math.Vector3f(0.5f, 0.5f, 0));

        face.setLocalTranslation(
                x - offset.x,
                y - offset.y,
                z - offset.z
        );
        cube.attachChild(face);
    }

    private static String texture(Block block) {
        String name = block.name().toLowerCase();
        if (name.endsWith("_wool")) {
            return name + ".png";
        }
        switch (block) {
            case GRASS:
                return "grass_block_top.png";
            case DIRT:
                return "dirt.png";
            case STONE:
                return "stone.png";
            case BEDROCK:
                return "bedrock.png";
            case SAND:
                return "sand.png";
            case GRAVEL:
                return "gravel.png";
            case WOOD:
                return "oak_log.png";
            case LEAVES:
                return "oak_leaves.png";
            case BRICKS:
                return "bricks.png";
            case COBBLESTONE:
                return "cobblestone.png";
            case OAK_PLANKS:
                return "oak_planks.png";
            case MOSSY_COBBLESTONE:
                return "mossy_cobblestone.png";
            case SANDSTONE:
                return "sandstone.png";
            case OBSIDIAN:
                return "obsidian.png";
            case COAL_ORE:
                return "coal_ore.png";
            case IRON_ORE:
                return "iron_ore.png";
            case GOLD_ORE:
                return "gold_ore.png";
            case DIAMOND_ORE:
                return "diamond_ore.png";
            case EMERALD_ORE:
                return "emerald_ore.png";
            case GLASS:
                return "glass.png";
            default:
                return "dirt.png";
        }
    }
}
