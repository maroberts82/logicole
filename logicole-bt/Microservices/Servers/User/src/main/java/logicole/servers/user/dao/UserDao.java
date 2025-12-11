package logicole.servers.user.dao;

import com.mongodb.client.model.Filters;
import com.mongodb.client.model.UpdateOptions;
import logicole.common.crossservice.util.PersistedEntityUtil;
import logicole.common.datamodels.organization.ENodeScope;
import logicole.common.datamodels.organization.OrganizationConstants;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.user.EInvitationStatus;
import logicole.common.datamodels.user.EUserStatus;
import logicole.common.datamodels.user.RoleRef;
import logicole.common.datamodels.user.UserProfile;
import logicole.common.datamodels.user.UserProfileRef;
import logicole.common.general.util.DateUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.Sort;
import logicole.common.servers.persistence.query.UpdateOperations;
import org.bson.types.ObjectId;

import javax.enterprise.context.Dependent;
import javax.inject.Inject;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

import static logicole.common.datamodels.user.RoleConstants.AUTHORIZED_ROLE_ID;

@Dependent
public class UserDao extends BaseUserDao<UserProfile> {

    public static final Integer DAYS_UNTIL_PROFILE_EXPIRATION = 30;
    private static final String COLLECTION_NAME = "AppUserProfile";
    private static final boolean IS_ALLOW_DELETES = false;
    private static final String MANAGED_BY_NODE_REF = "managedByNodeRef";
    private static final String CURRENT_NODE_REF = "currentNodeRef";
    private static final String ALL = "ALL";
    private static final String ACCEPTED_DATE = "invitation.acceptedDate";
    private static final String CURRENT_ORG_REF_ID = "currentNodeRef.id";
    private static final String EMAIL = "email";
    private static final String EXPIRATION_DATE = "profileExpirationDate";
    private static final String FIRST_NAME = "firstName";
    private static final String INVITATION_ID = "invitation.id";
    private static final String INVITATION_STATUS = "invitation.status";
    private static final String INVITATION_EXPIRATION_DATE = "invitation.expirationDate";
    private static final String LAST_LOGIN_DATE = "lastLoginDate";
    private static final String LAST_NAME = "lastName";
    private static final String LOCK_END_DATE = "lockEndDate";
    private static final String LOCK_START_DATE = "lockStartDate";
    private static final String ORG_TYPE_REF_ID = "nodeTypeRef.id";
    private static final String PKIDN = "pkiDn";
    private static final String PKIDN_UPDATE_ID = "pkiDnUpdate.updateId";
    private static final String MANAGED_BY_ORG_REF_ANCESTRY = "managedByNodeRef.ancestry";
    private static final String MANAGED_BY_ORG_REF_ID = "managedByNodeRef.id";
    private static final String ROLE_REFS_ID = "roleRefs.id";
    private static final String ASSIGNABLE_ROLE_REF_ELEMENTS = "assignableRoleRefs.$[element]";
    private static final String ASSIGNABLE_ROLE_REFS_ID = "assignableRoleRefs.id";
    private static final String SCOPE_ORG_REFS_ID = "scopeNodeRefs.id";
    private static final String SCOPE_ORG_REFS = "scopeNodeRefs";
    private static final String SYSTEM_PROFILE = "isSystemProfile";
    private static final String UNLOCK_DATE = "unlockedDate";
    private static final String USER_PROFILE_STATUS = "userProfileStatus";
    private static final String FULL_NAME = "fullName";
    private static final String USER_REQUEST_REF = "userRequestRef";
    private static final String USER_REQUEST_REF_ID = "userRequestRef.id";
    @Inject
    private DateUtil dateUtil;
    @Inject
    private PersistedEntityUtil persistedEntityUtil;
    public UserDao() {
        super(UserProfile.class, COLLECTION_NAME, UserProfileRef.class, IS_ALLOW_DELETES);
    }

