package com.alphavoxel.input;
import com.jme3.input.InputManager;
import com.jme3.input.KeyInput;
import com.jme3.input.controls.KeyTrigger;
import com.jme3.input.MouseInput;
import com.jme3.input.controls.ActionListener;
import com.jme3.input.controls.MouseButtonTrigger;

public class GameInput {
    private final InputManager input;
    public GameInput(InputManager input){this.input=input;}

    public void register(ActionListener listener) {
        input.addMapping("BreakBlock",new MouseButtonTrigger(MouseInput.BUTTON_LEFT));
        input.addMapping("PlaceBlock",new MouseButtonTrigger(MouseInput.BUTTON_RIGHT));
        input.addListener(listener,"BreakBlock","PlaceBlock");
        input.addMapping("OpenBuildMenu",new KeyTrigger(KeyInput.KEY_B));
        input.addListener(listener,"OpenBuildMenu");
    }
}
