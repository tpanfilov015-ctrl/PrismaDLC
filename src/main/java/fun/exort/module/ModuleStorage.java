package fun.exort.module;

import fun.exort.module.list.combat.*;
//import fun.exort.module.list.movement.*;
import fun.exort.module.list.player.*;
import fun.exort.module.list.render.*;
import fun.exort.module.list.render.hud.*;

import java.util.ArrayList;
import java.util.List;

public class ModuleStorage {
    private final List<Module> modules = new ArrayList<>();

    public void injectRegisterModules() {
        modules.addAll(List.of(
                new FullBright(),
                new ClickGui(),
                new FakePlayer(),
                new Hud(),
                new TriggerBot(),
                new NoRender(),
                new BlockESP(),
                new TargetESP(),
                new SeeInvisible()
        ));
    }

    public List<Module> getModules() {
        return modules;
    }

    public List<Module> getCategory(ModuleCategory category) {
        return modules.stream()
                .filter(module -> module.getCategory().equals(category))
                .toList();
    }

    public <T extends Module> T get(final Class<T> clazz) {
        return modules.stream()
                .filter(module -> clazz.isAssignableFrom(module.getClass()))
                .map(clazz::cast)
                .findFirst()
                .orElse(null);
    }

    public <T extends Module> T getModuleByClass(Class<T> clazz) {
        return get(clazz);
    }

    // ← ДОБАВЬ ЭТОТ МЕТОД:
    public Module getModuleByName(String name) {
        for (Module module : modules) {
            if (module.getName().equalsIgnoreCase(name)) {
                return module;
            }
        }
        return null;
    }
}