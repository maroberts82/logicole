package logicole.servers.user.business;

import logicole.common.datamodels.user.AssignableRolesCleanupResponse;
import logicole.common.datamodels.user.AssignableRolesCleanupResponseWrapper;
import logicole.common.datamodels.user.Role;
import logicole.common.datamodels.user.RoleRef;
import logicole.common.datamodels.user.UserProfile;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.user.dao.UserAssignableRolesCleanupDao;
import logicole.servers.user.dao.UserBackupDao;
import logicole.servers.user.dao.UserDao;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicReference;

@ApplicationScoped
public class UserAssignableRolesCleanupManager extends BaseManager {
    @Inject
    private RoleManager roleManager;
    @Inject
    private UserAssignableRolesCleanupDao userAssignableRolesCleanupDao;
    @Inject
    private UserBackupDao userBackupDao;
    @Inject
    private UserDao userDao;

    public static final String FUNCTIONAL_AREA_SLEP = "SLEP";
    public static final String SERVICE_REQUESTER_ROLE_ID = "6064f65d7cb6312c0a0395cd";
    public static final String COMMUNICATIONS_VIEWER_ROLE_ID = "60356057d3ff140da662351a";
    public static final String DIRECTORY_SERVICES_ROLE_ID = "5e67f6f67137ae320fa2af65";
    public static final String ABI_CATALOG_SEARCH_ROLE_ID = "59243e109e5f820f3720db89";

    public static final String ADMIN_MANAGER_ROLE_ID = "59f78b7c4c105535f770bb4b";
    public static final String MANAGE_USERS_ROLE_ID = "57800b36768bbb531eecd244";
    public static final String SLEP_ACCESS_MANAGER_ROLE_ID = "5b50ff8b216603607e41a0e8";

    public static final String AGENCY_ACCESS_LEVEL_TYPE_ID = "58efd61944c0a5e103d6f362";
    public static final String ROOT_ACCESS_LEVEL_TYPE_ID = "58efd64244c0a5e103d6f38a";

    public static final String SET_IS_ALL_ASSIGNABLE_TO_FALSE_MESSAGE = "Property isAllAssignableRoles value changed from 'true' to 'false' because the user profile does not have the JMLFDC Support - User Admin Manager role";

    public AssignableRolesCleanupResponseWrapper cleanupAssignableRoles(boolean isRunBackup) {
        if (isRunBackup) {
            userBackupDao.backupAppUserProfileCollection();
        }

        List<UserProfile> adminManagerUsers = userAssignableRolesCleanupDao.getAdminManagerProfiles();

        AtomicReference<AssignableRolesCleanupResponseWrapper> wrapper = new AtomicReference<>();
        wrapper.set(new AssignableRolesCleanupResponseWrapper());

        adminManagerUsers.forEach(userProfile -> {
            AssignableRolesCleanupResponse response = new AssignableRolesCleanupResponse();
            List<String> removedRoles = new ArrayList<>();
            List<String> addedRoles = new ArrayList<>();
            List<String> reasonList = new ArrayList<>();

            if (Objects.nonNull(userProfile.assignableRoleRefs) && !userProfile.assignableRoleRefs.isEmpty()) {
                ListIterator<RoleRef> assignableRoleRefsIterator = userProfile.assignableRoleRefs.listIterator();

                while (assignableRoleRefsIterator.hasNext()) {
                    RoleRef currentRoleRef = assignableRoleRefsIterator.next();
                    assignableRoleRefsIterator.remove();
                    removedRoles.add(currentRoleRef.name);
                    reasonList = addReasonToList(reasonList,
                            "Assignable roles removed because user profile has the JMLFDC Support - User Admin Manager role");
                }
            }

            boolean flagChanged = false;
            if (Objects.isNull(userProfile.isAllAssignableRoles) || Boolean.FALSE.equals(userProfile.isAllAssignableRoles)) {
                userProfile.isAllAssignableRoles = true;
                flagChanged = true;
                reasonList = addReasonToList(reasonList,
                        "Property isAllAssignableRoles value changed from 'false' to 'true' because this profile has the JMLFDC Support - User Admin Manager role");
            }

            createResponse(wrapper, response, userProfile, addedRoles, removedRoles, reasonList, flagChanged);
        });

        wrapper.set(cleanupSlepAccessManagers(wrapper));
        wrapper.set(cleanupManageUsersManagers(wrapper));
        wrapper.set(cleanupNonAdminManagerProfiles(wrapper));

        return wrapper.get();
    }

