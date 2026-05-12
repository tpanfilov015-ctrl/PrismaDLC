package fun.exort.module.settings;

import fun.exort.module.Module;

public abstract class Setting {
    private final String name;
    private final Module parent;
    private boolean visible = true;

    public Setting(String name, Module parent) {
        this.name = name;
        this.parent = parent;
    }

    public String getName() {
        return name;
    }

    public Module getParent() {
        return parent;
    }

    public boolean isVisible() {
        return visible;
    }

    public void setVisible(boolean visible) {
        this.visible = visible;
    }

    public abstract String getValueAsString();
    public abstract void setValueFromString(String value);
}