    private void includeActiveProfileQuery(Query<UserProfile> query, String currentOrgId, int loginLockDays, int relockDays) {
        Date curr = new Date();
        Calendar loginExpired = Calendar.getInstance();
        loginExpired.add(Calendar.DAY_OF_YEAR, -1 * loginLockDays);

        Calendar loginRelocked = Calendar.getInstance();
        loginRelocked.add(Calendar.DAY_OF_YEAR, relockDays);
        logger.info("**** loginRelocked: " + loginRelocked.getTime());

        query.and(
                query.or(
                        query.criteria(INVITATION_STATUS).equal(EInvitationStatus.MNG_APPROVED.toString()),
                        query.criteria(INVITATION_STATUS).equal(EInvitationStatus.USER_ACCEPTED.toString()),
                        query.and(
                                query.criteria(USER_REQUEST_REF).exists(),
                                query.criteria(USER_REQUEST_REF_ID).exists()
                        )
                ),
                query.criteria(EXPIRATION_DATE).greaterThan(curr),
//                query.or(
//                        query.criteria(UNLOCK_DATE).doesNotExist(),
//                        query.criteria(UNLOCK_DATE).lessThanOrEqual(loginRelocked.getTime())
//                ),
                query.or(
                        query.criteria(LAST_LOGIN_DATE).doesNotExist(),
                        query.criteria(LAST_LOGIN_DATE).greaterThanOrEq(loginExpired.getTime()),
//                        query.criteria(UNLOCK_DATE).doesNotExist(),
                        query.criteria(UNLOCK_DATE).lessThanOrEqual(loginRelocked.getTime())
                ),
                query.or(
                        query.criteria(LOCK_START_DATE).doesNotExist(),
                        query.criteria(LOCK_START_DATE).greaterThanOrEq(curr)
                )
        );

        if (!currentOrgId.equals(OrganizationConstants.DEV_ORG_ID)
                && !currentOrgId.equals(OrganizationConstants.ROOT_ORG_ID)) {
            query.field(SYSTEM_PROFILE).notEqual(true);
        }
    }

    public List<UserProfile> findAtLevelAndNotManagedHere(String levelId, String currentNodeId, boolean getPending, String userStatus) {
        Query<UserProfile> query = getQuery();

        if (getPending) {
            query.field(ACCEPTED_DATE).doesNotExist();
        } else {
            query.field(ACCEPTED_DATE).exists();
            if (userStatus.contains(ALL)) {
                query.field(USER_PROFILE_STATUS).notEqual(EUserStatus.PENDING.toString());
            } else {
                query.field(USER_PROFILE_STATUS).equal(userStatus);
            }
        }

        query.field(ORG_TYPE_REF_ID).equal(levelId);
        query.field(MANAGED_BY_ORG_REF_ID).notEqual(currentNodeId);
        return query.asList();
    }

    public List<UserProfile> getActiveProfilesByEmailPattern(String currentOrgId, String emailPattern) {
        Query<UserProfile> query = getQuery();
        query.or(
                query.field(INVITATION_ID).exists(),
                query.and(
                        query.criteria(USER_REQUEST_REF).exists(),
                        query.criteria(USER_REQUEST_REF_ID).exists()
                )
        );
        query.field(MANAGED_BY_ORG_REF_ID).equal(currentOrgId);
        query.field(EMAIL).regexMatchIgnoreCase(emailPattern);
        if (!currentOrgId.equals(OrganizationConstants.DEV_ORG_ID)) {
            query.field(SYSTEM_PROFILE).notEqual(true);
        }

        return query.asList();
    }

    private Query<UserProfile> getUserProfileQueryForStatus(OrganizationRef nodeRef, ENodeScope nodeScope, EUserStatus userStatus, boolean isGroupInvitation, boolean isPendingGroupInvitation) {
        Query<UserProfile> query = getNodeScopeQuery(nodeRef.getId(), nodeRef.ancestry, nodeScope);

        if (!isGroupInvitation) {
            query.field(USER_PROFILE_STATUS).equal(userStatus.toString());
        }

        if (userStatus == EUserStatus.PENDING) {
            query.field(INVITATION_ID).notEqual(null);
            if (isPendingGroupInvitation) {
                query.field(ACCEPTED_DATE).notEqual(null);
            } else {
                query.field(INVITATION_STATUS).equal(EInvitationStatus.PENDING_USER_ACCEPTANCE.toString());
                query.field(ACCEPTED_DATE).doesNotExist();
            }
        } else {
            query.or(
                    query.field(ACCEPTED_DATE).exists(),
                    query.and(
                            query.criteria(USER_REQUEST_REF).exists(),
                            query.criteria(USER_REQUEST_REF_ID).exists()
                    )
            );
        }

        if (!nodeRef.getId().equals(OrganizationConstants.DEV_ORG_ID)
                && !nodeRef.getId().equals(OrganizationConstants.ROOT_ORG_ID)) {
            query.field(SYSTEM_PROFILE).notEqual(true);
        }

        return query;
    }

