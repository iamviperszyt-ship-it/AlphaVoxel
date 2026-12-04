package com.alphavoxel;

import com.alphavoxel.world.Block;
import com.alphavoxel.world.World;
import com.jme3.asset.AssetManager;
import com.jme3.material.Material;
import com.jme3.material.RenderState;
import com.jme3.math.ColorRGBA;
import com.jme3.renderer.Camera;
import com.jme3.scene.Geometry;
import com.jme3.scene.Node;
import com.jme3.scene.shape.Quad;
import com.jme3.scene.Spatial;
import com.jme3.collision.CollisionResult;
import com.jme3.collision.CollisionResults;
import com.jme3.math.Ray;
import com.jme3.math.Vector3f;
import com.jme3.scene.Geometry;
import com.jme3.scene.Node;

public class BlockInteraction {

    private final Node rootNode;
    private final World world;

    public BlockInteraction(Node rootNode, World world) {
        this.rootNode = rootNode;
        this.world = world;
    }

    private CollisionResult target(Vector3f origin, Vector3f direction) {
        CollisionResults results = new CollisionResults();
        rootNode.collideWith(new Ray(origin, direction), results);

        for (int i = 0; i < results.size(); i++) {
            CollisionResult hit = results.getCollision(i);
            Geometry geometry = hit.getGeometry();

            if (world.getBlockPosition(geometry, hit.getTriangleIndex()) != null) {
                return hit;
            }
        }
        return null;
    }

    public void breakBlock(Vector3f origin, Vector3f direction) {
        CollisionResult hit = target(origin, direction);
        if (hit == null) {
            return;
        }

        Vector3f p = world.getBlockPosition(
                hit.getGeometry(), hit.getTriangleIndex()
        );

        if (p != null) {
            world.removeBlock(
                    Math.round(p.x), Math.round(p.y), Math.round(p.z)
            );
        }
    }

    public void placeBlock(Vector3f origin, Vector3f direction, Block block) {
        CollisionResult hit = target(origin, direction);
        if (hit == null) {
            return;
        }

        Vector3f p = world.getBlockPosition(
                hit.getGeometry(), hit.getTriangleIndex()
        );
        if (p == null) {
            return;
        }

        Vector3f n = hit.getContactNormal();

        int x = Math.round(p.x + Math.round(n.x));
        int y = Math.round(p.y + Math.round(n.y));
        int z = Math.round(p.z + Math.round(n.z));

        if (origin.distance(new Vector3f(x, y, z)) < 1.5f) {
            return;
        }

        world.addBlock(x, y, z, block);
    }
}
