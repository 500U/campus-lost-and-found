public final class AdminUser extends User {
    private static final long serialVersionUID = 1L;

    public AdminUser(String id, String name, String password) {
        super(id, name, password);
    }

    @Override
    public UserRole getRole() {
        return UserRole.ADMIN;
    }

    @Override
    public String getHomeTitle() {
        return "Administrator Dashboard";
    }
}