    public long getAlmostExpiringProfileCount(OrganizationRef nodeRef, ENodeScope nodeScope, int daysUntilExpiration) {
        Date currDate = new Date();
        Date profileAlmostExpiringDate = dateUtil.manipulateDate(currDate, Calendar.DATE, daysUntilExpiration);

        Query<UserProfile> query = getNodeScopeQuery(nodeRef.getId(), nodeRef.ancestry, nodeScope);

        query.and(
                query.field(EXPIRATION_DATE).lessThanOrEqual(profileAlmostExpiringDate),
                query.field(EXPIRATION_DATE).greaterThan(currDate)
        );

        query.field(USER_PROFILE_STATUS).equal(EUserStatus.ACTIVE.toString());
        query.or(
                query.field(ACCEPTED_DATE).exists(),
                query.and(
                        query.criteria(USER_REQUEST_REF).exists(),
                        query.criteria(USER_REQUEST_REF_ID).exists()
                )
        );

        if (!nodeRef.getId().equals(OrganizationConstants.DEV_ORG_ID)
                && !nodeRef.getId().equals(OrganizationConstants.ROOT_ORG_ID)) {
            query.field(SYSTEM_PROFILE).notEqual(true);
        }

        return query.count();
    }

    private Query<UserProfile> getNodeScopeQuery(String nodeRefId, String ancestry, ENodeScope nodeScope) {
        Query<UserProfile> query = getQuery();

        List<String> currentNodeAncestorIds = StringUtil.convertCsvToList(ancestry, StringUtil.EIncludeEmpty.No);

        if (nodeScope != null) {
            switch (nodeScope) {
                case HERE:
                    query.field(MANAGED_BY_ORG_REF_ID).equal(nodeRefId);
                    break;
                case ABOVE:
                    query.and(
                            query.field(SCOPE_ORG_REFS_ID).in(currentNodeAncestorIds),
                            query.field(MANAGED_BY_ORG_REF_ID).notEqual(nodeRefId)
                    );
                    break;
                case BELOW:
                    if (!nodeRefId.equals(OrganizationConstants.DEV_ORG_ID)) {
                        query.and(
                                query.field(MANAGED_BY_ORG_REF_ANCESTRY).contains(nodeRefId),
                                query.field(MANAGED_BY_ORG_REF_ID).notEqual(nodeRefId)
                        );
                    } else {
                        query.field(MANAGED_BY_ORG_REF_ID).notEqual(nodeRefId);
                    }
                    break;
                case ALL:
                case VISIBLE:
                    if (!nodeRefId.equals(OrganizationConstants.DEV_ORG_ID)) {
                        query.or(
                                query.field(MANAGED_BY_ORG_REF_ANCESTRY).contains(nodeRefId),
                                query.field(SCOPE_ORG_REFS_ID).in(currentNodeAncestorIds)
                        );
                    }
                    break;
                case HERE_OR_ABOVE:
                    query.or(
                            query.field(MANAGED_BY_ORG_REF_ID).equal(nodeRefId),
                            query.field(SCOPE_ORG_REFS_ID).in(currentNodeAncestorIds)
                    );
                    break;
            }
        } else {
            if (!nodeRefId.equals(OrganizationConstants.DEV_ORG_ID)) {
                query.or(
                        query.field(MANAGED_BY_ORG_REF_ANCESTRY).contains(nodeRefId),
                        query.field(SCOPE_ORG_REFS_ID).in(currentNodeAncestorIds)
                );
            }
        }

        return query;
    }

