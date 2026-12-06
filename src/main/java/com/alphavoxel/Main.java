package com.alphavoxel;

import com.alphavoxel.input.GameInput;
import com.alphavoxel.inventory.Hotbar;
import com.alphavoxel.player.PlayerController;
import com.alphavoxel.player.PlayerModel;
import com.alphavoxel.world.Block;
import com.alphavoxel.world.LiquidPhysics;
import com.alphavoxel.world.TerrainGenerator;
import com.alphavoxel.world.World;
import com.jme3.app.SimpleApplication;
import com.jme3.asset.plugins.FileLocator;
import com.jme3.collision.CollisionResult;
import com.jme3.collision.CollisionResults;
import com.jme3.font.BitmapText;
import com.jme3.input.controls.ActionListener;
import com.jme3.light.AmbientLight;
import com.jme3.light.DirectionalLight;
import com.jme3.math.ColorRGBA;
import com.jme3.math.Ray;
import com.jme3.math.Vector3f;
import com.jme3.scene.Geometry;
import com.jme3.system.AppSettings;
import java.util.Random;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.Display;

public class Main extends SimpleApplication {

    // ==================== CONSTANTS ====================
    private static final int SIZE = 512;
    private World world;
    private LiquidPhysics liquidPhysics;
    private PlayerController player;
    private Hotbar hotbar;
    private BuildMenu buildMenu;
    private BitmapText hud, crosshair;
    private long seed;
    private boolean buildMenuOpen = false;
    private int lastUiWidth = -1;
    private int lastUiHeight = -1;
    private final ActionListener listener = (name, pressed, tpf) -> {
        if (!pressed) {
            return;
        }
        if (name.equals("OpenBuildMenu")) {
            openBuildMenu();
            return;
        }
        if (buildMenuOpen) {
            return;
        }
        if (name.equals("BreakBlock")) {
            breakBlock();
        }
        if (name.equals("PlaceBlock")) {
            placeBlock();
        }
    };

    public static void main(String[] args) {
        Main app = new Main();
        AppSettings settings = new AppSettings(true);
        settings.setResolution(1280, 720);
        settings.setResizable(true);
        app.setSettings(settings);
        app.setShowSettings(false);
        app.start();
    }

    @Override
    public void simpleInitApp() {
        setDisplayFps(true);
        setDisplayStatView(false);
        flyCam.setEnabled(false);
        assetManager.registerLocator("assets", FileLocator.class);
        viewPort.setBackgroundColor(new ColorRGBA(.53f, .76f, .96f, 1));
        AmbientLight ambient = new AmbientLight();
        ambient.setColor(ColorRGBA.White.mult(.65f));
        rootNode.addLight(ambient);
        DirectionalLight sun = new DirectionalLight();
        sun.setDirection(new Vector3f(-1, -2, -1).normalizeLocal());
        sun.setColor(ColorRGBA.White.mult(1.2f));
        rootNode.addLight(sun);

        AmbientLight guiAmbient = new AmbientLight();
        guiAmbient.setColor(ColorRGBA.White.mult(.65f));
        guiNode.addLight(guiAmbient);

        DirectionalLight guiSun = new DirectionalLight();
        guiSun.setDirection(new Vector3f(-1, -2, -1).normalizeLocal());
        guiSun.setColor(ColorRGBA.White.mult(1.2f));
        guiNode.addLight(guiSun);
        seed = new Random().nextLong();
        world = new World(rootNode, assetManager, seed);
        liquidPhysics = new LiquidPhysics(world);
        world.generate(SIZE);
        int sx = SIZE / 2, sz = SIZE / 2, sy = new TerrainGenerator(seed).getHeight(sx, sz);
        player = new PlayerController(cam, inputManager, world);
        player.initialize(sx, sy, sz);
        PlayerModel playerModel = new PlayerModel(assetManager);
        rootNode.attachChild(playerModel.getNode());
        player.setModel(playerModel.getNode());

        com.jme3.scene.Node firstPersonHand
                = playerModel.createFirstPersonHand();

        rootNode.attachChild(firstPersonHand);
        player.setFirstPersonHand(firstPersonHand);
        Mouse.setGrabbed(true);
        inputManager.setCursorVisible(false);
        new GameInput(inputManager).register(listener);
        guiFont = assetManager.loadFont("Interface/Fonts/Default.fnt");
        hotbar = new Hotbar(assetManager, inputManager, guiNode, guiFont, cam);
        buildMenu = new BuildMenu(assetManager, inputManager, guiNode, cam, hotbar);
        buildMenu.setOnClose(() -> {
            buildMenuOpen = false;
            Mouse.setGrabbed(true);
            inputManager.setCursorVisible(false);
        });
        crosshair = new BitmapText(guiFont);
        crosshair.setText("+");
        crosshair.setSize(24);
        crosshair.setColor(ColorRGBA.White);
        guiNode.attachChild(crosshair);
        hud = new BitmapText(guiFont);
        hud.setSize(18);
        hud.setColor(ColorRGBA.White);
        hud.setLocalTranslation(15, cam.getHeight() - 15, 0);
        guiNode.attachChild(hud);
        updateHud();
        updateScreenLayout();
        System.out.println("ALPHAVOXEL CLASSIC 1.1 | Seed: " + seed);
        System.out.println("WASD: Walk | Mouse: Look | Space: Jump");
        System.out.println("Left click: Break | Right click: Place");
    }

