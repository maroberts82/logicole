package logicole.common.datamodels.user;

import logicole.common.datamodels.user.dashboardConfiguration.DashboardConfiguration;

import java.util.List;

public class MyProfileUpdate {
    public String id;
    public String profileName;
    public String firstName;
    public String lastName;
    public String email;
    public List<PhoneNumber> phoneNumbers;
    public DashboardConfiguration dashboardConfiguration;
}