    public List<UserProfile> getActiveProfilesByPkiDn(String pkiDn, String currentOrgId, int loginLockDays, int relockDays) {
        Query<UserProfile> query = getQuery();
        query.criteria(PKIDN).equal(pkiDn);
        includeActiveProfileQuery(query, currentOrgId, loginLockDays, relockDays);
        query.order(Sort.descending(LAST_LOGIN_DATE));
        return query.asList();
    }

    public UserProfile getUserProfileByUserRequestId(String userRequestId) {
        Query<UserProfile> query = getQuery();
        query.criteria(USER_REQUEST_REF_ID).equal(userRequestId);
        return query.get();
    }

    public Integer getCntActiveProfilesByPkiDn(String pkiDn, String currentOrgId, int loginLockDays, int relockDays) {
        Query<UserProfile> query = getQuery();
        query.criteria(PKIDN).equal(pkiDn);
        includeActiveProfileQuery(query, currentOrgId, loginLockDays, relockDays);
        return ((Number) query.count()).intValue();
    }

    public UserProfile getProfileByUpdateId(String updateId) {
        Query<UserProfile> query = getQuery();
        query.field(PKIDN_UPDATE_ID).equalIgnoreCase(updateId);
        return query.get();
    }

    public List<UserProfile> getUserByEmail(String email) {
        Query<UserProfile> query = getQuery();
        query.field(EMAIL).equalIgnoreCase(email);
        return query.asList();
    }

    public List<UserProfile> findActiveProfilesWithRoleRef(String roleId, String currentOrgId, int loginLockDays,
                                                           int relockDays, List<String> excludePkidns) {
        Query<UserProfile> query = getQuery();
        query.field(ROLE_REFS_ID).equal(roleId);
        query.and(
                query.criteria(USER_PROFILE_STATUS).notEqual(EUserStatus.DELETED.toString()),
                query.criteria(USER_PROFILE_STATUS).notEqual(EUserStatus.EXPIRED.toString())
        );
        includeActiveProfileQuery(query, currentOrgId, loginLockDays, relockDays);
        if (!excludePkidns.isEmpty()) {
            query.field(PKIDN).hasNoneOf(excludePkidns);
        }
        return query.asList();
    }

    // TODO: This is named findById, but uses profileName. Is this an error?
    public UserProfile findById(String pkiDn, String profileName) {
        Query<UserProfile> query = getQuery();
        query.field(PKIDN).equal(pkiDn);
        query.field("profileName").equal(profileName);
        return query.get();
    }

    public UserProfile findNewUserProfileByPkiDn(String pkiDn) {
        Query<UserProfile> query = getQuery();
        query.filter(USER_PROFILE_STATUS, EUserStatus.PENDING.toString());
        query.field(PKIDN).equalIgnoreCase(pkiDn);

        List<UserProfile> profiles = query.asList();
        UserProfile retval = null;
        if (!profiles.isEmpty()) {
            retval = profiles.get(0);
        }
        return retval;
    }

    public List<UserProfile> getApprovedUsers(String currentOrgId, String userStatus) {
        Query<UserProfile> query = getQuery();
        query.field(MANAGED_BY_ORG_REF_ID).equal(currentOrgId);
        if (!userStatus.equals(ALL)) {
            query.field(USER_PROFILE_STATUS).equal(userStatus);
        } else {
            query.field(USER_PROFILE_STATUS).notEqual(EUserStatus.PENDING.toString());
        }
        query.field(ACCEPTED_DATE).exists();

        if (!currentOrgId.equals(OrganizationConstants.DEV_ORG_ID)) {
            query.and(query.field(SYSTEM_PROFILE).notEqual(true));
        }

        return query.asList();
    }

    public UserProfile getUserByInvitationId(String invitationId) {
        return getFirstUserProfileMatching(invitationId, INVITATION_ID);
    }

