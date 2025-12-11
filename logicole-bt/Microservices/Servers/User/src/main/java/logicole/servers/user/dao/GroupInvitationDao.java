package logicole.servers.user.dao;

import logicole.common.datamodels.organization.OrganizationConstants;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.user.GroupInvitation;
import logicole.common.datamodels.user.RoleRef;
import logicole.common.general.util.string.StringUtil;

import logicole.common.servers.persistence.query.Query;

import java.util.List;
import javax.enterprise.context.Dependent;

@Dependent
public class GroupInvitationDao extends BaseUserDao<GroupInvitation> {
    private static final String COLLECTION_NAME = "GroupInvitation";

    private static final String CURRENT_NODE_REF = "userProfileTemplate.currentNodeRef";
    private static final String CURRENT_ORG_REF_ID = "userProfileTemplate.currentNodeRef.id";

    private static final String MANAGED_BY_NODE_REF = "userProfileTemplate.managedByNodeRef";
    private static final String MANAGED_BY_ORG_REF_ID = "userProfileTemplate.managedByNodeRef.id";

    private static final String SCOPE_ORG_REFS_ID = "userProfileTemplate.scopeNodeRefs.id";
    private static final String SCOPE_ORG_REFS = "userProfileTemplate.scopeNodeRefs";

    private static final String ASSIGNABLE_ROLE_REFS = "userProfileTemplate.assignableRoleRefs";

    public GroupInvitationDao() {
        super(GroupInvitation.class, COLLECTION_NAME);
    }

    public List<GroupInvitation> findAtLevelAndNotManagedHere(String levelId, String currentNodeId) {
        Query<GroupInvitation> query = getQuery();
        query.field("userProfileTemplate.nodeTypeRef.id").equal(levelId);
        query.field("userProfileTemplate.managedByNodeRef.id").notEqual(currentNodeId);
        return query.asList();
    }

    public List<GroupInvitation> getAllGroupInvitations(OrganizationRef organizationRef) {
        List<String> currentNodeAncestorIds;
        Query<GroupInvitation> query = getQuery();

        if (!organizationRef.getId().equals(OrganizationConstants.DEV_ORG_ID)) {
            currentNodeAncestorIds = StringUtil.convertCsvToList(organizationRef.ancestry, StringUtil.EIncludeEmpty.No);
            query.or(
                    query.field("userProfileTemplate.managedByNodeRef.ancestry").contains(organizationRef.getId()),
                    query.field("userProfileTemplate.scopeNodeRefs.id").in(currentNodeAncestorIds)
            );
        }

        return query.asList();
    }

    public Integer getCntAllGroupInvitations(OrganizationRef organizationRef) {
        List<String> currentNodeAncestorIds;
        Query<GroupInvitation> query = getQuery();

        if (!organizationRef.getId().equals(OrganizationConstants.DEV_ORG_ID)) {
            currentNodeAncestorIds = StringUtil.convertCsvToList(organizationRef.ancestry, StringUtil.EIncludeEmpty.No);
            query.or(
                    query.field("userProfileTemplate.managedByNodeRef.ancestry").contains(organizationRef.getId()),
                    query.field("userProfileTemplate.scopeNodeRefs.id").in(currentNodeAncestorIds)
            );
        }

        return ((Number) query.count()).intValue();
    }

    public List<GroupInvitation> getGroupInvitationsForNodeId(String entityId) {
        Query<GroupInvitation> query = getQuery();
        query.or(
                query.criteria(CURRENT_ORG_REF_ID).equal(entityId),
                query.criteria(MANAGED_BY_ORG_REF_ID).equal(entityId),
                query.criteria(SCOPE_ORG_REFS_ID).equal(entityId)
        );
        return query.asList();
    }

    public void updateOrganizationRefs(OrganizationRef organizationRef) {
        updateRefs(CURRENT_NODE_REF, organizationRef);
        updateRefs(MANAGED_BY_NODE_REF, organizationRef);
        updateArrayRefs(SCOPE_ORG_REFS, organizationRef);
    }

    public void deleteAssignableRoleRefs(RoleRef roleRef) {
        deleteArrayRefs(ASSIGNABLE_ROLE_REFS, roleRef);
    }

    public void updateAssignableRoleRefs(RoleRef roleRef) {
        updateArrayRefs(ASSIGNABLE_ROLE_REFS, roleRef);
    }

}

