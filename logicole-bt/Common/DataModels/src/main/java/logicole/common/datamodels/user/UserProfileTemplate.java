package logicole.common.datamodels.user;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.organization.OrganizationTypeRef;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import logicole.common.general.annotations.LcJsonFormatDate;

@JsonIgnoreProperties(ignoreUnknown = true)
public class UserProfileTemplate {
    //public String id;
    @LcJsonFormatDate
    public Date profileExpirationDate;
    public OrganizationRef currentNodeRef;
    public OrganizationRef managedByNodeRef;
    public OrganizationTypeRef nodeTypeRef;
    public List<OrganizationRef> scopeNodeRefs;
    public List<RoleRef> roleRefs;
    public List<RoleRef> assignableRoleRefs = new ArrayList<>();
    public Boolean isAllAssignableRoles;
    public List<PermissionRef> assignedPermissions = new ArrayList<>();
}
