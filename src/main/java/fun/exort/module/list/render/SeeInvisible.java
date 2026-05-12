package fun.exort.module.list.render;

import fun.exort.ExortWare;
import fun.exort.module.Module;
import fun.exort.module.ModuleCategory;
import fun.exort.module.ModuleInformation;
import fun.exort.module.settings.NumberSetting;

@ModuleInformation(moduleName = "SeeInvisible", moduleCategory = ModuleCategory.VISUALS)
public class SeeInvisible extends Module {

    public final NumberSetting opacity = new NumberSetting("Opacity", this, 0.5, 0.1, 1.0, 0.05);

    public SeeInvisible() {
        addSetting(opacity);
        ExortWare.getInstance().getEventBus().register(this);
    }
}