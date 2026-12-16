package com.example.mystretch;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.function.IntConsumer;

public class StretchScreen extends Screen {
    private static final int[][] PRESETS = {
            {4, 3}, {5, 4}, {1, 1}, {16, 10}, {16, 9}, {21, 9}};
    private final Screen parent;

    public StretchScreen(Screen parent) {
        super(Component.literal("Extra Options"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        MyStretch.Config c = MyStretch.config;
        int x = width / 2 - 155;
        int y = Math.max(8, height / 2 - 90);

        label("Extra Options", y);
        y += 16;
        button(x, y, 310, "Stretch: " + (c.enabled ? "ON" : "OFF"), () -> c.enabled = !c.enabled);
        y += 24;
        for (int i = 0; i < PRESETS.length; i++) {
            int[] p = PRESETS[i];
            button(x + (i % 3) * 105, y + (i / 3) * 24, 100, p[0] + ":" + p[1], () -> {
                c.width = p[0];
                c.height = p[1];
                c.enabled = true;
            });
        }
        y += 52;
        label("Or type any size or ratio (width, height)", y);
        y += 12;
        box(x, y, c.width, v -> c.width = v);
        box(x + 160, y, c.height, v -> c.height = v);
        y += 28;
        var options = minecraft.options;
        boolean borderless = options.fullscreen().get() && !options.exclusiveFullscreen().get();
        button(x, y, 310, "Borderless Fullscreen: " + (borderless ? "ON" : "OFF"), () -> {
            if (borderless) {
                options.fullscreen().set(false);
            } else {
                options.exclusiveFullscreen().set(false);
                options.fullscreen().set(true);
            }
            options.save();
        });
        y += 24;
        button(x, y, 310, "Done", this::onClose);
    }

    private void label(String text, int y) {
        StringWidget w = new StringWidget(Component.literal(text), font);
        w.setPosition(width / 2 - font.width(text) / 2, y);
        addRenderableWidget(w);
    }

    private void box(int x, int y, int value, IntConsumer set) {
        EditBox box = new EditBox(font, x, y, 150, 20, Component.literal("Size"));
        box.setMaxLength(5);
        box.setValue(Integer.toString(value));
        box.setResponder(text -> {
            if (text.matches("[1-9][0-9]{0,4}")) set.accept(Integer.parseInt(text));
        });
        addRenderableWidget(box);
    }

    private void button(int x, int y, int w, String text, Runnable action) {
        addRenderableWidget(Button.builder(Component.literal(text), b -> {
            action.run();
            MyStretch.save();
            if (minecraft.gui.screen() == this) rebuildWidgets();
        }).bounds(x, y, w, 20).build());
    }

    @Override
    public void onClose() {
        MyStretch.save();
        minecraft.gui.setScreen(parent);
    }
}
