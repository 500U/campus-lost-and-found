public final class StaffUser extends User {
    private static final long serialVersionUID = 1L;

    public StaffUser(String id, String name, String password) {
        super(id, name, password);
    }

    @Override
    public UserRole getRole() {
        return UserRole.STAFF;
    }

    @Override
    public String getHomeTitle() {
        return "Staff Dashboard";
    }
}
