export class UserDashboardInfo {
  public activeUsers: number = 0;
  public inactiveUsers: number = 0;
  public expiredUsers: number = 0;
  public lockedUsers: number = 0;
  public relockedUsers: number = 0;
  public pendingUsers: number = 0;
  public totalUsers: number = 0;

  public almostExpiringUsers: number = 0;
}
