import java.io.IOException;

public interface PortalRepository {
    PortalData load() throws IOException, ClassNotFoundException;
    void save(PortalData data) throws IOException;
}
