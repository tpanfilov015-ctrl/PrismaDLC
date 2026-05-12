package fun.exort.module.list.render;

import fun.exort.ExortWare;
import fun.exort.module.Module;
import fun.exort.module.ModuleCategory;
import fun.exort.module.ModuleInformation;

@ModuleInformation(moduleName = "SeeInvisible", moduleCategory = ModuleCategory.VISUALS)
public class SeeInvisible extends Module {

    public SeeInvisible() {
        ExortWare.getInstance().getEventBus().register(this);
    }
}