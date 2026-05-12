package fun.exort.module.list.render.hud;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

public abstract class HudElement {
    protected MinecraftClient mc = MinecraftClient.getInstance();
    public float x, y;
    public boolean dragging = false;
    protected float dragOffsetX, dragOffsetY;
    public String title;
    public boolean enabled = true;
    protected float currentWidth = 100;
    protected float currentHeight = 20;

    public HudElement(String title, float x, float y) {
        this.title = title;
        this.x = x;
        this.y = y;
    }

    public abstract void render(DrawContext context);

    public abstract void updateSize();

    public float getWidth() {
        return currentWidth;
    }

    public float getHeight() {
        return currentHeight;
    }

    public void startDragging(double mouseX, double mouseY) {
        dragging = true;
        dragOffsetX = (float) (mouseX - x);
        dragOffsetY = (float) (mouseY - y);
    }

    public void stopDragging() {
        dragging = false;
    }

    public void drag(double mouseX, double mouseY) {
        if (dragging) {
            x = (float) (mouseX - dragOffsetX);
            y = (float) (mouseY - dragOffsetY);
        }
    }

    public boolean isHoveringHeader(double mouseX, double mouseY) {
        updateSize();
        return mouseX >= x && mouseX <= x + currentWidth &&
                mouseY >= y && mouseY <= y + 18;
    }
}
