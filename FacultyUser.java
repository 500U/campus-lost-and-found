public final class FacultyUser extends User {
    private static final long serialVersionUID = 1L;

    public FacultyUser(String id, String name, String password) {
        super(id, name, password);
    }

    @Override
    public UserRole getRole() {
        return UserRole.FACULTY;
    }

    @Override
    public String getHomeTitle() {
        return "Faculty Dashboard";
    }
}
