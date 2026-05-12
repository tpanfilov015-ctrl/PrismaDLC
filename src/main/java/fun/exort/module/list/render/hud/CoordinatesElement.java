package fun.exort.module.list.render.hud;

import com.google.common.base.Suppliers;
import fun.exort.util.render.builders.Builder;
import fun.exort.util.render.builders.states.QuadColorState;
import fun.exort.util.render.builders.states.QuadRadiusState;
import fun.exort.util.render.builders.states.SizeState;
import fun.exort.util.render.msdf.MsdfFont;
import fun.exort.util.render.renderers.impl.BuiltBlur;
import fun.exort.util.render.renderers.impl.BuiltText;
import net.minecraft.client.gui.DrawContext;
import org.joml.Matrix4f;

import java.awt.*;
import java.util.function.Supplier;

public class CoordinatesElement extends HudElement {

    private static final Supplier<MsdfFont> BIKO_FONT = Suppliers.memoize(() ->
            MsdfFont.builder().atlas("biko").data("biko").build()
    );

    private String currentText = "";

    public CoordinatesElement() {
        super("", 5, 100);
    }

    @Override
    public void updateSize() {
        if (mc.player == null) return;
        String x = String.format("%.1f", mc.player.getX());
        String y = String.format("%.1f", mc.player.getY());
        String z = String.format("%.1f", mc.player.getZ());
        currentText = "X: " + x + "  Y: " + y + "  Z: " + z;
        currentWidth = BIKO_FONT.get().getWidth(currentText, 10) + 20;
        currentHeight = 20;
    }

    @Override
    public void render(DrawContext context) {
        if (!enabled || mc.player == null) return;
        updateSize();

        Matrix4f matrix = context.getMatrices().peek().getPositionMatrix();

        BuiltBlur blur = Builder.blur()
                .size(new SizeState(currentWidth, currentHeight))
                .color(new QuadColorState(new Color(30, 30, 30, 200)))
                .radius(new QuadRadiusState(6))
                .smoothness(1f)
                .blurRadius(8)
                .build();
        blur.render(matrix, x, y);

        BuiltText builtText = Builder.text()
                .font(BIKO_FONT.get())
                .size(10)
                .text(currentText)
                .thickness(0.02f)
                .color(Color.WHITE.getRGB())
                .build();
        builtText.render(matrix, x + 8, y + 5.5f);
    }
}