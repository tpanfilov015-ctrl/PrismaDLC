package fun.exort.module.list.render;

import fun.exort.ExortWare;
import fun.exort.module.Module;
import fun.exort.module.ModuleCategory;
import fun.exort.module.ModuleInformation;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;

@ModuleInformation(moduleName = "FullBright", moduleCategory = ModuleCategory.VISUALS)
public class FullBright extends Module {

    public FullBright() {
        ExortWare.getInstance().getEventBus().register(this);
    }

    @Override
    public void onEnable() {
        if (mc.player != null) {
            mc.player.addStatusEffect(new StatusEffectInstance(
                    StatusEffects.NIGHT_VISION,
                    -1,  // бесконечно
                    0,   // уровень 1
                    false, false, false
            ));
        }
    }

    @Override
    public void onDisable() {
        if (mc.player != null) {
            mc.player.removeStatusEffect(StatusEffects.NIGHT_VISION);
        }
    }
}