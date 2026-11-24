public final class UserFactory {
    private UserFactory() {
    }

    public static User create(UserRole role, String id, String name, String password) {
        switch (role) {
            case ADMIN:
                return new AdminUser(id, name, password);
            case STUDENT:
                return new StudentUser(id, name, password);
            case FACULTY:
                return new FacultyUser(id, name, password);
            case STAFF:
                return new StaffUser(id, name, password);
            default:
                throw new IllegalArgumentException("Unsupported user role: " + role);
        }
    }
}
