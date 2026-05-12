package fun.exort;

import com.google.common.eventbus.EventBus;
import com.google.common.eventbus.Subscribe;
import fun.exort.event.list.EventKeyInput;
import fun.exort.module.Module;
import fun.exort.module.ModuleStorage;
import fun.exort.util.input.MouseHandler;
import net.fabricmc.api.ModInitializer;
import net.minecraft.client.MinecraftClient;

public class ExortWare implements ModInitializer {

	// Сделано public для исправления ошибки "package does not exist"
	public static ExortWare instance;
	private final EventBus eventBus;
	private final ModuleStorage moduleStorage;

	public ExortWare() {
		instance = this;
		this.eventBus = new EventBus();
		this.moduleStorage = new ModuleStorage();
	}

	@Override
	public void onInitialize() {
		instance = this; // Гарантируем инициализацию
		eventBus.register(this);
		getModuleStorage().injectRegisterModules();
		MouseHandler.init();
	}

	public static ExortWare getInstance() {
		return instance;
	}

	public EventBus getEventBus() {
		return eventBus;
	}

	public ModuleStorage getModuleStorage() {
		return moduleStorage;
	}

	@Subscribe
	private void onModuleKeyPressed(EventKeyInput event) {
		if (MinecraftClient.getInstance().currentScreen != null) return;

		for (Module module : getModuleStorage().getModules()) {
			if (event.getAction() == 1) { // GLFW_PRESS
				if (module.getKeybind() == event.getKey()) {
					module.toggle();
				}
			}
		}
	}
}