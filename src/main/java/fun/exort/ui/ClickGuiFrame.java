package fun.exort.ui;

import com.google.common.base.Suppliers;
import fun.exort.ExortWare;
import fun.exort.module.Module;
import fun.exort.module.ModuleCategory;
import fun.exort.module.settings.*;
import fun.exort.util.render.builders.Builder;
import fun.exort.util.render.builders.states.QuadColorState;
import fun.exort.util.render.builders.states.QuadRadiusState;
import fun.exort.util.render.builders.states.SizeState;
import fun.exort.util.render.helper.HoverUtil;
import fun.exort.util.render.msdf.MsdfFont;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.joml.Matrix4f;

import java.awt.Color;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

public class ClickGuiFrame extends Screen {

    public float width = 140, height = 22;
    private float x, y;

    private static final Color CATEGORY_COLOR = new Color(89, 255, 231);
    private static final Color ENABLED_COLOR = new Color(255, 255, 255);
    private static final Color DISABLED_COLOR = new Color(160, 160, 160);
    private static final Color SETTING_COLOR = new Color(220, 220, 220);
    private static final Color ACCENT_COLOR = new Color(89, 255, 231, 180);

    private static final Supplier<MsdfFont> BIKO_FONT = Suppliers.memoize(() -> MsdfFont.builder().atlas("biko").data("biko").build());
    private Module selectedModule = null;

    // Скролл для каждой категории отдельно
    private final Map<ModuleCategory, Double> categoryScrollY = new HashMap<>();
    private final Map<ModuleCategory, Double> categoryMaxScroll = new HashMap<>();

    public ClickGuiFrame() {
        super(Text.of("Frame"));

        // Авто-центровка
        int screenWidth = MinecraftClient.getInstance().getWindow().getScaledWidth();

        int categoryCount = ModuleCategory.values().length;
        float totalWidth = categoryCount * (width + 10) - 10;

        x = (screenWidth - totalWidth) / 2f;
        y = 10; // всегда свер

        // Инициализируем скролл для всех категорий
        for (ModuleCategory category : ModuleCategory.values()) {
            categoryScrollY.put(category, 0.0);
            categoryMaxScroll.put(category, 0.0);
        }
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        float currentX = x;
        Matrix4f matrix = context.getMatrices().peek().getPositionMatrix();

        for (ModuleCategory category : ModuleCategory.values()) {
            List<Module> modules = ExortWare.getInstance().getModuleStorage().getCategory(category);

            // Считаем высоту контента категории
            float contentHeight = 0;
            if (selectedModule != null && selectedModule.getCategory() == category) {
                int visibleSettings = 0;
                for (Setting s : selectedModule.getSettings()) {
                    if (s.isVisible()) visibleSettings++;
                }
                contentHeight = (visibleSettings + 1) * (height + 2);
            } else {
                contentHeight = modules.size() * (height + 2);
            }

            float totalHeight = height + 5 + Math.min(contentHeight, 300); // Максимальная высота категории

            categoryMaxScroll.put(category, (double) Math.max(0, contentHeight - 300));

            // Рендер фона категории
            Builder.blur()
                    .size(new SizeState(width, totalHeight))
                    .radius(new QuadRadiusState(6))
                    .blurRadius(10f)
                    .color(new QuadColorState(new Color(20, 20, 20, 230)))
                    .build().render(matrix, currentX, y);

            drawCenteredText(matrix, category.name(), currentX, y, CATEGORY_COLOR);

            // Область скролла
            context.enableScissor(
                    (int) currentX,
                    (int) (y + height + 2),
                    (int) (currentX + width),
                    (int) (y + totalHeight)
            );

            float scrollY = categoryScrollY.get(category).floatValue();
            float elementY = y + height + 2 - scrollY;

            if (selectedModule != null && selectedModule.getCategory() == category) {
                drawBackBtn(matrix, currentX, elementY);
                elementY += height + 2;

                for (Setting setting : selectedModule.getSettings()) {
                    if (!setting.isVisible()) continue;
                    renderSetting(context, matrix, setting, currentX, elementY, mouseX, mouseY);
                    elementY += height + 2;
                }
            } else {
                for (Module module : modules) {
                    renderModuleBtn(context, matrix, module, currentX, elementY);
                    elementY += height + 2;
                }
            }

            context.disableScissor();
            currentX += width + 10;
        }
    }

    private void renderModuleBtn(DrawContext context, Matrix4f matrix, Module module, float x, float y) {
        Color textColor = module.isEnabled() ? ENABLED_COLOR : DISABLED_COLOR;

        if (module.isEnabled()) {
            context.fill((int)x + 2, (int)y + 4, (int)x + 4, (int)y + (int)height - 4, ACCENT_COLOR.getRGB());
        }

        drawText(matrix, module.getName(), x + 8, y + 6, textColor);
    }

