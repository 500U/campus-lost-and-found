public final class StudentUser extends User {
    private static final long serialVersionUID = 1L;

    public StudentUser(String id, String name, String password) {
        super(id, name, password);
    }

    @Override
    public UserRole getRole() {
        return UserRole.STUDENT;
    }

    @Override
    public String getHomeTitle() {
        return "Student Dashboard";
    }
}
