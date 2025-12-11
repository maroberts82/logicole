package logicole.common.datamodels.organization;

import logicole.common.datamodels.user.RoleRef;
import logicole.common.datamodels.user.UserProfile;

import java.util.List;

public class ScopeQuery {
    public String nodeTypeId;
    public String nodeTypeName;
    public List<String> scopeList;
    public UserProfile userProfile;

    public List<RoleRef> userProfileRoleRefs;
    public List<RoleRef> userProfileAssignableRoleRefs;
}
