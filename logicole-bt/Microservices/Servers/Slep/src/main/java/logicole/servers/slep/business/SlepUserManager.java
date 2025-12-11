package logicole.servers.slep.business;


import logicole.common.datamodels.slep.AppUserProfile;
import logicole.common.datamodels.slep.AppUserProfileRef;
import logicole.common.datamodels.slep.RequestDataInSlep;
import logicole.common.datamodels.slep.SlepRole;
import logicole.common.datamodels.slep.SlepDodaac;
import logicole.common.datamodels.slep.SlepDodaacRef;
import logicole.common.datamodels.slep.SlepUserProfile;
import logicole.common.datamodels.slep.UserProfileInfo;
import logicole.common.datamodels.user.Role;
import logicole.common.datamodels.user.RoleRef;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.exception.FatalProcessingException;
import logicole.common.general.util.JSONUtil;
import logicole.common.general.util.ListUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.common.restserver.http.RequestUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.slep.dao.UserProfileDao;
import logicole.servers.slep.utils.ErrMsgStr;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@ApplicationScoped
public class SlepUserManager extends BaseManager {
    public static final int MAX_COMMENT_SIZE = 200;

    private static final String ROLE_PM_ID = "5b033f872166030c9647f9d1";
    private static final String ROLE_SPM_ID = "5b033eadab7f21646b0bd9dc";
    private static final String ROLE_SR_ID = "5b033e382166030c9647f9ce";
    private static final String ROLE_UM_ID = "5b033dd3a46c8405dabb71fc";
    private static final String ROLE_RO_ID = "5ea84cf17bdb340c49a366d7";
    private static final String ROLE_JS_ID = "5f689ee494b4e33d42eb0e23";    // JMAR System Role

    static final String ERR_PARAM_TX = "current user profile";
    private static final String ERR_PARAM_DODAAC_TX = "dodaacs: ";

    protected static final String[] SLEP_ROLES_IN_ORDER = new String[]{
            ROLE_PM_ID,
            ROLE_RO_ID,
            ROLE_SPM_ID,
            ROLE_SR_ID,
            ROLE_UM_ID
    };


    @Inject
    private UserProfileDao userProfileDao;

    @Inject
    CommonManager commonService;

    @Inject
    DodaacManager dodaacService;

    @Inject
    private RequestDataInSlep slepRequestData;
    @Inject
    private RequestUtil requestUtil;
    @Inject
    private JSONUtil jsonUtil;

    @PostConstruct
    public void setBaseDao() {
        baseMongoDao = userProfileDao;
    }

    public List<SlepRole> getRoleList(List<Role> allowedSlepRoles) throws ApplicationException {
        RoleRef slepRole = checkCurrentProfileSlepRole();

        if (isUnitMonitor(slepRole.id)) {
            handleError(ERR_PARAM_TX, ErrMsgStr.STR_ERR_NO_PRIVILEGE_4_ACTION);
        }

        List<SlepRole> slepRoleList = new ArrayList<>(allowedSlepRoles.size());
        SlepRole roleInfo = null;
        for (Role role : allowedSlepRoles) {
            roleInfo = new SlepRole(role.getId(), role.name, role.description);
            switch (role.getId()) {
                case ROLE_PM_ID:
                case ROLE_RO_ID:
                    roleInfo.applySelectableRule(false, false, false);
                    slepRoleList.add(roleInfo);
                    break;
                case ROLE_SPM_ID:
                    roleInfo.applySelectableRule(true, false, false);
                    slepRoleList.add(roleInfo);
                    break;
                case ROLE_SR_ID:
                    roleInfo.applySelectableRule(true, true, true);
                    slepRoleList.add(roleInfo);
                    break;
                case ROLE_UM_ID:
                    roleInfo.applySelectableRule(true, true, false);
                    slepRoleList.add(roleInfo);
                    break;
                default:
                    break;
            }
        }

        return slepRoleList;
    }

