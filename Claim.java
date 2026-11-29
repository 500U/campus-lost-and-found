import java.io.Serializable;

public final class Claim implements Serializable, Validatable {
    private static final long serialVersionUID = 1L;

    private final int id;
    private final int itemId;
    private final String claimantId;
    private final String proof;
    private final Integer linkedLostReportId;
    private ClaimStatus status;

    public Claim(int id, int itemId, String claimantId, String proof) {
        this(id, itemId, claimantId, proof, null);
    }

    public Claim(int id, int itemId, String claimantId, String proof, Integer linkedLostReportId) {
        this.id = id;
        this.itemId = itemId;
        this.claimantId = claimantId.trim();
        this.proof = proof.trim();
        this.linkedLostReportId = linkedLostReportId;
        this.status = ClaimStatus.PENDING;
    }

    public int getId() { return id; }
    public int getItemId() { return itemId; }
    public String getClaimantId() { return claimantId; }
    public String getProof() { return proof; }
    public Integer getLinkedLostReportId() { return linkedLostReportId; }
    public ClaimStatus getStatus() { return status; }

    public void setStatus(ClaimStatus status) {
        this.status = status;
    }

    @Override
    public void validate() throws PortalValidationException {
        if (claimantId.isEmpty() || proof.isEmpty()) {
            throw new PortalValidationException("Proof of ownership is required.");
        }
    }
}