    public boolean hasRoleCheckById(UserProfile userProfile, String roleId) {
        boolean hasRole = false;

        RoleRef foundRef = userProfile.roleRefs.stream()
                .filter(ref -> roleId.equals(ref.getId()))
                .findAny()
                .orElse(null);

        if (Objects.nonNull(foundRef)) {
            hasRole = true;
        }

        return hasRole;
    }

    public boolean nodeTypeIsRealProperty(UserProfile userProfile) {
        boolean isRP = false;

        if (Objects.nonNull(userProfile.nodeTypeRef)) {
            isRP = StringUtil.doesStringContain(StringUtil.safeToUppercase(userProfile.nodeTypeRef.name),
                    "REAL PROPERTY",
                    true);
        }

        return isRP;
    }

    public AssignableRolesCleanupResponseWrapper cleanupSlepAccessManagers(
            AtomicReference<AssignableRolesCleanupResponseWrapper> wrapper) {
        List<Role> slepRoles = roleManager.getSlepAssignableRoles();
        List<String> slepRoleIds = getRoleListIdList(slepRoles);
        List<Role> logisticsRoles = roleManager.getLogisticsAssignableRoles();
        List<String> logisticsRoleIds = getRoleListIdList(logisticsRoles);
        List<Role> realPropertyRoles = roleManager.getRealPropertyAssignableRoles();
        List<String> realPropertyRoleIds = getRoleListIdList(realPropertyRoles);
        List<Role> commonRoles = getCommonRolesList();
        List<String> commonRoleIds = getRoleListIdList(commonRoles);

        List<UserProfile> slepProfiles = userAssignableRolesCleanupDao.getSlepAccessManagerProfiles();   // this returns either only slep or slep and manage users

        slepProfiles.forEach(userProfile -> {
            boolean hasAgencyLevelAccess = StringUtil.safeEqualsIgnoreCase(userProfile.nodeTypeRef.getId(), AGENCY_ACCESS_LEVEL_TYPE_ID);
            boolean hasManageUsersRole = hasRoleCheckById(userProfile, MANAGE_USERS_ROLE_ID);
            AssignableRolesCleanupResponse response = new AssignableRolesCleanupResponse();
            List<String> removedRoles = new ArrayList<>();
            List<String> addedRoles = new ArrayList<>();
            List<String>  reasonList = new ArrayList<>();

            if (Objects.nonNull(userProfile.assignableRoleRefs) && !userProfile.assignableRoleRefs.isEmpty()) {
                ListIterator<RoleRef> assignableRoleRefsIterator = userProfile.assignableRoleRefs.listIterator();

                while (assignableRoleRefsIterator.hasNext()) {
                    RoleRef currentRoleRef = assignableRoleRefsIterator.next();
                    String name = currentRoleRef.name;
                    String id = currentRoleRef.getId();

                    if (slepRoleIds.contains(id)) {
                        if (!hasAgencyLevelAccess) {
                            assignableRoleRefsIterator.remove();
                            removedRoles.add(name);
                            reasonList = addReasonToList(reasonList,
                                    "SLEP assignable roles removed because SLEP profile does not have Agency level access");

                        }
                    } else if (logisticsRoleIds.contains(id)) {
                        if (hasAgencyLevelAccess) {
                            assignableRoleRefsIterator.remove();
                            removedRoles.add(name);
                            reasonList = addReasonToList(reasonList,
                                    "Logistics assignable roles removed because the profile is a SLEP Access Manager and has Agency level access");
                        } else {
                            if (!hasManageUsersRole) {
                                assignableRoleRefsIterator.remove();
                                removedRoles.add(name);
                                reasonList = addReasonToList(reasonList,
                                        "Logistics assignable roles removed because the profile is a SLEP Access Manager without Agency level access and does not have the Manage User role");
                            } else {
                                if (nodeTypeIsRealProperty(userProfile)) {
                                    assignableRoleRefsIterator.remove();
                                    removedRoles.add(name);
                                    reasonList = addReasonToList(reasonList,
                                            "Logistics assignable roles removed because the profile is a SLEP Access Manager without Agency level access and the profile has the Manage User role with Real Property level access");
                                }
                            }
                        }
                    } else if (realPropertyRoleIds.contains(id)) {
                        if (hasAgencyLevelAccess) {
                            assignableRoleRefsIterator.remove();
                            removedRoles.add(name);
                            reasonList = addReasonToList(reasonList,
                                    "Logistics assignable roles removed because the profile is a SLEP Access Manager and has Agency level access");
                        } else {
                            if (!hasManageUsersRole) {
                                assignableRoleRefsIterator.remove();
                                removedRoles.add(name);
                                reasonList = addReasonToList(reasonList,
                                        "Real Property assignable roles removed because the profile is a SLEP Access Manager without Agency level access and the profile does not have Manage Users role");
                            } else {
                                if (!nodeTypeIsRealProperty(userProfile)) {
                                    assignableRoleRefsIterator.remove();
                                    removedRoles.add(name);
                                    reasonList = addReasonToList(reasonList,
                                            "Real Property assignable roles removed because the profile is a Managed User profile does not have Real Property level access");
                                }
                            }
                        }
                    } else {
                        if (commonRoleIds.contains(id)) {
                            if (hasAgencyLevelAccess) {
                                assignableRoleRefsIterator.remove();
                                removedRoles.add(name);
                                reasonList = addReasonToList(reasonList,
                                        "Common assignable roles removed because the profile is a SLEP Access Manager profile and has Agency level access");
                            } else if (!hasManageUsersRole) {
                                assignableRoleRefsIterator.remove();
                                removedRoles.add(name);
                                reasonList = addReasonToList(reasonList,
                                        "Common assignable roles removed because this SLEP Access Manager without Agency level access does not have the Manage Users role");
                            }
                        } else {
                            assignableRoleRefsIterator.remove();
                            removedRoles.add(name);
                            reasonList = addReasonToList(reasonList,
                                    name + " role removed from assignable roles because it is not a Common, Logistics, SLEP, or Real Property assignable role type");
                        }
                    }
                }

                addSlepAssignableRoles(userProfile, slepRoles, commonRoles, logisticsRoles, realPropertyRoles, addedRoles, reasonList);
            } else {
                addSlepAssignableRoles(userProfile, slepRoles, commonRoles, logisticsRoles, realPropertyRoles, addedRoles, reasonList);
            }

            boolean flagChanged = false;
            if (Objects.isNull(userProfile.isAllAssignableRoles) || Boolean.TRUE.equals(userProfile.isAllAssignableRoles)) {
                userProfile.isAllAssignableRoles = false;
                flagChanged = true;
                reasonList = addReasonToList(reasonList, SET_IS_ALL_ASSIGNABLE_TO_FALSE_MESSAGE);
            }

            createResponse(wrapper, response, userProfile, addedRoles, removedRoles, reasonList, flagChanged);
        });

        return wrapper.get();
    }