    public List<UserProfileInfo> getUserList(List<AppUserProfile> allUsers) throws ApplicationException {
        if (ListUtil.isEmpty(allUsers)) {
            throw new ApplicationException("cannot run this operation");
        }

        // validate whether current user has privilege to run this operation
        RoleRef currslepRole = checkCurrentProfileSlepRole();
        if (isUnitMonitor(currslepRole.id)) {
            handleError(ERR_PARAM_TX, ErrMsgStr.STR_ERR_NO_PRIVILEGE_4_ACTION);
        }

        AppUserProfile parentUser = allUsers.get(0);

        String parentId = parentUser.id;
        String parentRole = parentUser.slepRoleId;

        if (StringUtil.isEmptyOrNull(parentRole) || isUnitMonitor(parentRole)) {
            handleError("", ErrMsgStr.STR_ERR_NO_PRIVILEGE_4_ACTION);
        }

        String service = null;
        List<String> parentDodaacIds = null;
        // check whether this user has service
        if (!isPMRole(parentRole) && !isRORole(parentRole)) {
            SlepUserProfile entity = userProfileDao.getUserProfileByAppUserProfileId(parentId);
            service = (entity == null) ? null : entity.customer;
            if (StringUtil.isEmptyOrNull(service)) {
                handleError(ERR_PARAM_TX, ErrMsgStr.STR_ERR_NO_PRIVILEGE_4_ACTION);
            }

            // check dodaac list for this user
            parentDodaacIds = getDodaacIdsBySlepUserProfile(parentRole, entity);
            if (ListUtil.isEmpty(parentDodaacIds)) {
                handleError(ERR_PARAM_TX, ErrMsgStr.STR_ERR_NO_PRIVILEGE_4_ACTION);
            }
        }

        // the first element i parent user profile and the rest of elements are child user profiles
        List<AppUserProfile> appUserProfileList = allUsers.subList(1, allUsers.size());
        return getCombinedUserProfileList(appUserProfileList, service, parentDodaacIds, false);
    }

    public boolean isDodaacAssigned(String dodaacId) {
        return userProfileDao.isDodaacAssigned(dodaacId);
    }

    private List<String> getDodaacIdsBySlepUserProfile(String role, SlepUserProfile entity) {
        List<String> parentDodaacIds = null;

        if (entity == null)
            return parentDodaacIds;
        switch (role) {
            case ROLE_PM_ID:
                break;
            case ROLE_SPM_ID:
                parentDodaacIds = getDodaacIdsByService(entity.customer);
                break;
            case ROLE_SR_ID:
                parentDodaacIds = getDodaacIdsByDodaacRef(entity.slepDodaacRefs);
                break;
            case ROLE_UM_ID:
                parentDodaacIds = getDodaacIdsByDodaacRef(entity.slepDodaacRefs);
                if (!ListUtil.isEmpty(parentDodaacIds))
                    parentDodaacIds = parentDodaacIds.subList(0, 1);
                break;
            default:
                break;
        }

        return parentDodaacIds;
    }

    private List<String> getDodaacIdsByDodaacRef(List<SlepDodaacRef> dodaacList) {
        if (!ListUtil.isEmpty(dodaacList))
            return dodaacList.stream().map(dodaac -> dodaac.dodaacId).collect(Collectors.toList());
        else
            return new ArrayList<>();
    }

    private List<UserProfileInfo> getCombinedUserProfileList(List<AppUserProfile> appUserProfileList, String service, List<String> parentDodaacIds, boolean forceCheckService) {
        List<UserProfileInfo> userList = new ArrayList<>();

        if (ListUtil.isEmpty(appUserProfileList))
            return userList;


        List<String> appUserProfileIds = new ArrayList<>();
        for (AppUserProfile user : appUserProfileList) {
            appUserProfileIds.add(user.id);
        }

        if (!appUserProfileList.isEmpty()) {
            List<SlepUserProfile> slepUsers = null;
            slepUsers = userProfileDao.getUsersByAppUserProfileIds(appUserProfileIds);

            userList = fillSlepUserInfo(appUserProfileList, slepUsers, service, parentDodaacIds, forceCheckService);
        }

        return userList;
    }


