package logicole.servers.user.dao;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.UpdateOptions;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.user.RoleRef;
import logicole.common.datamodels.userRequest.UserRequest;
import logicole.common.datamodels.userRequest.UserRequestRef;
import logicole.common.datamodels.user.UserRequirementRef;
import logicole.common.servers.persistence.query.Constraint;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.UpdateOperations;
import org.bson.types.ObjectId;

import javax.enterprise.context.Dependent;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Dependent
public class UserRequestDao extends BaseUserDao<UserRequest> {

    private static final boolean IS_ALLOW_DELETES = false;
    private static final String ROLE_REF_ELEMENTS = "roleRefs.$[element]";
    private static final String ROLE_REFS_ID = "roleRefs.id";
    private static final String ASSIGNABLE_ROLE_REF_ELEMENTS = "assignableRoleRefs.$[element]";
    private static final String ASSIGNABLE_ROLE_REFS_ID = "assignableRoleRefs.id";
    private static final String MANAGED_BY_NODE_REF = "managedByNodeRef";
    private static final String MANAGED_BY_ID = "managedByNodeRef.id";
    private static final String MANAGED_BY_ANCESTRY = "managedByNodeRef.ancestry";
    private static final String SCOPE_ORG_REFS = "scopeNodeRefs";
    private static final String REQUIREMENT_REF_ELEMENTS = "userRequirementRefs.$[element]";
    private static final String REQUIREMENT_REFS_ID = "userRequirementRefs.id";
    private static final String PARTICIPANT_ID = "participants.userProfileRef.id";
    private static final String PARTICIPANT_TYPE = "participants.participantType";
    private static final String STATE = "state";

    public UserRequestDao() {
        super(UserRequest.class, "UserRequest", UserRequestRef.class, IS_ALLOW_DELETES);
    }

    public String generateUserRequestId() {
        ObjectId id = new ObjectId();
        return  id.toString();
    }

    public void updateUserRequestRequirementRefs(UserRequirementRef userRequirementRef) {
        Query<UserRequest> userRequestRequirementRefQuery = getQuery();
        userRequestRequirementRefQuery.criteria(REQUIREMENT_REFS_ID).equal(userRequirementRef.id);
        UpdateOperations<UserRequest> userRequestRequirementRefOps = getDatabaseOperation();
        userRequestRequirementRefOps.set(REQUIREMENT_REF_ELEMENTS, userRequirementRef);

        UpdateOptions updateOptions = new UpdateOptions();
        updateOptions.arrayFilters(Arrays.asList(Filters.eq("element.id", userRequirementRef.id)));

        update(userRequestRequirementRefQuery, userRequestRequirementRefOps, updateOptions);
    }

    public void updateOrganizationRefs(OrganizationRef organizationRef) {
        updateRefs(MANAGED_BY_NODE_REF, organizationRef);
        updateArrayRefs(SCOPE_ORG_REFS, organizationRef);
    }

    public void updateRoleRefs(RoleRef roleRef) {
        Query<UserRequest> roleRefQuery = getQuery();
        roleRefQuery.criteria(ROLE_REFS_ID).equal(roleRef.id);
        UpdateOperations<UserRequest> roleRefOps = getDatabaseOperation();
        roleRefOps.set(ROLE_REF_ELEMENTS, roleRef);

        Query<UserRequest> assignableRoleRefQuery = getQuery();
        assignableRoleRefQuery.criteria(ASSIGNABLE_ROLE_REFS_ID).equal(roleRef.id);
        UpdateOperations<UserRequest> assignableRoleRefOps = getDatabaseOperation();
        assignableRoleRefOps.set(ASSIGNABLE_ROLE_REF_ELEMENTS, roleRef);

        UpdateOptions updateOptions = new UpdateOptions();
        updateOptions.arrayFilters(Arrays.asList(Filters.eq("element.id", roleRef.id)));

        update(roleRefQuery, roleRefOps, updateOptions);
        update(assignableRoleRefQuery, assignableRoleRefOps, updateOptions);
    }

