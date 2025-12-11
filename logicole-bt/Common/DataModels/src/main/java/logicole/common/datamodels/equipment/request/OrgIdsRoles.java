package logicole.common.datamodels.equipment.request;

import logicole.common.datamodels.user.RoleRef;

import java.util.ArrayList;
import java.util.List;

public class OrgIdsRoles {
    public List<String> organizationIds = new ArrayList<>();
    public List<RoleRef> userRoles = new ArrayList<>();
}
