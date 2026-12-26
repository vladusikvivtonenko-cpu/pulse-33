package com.example.quickgrab;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class ConfigScreen extends Screen {
    private final Screen parent;
    private final ButtonWidget[] buttons = new ButtonWidget[QuickGrabClient.BINDS];
    private int listening = -1;

    public ConfigScreen(Screen parent) {
        super(Text.translatable("screen.quickgrab.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        for (int i = 0; i < QuickGrabClient.BINDS; i++) {
            int index = i;
            buttons[i] = addDrawableChild(ButtonWidget.builder(label(i), btn -> {
                if (listening >= 0) buttons[listening].setMessage(label(listening));
                listening = index;
                btn.setMessage(Text.translatable("screen.quickgrab.press"));
            }).dimensions(width / 2 - 155 + (i % 2) * 160, 32 + (i / 2) * 22, 150, 20).build());
        }

        int max = QuickGrabClient.MAX_DELAY_TICKS;
        double start = (QuickGrabClient.delayTicks - 1) / (double) (max - 1);
        addDrawableChild(new SliderWidget(width / 2 - 100, 146, 200, 20, delayLabel(), start) {
            @Override
            protected void updateMessage() {
                setMessage(delayLabel());
            }

            @Override
            protected void applyValue() {
                QuickGrabClient.delayTicks = 1 + (int) Math.round(value * (max - 1));
            }
        });

        addDrawableChild(ButtonWidget.builder(Text.translatable("gui.done"), b -> close())
                .dimensions(width / 2 - 100, 170, 200, 20).build());
    }

    private Text label(int i) {
        return Text.translatable("screen.quickgrab.key", i + 1, QuickGrabClient.keys[i].getBoundKeyLocalizedText());
    }

    private Text delayLabel() {
        return Text.translatable("screen.quickgrab.delay", QuickGrabClient.delayTicks * 50);
    }

    private void bind(InputUtil.Key newKey) {
        QuickGrabClient.keys[listening].setBoundKey(newKey);
        KeyBinding.updateKeysByCode();
        client.options.write();
        buttons[listening].setMessage(label(listening));
        listening = -1;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (listening < 0) return super.keyPressed(keyCode, scanCode, modifiers);
        // Esc снимает назначение
        bind(keyCode == GLFW.GLFW_KEY_ESCAPE ? InputUtil.UNKNOWN_KEY : InputUtil.fromKeyCode(keyCode, scanCode));
        return true;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (listening < 0) return super.mouseClicked(mouseX, mouseY, button);
        bind(InputUtil.Type.MOUSE.createFromCode(button));
        return true;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer, title, width / 2, 14, 0xFFFFFF);
    }

    @Override
    public void close() {
        QuickGrabClient.save();
        client.setScreen(parent);
    }
}