    public void addSlepAssignableRoles(UserProfile userProfile,
                                       List<Role> slepRoles,
                                       List<Role> commonRoles, List<Role> logisticsRoles, List<Role> realPropertyRoles,
                                       List<String> addedRoles, List<String> reasonList) {
        boolean hasAgencyLevelAccess = StringUtil.safeEqualsIgnoreCase(userProfile.nodeTypeRef.getId(), AGENCY_ACCESS_LEVEL_TYPE_ID);
        boolean hasManageUsersRole = hasRoleCheckById(userProfile, MANAGE_USERS_ROLE_ID);
        if (hasAgencyLevelAccess) {
            for (Iterator<Role> iterator = slepRoles.iterator(); iterator.hasNext(); ) {
                Role role = iterator.next();
                addedRoles = addRoleRefByIdToAssignableRoles(userProfile, role.getId(), addedRoles, role);
                reasonList = addReasonToList(reasonList,
                        "SLEP roles added to assignable roles because this SLEP Access Manager has Agency level access");
            }
            // Nothing happens if manage users
        } else {
            if (hasManageUsersRole) {
                for (Iterator<Role> iterator = commonRoles.iterator(); iterator.hasNext(); ) {
                    Role role = iterator.next();
                    addedRoles = addRoleRefByIdToAssignableRoles(userProfile, role.getId(), addedRoles, role);
                    reasonList = addReasonToList(reasonList,
                            "Common roles added to assignable roles because this profile has the Manage Users role");
                }
                if (!nodeTypeIsRealProperty(userProfile)) {
                    for (Iterator<Role> iterator = logisticsRoles.iterator(); iterator.hasNext(); ) {
                        Role role = iterator.next();
                        addedRoles = addRoleRefByIdToAssignableRoles(userProfile, role.getId(), addedRoles, role);
                        reasonList = addReasonToList(reasonList,
                                "Logistics assignable roles added to user profile because this profile has the Manage Users role but does not have Real Property level access");
                    }
                } else {
                    for (Iterator<Role> iterator = realPropertyRoles.iterator(); iterator.hasNext(); ) {
                        Role role = iterator.next();
                        addedRoles = addRoleRefByIdToAssignableRoles(userProfile, role.getId(), addedRoles, role);
                        reasonList = addReasonToList(reasonList,
                                "Real Property assignable roles added to user profile because this profile has the Manage Users role and has Real Property level access");
                    }
                }
            }
        }
    }

