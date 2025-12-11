package logicole.servers.user.dao;

import logicole.common.datamodels.user.UserProfile;
import logicole.common.datamodels.user.UserProfileRef;
import logicole.common.servers.persistence.query.Query;
import logicole.servers.user.business.UserAssignableRolesCleanupManager;

import javax.enterprise.context.Dependent;
import java.util.List;

@Dependent
public class UserAssignableRolesCleanupDao extends BaseUserDao<UserProfile> {
    private static final String COLLECTION_NAME = "AppUserProfile";
    private static final boolean IS_ALLOW_DELETES = false;

    private static final String ROLE_REFS_ID = "roleRefs.id";
    private static final String ROLE_TYPE_REF_ID = "roleTypeRef.id";

    public UserAssignableRolesCleanupDao() {
        super(UserProfile.class, COLLECTION_NAME, UserProfileRef.class, IS_ALLOW_DELETES);
    }

    public List<UserProfile> getAdminManagerProfiles() {
        Query<UserProfile> query = getQuery();

        query.field(ROLE_REFS_ID).equal(UserAssignableRolesCleanupManager.ADMIN_MANAGER_ROLE_ID);

        return query.asList();
    }

    public List<UserProfile> getSlepAccessManagerProfiles() {
        Query<UserProfile> query = getQuery();

        query.or(
                query.and(
                        query.field(ROLE_REFS_ID).equal(UserAssignableRolesCleanupManager.SLEP_ACCESS_MANAGER_ROLE_ID),
                        query.field(ROLE_REFS_ID).notEqual(UserAssignableRolesCleanupManager.ADMIN_MANAGER_ROLE_ID),
                        query.field(ROLE_REFS_ID).notEqual(UserAssignableRolesCleanupManager.MANAGE_USERS_ROLE_ID)
                ),
                query.and(
                        query.field(ROLE_REFS_ID).equal(UserAssignableRolesCleanupManager.SLEP_ACCESS_MANAGER_ROLE_ID),
                        query.field(ROLE_REFS_ID).equal(UserAssignableRolesCleanupManager.MANAGE_USERS_ROLE_ID),
                        query.field(ROLE_REFS_ID).notEqual(UserAssignableRolesCleanupManager.ADMIN_MANAGER_ROLE_ID)
                )
        );

        return query.asList();
    }
    public List<UserProfile> getManageUsersProfiles() {
        Query<UserProfile> query = getQuery();

        query.and(
                query.field(ROLE_REFS_ID).equal(UserAssignableRolesCleanupManager.MANAGE_USERS_ROLE_ID),
                query.field(ROLE_REFS_ID).notEqual(UserAssignableRolesCleanupManager.ADMIN_MANAGER_ROLE_ID)
        );

        return query.asList();
    }

    public List<UserProfile> getNonAccessManagerProfiles() {
        Query<UserProfile> query = getQuery();

        query.and(
                query.field(ROLE_REFS_ID).notEqual(UserAssignableRolesCleanupManager.MANAGE_USERS_ROLE_ID),
                query.field(ROLE_REFS_ID).notEqual(UserAssignableRolesCleanupManager.ADMIN_MANAGER_ROLE_ID),
                query.field(ROLE_REFS_ID).notEqual(UserAssignableRolesCleanupManager.SLEP_ACCESS_MANAGER_ROLE_ID)
        );

        return query.asList();
    }
}
