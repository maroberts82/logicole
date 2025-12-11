package logicole.common.datamodels.user;

public class InvitationDashboardInfo {
    public long pendingSingleInvitationProfiles;
    public long expiredSingleInvitationProfiles;
    public long totalSingleInvitationProfiles;

    public long pendingGroupInvitationProfiles;
    public long declinedGroupInvitationProfiles;
    public long expiredGroupInvitationProfiles;
    public long totalGroupInvitationProfiles;

    public void calculateTotal() {
        this.totalSingleInvitationProfiles = pendingSingleInvitationProfiles + expiredSingleInvitationProfiles;
        this.totalGroupInvitationProfiles = pendingGroupInvitationProfiles + declinedGroupInvitationProfiles + expiredGroupInvitationProfiles;
    }

}
