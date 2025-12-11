package logicole.servers.user.dao;

import logicole.common.datamodels.user.UserRequirement;
import logicole.common.datamodels.user.UserRequirementRef;

import javax.enterprise.context.Dependent;

@Dependent
public class UserRequirementsDao extends BaseUserDao<UserRequirement> {

    private static final boolean IS_ALLOW_DELETES = false;

    public UserRequirementsDao() {
        super(UserRequirement.class, "UserRequirement", UserRequirementRef.class, IS_ALLOW_DELETES);
    }

}