    private UserProfile getFirstUserProfileMatching(String id, String fieldName) {
        UserProfile userProfile = null;
        Query<UserProfile> query = getQuery();
        query.field(fieldName).equal(id);
        List<UserProfile> userProfiles = query.asList();
        if (!userProfiles.isEmpty()) {
            userProfile = userProfiles.get(0);
        }
        return userProfile;
    }

    public List<UserProfile> getProfilesByUpdateId(String updateId) {
        Query<UserProfile> query = getQuery();
        query.field(PKIDN_UPDATE_ID).equal(updateId);
        return query.asList();
    }

    @Override
    public UserProfile update(UserProfile userProfile) {
        userProfile.updatedDate = new Date();
        return super.update(userProfile);
    }

    public UserProfile updateSuper(UserProfile userProfile) {
        return super.update(userProfile);
    }

    public void updateAssignableRoleRefs(RoleRef roleRef) {
        Query<UserProfile> assignableRoleRefQuery = getQuery();
        assignableRoleRefQuery.criteria(ASSIGNABLE_ROLE_REFS_ID).equal(roleRef.id);
        UpdateOperations<UserProfile> assignableRoleRefOps = getDatabaseOperation();
        assignableRoleRefOps.set(ASSIGNABLE_ROLE_REF_ELEMENTS, roleRef);

        UpdateOptions updateOptions = new UpdateOptions();
        updateOptions.arrayFilters(Arrays.asList(Filters.eq("element.id", roleRef.id)));

        update(assignableRoleRefQuery, assignableRoleRefOps, updateOptions);
    }

    public List<UserProfile> getUsersForNodeId(String entityId) {
        Query<UserProfile> query = getQuery();
        query.or(
                query.criteria(CURRENT_ORG_REF_ID).equal(entityId),
                query.criteria(MANAGED_BY_ORG_REF_ID).equal(entityId),
                query.criteria(SCOPE_ORG_REFS_ID).equal(entityId)
        );
        return query.asList();
    }

    public UserProfile getPendingUserByGroupInvitationId(String invitationId, String pkiDn) {
        Query<UserProfile> query = getQuery();
        query.field(PKIDN).equal(pkiDn);
        query.field(INVITATION_ID).equal(invitationId);
        query.field(USER_PROFILE_STATUS).equal(EUserStatus.PENDING.toString());
        return query.get();
    }

    public List<UserProfile> getAllProfilesByInvitationId(String invitationId) {
        Query<UserProfile> query = getQuery();
        query.field(INVITATION_ID).equal(invitationId);
        query.field(EMAIL).exists();

        return query.asList();
    }

    public Integer findGroupInvitationCounts(String invitationId, EUserStatus userProfileStatus) {
        Query<UserProfile> query = getQuery();
        switch (userProfileStatus) {
            case PENDING:
                query.field(ACCEPTED_DATE).notEqual(null);
                query.criteria(INVITATION_STATUS).equal(EInvitationStatus.PENDING_MNG_APPROVAL.toString());
                break;
            case ACTIVE:
                query.or(
                        query.criteria(INVITATION_STATUS).equal(EInvitationStatus.MNG_APPROVED.toString()),
                        query.criteria(USER_PROFILE_STATUS).equal(EUserStatus.ACTIVE.toString())
                );
                break;
            case CANCELLED:
                query.or(
                        query.criteria(INVITATION_STATUS).equal(EInvitationStatus.MNG_DECLINED.toString())
                        /*Group Invitations - User Declined profiles never show in the UI b/c we don't save
                        name, email, phone, etc fields for these profiles so we aren't including them in the count*/
                        /*query.criteria(INVITATION_STATUS).equal(InvitationStatus.USER_DECLINED.toString())*/
                );
                break;
        }

        query.criteria(INVITATION_ID).equal(invitationId);

        return ((Number) query.count()).intValue();
    }

    public List<UserProfile> getUsersForRoleId(String id) {
        Query<UserProfile> query = getQuery();
        query.filter(ROLE_REFS_ID, id);
        return query.asList();
    }