    public AssignableRolesCleanupResponseWrapper cleanupManageUsersManagers(
            AtomicReference<AssignableRolesCleanupResponseWrapper> wrapper) {
        List<Role> commonRoles = getCommonRolesList();
        List<String> commonRoleIds = getRoleListIdList(commonRoles);
        List<Role> realPropertyRoles = roleManager.getRealPropertyAssignableRoles();
        List<String> realPropertyRoleIds = getRoleListIdList(realPropertyRoles);
        List<Role> logisticsRoles = roleManager.getLogisticsAssignableRoles();
        List<String> logisticsRoleIds = getRoleListIdList(logisticsRoles);
        List<Role> slepRoles = roleManager.getSlepAssignableRoles();
        List<String> slepRoleIds = getRoleListIdList(slepRoles);

        List<UserProfile> manageUsersProfiles = userAssignableRolesCleanupDao.getManageUsersProfiles(); // manage user might be slep also

        manageUsersProfiles.forEach(userProfile -> {
            boolean isRealProperty = nodeTypeIsRealProperty(userProfile);
            boolean hasSlepAccessManagerRole = hasRoleCheckById(userProfile, SLEP_ACCESS_MANAGER_ROLE_ID);
            boolean hasAgencyLevelAccess = StringUtil.safeEqualsIgnoreCase(userProfile.nodeTypeRef.getId(), AGENCY_ACCESS_LEVEL_TYPE_ID);
            boolean hasRootLevelAccess = StringUtil.safeEqualsIgnoreCase(userProfile.nodeTypeRef.getId(), ROOT_ACCESS_LEVEL_TYPE_ID);

            AssignableRolesCleanupResponse response = new AssignableRolesCleanupResponse();
            List<String> removedRoles = new ArrayList<>();
            List<String> addedRoles = new ArrayList<>();
            List<String> reasonList = new ArrayList<>();

            if (!hasAgencyLevelAccess && !hasRootLevelAccess) {
                if (Objects.nonNull(userProfile.assignableRoleRefs) && !userProfile.assignableRoleRefs.isEmpty()) {
                    ListIterator<RoleRef> assignableRoleRefsIterator = userProfile.assignableRoleRefs.listIterator();

                    while (assignableRoleRefsIterator.hasNext()) {
                        RoleRef roleRef = assignableRoleRefsIterator.next();
                        String name = roleRef.name;
                        String id = roleRef.getId();

                        if (realPropertyRoleIds.contains(id)) {
                            if (!isRealProperty) {
                                assignableRoleRefsIterator.remove();
                                removedRoles.add(name);
                                reasonList = addReasonToList(reasonList,
                                        "Real Property assignable roles removed because this Manage Users profile does not have Real Property level access");
                            }
                        } else if (logisticsRoleIds.contains(id)) {
                            if (isRealProperty) {
                                assignableRoleRefsIterator.remove();
                                removedRoles.add(name);
                                reasonList = addReasonToList(reasonList,
                                        "Logistics assignable roles removed because this Manage Users profile has Real Property level access");
                            }
                        } else if (slepRoleIds.contains(id)) {
                                assignableRoleRefsIterator.remove();
                                removedRoles.add(name);
                                reasonList = addReasonToList(reasonList,
                                        "SLEP assignable roles removed because this Manage Users profile does not have the SLEP Access Manager role or the profile has the SLEP Access Manager role but does not have Agency level access");
                        } else {
                            if (commonRoleIds.contains(id)) {
                                if (hasSlepAccessManagerRole && hasAgencyLevelAccess) {
                                    assignableRoleRefsIterator.remove();
                                    removedRoles.add(name);
                                    reasonList = addReasonToList(reasonList,
                                            "Common assignable roles removed because this Manage Users profile is also a SLEP profile with Agency level access");
                                }
                            } else {
                                assignableRoleRefsIterator.remove();
                                removedRoles.add(name);
                                reasonList = addReasonToList(reasonList,
                                        name + " role removed from assignable roles because it is not a Common, Logistics, SLEP, or Real Property assignable role type");
                            }
                        }
                    }

                    addManageUserAssignableRoles(userProfile, slepRoles, commonRoles, logisticsRoles, realPropertyRoles, addedRoles, reasonList);
                } else {
                    addManageUserAssignableRoles(userProfile, slepRoles, commonRoles, logisticsRoles, realPropertyRoles, addedRoles, reasonList);
                }

                boolean flagChanged = false;
                if (Objects.isNull(userProfile.isAllAssignableRoles) || Boolean.TRUE.equals(userProfile.isAllAssignableRoles)) {
                    userProfile.isAllAssignableRoles = false;
                    flagChanged = true;
                    reasonList = addReasonToList(reasonList, SET_IS_ALL_ASSIGNABLE_TO_FALSE_MESSAGE);
                }

                createResponse(wrapper, response, userProfile, addedRoles, removedRoles, reasonList, flagChanged);
            }
        });

        return wrapper.get();
    }

