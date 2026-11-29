import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class PortalData implements Serializable {
    private static final long serialVersionUID = 1L;

    private final ArrayList<User> users = new ArrayList<>();
    private final ArrayList<Item> items = new ArrayList<>();
    private final ArrayList<Claim> claims = new ArrayList<>();
    private int nextItemId = 1;
    private int nextClaimId = 1;

    public List<User> getUsers() {
        return Collections.unmodifiableList(users);
    }

    public List<Item> getItems() {
        return Collections.unmodifiableList(items);
    }

    public List<Claim> getClaims() {
        return Collections.unmodifiableList(claims);
    }

    public void addUser(User user) {
        users.add(user);
    }

    public Item addItem(ItemType type, String name, String description, String location,
                        String date, String reporterId) {
        Item item = new Item(nextItemId++, type, name, description, location, date, reporterId);
        items.add(item);
        return item;
    }

    public Claim addClaim(int itemId, String claimantId, String proof) {
        return addClaim(itemId, claimantId, proof, null);
    }

    public Claim addClaim(int itemId, String claimantId, String proof, Integer linkedLostReportId) {
        Claim claim = new Claim(nextClaimId++, itemId, claimantId, proof, linkedLostReportId);
        claims.add(claim);
        return claim;
    }

    public void removeItem(Item item) {
        items.remove(item);
    }

    public User findUser(String id) {
        return users.stream().filter(user -> user.getId().equalsIgnoreCase(id)).findFirst().orElse(null);
    }

    public Item findItem(int id) {
        return items.stream().filter(item -> item.getId() == id).findFirst().orElse(null);
    }

    public Claim findClaim(int id) {
        return claims.stream().filter(claim -> claim.getId() == id).findFirst().orElse(null);
    }
}
