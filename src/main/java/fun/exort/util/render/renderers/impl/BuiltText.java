package fun.exort.util.render.renderers.impl;

import fun.exort.util.render.msdf.MsdfFont;
import fun.exort.util.render.providers.ColorProvider;
import fun.exort.util.render.providers.ResourceProvider;
import org.joml.Matrix4f;

import com.mojang.blaze3d.systems.RenderSystem;

import fun.exort.util.render.renderers.IRenderer;
import net.minecraft.client.gl.Defines;
import net.minecraft.client.gl.ShaderProgram;
import net.minecraft.client.gl.ShaderProgramKey;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.BuiltBuffer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat.DrawMode;
import net.minecraft.client.render.VertexFormats;

public record BuiltText(
		MsdfFont font,
		String text,
		float size,
		float thickness,
		int color,
		float smoothness,
		float spacing,
		int outlineColor,
		float outlineThickness
) implements IRenderer {

	private static final ShaderProgramKey MSDF_FONT_SHADER_KEY = new ShaderProgramKey(
			ResourceProvider.getShaderIdentifier("msdf_font"),
			VertexFormats.POSITION_TEXTURE_COLOR, Defines.EMPTY);

	@Override
	public void render(Matrix4f matrix, float x, float y, float z) {
		// ЗАЩИТА: Если текст пустой или null, выходим СРАЗУ.
		// Это предотвратит вызов Tessellator и последующий краш BufferBuilder.
		if (this.text == null || this.text.isEmpty()) {
			return;
		}

		RenderSystem.enableBlend();
		RenderSystem.defaultBlendFunc();
		RenderSystem.disableCull();

		RenderSystem.setShaderTexture(0, this.font.getTextureId());

		boolean outlineEnabled = (this.outlineThickness > 0.0f);
		ShaderProgram shader = RenderSystem.setShader(MSDF_FONT_SHADER_KEY);

		if (shader != null) {
			if (shader.getUniform("Range") != null) shader.getUniform("Range").set(this.font.getAtlas().range());
			if (shader.getUniform("Thickness") != null) shader.getUniform("Thickness").set(this.thickness);
			if (shader.getUniform("Smoothness") != null) shader.getUniform("Smoothness").set(this.smoothness);
			if (shader.getUniform("Outline") != null) shader.getUniform("Outline").set(outlineEnabled ? 1 : 0);

			if (outlineEnabled) {
				float[] outlineComponents = ColorProvider.normalize(this.outlineColor);
				if (shader.getUniform("OutlineThickness") != null) shader.getUniform("OutlineThickness").set(this.outlineThickness);
				if (shader.getUniform("OutlineColor") != null) {
					shader.getUniform("OutlineColor").set(outlineComponents[0], outlineComponents[1],
							outlineComponents[2], outlineComponents[3]);
				}
			}
		}

		// Начинаем отрисовку
		BufferBuilder builder = Tessellator.getInstance().begin(DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);

		this.font.applyGlyphs(matrix, builder, this.text, this.size,
				(this.thickness + this.outlineThickness * 0.5f) * 0.5f * this.size, this.spacing,
				x, y + this.font.getMetrics().baselineHeight() * this.size, z, this.color);

		// В 1.21.4 end() может вернуть null или кинуть ошибку, если applyGlyphs ничего не записал
		try {
			BuiltBuffer builtBuffer = builder.end();
			if (builtBuffer != null) {
				BufferRenderer.drawWithGlobalProgram(builtBuffer);
			}
		} catch (IllegalStateException e) {
			// Если мы всё же попали сюда с пустым буфером — просто молчим
		}

		RenderSystem.setShaderTexture(0, 0);
		RenderSystem.enableCull();
		RenderSystem.disableBlend();
	}
}