    private void renderSetting(DrawContext context, Matrix4f matrix, Setting setting, float x, float y, int mx, int my) {
        drawText(matrix, setting.getName(), x + 6, y + 6, SETTING_COLOR);

        if (setting instanceof BooleanSetting bool) {
            float cbSize = 10;
            float cbX = x + width - 16;
            float cbY = y + (height / 2) - (cbSize / 2);

            context.fill((int) cbX, (int) cbY, (int) (cbX + cbSize), (int) (cbY + cbSize), 0xFF444444);
            if (bool.getValue()) {
                context.fill((int) cbX + 2, (int) cbY + 2, (int) (cbX + cbSize - 2), (int) (cbY + cbSize - 2), ACCENT_COLOR.getRGB());
            }
        } else if (setting instanceof NumberSetting num) {
            float sliderWidth = width - 12;
            float sx = x + 6;
            float sy = y + height - 4;
            float renderWidth = (float) ((num.getValue() - num.getMin()) / (num.getMax() - num.getMin()) * sliderWidth);

            context.fill((int) sx, (int) sy, (int) (sx + sliderWidth), (int) (sy + 2), 0xFF444444);
            context.fill((int) sx, (int) sy, (int) (sx + renderWidth), (int) (sy + 2), ACCENT_COLOR.getRGB());

            String val = String.format("%.1f", num.getValue());
            drawText(matrix, val, x + width - 35, y + 6, DISABLED_COLOR);
        } else if (setting instanceof ModeSetting mode) {
            String currentMode = mode.getValue();
            drawText(matrix, currentMode, x + width - (currentMode.length() * 5) - 10, y + 6, DISABLED_COLOR);
        }
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        float currentX = x;

        for (ModuleCategory category : ModuleCategory.values()) {
            if (mouseX >= currentX && mouseX <= currentX + width && mouseY >= y && mouseY <= y + 322) {
                double newScroll = categoryScrollY.get(category) - verticalAmount * 20;
                double maxScroll = categoryMaxScroll.get(category);

                if (newScroll < 0) newScroll = 0;
                if (newScroll > maxScroll) newScroll = maxScroll;

                categoryScrollY.put(category, newScroll);
                return true;
            }
            currentX += width + 10;
        }

        return false;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        float currentX = x;

        for (ModuleCategory category : ModuleCategory.values()) {
            if (HoverUtil.isHovered(mouseX, mouseY, currentX, y, width, 322)) {
                float scrollY = categoryScrollY.get(category).floatValue();
                float elementY = y + height + 2 - scrollY;

                if (selectedModule != null && selectedModule.getCategory() == category) {
                    if (HoverUtil.isHovered(mouseX, mouseY, currentX, elementY, width, height)) {
                        selectedModule = null;
                        return true;
                    }
                    elementY += height + 2;

                    for (Setting setting : selectedModule.getSettings()) {
                        if (!setting.isVisible()) continue;

                        if (HoverUtil.isHovered(mouseX, mouseY, currentX, elementY, width, height)) {
                            if (setting instanceof NumberSetting num) {
                                double percent = (mouseX - (currentX + 6)) / (width - 12);
                                percent = Math.min(1, Math.max(0, percent));
                                double val = num.getMin() + (percent * (num.getMax() - num.getMin()));
                                num.setValue(val);
                            } else {
                                handleSettingClick(setting);
                            }
                            return true;
                        }
                        elementY += height + 2;
                    }
                } else {
                    for (Module module : ExortWare.getInstance().getModuleStorage().getCategory(category)) {
                        if (HoverUtil.isHovered(mouseX, mouseY, currentX, elementY, width, height)) {
                            if (button == 0) module.toggle();
                            else if (button == 1) selectedModule = module;
                            return true;
                        }
                        elementY += height + 2;
                    }
                }
            }
            currentX += width + 10;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    private void handleSettingClick(Setting setting) {
        if (setting instanceof BooleanSetting bool) {
            bool.toggle();
        } else if (setting instanceof ModeSetting mode) {
            mode.cycle();
        }
    }

    private void drawText(Matrix4f matrix, String text, float x, float y, Color color) {
        Builder.text().text(text).color(color).size(9f).font(BIKO_FONT.get()).thickness(0.05F).build().render(matrix, x, y);
    }

    private void drawCenteredText(Matrix4f matrix, String text, float x, float y, Color color) {
        drawText(matrix, text, x + (width / 2) - 30, y + 6, color);
    }

    private void drawBackBtn(Matrix4f matrix, float x, float y) {
        drawText(matrix, "<- Back", x + 6, y + 6, CATEGORY_COLOR);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}