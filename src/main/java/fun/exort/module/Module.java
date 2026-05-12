package fun.exort.module;

import fun.exort.ExortWare;
import fun.exort.module.settings.Setting;
import net.minecraft.client.MinecraftClient;

import java.util.ArrayList;
import java.util.List;

public class Module {
    private String name, desc;
    private ModuleCategory category;
    private int keybind;
    private boolean enabled;

    public final MinecraftClient mc = MinecraftClient.getInstance();
    private final List<Setting> settings = new ArrayList<>();

    public Module() {
        ModuleInformation information = getClass().getAnnotation(ModuleInformation.class);
        if (information != null) {
            this.name = information.moduleName();
            this.desc = information.moduleDesc();
            this.category = information.moduleCategory();
            this.keybind = information.moduleKeybind();
        } else {
            this.name = getClass().getSimpleName();
            this.category = ModuleCategory.MISC;
        }
    }

    public void setEnabled(boolean enabled) {
        if (this.enabled == enabled) return;
        this.enabled = enabled;

        if (enabled) {
            ExortWare.getInstance().getEventBus().register(this);
            onEnable();
            System.out.println("[Module System] " + name + " зарегистрирован в EventBus.");
        } else {
            ExortWare.getInstance().getEventBus().unregister(this);
            onDisable();
            System.out.println("[Module System] " + name + " отписан от EventBus.");
        }
    }

    public void onEnable() {}
    public void onDisable() {}

    public void toggle() {
        setEnabled(!this.enabled);
    }

    // --- МЕТОДЫ ДЛЯ НАСТРОЕК ---

    // Этот метод исправит ошибки в TriggerBot, Hud и других модулях
    public void addSetting(Setting setting) {
        this.settings.add(setting);
    }

    // Этот метод используется в твоем новом BlockESP
    public void addSettings(Setting... settings) {
        for (Setting s : settings) {
            this.settings.add(s);
        }
    }

    // ---------------------------

    public List<Setting> getSettings() {
        return settings;
    }

    public String getName() { return name; }
    public String getDesc() { return desc; }
    public ModuleCategory getCategory() { return category; }
    public int getKeybind() { return keybind; }
    public void setKeybind(int keybind) { this.keybind = keybind; }
    public boolean isEnabled() { return enabled; }
}