    RoleRef checkCurrentProfileSlepRole() throws ApplicationException {
        AppUserProfile userProfile = getCurrentSlepUser();
        if (userProfile == null) {
            handleError(ERR_PARAM_TX, ErrMsgStr.STR_ERR_NO_PRIVILEGE_4_ACTION);
        }

        RoleRef slepRole = new RoleRef();
        slepRole.id = userProfile.slepRoleId;

        return slepRole;
    }

    public UserProfileInfo getUser(AppUserProfile appUserProfileInfo) throws ApplicationException {
        String appUserProfileId = appUserProfileInfo.id;
        RoleRef currslepRole = checkCurrentProfileSlepRole();

        if (isUnitMonitor(currslepRole.id) && !getCurrentUserProfileId().equals(appUserProfileId)) {
            handleError(ERR_PARAM_TX, ErrMsgStr.STR_ERR_NO_PRIVILEGE_4_ACTION);
        }

        UserProfileInfo userInfo = new UserProfileInfo();
        userInfo.setAppUserProfile(appUserProfileInfo);

        SlepUserProfile entity = null;
        try {
            entity = userProfileDao.getUserProfileByAppUserProfileId(appUserProfileId);
        } catch (Exception e) {
            handleError(ErrMsgStr.STR_ERR_USER_GET_PROFILE, e.getMessage());
        }

        if (entity != null) {
            userInfo.setSlepUserProfile(entity);
        }

        return userInfo;
    }

    private void handleError(String errParamTx, String errParamMsg) throws ApplicationException {
        logger.error(errParamMsg);
        throw new ApplicationException(errParamTx + " " + errParamMsg);
    }

    private void validateCurrentUser4Update(UserProfileInfo combinedUserInfo) throws ApplicationException {
        UserProfileInfo parentUser = getCurrentUserProfile();
        String roleName = getSlepRoleId(parentUser);
        SlepUserProfile userInfo = combinedUserInfo.getSlepUserProfile();

        // validate service
        List<String> services = new ArrayList<>();
        if (!isPMRole(roleName) && !isRORole(roleName)) {
            // check whether user has the same service as the parent's
            String service = getUserSlepService(parentUser);
            if (StringUtil.isEmptyOrNull(service)) {
                handleError(ERR_PARAM_TX, ErrMsgStr.STR_ERR_NO_PRIVILEGE_4_ACTION);
            }
            services.add(service);
        } else {
            services = dodaacService.getFullServiceAgencyList(null);
        }
        if (ListUtil.isEmpty(services) || !services.contains(userInfo.customer)) {
            handleError("customer: ", ErrMsgStr.STR_ERR_USER_INVALID_SERVICE);
        }

        // verify the dodaac parameter
        List<String> parentDodaacIds = null;
        if (isSRRole(roleName)) { // SR role
            parentDodaacIds = getDodaacIds(getUserSlepDodaacs(parentUser));
        } else {
            parentDodaacIds = getDodaacIdsByService(userInfo.customer);
        }

        if (ListUtil.isEmpty(parentDodaacIds)) {
            handleError(ERR_PARAM_TX, ErrMsgStr.STR_ERR_NO_PRIVILEGE_4_ACTION);
        }

        if (!validateDodaacList(parentDodaacIds, userInfo.slepDodaacRefs)) {
            handleError(ERR_PARAM_DODAAC_TX, ErrMsgStr.STR_ERR_USER_INVALID_DODAAC);
        }


    }

