package logicole.servers.user.dao;

import logicole.common.datamodels.user.Role;
import logicole.common.datamodels.user.RoleRef;
import logicole.common.general.util.ListUtil;
import logicole.common.servers.persistence.query.Query;
import logicole.servers.user.business.UserAssignableRolesCleanupManager;
import org.bson.types.ObjectId;

import javax.enterprise.context.Dependent;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static logicole.common.datamodels.user.RoleConstants.CMMS_MAXIMO_WORK_ORDER_MANAGER_ID;
import static logicole.common.datamodels.user.RoleConstants.FINAL_ACCEPTANCE_MANAGER_ID;
import static logicole.common.datamodels.user.RoleConstants.LAMARR_ACCESS_MANAGER_ROLE_ID;
import static logicole.common.datamodels.user.RoleConstants.LAMARR_ACCESS_REVIEWER_ROLE_ID;
import static logicole.common.datamodels.user.RoleConstants.LAMARR_SUPERVISOR_ROLE_ID;
import static logicole.common.datamodels.user.RoleConstants.USER_MANAGEMENT_ROLE_IDS;
import static logicole.common.datamodels.user.RoleConstants.QUALITY_ASSURANCE_MANAGER_ID;
import static logicole.common.datamodels.user.RoleConstants.QUALITY_CONTROL_MANAGER_ID;
import static logicole.common.datamodels.user.RoleConstants.SPACE_EQUIPMENT_CRITERIA_MANAGER_ID;
import static logicole.common.datamodels.user.RoleConstants.WORK_ORDER_REFERENCE_DATA_MANAGER_ID;

@Dependent
public class RoleDao extends BaseUserDao<Role> {
    private static final String COLLECTION_NAME = "Role";

    private static final String IS_ACTIVE = "isActive";
    private static final String SYSTEM_ROLE = "systemRole";
    private static final String NODE_TYPE_REF_ID = "nodeTypeRefs.id";
    private static final String FUNCTIONAL_AREA = "functionalArea";
    private static final String NAME = "name";
    private static final String UNDERSCORE_ID = "_id";
    private static final String SLEP = "SLEP";
    private static final String USER_ADMIN_MANAGER_ROLE_NAME = "JMLFDC Support - User Admin Manager";

    // TODO: Functional Area Constants?
    private static final String REAL_PROPERTY = "Real Property";
    private static final String BUSINESS_INTELLIGENCE = "Business Intelligence";
    private static final String JMLFDC_SUPPORT = "JMLFDC Support";

    public RoleDao() {
        super(Role.class, COLLECTION_NAME, RoleRef.class);
    }

    public List<Role> findActive() {
        Query<Role> query = getQuery();
        query.field(IS_ACTIVE).equal(true);

        return query.asList();
    }

    public List<Role> findByIds(String... ids) {
        return getRolesByRoleIds(IS_ACTIVE, ids);
    }

    public List<Role> findByIdsAndNodeTypeId(String nodeTypeId, String... ids) {
        List<ObjectId> keys = new ArrayList<>();

        Query<Role> query = getQuery();
        query.field(IS_ACTIVE).equal(true);
        query.field(SYSTEM_ROLE).equal(false);
        query.field(NODE_TYPE_REF_ID).equal(nodeTypeId);
        for (String id : ids) {
            keys.add(new ObjectId(id));
        }

        query.field("_id").hasAnyOf(keys);

        return query.asList();
    }

    public List<Role> findByName(String name) {
        Query<Role> query = getQuery();
        query.field("name").equal(name);
        query.field(IS_ACTIVE).equal(true);

        return query.asList();
    }

    public String findRoleNameByName(String roleName) {
        Query<Role> query = this.getQuery();

        String roleNameTrimmed = roleName.trim();

        query.field("name").equalIgnoreCase(roleNameTrimmed);
        query.project("name", true);
        // TODO need to re-add limit here...
        // query.limit(1);
        Role roleDO = query.get();

        String retVal = null;
        if (null != roleDO) {
            retVal = roleDO.name;
        }
        return retVal;
    }

