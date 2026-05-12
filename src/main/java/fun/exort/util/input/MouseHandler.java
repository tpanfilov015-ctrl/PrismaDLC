package fun.exort.util.input;

import fun.exort.ExortWare;
import fun.exort.module.list.render.hud.Hud;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ChatScreen;
import org.lwjgl.glfw.GLFW;

public class MouseHandler {

    private static boolean wasPressed = false;

    public static void init() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            // Работаем ТОЛЬКО когда открыт чат
            if (!(client.currentScreen instanceof ChatScreen)) {
                return;
            }

            long window = client.getWindow().getHandle();

            double mouseX = client.mouse.getX() * client.getWindow().getScaledWidth() / client.getWindow().getWidth();
            double mouseY = client.mouse.getY() * client.getWindow().getScaledHeight() / client.getWindow().getHeight();

            boolean isPressed = GLFW.glfwGetMouseButton(window, GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;

            Hud hud = ExortWare.getInstance().getModuleStorage().get(Hud.class);
            if (hud != null && hud.isEnabled()) {
                if (isPressed && !wasPressed) {
                    // Нажатие
                    System.out.println("[HUD] Click at: " + mouseX + ", " + mouseY);
                    hud.onMouseClick(mouseX, mouseY, 0, 1);
                } else if (!isPressed && wasPressed) {
                    // Отпускание
                    System.out.println("[HUD] Release");
                    hud.onMouseClick(mouseX, mouseY, 0, 0);
                } else if (isPressed && wasPressed) {
                    // Перетаскивание
                    hud.onMouseDrag(mouseX, mouseY);
                }
            }

            wasPressed = isPressed;
        });
    }
}