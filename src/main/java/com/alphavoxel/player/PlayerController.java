package com.alphavoxel.player;

import com.alphavoxel.world.Block;
import com.alphavoxel.world.World;
import com.jme3.input.InputManager;
import com.jme3.input.KeyInput;
import com.jme3.input.MouseInput;
import com.jme3.input.controls.ActionListener;
import com.jme3.input.controls.AnalogListener;
import com.jme3.input.controls.KeyTrigger;
import com.jme3.input.controls.MouseAxisTrigger;
import com.jme3.math.Quaternion;
import com.jme3.math.Vector3f;
import com.jme3.renderer.Camera;
import com.jme3.scene.Node;
import com.jme3.scene.Spatial;

public class PlayerController {

    public void setLookEnabled(boolean enabled) {
        lookEnabled = enabled;
    }

    private static final float EYE_HEIGHT = 1.62f;
    private static final float PLAYER_RADIUS = 0.30f;
    private static final float PLAYER_HEIGHT = 1.80f;
    private static final float WALK_SPEED = 5f;
    private static final float GRAVITY = 22f;
    private static final float JUMP_SPEED = 8f;
    private static final float SENSITIVITY = 0.35f;
    private static final float CAMERA_DISTANCE = 5f;

    private final Camera camera;
    private final InputManager input;
    private final World world;

    private final Vector3f position = new Vector3f();
    private Node playerModel;
    private Node firstPersonHand;

    private float yaw;
    private float pitch;
    private float velocityY;

    private boolean forward, backward, left, right;
    private boolean jump, grounded, thirdPerson;

    private final ActionListener keyListener = (name, pressed, tpf) -> {
        switch (name) {
            case "Forward" ->
                forward = pressed;
            case "Backward" ->
                backward = pressed;
            case "Left" ->
                left = pressed;
            case "Right" ->
                right = pressed;
            case "Jump" -> {
                if (pressed) {
                    jump = true;
                }
            }
            case "ToggleCamera" -> {
                if (pressed) {
                    thirdPerson = !thirdPerson;
                }
            }
        }
    };

    private final AnalogListener mouseListener;
    private boolean lookEnabled = true;

    public PlayerController(Camera camera, InputManager input, World world) {
        this.camera = camera;
        this.camera.setFrustumPerspective(
                45f,
                (float) this.camera.getWidth() / this.camera.getHeight(),
                0.05f,
                1000f
        );
        this.input = input;
        this.world = world;
        this.mouseListener = (name, value, tpf) -> handleMouse(name, value);
    }

    public void setModel(Node model) {
        playerModel = model;
        updateCamera();
    }

    public void setFirstPersonHand(Node hand) {
        firstPersonHand = hand;
        updateCamera();
    }

    public void initialize(float x, float surfaceY, float z) {
        position.set(x, surfaceY + 0.5f, z);

        input.setCursorVisible(false);

        input.addMapping("Forward", new KeyTrigger(KeyInput.KEY_W));
        input.addMapping("Backward", new KeyTrigger(KeyInput.KEY_S));
        input.addMapping("Left", new KeyTrigger(KeyInput.KEY_A));
        input.addMapping("Right", new KeyTrigger(KeyInput.KEY_D));
        input.addMapping("Jump", new KeyTrigger(KeyInput.KEY_SPACE));
        input.addMapping("ToggleCamera", new KeyTrigger(KeyInput.KEY_F5));

        input.addMapping("LookLeft",
                new MouseAxisTrigger(MouseInput.AXIS_X, true));
        input.addMapping("LookRight",
                new MouseAxisTrigger(MouseInput.AXIS_X, false));
        input.addMapping("LookUp",
                new MouseAxisTrigger(MouseInput.AXIS_Y, true));
        input.addMapping("LookDown",
                new MouseAxisTrigger(MouseInput.AXIS_Y, false));

        input.addListener(keyListener,
                "Forward", "Backward", "Left", "Right",
                "Jump", "ToggleCamera");

        input.addListener(mouseListener,
                "LookLeft", "LookRight", "LookUp", "LookDown");

        updateCamera();
    }

    private void handleMouse(String name, float value) {
        if (!lookEnabled) {
            return;
        }
        if (name.equals("LookLeft")) {
            yaw += value * SENSITIVITY;
        }
        if (name.equals("LookRight")) {
            yaw -= value * SENSITIVITY;
        }
        if (name.equals("LookUp")) {
            pitch += value * SENSITIVITY;
        }
        if (name.equals("LookDown")) {
            pitch -= value * SENSITIVITY;
        }

        pitch = Math.max(-1.50f, Math.min(1.50f, pitch));
        updateCamera();
    }

