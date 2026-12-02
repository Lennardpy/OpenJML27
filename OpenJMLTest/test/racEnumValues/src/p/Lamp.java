package p;

public class Lamp {
    public enum Setting {OFF, LOW, MEDIUM, HIGH}

    private Setting setting = Setting.OFF;

    public void next() {
        Setting[] values = Setting.values();
        setting = values[(setting.ordinal() + 1) % values.length];
    }

    public static void main(String[] args) {
        Lamp lamp = new Lamp();
        for (int i = 0; i < 5; i++) {
            System.out.print(lamp.setting + " ");
            lamp.next();
        }
        System.out.println(Setting.valueOf("HIGH").ordinal());
    }
}
