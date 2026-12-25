package com.example.sprinthud;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.Properties;

public class SprintHud implements ClientModInitializer {
    public static String text = "[Sprinting (Toggled)]";
    // opacity, red, green, blue, x %, y %, angle, outline (0 or 1)
    public static final String[] NAMES = {"Opacity", "Red", "Green", "Blue", "X position", "Y position", "Angle", "Outline", "Size %"};
    public static final int[] MIN = {5, 0, 0, 0, 0, 0, 0, 0, 50};
    public static final int[] MAX = {100, 255, 255, 255, 100, 100, 359, 1, 400};
    public static final int[] value = {100, 255, 255, 255, 2, 5, 0, 1, 100};
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("sprinthud.properties");

    @Override
    public void onInitializeClient() {
        load();
        KeyMapping menu = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.sprinthud.menu",
                InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_H,
                KeyMapping.Category.register(Identifier.fromNamespaceAndPath("sprinthud", "main"))));
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (menu.consumeClick()) mc.setScreen(new OptionsScreen());
        });
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("sprinthud", "text"), (g, delta) -> {
            Minecraft mc = Minecraft.getInstance();
            // With Sprint set to Toggle, isDown() stays true while sprint is toggled on
            if (mc.player != null && !(mc.screen instanceof OptionsScreen)
                    && mc.options.toggleSprint().get() && mc.options.keySprint.isDown()) draw(g);
        });
    }

    public static void draw(GuiGraphics g) {
        var font = Minecraft.getInstance().font;
        int w = font.width(text), h = font.lineHeight;
        int alpha = value[0] * 255 / 100 << 24;
        float scale = value[8] / 100f;
        // Position is the text's centre, kept on screen
        float x = w * scale / 2f + (g.guiWidth() - w * scale) * value[4] / 100f;
        float y = h * scale / 2f + (g.guiHeight() - h * scale) * value[5] / 100f;
        g.pose().pushMatrix();
        g.pose().translate(x, y);
        g.pose().rotate((float) Math.toRadians(value[6]));
        g.pose().scale(scale, scale);
        g.pose().translate(-w / 2f, -h / 2f);
        if (value[7] == 1) {
            for (int dx = -1; dx <= 1; dx++)
                for (int dy = -1; dy <= 1; dy++)
                    if (dx != 0 || dy != 0) g.drawString(font, text, dx, dy, alpha, false);
        }
        g.drawString(font, text, 0, 0, alpha | value[1] << 16 | value[2] << 8 | value[3], false);
        g.pose().popMatrix();
    }

    private static void load() {
        try (Reader r = Files.newBufferedReader(FILE, StandardCharsets.UTF_8)) {
            Properties p = new Properties();
            p.load(r);
            text = p.getProperty("text", text);
            for (int i = 0; i < value.length; i++) {
                int v = Integer.parseInt(p.getProperty(NAMES[i], String.valueOf(value[i])));
                value[i] = Math.max(MIN[i], Math.min(MAX[i], v));
            }
        } catch (IOException | NumberFormatException ignored) { }
    }

    public static void save() {
        Properties p = new Properties();
        p.setProperty("text", text);
        for (int i = 0; i < value.length; i++) p.setProperty(NAMES[i], String.valueOf(value[i]));
        try (Writer w = Files.newBufferedWriter(FILE, StandardCharsets.UTF_8)) { p.store(w, null); } catch (IOException ignored) { }
    }
}
