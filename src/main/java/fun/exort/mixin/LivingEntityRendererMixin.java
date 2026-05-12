package fun.exort.mixin;

import com.mojang.blaze3d.systems.RenderSystem;
import fun.exort.ExortWare;
import fun.exort.module.list.render.SeeInvisible;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntityRenderer.class)
public class LivingEntityRendererMixin {

    @Inject(method = "isVisible", at = @At("HEAD"), cancellable = true)
    private void isVisible(LivingEntity entity, CallbackInfoReturnable<Boolean> cir) {
        SeeInvisible module = (SeeInvisible) ExortWare.getInstance()
                .getModuleStorage().getModuleByName("SeeInvisible");

        if (module != null && module.isEnabled() && entity.isInvisible()) {
            cir.setReturnValue(true);
            RenderSystem.setShaderColor(1, 1, 1, 0.5f);
        }
    }
}