    public List<UserProfile> getAllApprovedUsers(String currentNodeRefId, String ancestry, String userStatus,
                                                 ENodeScope nodeScope) {
        Query<UserProfile> query = getNodeScopeQuery(currentNodeRefId, ancestry, nodeScope);

        query.or(
                query.field(ACCEPTED_DATE).exists(),
                query.and(
                        query.criteria(USER_REQUEST_REF).exists(),
                        query.criteria(USER_REQUEST_REF_ID).exists()
                )
        );

        if (userStatus != null && !userStatus.isEmpty()) {
            List<String> csvList = StringUtil.convertCsvToList(userStatus, StringUtil.EIncludeEmpty.No);
            if (!csvList.isEmpty()) {
                if (csvList.contains("EXPIRING WITHIN " + DAYS_UNTIL_PROFILE_EXPIRATION.toString() + " DAYS")) {
                    Date currDate = new Date();
                    Date profileAlmostExpiringDate = dateUtil.manipulateDate(currDate, Calendar.DATE, DAYS_UNTIL_PROFILE_EXPIRATION);

                    query.or(
                            query.and(
                                    query.field(USER_PROFILE_STATUS).equal(EUserStatus.ACTIVE.toString()),
                                    query.field(EXPIRATION_DATE).lessThanOrEqual(profileAlmostExpiringDate),
                                    query.field(EXPIRATION_DATE).greaterThan(currDate)
                            ),
                            query.field(USER_PROFILE_STATUS).in(csvList)
                    );
                } else {
                    query.field(USER_PROFILE_STATUS).in(csvList);
                }
            }
        } else {
            query.and(
                    query.field(USER_PROFILE_STATUS).notEqual(EUserStatus.PENDING.toString()),
                    query.field(USER_PROFILE_STATUS).notEqual(EUserStatus.DELETED.toString()),
                    query.field(USER_PROFILE_STATUS).notEqual(EUserStatus.DENIED.toString()),
                    query.field(USER_PROFILE_STATUS).notEqual(EUserStatus.REJECTED.toString()),
                    query.field(USER_PROFILE_STATUS).notEqual(EUserStatus.CANCELLED.toString()),
                    query.field(USER_PROFILE_STATUS).notEqual(EUserStatus.SUSPENDED.toString())
            );
        }

        if (!currentNodeRefId.equals(OrganizationConstants.DEV_ORG_ID)
                && !currentNodeRefId.equals(OrganizationConstants.ROOT_ORG_ID)) {
            query.and(query.field(SYSTEM_PROFILE).notEqual(true));
        }

        return query.asList();
    }


    public List<UserProfile> getUserProfilesWithStatus(OrganizationRef nodeRef, ENodeScope nodeScope,
                                                       EUserStatus userStatus) {
        Query<UserProfile> query = getUserProfileQueryForStatus(nodeRef, nodeScope, userStatus, false, false);
        return query.asList();
    }

    public List<UserProfile> getUserProfilesWithRoleAndStatus(OrganizationRef nodeRef, ENodeScope nodeScope,
                                                              EUserStatus userStatus, List<String> roleIds, List<String> excludePKIDns) {
        Query<UserProfile> query = getUserProfileQueryForStatus(nodeRef, nodeScope, userStatus, false, false);
        query.field("roleRefs.id").hasAnyOf(roleIds);
        query.field("pkiDn").hasNoneOf(excludePKIDns);
        return query.asList();
    }

    public Integer getCntUserProfilesWithProfileStatusAndInvitationStatus(OrganizationRef nodeRef, ENodeScope nodeScope, EUserStatus userStatus, String invitationStatus, boolean checkExpirationDate, boolean dateLessThanEq, Date givenDate) {
        boolean isSingleInvitation = false;
        boolean isPendingGroupInvitation = false;

        if (invitationStatus == EInvitationStatus.PENDING_USER_ACCEPTANCE.toString()) {
            isSingleInvitation = true;
        } else if (userStatus == EUserStatus.PENDING && invitationStatus == EInvitationStatus.PENDING_MNG_APPROVAL.toString()) {
            isPendingGroupInvitation = true;
        } else {
            isPendingGroupInvitation = false;
        }

        Query<UserProfile> query = getUserProfileQueryForStatus(nodeRef, nodeScope, userStatus, true, isPendingGroupInvitation);

        if (!invitationStatus.isEmpty()) {
            query.field(INVITATION_STATUS).equal(invitationStatus);
        }

        if (checkExpirationDate) {
            if (dateLessThanEq) {
                query.field(INVITATION_EXPIRATION_DATE).lessThanOrEqual(givenDate);
            } else {
                query.field(INVITATION_EXPIRATION_DATE).greaterThan(givenDate);
            }
        }

        if (isSingleInvitation) {
            query.field(USER_PROFILE_STATUS).equal(userStatus.toString());
        }

        return ((Number) query.count()).intValue();
    }

