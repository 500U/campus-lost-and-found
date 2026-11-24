public enum ItemStatus {
    OPEN("Open"),
    MATCHED("Matched"),
    CLAIM_REQUESTED("Claim Requested"),
    CLAIMED("Claimed");

    private final String label;

    ItemStatus(String label) {
        this.label = label;
    }

    @Override
    public String toString() {
        return label;
    }
}
