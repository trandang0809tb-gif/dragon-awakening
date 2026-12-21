package com.dragonawakening.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import org.lwjgl.glfw.GLFW;

public class ClientKeybinds {
    public static final String CATEGORY = "key.categories.dragonawakening";

    public static final KeyMapping SKILL_Z = new KeyMapping("key.dragonawakening.skill_z", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_Z, CATEGORY);
    public static final KeyMapping SKILL_X = new KeyMapping("key.dragonawakening.skill_x", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_X, CATEGORY);
    public static final KeyMapping SKILL_C = new KeyMapping("key.dragonawakening.skill_c", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_C, CATEGORY);
    public static final KeyMapping SKILL_V = new KeyMapping("key.dragonawakening.skill_v", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_V, CATEGORY);
    public static final KeyMapping SKILL_F = new KeyMapping("key.dragonawakening.skill_f", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_F, CATEGORY);
    public static final KeyMapping SORU_R = new KeyMapping("key.dragonawakening.soru_r", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_R, CATEGORY);
    public static final KeyMapping ARMAMENT_J = new KeyMapping("key.dragonawakening.armament_j", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_J, CATEGORY);
    public static final KeyMapping OBSERVATION_K = new KeyMapping("key.dragonawakening.observation_k", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_K, CATEGORY);
    public static final KeyMapping OPEN_SKIN_GUI_G = new KeyMapping("key.dragonawakening.open_gui_g", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_G, CATEGORY);
}
