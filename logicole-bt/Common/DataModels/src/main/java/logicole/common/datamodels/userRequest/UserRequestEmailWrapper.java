package logicole.common.datamodels.userRequest;

import logicole.common.datamodels.user.UserRequirement;

public class UserRequestEmailWrapper {
    public EUserRequestEmailType userRequestEmailType;
    public String userRequestId;
    public UserRequirement requirement = new UserRequirement();
}
