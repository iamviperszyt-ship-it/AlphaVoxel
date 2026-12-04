package com.alphavoxel.player;

import com.jme3.asset.AssetManager;
import com.jme3.material.Material;
import com.jme3.material.RenderState;
import com.jme3.math.Vector3f;
import com.jme3.scene.Geometry;
import com.jme3.scene.Mesh;
import com.jme3.scene.Node;
import com.jme3.scene.Spatial;
import com.jme3.scene.VertexBuffer;
import com.jme3.scene.shape.Box;
import com.jme3.util.BufferUtils;
import com.jme3.texture.Texture;

public class PlayerModel {

    private final Node model = new Node("AlphaVoxel_Player");
    private AssetManager assetsForHand;
    private Texture skinForHand;

    private record UV(float x1, float y1, float x2, float y2) {}

    public PlayerModel(AssetManager assets) {
        assetsForHand = assets;

        Texture skin = assets.loadTexture(
            "Textures/Player/default.png"
        );
        skinForHand = skin;

        // Head
        addCuboid(assets, skin, "Head",
            .25f, .25f, .25f, 0, 1.55f, 0,
            new UV(8,8,16,16), new UV(24,8,32,16),
            new UV(16,8,24,16), new UV(0,8,8,16),
            new UV(8,0,16,8), new UV(16,0,24,8));

        // Body
        addCuboid(assets, skin, "Torso",
            .25f, .375f, .15f, 0, 1.05f, 0,
            new UV(20,20,28,32), new UV(32,20,40,32),
            new UV(28,20,32,32), new UV(16,20,20,32),
            new UV(20,16,28,20), new UV(28,16,36,20));

        // Right arm
        addCuboid(assets, skin, "RightArm",
            .125f, .375f, .15f, .375f, 1.05f, 0,
            new UV(44,20,48,32), new UV(52,20,56,32),
            new UV(48,20,52,32), new UV(40,20,44,32),
            new UV(44,16,48,20), new UV(48,16,52,20));

        // Left arm
        addCuboid(assets, skin, "LeftArm",
            .125f, .375f, .15f, -.375f, 1.05f, 0,
            new UV(36,52,40,64), new UV(44,52,48,64),
            new UV(40,52,44,64), new UV(32,52,36,64),
            new UV(36,48,40,52), new UV(40,48,44,52));

        // Right leg
        addCuboid(assets, skin, "RightLeg",
            .125f, .35f, .15f, .125f, .35f, 0,
            new UV(4,20,8,32), new UV(12,20,16,32),
            new UV(8,20,12,32), new UV(0,20,4,32),
            new UV(4,16,8,20), new UV(8,16,12,20));

        // Left leg
        addCuboid(assets, skin, "LeftLeg",
            .125f, .35f, .15f, -.125f, .35f, 0,
            new UV(20,52,24,64), new UV(28,52,32,64),
            new UV(24,52,28,64), new UV(16,52,20,64),
            new UV(20,48,24,52), new UV(24,48,28,52));
    }

    private Geometry addCuboid(
        AssetManager assets, Texture skin, String name,
        float hx, float hy, float hz,
        float px, float py, float pz,
        UV front, UV back, UV left, UV right, UV top, UV bottom
    ) {
        Mesh mesh = new Mesh();

        float[][] vertices = {
            // Front (+Z)
            {-hx,-hy,hz}, {hx,-hy,hz}, {hx,hy,hz}, {-hx,hy,hz},

            // Back (-Z)
            {hx,-hy,-hz}, {-hx,-hy,-hz}, {-hx,hy,-hz}, {hx,hy,-hz},

            // Left (-X)
            {-hx,-hy,-hz}, {-hx,-hy,hz}, {-hx,hy,hz}, {-hx,hy,-hz},

            // Right (+X)
            {hx,-hy,hz}, {hx,-hy,-hz}, {hx,hy,-hz}, {hx,hy,hz},

            // Top (+Y)
            {-hx,hy,hz}, {hx,hy,hz}, {hx,hy,-hz}, {-hx,hy,-hz},

            // Bottom (-Y)
            {-hx,-hy,-hz}, {hx,-hy,-hz}, {hx,-hy,hz}, {-hx,-hy,hz}
        };

        UV[] faces = {front, back, left, right, top, bottom};

        float[] positions = new float[72];
        float[] texCoords = new float[48];
        int[] indices = new int[36];

        for (int face = 0; face < 6; face++) {
            UV uv = faces[face];

            float u1 = uv.x1 / 64f;
            float u2 = uv.x2 / 64f;
            float v1 = 1f - uv.y1 / 64f;
            float v2 = 1f - uv.y2 / 64f;

            float[][] faceUV = {
                {u1,v2}, {u2,v2}, {u2,v1}, {u1,v1}
            };

            for (int vertex = 0; vertex < 4; vertex++) {
                int index = face * 4 + vertex;

                positions[index * 3] = vertices[index][0];
                positions[index * 3 + 1] = vertices[index][1];
                positions[index * 3 + 2] = vertices[index][2];

                texCoords[index * 2] = faceUV[vertex][0];
                texCoords[index * 2 + 1] = faceUV[vertex][1];
            }

            int base = face * 4;
            int offset = face * 6;

            indices[offset] = base;
            indices[offset + 1] = base + 1;
            indices[offset + 2] = base + 2;
            indices[offset + 3] = base;
            indices[offset + 4] = base + 2;
            indices[offset + 5] = base + 3;
        }

        mesh.setBuffer(VertexBuffer.Type.Position, 3,
            BufferUtils.createFloatBuffer(positions));
        mesh.setBuffer(VertexBuffer.Type.TexCoord, 2,
            BufferUtils.createFloatBuffer(texCoords));
        mesh.setBuffer(VertexBuffer.Type.Index, 3,
            BufferUtils.createIntBuffer(indices));
        mesh.updateBound();
        mesh.updateCounts();

        Geometry part = new Geometry(name, mesh);

        Material material = new Material(
            assets, "Common/MatDefs/Misc/Unshaded.j3md"
        );

        skin.setMinFilter(Texture.MinFilter.NearestNoMipMaps);
        skin.setMagFilter(Texture.MagFilter.Nearest);
        material.setTexture("ColorMap", skin);
        part.setMaterial(material);

        if (name.equals("FirstPersonHand")) {
            material.getAdditionalRenderState()
                .setFaceCullMode(RenderState.FaceCullMode.Off);
            material.getAdditionalRenderState().setDepthTest(false);
            material.getAdditionalRenderState().setDepthWrite(false);
            material.setTransparent(true);
            part.setQueueBucket(
                com.jme3.renderer.queue.RenderQueue.Bucket.Transparent
            );
        }
        part.setLocalTranslation(px, py, pz);

        model.attachChild(part);
        return part;
    }

    public Node createFirstPersonHand() {
        Node hand = new Node("AlphaVoxel_FirstPersonHand");

        Geometry arm = addCuboid(
            assetsForHand, skinForHand, "FirstPersonHand",
            .125f, .375f, .125f, 0, 0, 0,
            new UV(44,20,48,32),
            new UV(52,20,56,32),
            new UV(48,20,52,32),
            new UV(40,20,44,32),
            new UV(44,16,48,20),
            new UV(48,16,52,20)
        );

        model.detachChild(arm);
        arm.rotate((float)Math.PI, (float)Math.toRadians(55), 0f);
        hand.attachChild(arm);
        return hand;
    }

    public Node getNode() {
        return model;
    }

    public void setPosition(float x, float y, float z) {
        model.setLocalTranslation(x, y, z);
    }
}
