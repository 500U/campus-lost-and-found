import java.io.Serializable;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public final class Item implements Serializable, Validatable {
    private static final long serialVersionUID = 1L;

    private final int id;
    private final ItemType type;
    private final String reporterId;
    private String name;
    private String description;
    private String location;
    private String date;
    private ItemStatus status;
    private Integer matchedItemId;

    public Item(int id, ItemType type, String name, String description, String location,
                String date, String reporterId) {
        this.id = id;
        this.type = type;
        this.name = name.trim();
        this.description = description.trim();
        this.location = location.trim();
        this.date = date.trim();
        this.reporterId = reporterId.trim();
        this.status = ItemStatus.OPEN;
    }

    public int getId() { return id; }
    public ItemType getType() { return type; }
    public String getReporterId() { return reporterId; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public String getLocation() { return location; }
    public String getDate() { return date; }
    public ItemStatus getStatus() { return status; }
    public Integer getMatchedItemId() { return matchedItemId; }

    public void setStatus(ItemStatus status) {
        this.status = status;
    }

    public void setMatchedItemId(Integer matchedItemId) {
        this.matchedItemId = matchedItemId;
    }

    public void updateDetails(String name, String description, String location, String date) {
        this.name = name.trim();
        this.description = description.trim();
        this.location = location.trim();
        this.date = date.trim();
    }

    @Override
    public void validate() throws PortalValidationException {
        if (name.isEmpty() || description.isEmpty() || location.isEmpty() || reporterId.isEmpty()) {
            throw new PortalValidationException("Item name, description, and location are required.");
        }
        try {
            LocalDate reportDate = LocalDate.parse(date);
            if (reportDate.isAfter(LocalDate.now())) {
                throw new PortalValidationException("The report date cannot be in the future.");
            }
        } catch (DateTimeParseException ex) {
            throw new PortalValidationException("Enter a valid date in YYYY-MM-DD format.");
        }
    }

    @Override
    public String toString() {
        return name + " — " + description;
    }
}
