package logicole.common.datamodels.user;

public class UserDashboardInfo {
    public long activeUsers;
    public long inactiveUsers;
    public long expiredUsers;
    public long lockedUsers;
    public long relockedUsers;
    public long pendingUsers;
    public long totalUsers;

    public long almostExpiringUsers;

    public void calculateTotal() {
        this.totalUsers = activeUsers + inactiveUsers + expiredUsers + lockedUsers + relockedUsers;
    }

}
