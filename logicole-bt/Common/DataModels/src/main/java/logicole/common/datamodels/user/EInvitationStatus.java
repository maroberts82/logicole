package logicole.common.datamodels.user;

public enum EInvitationStatus {

    ACTIVE("Active"),
    DELETED("Deleted"),
    EXPIRED("Expired"),
    INACTIVE("Inactive"),
    LOCKED("Locked"),
    REJECTED("Rejected"),
    CANCELLED("Cancelled"),
    SUSPENDED("Suspended"),
    USER_DECLINED("User Declined"),
    USER_ACCEPTED("User Accepted"),
    PENDING_USER_ACCEPTANCE("Pending User Acceptance"),
    PENDING_MNG_APPROVAL("Pending Manager Approval"),
    MNG_APPROVED("Manager Approved"),
    MNG_DECLINED("Manager Declined"),
    MNG_ACTIVATED("Manager Activated");

    public final String displayText;

    EInvitationStatus(String displayText) {
        this.displayText = displayText;
    }

    //TODO: From Tom - this should be removed at some point.  We shouldn't be comparing display text.  We should be comparing the constants.
    public boolean equalsName(String otherName) {
        return (otherName == null) ? false : displayText.equals(otherName);
    }

    @Override
    public String toString() {
        return this.displayText;
    }
}
