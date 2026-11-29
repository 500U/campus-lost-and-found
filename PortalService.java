public final class PortalService {
    private PortalService() {
    }

    public static boolean hasRejectedClaim(PortalData data, int itemId, String claimantId) {
        return data.getClaims().stream().anyMatch(claim -> claim.getItemId() == itemId
                && claim.getClaimantId().equalsIgnoreCase(claimantId)
                && claim.getStatus() == ClaimStatus.REJECTED);
    }

    public static Claim submitClaim(PortalData data, int itemId, String claimantId, String proof)
            throws PortalValidationException {
        return submitClaim(data, itemId, claimantId, proof, null);
    }

    public static Claim submitClaim(PortalData data, int itemId, String claimantId, String proof,
                                    Integer linkedLostReportId) throws PortalValidationException {
        Item item = data.findItem(itemId);
        if (item == null || item.getType() != ItemType.FOUND
                || (item.getStatus() != ItemStatus.OPEN && item.getStatus() != ItemStatus.MATCHED)) {
            throw new PortalValidationException("This found item is not available to claim.");
        }
        if (item.getReporterId().equalsIgnoreCase(claimantId)) {
            throw new PortalValidationException("You cannot claim an item you reported finding.");
        }
        if (hasRejectedClaim(data, itemId, claimantId)) {
            throw new PortalValidationException("Your claim for this item was already rejected.");
        }
        if (linkedLostReportId != null) {
            Item lostReport = data.findItem(linkedLostReportId);
            boolean ownsLostReport = lostReport != null
                    && lostReport.getType() == ItemType.LOST
                    && lostReport.getReporterId().equalsIgnoreCase(claimantId);
            boolean openReport = ownsLostReport && lostReport.getStatus() == ItemStatus.OPEN;
            boolean matchedReport = ownsLostReport && lostReport.getStatus() == ItemStatus.MATCHED
                    && lostReport.getMatchedItemId() != null
                    && lostReport.getMatchedItemId() == item.getId()
                    && item.getStatus() == ItemStatus.MATCHED;
            if (!openReport && !matchedReport) {
                throw new PortalValidationException(
                        "Choose one of your own Open lost reports or its matched found item.");
            }
        }
        Claim candidate = new Claim(0, itemId, claimantId, proof, linkedLostReportId);
        candidate.validate();
        item.setStatus(ItemStatus.CLAIM_REQUESTED);
        return data.addClaim(itemId, claimantId, proof, linkedLostReportId);
    }

    public static void matchReports(Item lostItem, Item foundItem) throws PortalValidationException {
        if (lostItem.getId() == foundItem.getId()
                || lostItem.getType() != ItemType.LOST || foundItem.getType() != ItemType.FOUND
                || lostItem.getStatus() != ItemStatus.OPEN || foundItem.getStatus() != ItemStatus.OPEN) {
            throw new PortalValidationException("Choose one Open lost report and one Open found report.");
        }
        lostItem.setStatus(ItemStatus.MATCHED);
        foundItem.setStatus(ItemStatus.MATCHED);
        lostItem.setMatchedItemId(foundItem.getId());
        foundItem.setMatchedItemId(lostItem.getId());
    }

    public static void unmatchReport(PortalData data, Item item) throws PortalValidationException {
        Integer linkedId = item.getMatchedItemId();
        if (linkedId != null) {
            Item linkedItem = data.findItem(linkedId);
            Item foundItem = item.getType() == ItemType.FOUND ? item : linkedItem;
            if (foundItem != null && foundItem.getType() == ItemType.FOUND
                    && data.getClaims().stream().anyMatch(claim -> claim.getItemId() == foundItem.getId()
                            && claim.getStatus() == ClaimStatus.PENDING)) {
                throw new PortalValidationException(
                        "Resolve the pending claim before unmatching or deleting this report.");
            }
            if (linkedItem != null && linkedItem.getMatchedItemId() != null
                    && item.getId() == linkedItem.getMatchedItemId()) {
                linkedItem.setStatus(ItemStatus.OPEN);
                linkedItem.setMatchedItemId(null);
            }
        }
        item.setStatus(ItemStatus.OPEN);
        item.setMatchedItemId(null);
    }

    public static void reviewClaim(PortalData data, Claim claim, boolean approve)
            throws PortalValidationException {
        if (claim.getStatus() != ClaimStatus.PENDING) {
            throw new PortalValidationException("This claim has already been reviewed.");
        }
        Item foundItem = data.findItem(claim.getItemId());
        if (foundItem == null || foundItem.getType() != ItemType.FOUND) {
            throw new PortalValidationException("The found item for this claim no longer exists.");
        }
        if (foundItem.getStatus() != ItemStatus.CLAIM_REQUESTED) {
            throw new PortalValidationException("This item does not have an active claim request.");
        }

        claim.setStatus(approve ? ClaimStatus.APPROVED : ClaimStatus.REJECTED);
        if (approve) {
            foundItem.setStatus(ItemStatus.CLAIMED);
            Item lostReport = linkedLostReport(data, foundItem);
            if (lostReport != null) {
                if (lostReport.getReporterId().equalsIgnoreCase(claim.getClaimantId())) {
                    lostReport.setStatus(ItemStatus.CLAIMED);
                } else {
                    unmatchReport(data, foundItem);
                    foundItem.setStatus(ItemStatus.CLAIMED);
                }
            }
            Integer claimedLostReportId = claim.getLinkedLostReportId();
            if (claimedLostReportId != null) {
                Item claimedLostReport = data.findItem(claimedLostReportId);
                if (claimedLostReport != null
                        && claimedLostReport.getType() == ItemType.LOST
                        && claimedLostReport.getReporterId().equalsIgnoreCase(claim.getClaimantId())) {
                    Integer matchedFoundItemId = claimedLostReport.getMatchedItemId();
                    if (matchedFoundItemId != null) {
                        Item matchedFoundItem = data.findItem(matchedFoundItemId);
                        if (matchedFoundItem != null && matchedFoundItem.getType() == ItemType.FOUND) {
                            if (matchedFoundItem.getStatus() == ItemStatus.MATCHED) {
                                matchedFoundItem.setStatus(ItemStatus.OPEN);
                            }
                            matchedFoundItem.setMatchedItemId(null);
                        }
                        claimedLostReport.setMatchedItemId(null);
                    }
                    claimedLostReport.setStatus(ItemStatus.CLAIMED);
                }
            }
            return;
        }

        foundItem.setStatus(ItemStatus.OPEN);
        Item lostReport = linkedLostReport(data, foundItem);
        if (lostReport == null) {
            foundItem.setMatchedItemId(null);
        } else if (lostReport.getReporterId().equalsIgnoreCase(claim.getClaimantId())) {
            unmatchReport(data, foundItem);
        } else {
            foundItem.setStatus(ItemStatus.MATCHED);
            lostReport.setStatus(ItemStatus.MATCHED);
        }
    }

    private static Item linkedLostReport(PortalData data, Item foundItem) {
        Integer linkedId = foundItem.getMatchedItemId();
        if (linkedId == null) return null;
        Item lostReport = data.findItem(linkedId);
        if (lostReport == null || lostReport.getType() != ItemType.LOST
                || lostReport.getMatchedItemId() == null
                || lostReport.getMatchedItemId() != foundItem.getId()) {
            foundItem.setMatchedItemId(null);
            return null;
        }
        return lostReport;
    }
}