    public void update(float tpf) {
        float dt = Math.min(tpf, 0.05f);

        Vector3f direction = new Vector3f(
                (float) Math.sin(yaw), 0, (float) Math.cos(yaw));

        Vector3f side = Vector3f.UNIT_Y.cross(direction).normalizeLocal();
        Vector3f movement = new Vector3f();

        if (forward) {
            movement.addLocal(direction);
        }
        if (backward) {
            movement.subtractLocal(direction);
        }
        if (left) {
            movement.addLocal(side);
        }
        if (right) {
            movement.subtractLocal(side);
        }

        if (movement.lengthSquared() > 0) {
            movement.normalizeLocal().multLocal(WALK_SPEED * dt);
            moveHorizontal(movement.x, movement.z);
        }

        if (jump && grounded) {
            velocityY = JUMP_SPEED;
            grounded = false;
        }

        jump = false;
        velocityY -= GRAVITY * dt;
        moveVertical(velocityY * dt);

        if (playerModel != null) {
            playerModel.setLocalTranslation(position);
            playerModel.setLocalRotation(
                    new Quaternion().fromAngleAxis(yaw, Vector3f.UNIT_Y));
            playerModel.setCullHint(thirdPerson
                    ? Spatial.CullHint.Never : Spatial.CullHint.Always);
        }

        updateCamera();
    }

    private void moveHorizontal(float dx, float dz) {
        if (!collides(position.x + dx, position.y, position.z)) {
            position.x += dx;
        }

        if (!collides(position.x, position.y, position.z + dz)) {
            position.z += dz;
        }
    }

    private void moveVertical(float dy) {
        if (!collides(position.x, position.y + dy, position.z)) {
            position.y += dy;
            grounded = false;
        } else {
            if (dy < 0) {
                grounded = true;
            }
            velocityY = 0;
        }
    }

    private boolean collides(float x, float feetY, float z) {
        // Blocks are centered on integer coordinates.
        float minX = x - PLAYER_RADIUS;
        float maxX = x + PLAYER_RADIUS;
        float minY = feetY + 0.02f;
        float maxY = feetY + PLAYER_HEIGHT - 0.02f;
        float minZ = z - PLAYER_RADIUS;
        float maxZ = z + PLAYER_RADIUS;

        int startX = (int) Math.floor(minX + 0.5f);
        int endX = (int) Math.floor(maxX + 0.4999f);
        int startY = (int) Math.floor(minY + 0.5f);
        int endY = (int) Math.floor(maxY + 0.4999f);
        int startZ = (int) Math.floor(minZ + 0.5f);
        int endZ = (int) Math.floor(maxZ + 0.4999f);

        for (int bx = startX; bx <= endX; bx++) {
            for (int by = startY; by <= endY; by++) {
                for (int bz = startZ; bz <= endZ; bz++) {
                    Block block = world.getBlock(bx, by, bz);

                    if (block != null && block.isSolid()) {
                        return true;
                    }
                }
            }
        }

        return false;
    }

    private void updateCamera() {
        if (!thirdPerson) {
            camera.setLocation(position.add(0, EYE_HEIGHT, 0));
            camera.setRotation(new Quaternion().fromAngles(pitch, yaw, 0));
        } else {
            Vector3f target = position.add(0, 1.15f, 0);
            float horizontal = CAMERA_DISTANCE * (float) Math.cos(pitch);

            Vector3f offset = new Vector3f(
                    -(float) Math.sin(yaw) * horizontal,
                    1.5f + CAMERA_DISTANCE * (float) Math.sin(pitch),
                    -(float) Math.cos(yaw) * horizontal
            );

            camera.setLocation(target.add(offset));
            camera.lookAt(target, Vector3f.UNIT_Y);
        }

        updateFirstPersonHand();
    }

    private void updateFirstPersonHand() {
        if (firstPersonHand == null) {
            return;
        }

        firstPersonHand.setCullHint(thirdPerson
                ? Spatial.CullHint.Always
                : Spatial.CullHint.Never);

        Quaternion rotation = camera.getRotation();

        Vector3f offset = camera.getDirection().mult(0.95f)
                .add(camera.getLeft().mult(-0.42f))
                .add(camera.getUp().mult(-0.48f));

        firstPersonHand.setLocalTranslation(
                camera.getLocation().add(offset)
        );

        firstPersonHand.setLocalRotation(rotation);
    }

    public Vector3f getPosition() {
        return position.add(0, EYE_HEIGHT, 0);
    }
}
