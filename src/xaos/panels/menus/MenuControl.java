package xaos.panels.menus;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import java.util.function.IntFunction;
import java.util.function.IntSupplier;

import xaos.utils.UtilFont;

/**
 * A setting that can be changed in the row of a menu
 */
public final class MenuControl {

    public enum Kind {
        CHECKBOX, SLIDER, CHOICE
    }

    private final Kind kind;
    private final int min;
    private final IntSupplier max;
    private final IntSupplier getter;
    private final IntConsumer setter;
    private final IntFunction<String> text;
    private BooleanSupplier enabled = () -> true;

    private MenuControl(Kind kind, int min, IntSupplier max, IntSupplier getter, IntConsumer setter, IntFunction<String> text) {
        this.kind = kind;
        this.min = min;
        this.max = max;
        this.getter = getter;
        this.setter = setter;
        this.text = text;
    }

    public static MenuControl checkbox(BooleanSupplier getter, Consumer<Boolean> setter) {
        return new MenuControl(Kind.CHECKBOX, 0, () -> 1, () -> getter.getAsBoolean() ? 1 : 0, value -> setter.accept(value == 1), value -> ""); //$NON-NLS-1$
    }

    /**
     * @param text the text shown for each value from min to max
     */
    public static MenuControl slider(int min, int max, IntSupplier getter, IntConsumer setter, IntFunction<String> text) {
        return new MenuControl(Kind.SLIDER, min, () -> max, getter, setter, text);
    }

    /**
     * Shows one value at a time, with an arrow at each side
     *
     * @param text the text shown for each value from 0 to max
     */
    public static MenuControl choice(IntSupplier max, IntSupplier getter, IntConsumer setter, IntFunction<String> text) {
        return new MenuControl(Kind.CHOICE, 0, max, getter, setter, text);
    }

    /**
     * @param condition the control can only be used while this is true
     */
    public MenuControl enabledWhen(BooleanSupplier condition) {
        enabled = condition;
        return this;
    }

    public boolean isEnabled() {
        return enabled.getAsBoolean();
    }

    public Kind getKind() {
        return kind;
    }

    public int getMin() {
        return min;
    }

    public int getMax() {
        return max.getAsInt();
    }

    public int getValue() {
        return Math.max(min, Math.min(getMax(), getter.getAsInt()));
    }

    /**
     * Changes the setting, unless it already has that value
     */
    public void setValue(int value) {
        int newValue = Math.max(min, Math.min(getMax(), value));
        if (newValue != getValue()) {
            setter.accept(newValue);
        }
    }

    public String getText() {
        return text.apply(getValue());
    }

    /**
     * @return the width of the longest text
     */
    public int getTextWidth() {
        int width = 0;
        for (int i = min; i <= getMax(); i++) {
            width = Math.max(width, UtilFont.getWidth(text.apply(i)));
        }
        return width;
    }
}