    public int updateUser(UserProfileInfo combinedUserInfo) throws ApplicationException {
        // check if the user exists
        if (combinedUserInfo == null) {
            handleError("user profile ID", ErrMsgStr.STR_ERR_USER_NOT_EXISTS);
        }

        validateCurrentUser4Update(combinedUserInfo);

        SlepUserProfile slepUserInfo = combinedUserInfo.getSlepUserProfile();
        String userId = slepUserInfo.appUserProfileRef.id;
        String userRole = getSlepRoleId(combinedUserInfo);

        if (isSPMRole(userRole)) {
            slepUserInfo.slepDodaacRefs = null;
        }

        if (isSRRole(userRole) || isUnitMonitor(userRole)) {
            if (ListUtil.isEmpty(slepUserInfo.slepDodaacRefs)) {
                handleError(ERR_PARAM_DODAAC_TX, ErrMsgStr.STR_ERR_USER_INVALID_DODAAC);
            }

            if (isUnitMonitor(userRole) && slepUserInfo.slepDodaacRefs.size() > 1) {
                handleError(ERR_PARAM_DODAAC_TX, ErrMsgStr.STR_ERR_USER_INVALID_DODAAC);
            }
        }

        SlepUserProfile slepUserDO = userProfileDao.getUserProfileByAppUserProfileId(userId);
        if (slepUserDO == null) {
            slepUserDO = new SlepUserProfile();
            AppUserProfileRef appUserRef = new AppUserProfileRef();
            appUserRef.id = userId;
            slepUserDO.appUserProfileRef = appUserRef;
        }

        // convert SlepUserProfile into slepUserDO
        convertToSlepUserEntity(slepUserInfo, slepUserDO);

        userProfileDao.updateUser(slepUserDO);
        return 0;
    }

    private boolean validateDodaacList(List<String> allowedDodaacIds, List<SlepDodaacRef> dodaacList) {
        if (ListUtil.isEmpty(allowedDodaacIds)) {
            return false;
        }

        List<String> dodaacIds = getDodaacIds(dodaacList);
        return allowedDodaacIds.containsAll(dodaacIds);
    }

    private List<String> getDodaacIdsByService(String service) {
        List<SlepDodaac> dodaacList = dodaacService.getDoDAACListByService(service);
        return getSlepDodaacIds(dodaacList);
    }

    private List<String> getDodaacIds(List<SlepDodaacRef> dodaacList) {
        if (!ListUtil.isEmpty(dodaacList))
            return dodaacList.stream().map(dodaac -> dodaac.dodaacId).collect(Collectors.toList());
        else
            return new ArrayList<>();

    }

    private List<String> getSlepDodaacIds(List<SlepDodaac> dodaacList) {
        if (!ListUtil.isEmpty(dodaacList))
            return dodaacList.stream().map(dodaac -> dodaac.dodaacId).collect(Collectors.toList());
        else
            return new ArrayList<>();

    }

    private SlepUserProfile convertToSlepUserEntity(SlepUserProfile userInfo, SlepUserProfile slepUser) {
        List<SlepDodaacRef> dodaacList = userInfo.slepDodaacRefs;

        if (ListUtil.isEmpty(dodaacList))
            slepUser.slepDodaacRefs = null;
        else {
            slepUser.slepDodaacRefs = dodaacList;
        }

        if (!StringUtil.isEmptyOrNull(userInfo.comment))
            slepUser.comment = userInfo.comment;

        if (!StringUtil.isEmptyOrNull(userInfo.customer))
            slepUser.customer = userInfo.customer;

        return slepUser;
    }

    private List<UserProfileInfo> fillSlepUserInfo(List<AppUserProfile> appUserList, List<SlepUserProfile> slepUserList,
                                                   String service, List<String> dodaacIds, boolean forceCheckService) {
        List<UserProfileInfo> userList = new ArrayList<>();
        UserProfileInfo validUser;
        for (AppUserProfile user : appUserList) {
            String appUserProfileId = user.id;
            validUser = null;

            SlepUserProfile foundUser = findSlepUserInfo(slepUserList, appUserProfileId);
            if (service == null)
                validUser = new UserProfileInfo(user, foundUser);
            else {
                if (isServiceMatched(service, foundUser)) {
                    if (dodaacIds != null && dodaacIds.containsAll(getDodaacIds(foundUser.slepDodaacRefs)))
                        validUser = new UserProfileInfo(user, foundUser);
                } else if (!forceCheckService && foundUser == null) { // for new slep user
                    validUser = new UserProfileInfo(user);
                }
            }

            if (validUser != null)
                userList.add(validUser);
        }

        return userList;
    }


