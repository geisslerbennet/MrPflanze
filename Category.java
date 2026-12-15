package dev.voidclient.module;
public enum Category {
    COMBAT("Combat"), PLAYER("Player"), RENDER("Render"),
    MOVEMENT("Movement"), VISUALS("Visuals"), MISC("Misc");
    private final String label;
    Category(String label) { this.label = label; }
    public String label() { return label; }
}
