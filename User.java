import java.io.Serializable;

public abstract class User implements Serializable, Validatable {
    private static final long serialVersionUID = 1L;

    private final String id;
    private final String name;
    private final String password;

    protected User(String id, String name, String password) {
        this.id = id.trim();
        this.name = name.trim();
        this.password = password;
    }

    public final String getId() {
        return id;
    }

    public final String getName() {
        return name;
    }

    public final boolean passwordMatches(String enteredPassword) {
        return password.equals(enteredPassword);
    }

    public abstract UserRole getRole();

    public abstract String getHomeTitle();

    @Override
    public void validate() throws PortalValidationException {
        if (id.isEmpty() || name.isEmpty() || password.isEmpty()) {
            throw new PortalValidationException("Name, ID, and password are required.");
        }
    }
}
