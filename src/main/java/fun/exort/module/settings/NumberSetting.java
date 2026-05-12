package fun.exort.module.settings;

import fun.exort.module.Module;

public class NumberSetting extends Setting {
    private double value;
    private final double min;
    private final double max;
    private final double step;
    private boolean visible = true;  // ← добавь это поле

    public NumberSetting(String name, Module parent, double defaultValue, double min, double max, double step) {
        super(name, parent);
        this.min = min;
        this.max = max;
        this.step = step;
        setValue(defaultValue);
    }

    public double getValue() {
        return value;
    }

    public int getIntValue() {
        return (int) value;
    }

    public float getFloatValue() {
        return (float) value;
    }

    public void setValue(double value) {
        double clampedValue = Math.max(min, Math.min(max, value));
        double steppedValue = Math.round(clampedValue / step) * step;
        this.value = roundToPlace(steppedValue, getDecimalPlaces(step));
    }

    public void increment() {
        setValue(value + step);
    }

    public void decrement() {
        setValue(value - step);
    }

    public double getMin() {
        return min;
    }

    public double getMax() {
        return max;
    }

    public double getStep() {
        return step;
    }

    // ← добавь эти методы:
    public boolean isVisible() {
        return visible;
    }

    public void setVisible(boolean visible) {
        this.visible = visible;
    }

    @Override
    public String getValueAsString() {
        if (value == (long) value) {
            return String.format("%d", (long) value);
        } else {
            return Double.toString(value);
        }
    }

    @Override
    public void setValueFromString(String value) {
        try {
            setValue(Double.parseDouble(value));
        } catch (NumberFormatException ignored) {}
    }

    private int getDecimalPlaces(double step) {
        String s = Double.toString(Math.abs(step));
        int decimalSeparator = s.indexOf('.');
        if (decimalSeparator < 0) return 0;
        return s.length() - decimalSeparator - 1;
    }

    private double roundToPlace(double value, int places) {
        if (places < 0) return value;
        long factor = (long) Math.pow(10, places);
        return (double) Math.round(value * factor) / factor;
    }
}