public enum ItemType {
    LOST("Lost"),
    FOUND("Found");

    private final String label;

    ItemType(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public static ItemType fromLabel(String label) {
        for (ItemType type : values()) {
            if (type.label.equalsIgnoreCase(label)) return type;
        }
        throw new IllegalArgumentException("Unknown item type: " + label);
    }
}
