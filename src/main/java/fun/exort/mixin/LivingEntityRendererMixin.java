package fun.exort.mixin;

import com.mojang.blaze3d.systems.RenderSystem;
import fun.exort.ExortWare;
import fun.exort.module.list.render.SeeInvisible;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntityRenderer.class)
public class LivingEntityRendererMixin {

    @Inject(method = "isVisible", at = @At("HEAD"), cancellable = true)
    private void isVisible(LivingEntityRenderState state, CallbackInfoReturnable<Boolean> cir) {
        SeeInvisible module = (SeeInvisible) ExortWare.getInstance()
                .getModuleStorage().getModuleByName("SeeInvisible");

        if (module != null && module.isEnabled() && state.invisible) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "render", at = @At("HEAD"))
    private void preRender(LivingEntityRenderState state, MatrixStack matrixStack, VertexConsumerProvider vertexConsumerProvider, int i, CallbackInfo ci) {
        SeeInvisible module = (SeeInvisible) ExortWare.getInstance()
                .getModuleStorage().getModuleByName("SeeInvisible");

        if (module != null && module.isEnabled() && state.invisible) {
            float alpha = module.opacity.getFloatValue();
            RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, alpha);
        }
    }

    @Inject(method = "render", at = @At("RETURN"))
    private void postRender(LivingEntityRenderState state, MatrixStack matrixStack, VertexConsumerProvider vertexConsumerProvider, int i, CallbackInfo ci) {
        RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f);
    }
}