    private void updateCrosshair() {
        if (crosshair != null) {
            crosshair.setLocalTranslation(cam.getWidth() / 2f - crosshair.getLineWidth() / 2f, cam.getHeight() / 2f + crosshair.getLineHeight() / 2f, 1);

        }
    }

    private void updateHud() {
        hud.setText(
                "ALPHAVOXEL CLASSIC 1.1\n"
                + "Loaded chunks: " + world.getLoadedChunkCount() + "\n"
                + "Seed: " + seed
        );
    }

    private void updateScreenLayout() {
        int width = cam.getWidth();
        int height = cam.getHeight();

        if (width == lastUiWidth && height == lastUiHeight) {
            return;
        }

        lastUiWidth = width;
        lastUiHeight = height;

        if (hotbar != null) {
            hotbar.updateLayout(width, height);
        }

        if (hud != null) {
            hud.setLocalTranslation(15, height - 15, 0);
        }

        updateCrosshair();
    }

    @Override
    public void simpleUpdate(float tpf) {
        updateScreenLayout();
        player.setLookEnabled(!buildMenuOpen);

        if (Display.isActive() && !buildMenuOpen) {
            if (!Mouse.isGrabbed()) {
                Mouse.setGrabbed(true);
            }
            inputManager.setCursorVisible(false);
        } else {
            Mouse.setGrabbed(false);
            inputManager.setCursorVisible(true);
        }

        player.update(tpf);
        world.update(player.getPosition());
        liquidPhysics.seedLoadedLiquids();
        liquidPhysics.update(tpf);
        updateHud();
    }

    private CollisionResult target() {
        CollisionResults results = new CollisionResults();
        rootNode.collideWith(new Ray(cam.getLocation(), cam.getDirection()), results);

        for (int i = 0; i < results.size(); i++) {
            CollisionResult hit = results.getCollision(i);
            Geometry geometry = hit.getGeometry();

            if (world.getBlockPosition(geometry, hit.getTriangleIndex()) != null) {
                return hit;
            }
        }

        return null;
    }

    private void breakBlock() {
        CollisionResult hit = target();
        if (hit == null) {
            return;

        }
        Vector3f p = world.getBlockPosition(hit.getGeometry(), hit.getTriangleIndex());
        if (p != null) {
            int x = Math.round(p.x);
            int y = Math.round(p.y);
            int z = Math.round(p.z);

            Block targetBlock = world.getBlock(x, y, z);

            if (targetBlock != Block.AIR
                    && targetBlock != Block.BEDROCK
                    && !targetBlock.isLiquid()) {
                world.removeBlock(x, y, z);
                liquidPhysics.activateAround(x, y, z);
            }
        }
    }

    private void placeBlock() {
        CollisionResult hit = target();
        if (hit == null) {
            return;

        }
        Vector3f p = world.getBlockPosition(hit.getGeometry(), hit.getTriangleIndex());
        if (p == null) {
            return;

        }
        Vector3f n = hit.getContactNormal();
        int x = Math.round(p.x + Math.round(n.x)), y = Math.round(p.y + Math.round(n.y)), z = Math.round(p.z + Math.round(n.z));
        if (cam.getLocation().distance(new Vector3f(x, y, z)) < 1.5f) {
            return;

        }
        Block selected = hotbar.getSelectedBlock();
        world.addBlock(x, y, z, selected);

        if (selected.isLiquid() && world.getBlock(x, y, z) == selected) {
            liquidPhysics.addSource(x, y, z);
        }
    }

    private void openBuildMenu() {
        buildMenuOpen = !buildMenuOpen;

        if (buildMenuOpen) {
            buildMenu.toggle();
            Mouse.setGrabbed(false);
            inputManager.setCursorVisible(true);
        } else {
            buildMenu.toggle();
        }
    }
}