    public List<Role> findByNodeType(String nodeType) {
        Query<Role> query = getQuery();

        query.or(
                query.criteria(NODE_TYPE_REF_ID).equal(nodeType),
                query.criteria("nodeTypeRefs.name").equal(nodeType));

        query.field(IS_ACTIVE).equal(true);
        query.field(SYSTEM_ROLE).equal(false);

        return query.asList();
    }

    public List<Role> findAllAppRoles() {
        Query<Role> query = getQuery();
        return query.asList();
    }

    @Override
    public Role update(Role role) {
        role.updatedDate = new Date();
        return super.update(role);
    }

    public List<Role> findByFunctionalArea(String functionalArea) {
        Query<Role> query = getQuery();
        query.field(FUNCTIONAL_AREA).equal(functionalArea);
        query.field(IS_ACTIVE).equal(true);

        return query.asList();
    }

    public List<Role> findSysRolesById(List<String> roleIds) {
        return getRolesByRoleIds(SYSTEM_ROLE, ListUtil.listOfStringsToArray(roleIds));
    }

    private List<Role> getRolesByRoleIds(String fieldName, String[] roleIds) {
        List<ObjectId> keys = new ArrayList<>();

        Query<Role> query = getQuery();
        query.field(fieldName).equal(true);
        for (String id : roleIds) {
            keys.add(new ObjectId(id));
        }
        query.field("_id").hasAnyOf(keys);

        return query.asList();
    }

    public List<Role> getRolesForPermission(String permissionId) {
        Query<Role> query = getQuery();
        query.field("assignedPermissions.id").equal(permissionId);
        return query.asList();
    }

    public List<Role> getRolesForPermissions(List<String> permissionIds) {
        Query<Role> query = getQuery();
        query.field("assignedPermissions.id").hasAnyOf(permissionIds);
        return query.asList();
    }

    public Role getAdminManagerRole() {
        Query<Role> query = getQuery();
        query.field("name").equalIgnoreCase(USER_ADMIN_MANAGER_ROLE_NAME);
        return query.get();
    }

    public boolean isManagerRole(String roleId) {
        Query<Role> query = getQuery();
        query.field("_id").equal(new ObjectId(roleId));
        query.field("name").in(USER_MANAGEMENT_ROLE_IDS);
        return query.asList().size() > 0;
    }

    public List<Role> getRealPropertyAssignableRoles() {
        Query<Role> query = getQuery();

        query.field(IS_ACTIVE).equal(true);
        query.or(
                query.field(FUNCTIONAL_AREA).equal(REAL_PROPERTY),
                query.field(UNDERSCORE_ID).equal(new ObjectId(SPACE_EQUIPMENT_CRITERIA_MANAGER_ID)),
                query.field(UNDERSCORE_ID).equal(new ObjectId(FINAL_ACCEPTANCE_MANAGER_ID)),
                query.field(UNDERSCORE_ID).equal(new ObjectId(CMMS_MAXIMO_WORK_ORDER_MANAGER_ID)),
                query.field(UNDERSCORE_ID).equal(new ObjectId(QUALITY_ASSURANCE_MANAGER_ID)),
                query.field(UNDERSCORE_ID).equal(new ObjectId(QUALITY_CONTROL_MANAGER_ID)),
                query.field(UNDERSCORE_ID).equal(new ObjectId(WORK_ORDER_REFERENCE_DATA_MANAGER_ID)),
                query.and(query.field(FUNCTIONAL_AREA).notEqual(SLEP),
                        query.field(FUNCTIONAL_AREA).notEqual(REAL_PROPERTY),
                        query.field(FUNCTIONAL_AREA).notEqual(JMLFDC_SUPPORT),
                        query.field(NAME).contains(REAL_PROPERTY),
                        query.field(UNDERSCORE_ID).notEqual(new ObjectId(UserAssignableRolesCleanupManager.SERVICE_REQUESTER_ROLE_ID)),
                        query.field(UNDERSCORE_ID).notEqual(new ObjectId(UserAssignableRolesCleanupManager.COMMUNICATIONS_VIEWER_ROLE_ID)),
                        query.field(UNDERSCORE_ID).notEqual(new ObjectId(UserAssignableRolesCleanupManager.DIRECTORY_SERVICES_ROLE_ID)),
                        query.field(UNDERSCORE_ID).notEqual(new ObjectId(UserAssignableRolesCleanupManager.ABI_CATALOG_SEARCH_ROLE_ID))
                )
        );

        return query.asList();
    }

