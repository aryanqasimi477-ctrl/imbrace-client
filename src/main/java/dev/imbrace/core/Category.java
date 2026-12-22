package dev.imbrace.core;

public enum Category {
    COMBAT("Combat"),
    MOVEMENT("Movement"),
    PLAYER("Player"),
    VISUALS("Visuals"),
    MISC("Misc");

    public final String label;
    Category(String label) { this.label = label; }
}