    public void addManageUserAssignableRoles(UserProfile userProfile,
                                             List<Role> slepRoles,
                                             List<Role> commonRoles, List<Role> logisticsRoles,
                                             List<Role> realPropertyRoles,
                                             List<String> addedRoles,
                                             List<String> reasonList) {
        boolean isRealProperty = nodeTypeIsRealProperty(userProfile);
        boolean hasAgencyLevelAccess = StringUtil.safeEqualsIgnoreCase(userProfile.nodeTypeRef.getId(), AGENCY_ACCESS_LEVEL_TYPE_ID);
        boolean hasRootLevelAccess = StringUtil.safeEqualsIgnoreCase(userProfile.nodeTypeRef.getId(), ROOT_ACCESS_LEVEL_TYPE_ID);
        boolean hasSlepAccessManagerRole = hasRoleCheckById(userProfile, SLEP_ACCESS_MANAGER_ROLE_ID);

        if (isRealProperty) {
            for (Iterator<Role> iterator = commonRoles.iterator(); iterator.hasNext(); ) {
                Role role = iterator.next();
                addedRoles = addRoleRefByIdToAssignableRoles(userProfile, role.getId(), addedRoles, role);
                reasonList = addReasonToList(reasonList,
                        "Common assignable roles added because this Manage Users profile has Real Property level access");
            }

            for (Iterator<Role> iterator = realPropertyRoles.iterator(); iterator.hasNext(); ) {
                Role role = iterator.next();
                addedRoles = addRoleRefByIdToAssignableRoles(userProfile, role.getId(), addedRoles, role);
                reasonList = addReasonToList(reasonList,
                        "Real Property assignable roles added because this Manage Users profile has Real Property level access");
            }
        } else if (hasSlepAccessManagerRole) {
            if (hasAgencyLevelAccess) {
                for (Iterator<Role> iterator = slepRoles.iterator(); iterator.hasNext(); ) {
                    Role role = iterator.next();
                    addedRoles = addRoleRefByIdToAssignableRoles(userProfile, role.getId(), addedRoles, role);
                    reasonList = addReasonToList(reasonList,
                            "SLEP assignable roles added because this Manage Users profile has the SLEP Access Manager role and also has Agency level access");
                }
            }
        } else {
            if (!hasAgencyLevelAccess && !hasRootLevelAccess) {
                for (Iterator<Role> iterator = commonRoles.iterator(); iterator.hasNext(); ) {
                    Role role = iterator.next();
                    addedRoles = addRoleRefByIdToAssignableRoles(userProfile, role.getId(), addedRoles, role);
                    reasonList = addReasonToList(reasonList,
                            "Common assignable roles added because this Manage User profile does not have Root or Agency level access");
                }

                for (Iterator<Role> iterator = logisticsRoles.iterator(); iterator.hasNext(); ) {
                    Role role = iterator.next();
                    addedRoles = addRoleRefByIdToAssignableRoles(userProfile, role.getId(), addedRoles, role);
                    reasonList = addReasonToList(reasonList,
                            "Logistics assignable roles added because this Manage User profile does not have Root or Agency level access");
                }
            }
        }
    }

