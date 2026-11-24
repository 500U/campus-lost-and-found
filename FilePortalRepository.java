import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

public final class FilePortalRepository implements PortalRepository {
    private final File dataFile;

    public FilePortalRepository() {
        this(new File("portal-data.ser"));
    }

    public FilePortalRepository(File dataFile) {
        this.dataFile = dataFile;
    }

    @Override
    public PortalData load() throws IOException, ClassNotFoundException {
        if (!dataFile.exists()) return null;
        try (ObjectInputStream input = new ObjectInputStream(new FileInputStream(dataFile))) {
            Object value = input.readObject();
            if (!(value instanceof PortalData)) {
                throw new IOException("Saved data file has an unexpected format.");
            }
            return (PortalData) value;
        }
    }

    @Override
    public void save(PortalData data) throws IOException {
        try (ObjectOutputStream output = new ObjectOutputStream(new FileOutputStream(dataFile))) {
            output.writeObject(data);
        }
    }
}