    public List<Role> getLogisticsAssignableRoles() {
        Query<Role> query = getQuery();

        query.field(IS_ACTIVE).equal(true);
        query.and(
                query.field(SYSTEM_ROLE).equal(false),
                query.field(FUNCTIONAL_AREA).notEqual(REAL_PROPERTY),
                query.field(FUNCTIONAL_AREA).notEqual(SLEP),
                query.field(FUNCTIONAL_AREA).notEqual(JMLFDC_SUPPORT),
                query.field(NAME).regexMatchIgnoreCase("^((?!Real Property).)*$"),
                query.field(NAME).regexMatchIgnoreCase("^((?!SLEP).)*$"),
                query.field(UNDERSCORE_ID).notEqual(new ObjectId(UserAssignableRolesCleanupManager.ADMIN_MANAGER_ROLE_ID)),
                query.field(UNDERSCORE_ID).notEqual(new ObjectId(UserAssignableRolesCleanupManager.MANAGE_USERS_ROLE_ID)),
                query.field(UNDERSCORE_ID).notEqual(new ObjectId(UserAssignableRolesCleanupManager.SERVICE_REQUESTER_ROLE_ID)),
                query.field(UNDERSCORE_ID).notEqual(new ObjectId(UserAssignableRolesCleanupManager.COMMUNICATIONS_VIEWER_ROLE_ID)),
                query.field(UNDERSCORE_ID).notEqual(new ObjectId(UserAssignableRolesCleanupManager.DIRECTORY_SERVICES_ROLE_ID)),
                query.field(UNDERSCORE_ID).notEqual(new ObjectId(UserAssignableRolesCleanupManager.ABI_CATALOG_SEARCH_ROLE_ID)),
                query.field(UNDERSCORE_ID).notEqual(new ObjectId(LAMARR_ACCESS_MANAGER_ROLE_ID)),
                query.field(UNDERSCORE_ID).notEqual(new ObjectId(LAMARR_ACCESS_REVIEWER_ROLE_ID)),
                query.field(UNDERSCORE_ID).notEqual(new ObjectId(LAMARR_SUPERVISOR_ROLE_ID)),
                query.field(NAME).regexMatchIgnoreCase("^((?!Space Equipment Criteria Manager).)*$"),
                query.field(NAME).regexMatchIgnoreCase("^((?!Final Acceptance Manager).)*$"),
                query.field(NAME).regexMatchIgnoreCase("^((?!CMMS/MAXIMO Work Order Manager).)*$"),
                query.field(NAME).regexMatchIgnoreCase("^((?!Quality Assurance Manager).)*$"),
                query.field(NAME).regexMatchIgnoreCase("^((?!Quality Control Manager).)*$"),
                query.field(NAME).regexMatchIgnoreCase("^((?!Work Order Reference Data Manager).)*$")
        );

        return query.asList();
    }

    public List<Role> getSlepAssignableRoles() {
        Query<Role> query = getQuery();

        query.field(IS_ACTIVE).equal(true);
        query.field(SYSTEM_ROLE).equal(false);
        query.or(
                query.and(
                        query.field(FUNCTIONAL_AREA).equal(SLEP),
                        query.field(UNDERSCORE_ID).notEqual(new ObjectId(UserAssignableRolesCleanupManager.SLEP_ACCESS_MANAGER_ROLE_ID))
                ),
                query.and(
                        query.field(FUNCTIONAL_AREA).equal(BUSINESS_INTELLIGENCE),
                        query.field(NAME).contains(SLEP)
                )
        );
        return query.asList();
    }
}