    public void createResponse(
            AtomicReference<AssignableRolesCleanupResponseWrapper> wrapper,
            AssignableRolesCleanupResponse response,
            UserProfile userProfile,
            List<String> addedRoles,
            List<String> removedRoles,
            List<String> reasonList,
            boolean flagChanged) {

        if (Boolean.TRUE.equals(flagChanged) || !addedRoles.isEmpty() || !removedRoles.isEmpty()) {
            userProfile = userDao.update(userProfile);

            response.addedAssignableRoles = addedRoles;
            response.email = userProfile.email;
            response.id = userProfile.getId();
            response.removedAssignableRoles = removedRoles;
            response.firstName = userProfile.firstName;
            response.lastName = userProfile.lastName;
            response.expirationDate = userProfile.profileExpirationDate;
            response.profileName = userProfile.profileName;
            response.pkiDn = userProfile.pkiDn;
            response.phoneNumbers = userProfile.phoneNumbers;
            response.reasonList = reasonList;

            AssignableRolesCleanupResponseWrapper w = wrapper.get();
            w.cleanupResponses.add(response);
            wrapper.set(w);
        }
    }

    public List<String> addRoleRefByIdToAssignableRoles(UserProfile userProfile, String roleId, List<String> addedRoles, Role role) {
        RoleRef foundRef = userProfile.assignableRoleRefs.stream()
                .filter(ref -> roleId.equals(ref.getId()))
                .findAny()
                .orElse(null);

        if (Objects.isNull(foundRef)) {
            userProfile.assignableRoleRefs.add(role.getRef());
            addedRoles.add(role.name);
        }

        return addedRoles;
    }

    public AssignableRolesCleanupResponseWrapper cleanupNonAdminManagerProfiles(
            AtomicReference<AssignableRolesCleanupResponseWrapper> wrapper) {

        List<UserProfile> nonAdminManagerProfiles = userAssignableRolesCleanupDao.getNonAccessManagerProfiles();

        nonAdminManagerProfiles.forEach(userProfile -> {
            AssignableRolesCleanupResponse response = new AssignableRolesCleanupResponse();
            List<String> removedRoles = new ArrayList<>();
            List<String> addedRoles = new ArrayList<>();
            List<String> reasonList = new ArrayList<>();

            if (Objects.nonNull(userProfile.assignableRoleRefs) && !userProfile.assignableRoleRefs.isEmpty()) {
                ListIterator<RoleRef> assignableRoleRefsIterator = userProfile.assignableRoleRefs.listIterator();

                while (assignableRoleRefsIterator.hasNext()) {
                    String name = assignableRoleRefsIterator.next().name;
                    assignableRoleRefsIterator.remove();
                    removedRoles.add(name);
                    reasonList = addReasonToList(reasonList,
                            "All assignable roles removed because user profile is not an access manager");
                }
            }

            boolean flagChanged = false;
            if (Objects.isNull(userProfile.isAllAssignableRoles) || Boolean.TRUE.equals(userProfile.isAllAssignableRoles)) {
                userProfile.isAllAssignableRoles = false;
                flagChanged = true;
                reasonList = addReasonToList(reasonList, SET_IS_ALL_ASSIGNABLE_TO_FALSE_MESSAGE);
            }

            createResponse(wrapper, response, userProfile, addedRoles, removedRoles, reasonList, flagChanged);
        });

        return wrapper.get();
    }

    public boolean revertAppUserProfileCollection() {
        userBackupDao.revertAppUserProfileCollection();
        return true;
    }

    public List<String> getRoleListIdList(List<Role> roleList) {
        List<String> listOfIds = new ArrayList<>();

        for (Iterator<Role> iterator = roleList.iterator(); iterator.hasNext(); ) {
            Role role = iterator.next();
            listOfIds.add(role.getId());
        }

        return listOfIds;
    }

    public List<Role> getCommonRolesList() {
        AtomicReference<List<Role>> commonRoles = new AtomicReference<>(new ArrayList<>());
        List<String> commonRoleIdList = Arrays.asList(
                SERVICE_REQUESTER_ROLE_ID,
                COMMUNICATIONS_VIEWER_ROLE_ID,
                DIRECTORY_SERVICES_ROLE_ID,
                ABI_CATALOG_SEARCH_ROLE_ID);

        commonRoleIdList.forEach(id -> {
            Role role = roleManager.getRoleById(id);
            commonRoles.get().add(role);
        });

        return commonRoles.get();
    }

    public List<String> addReasonToList(List<String> reasonList, String reason) {
        if (!reasonList.contains(reason)) {
            reasonList.add(reason);
        }

        return reasonList;
    }

    public Boolean clearUserBackup() {
        userBackupDao.clearUserBackup();
        return true;
    }
}