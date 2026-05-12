package fun.exort.module.list.render.hud;

import com.google.common.base.Suppliers;
import fun.exort.ExortWare;
import fun.exort.module.Module;
import fun.exort.util.render.builders.Builder;
import fun.exort.util.render.builders.states.QuadColorState;
import fun.exort.util.render.builders.states.QuadRadiusState;
import fun.exort.util.render.builders.states.SizeState;
import fun.exort.util.render.msdf.MsdfFont;
import fun.exort.util.render.renderers.impl.BuiltBlur;
import net.minecraft.client.gui.DrawContext;
import org.joml.Matrix4f;

import java.awt.*;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Supplier;

public class ArrayListElement extends HudElement {

    private static final Supplier<MsdfFont> BIKO_FONT = Suppliers.memoize(() ->
            MsdfFont.builder().atlas("biko").data("biko").build()
    );

    private List<Module> enabledModules = new ArrayList<>();

    public ArrayListElement() {
        super("Active Modules", 5, 200);
    }

    private void updateModules() {
        enabledModules.clear();
        for (Module module : ExortWare.getInstance().getModuleStorage().getModules()) {
            if (module.isEnabled() && !module.getName().equals("Hud")) {
                enabledModules.add(module);
            }
        }
        enabledModules.sort((a, b) ->
                Integer.compare(b.getName().length(), a.getName().length())
        );
    }

    @Override
    public void updateSize() {
        updateModules();

        float maxWidth = 0;
        float totalHeight = 18;

        float headerWidth = mc.textRenderer.getWidth("Active Modules");
        maxWidth = headerWidth + 30;

        for (Module module : enabledModules) {
            float width = mc.textRenderer.getWidth(module.getName()) + 25;
            if (width > maxWidth) maxWidth = width;
            totalHeight += 16;
        }

        currentWidth = maxWidth + 10;
        currentHeight = totalHeight;
    }

    @Override
    public void render(DrawContext context) {
        if (!enabled) return;
        updateModules();
        updateSize();

        if (enabledModules.isEmpty()) return;

        Matrix4f matrix = context.getMatrices().peek().getPositionMatrix();

        float headerHeight = 18;
        float itemHeight = 15;

        // Фон заголовка
        BuiltBlur headerBlur = Builder.blur()
                .size(new SizeState(currentWidth, headerHeight))
                .color(new QuadColorState(new Color(30, 30, 30, 200)))
                .radius(new QuadRadiusState(6))
                .smoothness(1f)
                .blurRadius(8)
                .build();
        headerBlur.render(matrix, x, y);

        // Текст заголовка
        context.drawText(mc.textRenderer, "Active Modules", (int)x + 8, (int)y + 5, new Color(89, 255, 231).getRGB(), false);

        float currentY = y + headerHeight + 2;

        for (Module module : enabledModules) {
            String moduleName = module.getName();

            // Фон для каждого модуля
            BuiltBlur itemBlur = Builder.blur()
                    .size(new SizeState(currentWidth, itemHeight))
                    .color(new QuadColorState(new Color(30, 30, 30, 180)))
                    .radius(new QuadRadiusState(4))
                    .smoothness(1f)
                    .blurRadius(6)
                    .build();
            itemBlur.render(matrix, x, currentY);

            // Текст модуля (белый, без цветов)
            context.drawText(mc.textRenderer, moduleName, (int)x + 8, (int)currentY + 4, Color.WHITE.getRGB(), false);

            currentY += itemHeight + 1;
        }
    }
}