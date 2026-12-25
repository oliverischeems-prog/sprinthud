package com.example.sprinthud;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class OptionsScreen extends Screen {
    public OptionsScreen() { super(Component.literal("Sprint HUD")); }

    @Override
    protected void init() {
        int x = width / 2 - 100, y = height / 2 - 110;
        EditBox box = new EditBox(font, x, y, 200, 18, Component.literal("Text"));
        box.setMaxLength(64);
        box.setValue(SprintHud.text);
        box.setResponder(s -> SprintHud.text = s);
        addRenderableWidget(box);
        for (int i = 0; i < 7; i++) addRenderableWidget(slider(i, x, y + 22 + i * 22));
        addRenderableWidget(slider(8, x, y + 176));
        addRenderableWidget(Button.builder(outlineText(), b -> {
            SprintHud.value[7] ^= 1;
            b.setMessage(outlineText());
        }).bounds(x, y + 198, 98, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Done"), b -> onClose()).bounds(x + 102, y + 198, 98, 20).build());
    }

    private AbstractSliderButton slider(int i, int x, int y) {
        int min = SprintHud.MIN[i], range = SprintHud.MAX[i] - min;
        return new AbstractSliderButton(x, y, 200, 20, label(i), (SprintHud.value[i] - min) / (double) range) {
            @Override protected void updateMessage() { setMessage(label(i)); }
            @Override protected void applyValue() { SprintHud.value[i] = min + (int) Math.round(value * range); }
        };
    }

    private static Component label(int i) { return Component.literal(SprintHud.NAMES[i] + ": " + SprintHud.value[i]); }
    private static Component outlineText() { return Component.literal("Outline: " + (SprintHud.value[7] == 1 ? "ON" : "OFF")); }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        SprintHud.draw(g); // live preview
    }

    @Override
    public void removed() { SprintHud.save(); }

    @Override
    public boolean isPauseScreen() { return false; }
}
