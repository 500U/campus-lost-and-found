public enum UserRole {
    ADMIN("Administrator"),
    STUDENT("Student"),
    FACULTY("Faculty"),
    STAFF("Staff");

    private final String label;

    UserRole(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    @Override
    public String toString() {
        return label;
    }
}