    public List<UserRequest> getAllUserRequestsByNodeScope(List<String> scopeNodeIds, UserRequest.EState state) {
        Query<UserRequest> query = getAllUserRequestsByNodeScopeQuery(scopeNodeIds, state);
        return query.asList();
    }

    public Integer getAllUserRequestsByNodeScopeCount(List<String> scopeNodeIds, UserRequest.EState state) {
        Query<UserRequest> query = getAllUserRequestsByNodeScopeQuery(scopeNodeIds, state);
        return ((Number) query.count()).intValue();
    }

    private Query<UserRequest> getAllUserRequestsByNodeScopeQuery(List<String> scopeNodeIds, UserRequest.EState state) {
        Query<UserRequest> query = getQuery();
        List<Constraint> constraints = new ArrayList<>();

        for (String id : scopeNodeIds) {
            constraints.add(query.field(MANAGED_BY_ANCESTRY).contains(id));
        }

        if (state != UserRequest.EState.ALL) {
            query.field(STATE).equal(state.toString());
        }

        Constraint[] args = new Constraint[constraints.size()];
        constraints.toArray(args);
        query.or(args);

        return query;
    }

    public List<UserRequest> getAllUserRequestByUser(String userId, String nodeRefId, UserRequest.EParticipantType participantType, UserRequest.EState state) {
        Query<UserRequest> query = getAllUserRequestByUserQuery(userId, nodeRefId, participantType, state);
        return query.asList();
    }

    public Integer getAllUserRequestByUserCount(String userId, String nodeRefId, UserRequest.EParticipantType participantType, UserRequest.EState state) {
        Query<UserRequest> query = getAllUserRequestByUserQuery(userId, nodeRefId, participantType, state);
        return ((Number) query.count()).intValue();
    }

    private Query<UserRequest> getAllUserRequestByUserQuery(String userId, String nodeRefId, UserRequest.EParticipantType participantType, UserRequest.EState state) {
        Query<UserRequest> query = getQuery();
        query.field(MANAGED_BY_ID).equal(nodeRefId);
        query.field(PARTICIPANT_ID).equal(userId);
        query.field(PARTICIPANT_TYPE).equal(participantType.name());

        if (state != UserRequest.EState.ALL) {
            query.field(STATE).equal(state.toString());
        }
        return query;
    }

    public List<UserRequest> getAllUserRequestByUserAndNodeScope(String userId, List<String> scopeNodeIds, UserRequest.EParticipantType participantType, UserRequest.EState state) {
        Query<UserRequest> query = getAllUserRequestByUserAndNodeScopeQuery(userId, scopeNodeIds, participantType, state);
        return query.asList();
    }

    public Integer getAllUserRequestByUserAndNodeScopeCount(String userId, List<String> scopeNodeIds, UserRequest.EParticipantType participantType, UserRequest.EState state) {
        Query<UserRequest> query = getAllUserRequestByUserAndNodeScopeQuery(userId, scopeNodeIds, participantType, state);
        return ((Number) query.count()).intValue();
    }

    private Query<UserRequest> getAllUserRequestByUserAndNodeScopeQuery(String userId, List<String> scopeNodeIds, UserRequest.EParticipantType participantType, UserRequest.EState state) {
        Query<UserRequest> query = getQuery();
        List<Constraint> constraints = new ArrayList<>();

        for (String id : scopeNodeIds) {
            constraints.add(query.field(MANAGED_BY_ANCESTRY).contains(id));
        }

        query.field(PARTICIPANT_ID).equal(userId);
        query.field(PARTICIPANT_TYPE).equal(participantType.name());

        if (state != UserRequest.EState.ALL) {
            query.field(STATE).equal(state.toString());
        }

        Constraint[] args = new Constraint[constraints.size()];
        constraints.toArray(args);
        query.or(args);

        return query;
    }
}