    private boolean isServiceMatched(String service, SlepUserProfile foundUser) {
        if (foundUser == null || service == null)
            return false;

        return (!service.isEmpty() && service.equals(foundUser.customer));
    }

    private SlepUserProfile findSlepUserInfo(List<SlepUserProfile> slepUserList, String appUserProfileId) {
        if (slepUserList == null || slepUserList.isEmpty())
            return null;

        SlepUserProfile foundUser = null;
        for (SlepUserProfile slepUser : slepUserList) {
            if (appUserProfileId.equals(slepUser.appUserProfileRef.id)) {
                foundUser = slepUser;
                break;
            }
        }

        return foundUser;
    }

    private boolean isUnitMonitor(String roleID) {
        return ROLE_UM_ID.equals(roleID);
    }

    public boolean isPMRole() {
        UserProfileInfo slepProfile = null;
        try {
            slepProfile = getCurrentUserProfile();
        } catch (ApplicationException e) {
            return false;
        }
        return isPMRole(getSlepRoleId(slepProfile));
    }

    public boolean isPMRole(String roleId) {
        return ROLE_PM_ID.equals(roleId);
    }

    public boolean isRORole() {
        UserProfileInfo slepProfile = null;
        try {
            slepProfile = getCurrentUserProfile();
        } catch (ApplicationException e) {
            return false;
        }
        return isRORole(getSlepRoleId(slepProfile));
    }

    public boolean isRORole(String roleId) {
        return ROLE_RO_ID.equals(roleId);
    }

    public boolean isSPMRole(String roleId) {
        return ROLE_SPM_ID.equals(roleId);
    }

    public boolean isSRRole(String roleId) {
        return ROLE_SR_ID.equals(roleId);
    }

    public boolean isJSRole(String roleId) {
        return ROLE_JS_ID.equals(roleId);
    }

    public UserProfileInfo getCurrentUserProfile() throws ApplicationException {
        return getUser(getCurrentSlepUser());
    }

    public String getSlepRoleId(UserProfileInfo user) {
        if (user == null)
            return null;

        return user.getAppUserProfile().slepRoleId;
    }


    public String getUserSlepService(UserProfileInfo user) {
        SlepUserProfile slepProfile;
        if (user != null && (slepProfile = user.getSlepUserProfile()) != null)
            return slepProfile.customer;

        return null;
    }

    public List<SlepDodaacRef> getUserSlepDodaacs(UserProfileInfo user) {
        SlepUserProfile slepProfile;
        if (user != null && (slepProfile = user.getSlepUserProfile()) != null)
            return slepProfile.slepDodaacRefs;

        return null;
    }

    private String getCurrentUserProfileId() {
        return getCurrentUser().id;
    }

    private AppUserProfile getCurrentSlepUser() {
        if (!slepRequestData.hasCurrentSlepUserRef()) {
            try {
                getCurrentUserFromRequest();
            } catch (IOException ex) {
                throw new FatalProcessingException("Current user not available", ex);
            }
        }
        return slepRequestData.getCurrentSlepUserRef();

    }


    private void getCurrentUserFromRequest() throws IOException {
        String currentUser = requestUtil.getHeaderValue(RequestDataInSlep.SLEP_CURRENT_USER);
        if (!StringUtil.isEmptyOrNull(currentUser)) {
            AppUserProfile ref = jsonUtil.deserialize(currentUser, AppUserProfile.class);
            slepRequestData.setCurrentSlepUserRef(ref);
        }
    }

}
