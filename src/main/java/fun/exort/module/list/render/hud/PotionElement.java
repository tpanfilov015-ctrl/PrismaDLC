package fun.exort.module.list.render.hud;

import com.google.common.base.Suppliers;
import fun.exort.util.render.builders.Builder;
import fun.exort.util.render.builders.states.QuadColorState;
import fun.exort.util.render.builders.states.QuadRadiusState;
import fun.exort.util.render.builders.states.SizeState;
import fun.exort.util.render.msdf.MsdfFont;
import fun.exort.util.render.renderers.impl.BuiltBlur;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.effect.StatusEffectInstance;
import org.joml.Matrix4f;

import java.awt.*;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Supplier;

public class PotionElement extends HudElement {

    private static final Supplier<MsdfFont> BIKO_FONT = Suppliers.memoize(() ->
            MsdfFont.builder().atlas("biko").data("biko").build()
    );

    private List<StatusEffectInstance> potions = new ArrayList<>();

    public PotionElement() {
        super("Active Potions", 5, 150);
    }

    private void updatePotions() {
        potions.clear();
        if (mc.player == null) return;
        potions.addAll(mc.player.getActiveStatusEffects().values());
        potions.sort(Comparator.comparing(
                p -> p.getEffectType().value().getName().getString().toLowerCase()
        ));
    }

    private String getRomanNumeral(int num) {
        switch (num) {
            case 1: return "I";
            case 2: return "II";
            case 3: return "III";
            case 4: return "IV";
            case 5: return "V";
            default: return String.valueOf(num);
        }
    }

    private String formatDuration(int ticks) {
        int seconds = ticks / 20;
        int minutes = seconds / 60;
        int secs = seconds % 60;
        if (minutes > 0) {
            return minutes + ":" + String.format("%02d", secs);
        }
        return secs + "s";
    }

    @Override
    public void updateSize() {
        updatePotions();

        float maxWidth = 0;
        float totalHeight = 18;

        float headerWidth = mc.textRenderer.getWidth("Active Potions");
        maxWidth = headerWidth + 30;

        for (StatusEffectInstance effect : potions) {
            String name = effect.getEffectType().value().getName().getString();
            int level = effect.getAmplifier() + 1;
            String duration = formatDuration(effect.getDuration());
            String roman = getRomanNumeral(level);
            String line = name + " " + roman + " - " + duration;
            float width = mc.textRenderer.getWidth(line) + 25;
            if (width > maxWidth) maxWidth = width;
            totalHeight += 16;
        }

        currentWidth = maxWidth + 10;
        currentHeight = totalHeight;
    }

    @Override
    public void render(DrawContext context) {
        if (!enabled) return;
        updatePotions();
        updateSize();

        if (potions.isEmpty()) return;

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

        // Текст заголовка (стандартный)
        context.drawText(mc.textRenderer, "Active Potions", (int)x + 8, (int)y + 5, new Color(89, 255, 231).getRGB(), false);

        float currentY = y + headerHeight + 2;

        for (StatusEffectInstance effect : potions) {
            String name = effect.getEffectType().value().getName().getString();
            int level = effect.getAmplifier() + 1;
            String duration = formatDuration(effect.getDuration());
            String roman = getRomanNumeral(level);
            String displayText = name + " " + roman + " - " + duration;

            // Фон для каждого зелья
            BuiltBlur itemBlur = Builder.blur()
                    .size(new SizeState(currentWidth, itemHeight))
                    .color(new QuadColorState(new Color(30, 30, 30, 180)))
                    .radius(new QuadRadiusState(4))
                    .smoothness(1f)
                    .blurRadius(6)
                    .build();
            itemBlur.render(matrix, x, currentY);

            // Текст зелья (стандартный)
            context.drawText(mc.textRenderer, displayText, (int)x + 8, (int)currentY + 4, Color.WHITE.getRGB(), false);

            currentY += itemHeight + 1;
        }
    }
}