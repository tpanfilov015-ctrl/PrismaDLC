package fun.exort.module.settings;

import fun.exort.module.Module;
import java.awt.Color;

public class ColorSetting extends Setting {
    private Color value;
    private boolean rainbow;

    public ColorSetting(String name, Module parent, Color defaultValue) {
        super(name, parent);
        this.value = defaultValue;
        this.rainbow = false;
    }

    public Color getValue() {
        if (rainbow) {
            float hue = (System.currentTimeMillis() % 10000) / 10000f;
            return Color.getHSBColor(hue, 1f, 1f);
        }
        return value;
    }

    public void setValue(Color value) {
        this.value = value;
    }

    public boolean isRainbow() {
        return rainbow;
    }

    public void setRainbow(boolean rainbow) {
        this.rainbow = rainbow;
    }

    @Override
    public void setValueFromString(String string) {
        try {
            if (string.startsWith("#")) {
                value = Color.decode(string);
            } else {
                String[] rgb = string.split(",");
                if (rgb.length == 3) {
                    value = new Color(Integer.parseInt(rgb[0]), Integer.parseInt(rgb[1]), Integer.parseInt(rgb[2]));
                }
            }
        } catch (Exception e) {}
    }

    @Override
    public String getValueAsString() {
        return String.format("%d,%d,%d", value.getRed(), value.getGreen(), value.getBlue());
    }
}