    public UserProfile findPendingOrActiveUserByGroupInvitationId(String invitationId, String pkiDn) {
        Query<UserProfile> query = getQuery();

        query.or(
                query.field(USER_PROFILE_STATUS).equal(EUserStatus.PENDING.toString()),
                query.field(USER_PROFILE_STATUS).equal(EUserStatus.ACTIVE.toString())
        );
        query.or(
                query.field(INVITATION_STATUS).equal(EInvitationStatus.PENDING_MNG_APPROVAL.toString()),
                query.field(INVITATION_STATUS).equal(EInvitationStatus.MNG_APPROVED.toString())
        );
        query.field(PKIDN).equal(pkiDn);
        query.field(INVITATION_ID).equal(invitationId);

        return query.get();
    }

    public long getProfileCountPerStatus(OrganizationRef nodeRef, ENodeScope nodeScope, String userStatus) {
        EUserStatus status = EUserStatus.valueOf(userStatus);
        return getUserProfileQueryForStatus(nodeRef, nodeScope, status, false, false).count();
    }

    /* Called by login, used to set currentUserBt */
    public List<UserProfile> getProfilesByPkiDnDescendingLastLogin(String pkiDn) {
        Query<UserProfile> query = getQuery();
        List<String> authRoleIdList = StringUtil.convertCsvToList(AUTHORIZED_ROLE_ID, StringUtil.EIncludeEmpty.No);
        query.field(PKIDN).equal(pkiDn);
        query.order(Sort.descending(LAST_LOGIN_DATE));
        query.field(ROLE_REFS_ID).in(authRoleIdList);

        return query.asList();
    }

    public void setCurrentUser(String id) {
        Query<UserProfile> query = getQuery();
        query.field("_id").equal(new ObjectId(id));
        UpdateOperations<UserProfile> ops = getDatabaseOperation();
        ops.set(LAST_LOGIN_DATE, new Date());
        update(query, ops);
    }

    public List<UserProfile> getParticipantProfiles(String ancestry, String id) {
        List<String> managedByAncestorIds = StringUtil.convertCsvToList(ancestry, StringUtil.EIncludeEmpty.No);
        Query<UserProfile> query = getQuery();

        query.filter(ROLE_REFS_ID, id);
        query.field(SCOPE_ORG_REFS_ID).in(managedByAncestorIds);
        query.criteria(USER_PROFILE_STATUS).equal(EUserStatus.ACTIVE.toString());
        query.order(Sort.ascending(FULL_NAME));
        return query.asList();
    }

    public void updateOrgRefs(OrganizationRef organizationRef) {
        updateRefs(CURRENT_NODE_REF, organizationRef);
        updateRefs(MANAGED_BY_NODE_REF, organizationRef);
        updateArrayRefs(SCOPE_ORG_REFS, organizationRef);
    }

    public UserProfile getUserInformationByName(String firstName, String lastName) {
        Query<UserProfile> query = getQuery();
        query.field(FIRST_NAME).equalIgnoreCase(firstName);
        query.field(LAST_NAME).equalIgnoreCase(lastName);
        List<UserProfile> userProfiles = query.asList();
        if (!userProfiles.isEmpty()) {
            return userProfiles.get(0);
        }
        return null;
    }

    public List<UserProfile> getUsersByNodeTypeId(String entityId) {
        Query<UserProfile> query = getQuery();
        query.field(ORG_TYPE_REF_ID).equal(entityId);
        return query.asList();
    }

}
