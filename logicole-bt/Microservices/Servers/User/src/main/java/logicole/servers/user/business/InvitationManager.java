package logicole.servers.user.business;

import logicole.common.datamodels.notification.EmailMessage;
import logicole.common.datamodels.organization.ENodeScope;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.ref.DataReferenceUpdate;
import logicole.common.datamodels.user.AdminProfileUpdate;
import logicole.common.datamodels.user.EInvitationStatus;
import logicole.common.datamodels.user.EInvitationType;
import logicole.common.datamodels.user.EPhoneNumberType;
import logicole.common.datamodels.user.EUserStatus;
import logicole.common.datamodels.user.GroupInvitation;
import logicole.common.datamodels.user.GroupInvitationProfileTableData;
import logicole.common.datamodels.user.Invitation;
import logicole.common.datamodels.user.InvitationDashboardInfo;
import logicole.common.datamodels.user.PhoneNumber;
import logicole.common.datamodels.user.RoleRef;
import logicole.common.datamodels.user.UserProfile;
import logicole.common.datamodels.user.UserProfileTemplate;
import logicole.common.datamodels.user.UserProfileWrapper;
import logicole.common.general.configuration.ConfigurationManager;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.exception.ValidationException;
import logicole.common.general.util.DateUtil;
import logicole.common.general.util.ListUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.user.dao.GroupInvitationDao;
import logicole.servers.user.dao.UserDao;
import org.apache.commons.lang3.BooleanUtils;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.UUID;

import static logicole.common.datamodels.user.RoleConstants.AUTHORIZED_ROLE_ID;
import static logicole.common.datamodels.user.RoleConstants.PRE_ACCESS_ROLE_ID;

@ApplicationScoped
public class InvitationManager extends BaseManager {

    @Inject
    private DateUtil dateUtil;
    @Inject
    private RoleUtil roleUtil;
    @Inject
    private UserDao userDao;
    @Inject
    private RoleManager roleManager;
    @Inject
    private UserEmailManager userEmailManager;
    @Inject
    private ConfigurationManagerFactory configurationManagerFactory;
    @Inject
    private ConfigurationManager configurationManager;
    @Inject
    private UserManager userManager;
    @Inject
    private GroupInvitationDao groupInvitationDao;

    private UserConfigurationManager userConfigurationManager;

    private static final String EXPIRED_INVITATION = "WARN:This invitation has expired. Contact your Access Manager for assistance.";
    private static final String UNABLE_TO_NOTIFY_MANAGER = "Unable to notify Access Manager via email.  Please contact your Access Manager to let them know your profile is ready for approval.";

    @PostConstruct
    public void setConfigurationManager(){
        userConfigurationManager = configurationManagerFactory.buildConfigurationManager();
    }

    public UserProfile acceptInvitationByPendingUser(UserProfile userProfile) throws ApplicationException {

        UserProfile persistedProfile = userDao.findById(userProfile.getId());

        if (!persistedProfile.userProfileStatus.equals(EUserStatus.PENDING.toString())) {
            throw new ApplicationException("The current user is not pending invitation acceptance.");
        }

        Invitation invitation = persistedProfile.invitation;
        if (invitation == null) {
            throw new ApplicationException("No invitation exists for the current user.");
        }

        if (dateUtil.isDateInPast(invitation.expirationDate)) {
            throw new ApplicationException(EXPIRED_INVITATION);
        }

        persistedProfile.profileName = userProfile.profileName;
        persistedProfile.firstName = userProfile.firstName;
        persistedProfile.lastName = userProfile.lastName;
        persistedProfile.phoneNumbers = userProfile.phoneNumbers;
        persistedProfile.updatedBy = getFullName();

        // Add Authorized if it's missing
        if (!roleManager.isRoleRefFound(AUTHORIZED_ROLE_ID, persistedProfile.roleRefs)) {
            persistedProfile.roleRefs.add(roleManager.getAuthRoleRef());
        }
        persistedProfile.invitation.acceptedDate = new Date();
        persistedProfile.invitation.status = EInvitationStatus.USER_ACCEPTED.toString();
        persistedProfile.userProfileStatus = EUserStatus.ACTIVE.toString();

        return userDao.update(persistedProfile);
    }

    public UserProfile approveInvitationByManager(UserProfile userProfile) {

        if (!userConfigurationManager.isOwnProfileEditingAllowed() && userProfile.pkiDn.equals(getCurrentUser().pkiDn)) {
            throw new ValidationException("Cannot approve your own invitation");
        }

        // Add Authorized if it's missing
        if (!roleManager.isRoleRefFound(AUTHORIZED_ROLE_ID, userProfile.roleRefs)) {
            userProfile.roleRefs.add(roleManager.getAuthRoleRef());
        }

        userProfile.invitation.acceptedDate = new Date();
        userProfile.invitation.status = EInvitationStatus.MNG_APPROVED.toString();

        userProfile.userProfileStatus = EUserStatus.ACTIVE.toString();
        userProfile.updatedBy = getFullName();
        userProfile.businessIntelligenceId = userManager.getBusinessIntelligenceId(userProfile.pkiDn);

        return userDao.update(userProfile);
    }

    public GroupInvitation createInvitation(GroupInvitation groupInvitation) {
        validateGroupInvitationFields(groupInvitation);

        // Add Pre Access Role so that user can accept the invitation
        List<RoleRef> roleRefs = groupInvitation.userProfileTemplate.roleRefs;
        if (!roleManager.isRoleRefFound(PRE_ACCESS_ROLE_ID, roleRefs)) {
            roleRefs.add(roleManager.getPreAccessRoleRef());
        }

        return groupInvitationDao.insert(groupInvitation);
    }

    public UserProfile denyGroupInvitationByManager(@NotNull String userProfileId, @NotNull String reason) {
        UserProfile userProfile = userDao.findById(userProfileId);

        if (!userConfigurationManager.isOwnProfileEditingAllowed() && userProfile.pkiDn.equals(getCurrentUser().pkiDn)) {
            throw new ValidationException("Cannot deny your own invitation");
        }

        userProfile.invitation.deniedDate = new Date();
        userProfile.invitation.deniedReason = reason;
        userProfile.invitation.status = EInvitationStatus.MNG_DECLINED.toString();
        userProfile.userProfileStatus = EUserStatus.DENIED.toString();
        userProfile.updatedBy = getFullName();

        return userDao.update(userProfile);
    }

    public boolean denyGroupInvitationByUser(String userProfileId) {
        UserProfile userProfile = userDao.findById(userProfileId);
        userProfile.invitation.deniedDate = new Date();
        userProfile.invitation.status = EInvitationStatus.USER_DECLINED.toString();

        userProfile.userProfileStatus = EUserStatus.DENIED.toString();
        userProfile.updatedBy = getFullName();
        userDao.update(userProfile);

        return true;
    }


    public UserProfile denySingleInvitationByAdmin(@NotNull String invitationId, @NotNull String reason) {
        UserProfile userProfile = userDao.getUserByInvitationId(invitationId);

        if (!userConfigurationManager.isOwnProfileEditingAllowed() && userProfile.pkiDn.equals(getCurrentUser().pkiDn)) {
            throw new ValidationException("Cannot cancel your own invitation");
        }

        userProfile.invitation.deniedDate = new Date();
        userProfile.invitation.deniedReason = reason;
        userProfile.invitation.status = EInvitationStatus.CANCELLED.toString();
        userProfile.userProfileStatus = EUserStatus.CANCELLED.toString();
        userProfile.updatedBy = getFullName();

        return userDao.update(userProfile);
    }

    public boolean denySingleInvitationByUser(String invitationId) {
        UserProfile userProfile = userDao.getUserByInvitationId(invitationId);

        userProfile.invitation.deniedDate = new Date();
        userProfile.invitation.status = EInvitationStatus.USER_DECLINED.toString();

        userProfile.userProfileStatus = EUserStatus.REJECTED.toString();
        userProfile.updatedBy = getFullName();
        userDao.update(userProfile);

        return true;
    }

    public GroupInvitation getGroupInvitation(String invitationId) {
        return groupInvitationDao.findById(invitationId);
    }

    public String getGroupInvitationUrl(String invitationId) throws ApplicationException {
        return this.getInvitationUrl(invitationId, EInvitationType.GROUP.toString());
    }

    public List<GroupInvitationProfileTableData> getProfilesByGroupInvitationId(String groupInvitationId) {
        List<UserProfile> userProfiles = userDao.getAllProfilesByInvitationId(groupInvitationId);
        List<GroupInvitationProfileTableData> returnList = new ArrayList<>();

        for (UserProfile userProfile : userProfiles) {
            GroupInvitationProfileTableData groupProfileData = new GroupInvitationProfileTableData();
            groupProfileData.id = UUID.randomUUID().toString();
            groupProfileData.profileId = userProfile.getId();
            groupProfileData.invitationStatus = userProfile.invitation.status;
            if (!StringUtil.isEmptyOrNull(userProfile.pkiDn)) {
                groupProfileData.pkiDn = getPkiDnSubject(userProfile.pkiDn);
            }
            groupProfileData.profileName = userProfile.profileName;
            groupProfileData.lastName = userProfile.lastName;
            groupProfileData.firstName = userProfile.firstName;
            groupProfileData.email = userProfile.email;
            groupProfileData.managedByNodeRefName = userProfile.managedByNodeRef.name;
            groupProfileData.lastLoginDate = userProfile.lastLoginDate;
            groupProfileData.updatedDate = userProfile.updatedDate;
            returnList.add(groupProfileData);
        }

        return returnList;
    }

    public UserProfile getProfileByInvitationId(String invitationId) {
        return userDao.getUserByInvitationId(invitationId);
    }

    private String getPkiDnSubject(String pkiDn) {
        return pkiDn.split(",")[0];
    }

    public List<GroupInvitation> getAllGroupInvitations(OrganizationRef organizationRef) {
        Date now = new Date();
        List<GroupInvitation> groupInvitations = groupInvitationDao.getAllGroupInvitations(organizationRef);
        for (GroupInvitation group: groupInvitations) {
            if (group.expirationDate.before(now)) {
                group.isExpired = "Yes";
            } else {
                group.isExpired = "No";
            }
        }
        return groupInvitations;
    }

    public String getCurrentOrgId() {
        return getCurrentUser().currentOrgId;
    }

    public Integer getGroupInvitationCounts(String invitationId, EUserStatus userProfileStatus) {
        return userDao.findGroupInvitationCounts(invitationId, userProfileStatus);
    }

    public String getInvitationUrl(@NotNull String invitationId, String invitationType) throws ApplicationException {
        String urlString;

        if (EInvitationType.GROUP.toString().equals(invitationType)) {
            urlString = configurationManager.getGroupMailInviteURL();
        } else {
            urlString = configurationManager.getMailInviteURL();
        }

        urlString = String.format("%s?invitationId=%s", urlString, invitationId);

        return urlString;
    }

    public UserProfileWrapper resendInvitation(@NotNull String invitationId) throws ApplicationException {
        Date currDate = new Date();

        UserProfileWrapper wrapper = new UserProfileWrapper();

        UserProfile userProfile = userDao.getUserByInvitationId(invitationId);

        if (!userConfigurationManager.isOwnProfileEditingAllowed() && userProfile.pkiDn.equals(getCurrentUser().pkiDn)) {
            throw new ValidationException("Cannot resend your own invitation");
        }

        String urlString = getInvitationUrl(invitationId, EInvitationType.SINGLE.toString());
        Invitation invitation = userProfile.invitation;
        invitation.expirationDate = dateUtil.manipulateDate(currDate, Calendar.DATE, UserManager.PROFILE_EXPIRATION_DAYS);
        userProfile.invitation.status = (EInvitationStatus.PENDING_USER_ACCEPTANCE.toString());

        userProfile.userProfileStatus = EUserStatus.PENDING.toString();
        userProfile.updatedBy = getFullName();

        try {
            wrapper.messages.add(userEmailManager.buildSingleInvitationEmail(userProfile, invitation.status, urlString));
            invitation.sentDate = currDate;
        } catch (Exception e) {
            invitation.sentDate = null;
            logger.error("Error resending sending email: " + e.getMessage());
        }
        wrapper.profile = userDao.update(userProfile);
        return wrapper;
    }

    public GroupInvitation updateGroupInvitation(boolean isUserRequestFeatureFlagActive, GroupInvitation groupInvitation) throws ApplicationException {
        UserProfile currentUserProfile = userDao.findById(getCurrentUser().getId());
        GroupInvitation groupInvitationBeforeUpdate = groupInvitationDao.findById(groupInvitation.getId());

        if (null == groupInvitationBeforeUpdate) {
            throw new ApplicationException("Group Invitation not found.");
        }

        if (!groupInvitationBeforeUpdate.userProfileTemplate.nodeTypeRef.getId().equals(groupInvitation.userProfileTemplate.nodeTypeRef.getId())) {
            throw new ApplicationException("Cannot change Organization Access Level on an existing group invitation.");
        }

        // Current user must have assignableRoleRefs or isAllAssignableRoles to edit roles
        if (roleUtil.checkIfRoleRefsNotInCurrentUserAssignableRoles(groupInvitation.userProfileTemplate.roleRefs, currentUserProfile.assignableRoleRefs)
                && BooleanUtils.isNotTrue(currentUserProfile.isAllAssignableRoles)) {
            throw new ApplicationException("No permission for this operation.");
        }

        List<RoleRef> totalRoleRefs = new ArrayList<>();
        if (groupInvitation.userProfileTemplate.roleRefs != null
                && !groupInvitation.userProfileTemplate.roleRefs.isEmpty()) {
            totalRoleRefs.addAll(groupInvitation.userProfileTemplate.roleRefs);
        }

        // If current user has Assignable Roles and there are roles not in this scope,
        // add them bc we don't want to overwrite them. They're disabled in the UI
        if (BooleanUtils.isNotTrue(currentUserProfile.isAllAssignableRoles)) {
            totalRoleRefs = roleUtil.addRoleRefsNotInCurrentUserAssignableRoles(groupInvitationBeforeUpdate.userProfileTemplate.roleRefs,
                    totalRoleRefs,
                    currentUserProfile.assignableRoleRefs);
        }

        // add total roles to user's profile
        groupInvitation.userProfileTemplate.roleRefs = totalRoleRefs;

        // Clear out assignableRoleRefs and isAllAssignableRoles if no roles w/Assignable Roles are assigned
        if (!roleManager.determineIfRoleWithAssignableRolesAssigned(isUserRequestFeatureFlagActive, groupInvitation.userProfileTemplate.roleRefs)) {
            groupInvitation.userProfileTemplate.assignableRoleRefs = new ArrayList<>();
            groupInvitation.userProfileTemplate.isAllAssignableRoles = false;
        }

        groupInvitation.updatedDate = new Date();
        groupInvitation.updatedBy = getFullName();

        return groupInvitationDao.update(groupInvitation);
    }

    public GroupInvitation saveGroupInvitationAssignableRoles(GroupInvitation groupInvitation) {
        UserProfile currentUserProfile = userDao.findById(getCurrentUser().getId());
        GroupInvitation groupInvitationSave = groupInvitationDao.findById(groupInvitation.getId());

        // Current user must have assignableRoleRefs or isAllAssignableRoles to edit assignable roles
        if (roleUtil.checkIfRoleRefsNotInCurrentUserAssignableRoles(groupInvitation.userProfileTemplate.assignableRoleRefs, currentUserProfile.assignableRoleRefs)
                && BooleanUtils.isNotTrue(currentUserProfile.isAllAssignableRoles)) {
            throw new ApplicationException("No permission for this operation.");
        }

        List<RoleRef> totalRoleRefs = new ArrayList<>();
        if (groupInvitation.userProfileTemplate.assignableRoleRefs != null
                && !groupInvitation.userProfileTemplate.assignableRoleRefs.isEmpty()) {
            totalRoleRefs.addAll(groupInvitation.userProfileTemplate.assignableRoleRefs);
        }

        if (BooleanUtils.isTrue(currentUserProfile.isAllAssignableRoles)) {
            groupInvitationSave.userProfileTemplate.isAllAssignableRoles = groupInvitation.userProfileTemplate.isAllAssignableRoles;
        }

        if (BooleanUtils.isTrue(groupInvitationSave.userProfileTemplate.isAllAssignableRoles)) {
            groupInvitationSave.userProfileTemplate.assignableRoleRefs = new ArrayList<>();
        } else {
            if (BooleanUtils.isNotTrue(currentUserProfile.isAllAssignableRoles)) {
                totalRoleRefs = roleUtil.addRoleRefsNotInCurrentUserAssignableRoles(groupInvitationSave.userProfileTemplate.assignableRoleRefs,
                        totalRoleRefs,
                        currentUserProfile.assignableRoleRefs);
            }

            // add total roles to user's profile
            groupInvitationSave.userProfileTemplate.assignableRoleRefs = totalRoleRefs;
        }

        groupInvitationSave.updatedDate = new Date();
        groupInvitationSave.updatedBy = getFullName();

        return groupInvitationDao.update(groupInvitationSave);
    }

    public String getFullName() {
        return getCurrentUser().fullName;
    }

    public List<GroupInvitation> findAtLevelAndNotManagedHere(String levelId, String currentNodeId) {
        return groupInvitationDao.findAtLevelAndNotManagedHere(levelId, currentNodeId);
    }

    public List<GroupInvitation> getGroupInvitationsManagedAbove(List<OrganizationRef> organizationAccess) {
        List<GroupInvitation> groupInvitationList = new ArrayList<>();
        List<GroupInvitation> groupInvitations = groupInvitationDao.findAtLevelAndNotManagedHere(getOrgTypeId(), getCurrentOrgId());

        for (GroupInvitation profile : groupInvitations) {
            organizationAccess.stream().filter(nodeRef -> getCurrentOrgId().equals(nodeRef.id)).forEach(nodeRef -> groupInvitationList.add(profile));
        }
        return groupInvitationList;
    }

    public String getOrgTypeId() {
        return getCurrentUser().orgTypeId;
    }


    public UserProfile updateProfileInvitationByAdmin(@NotNull AdminProfileUpdate profile) {
        UserProfile persistedProfile = userDao.findById(profile.id);

        if (!userConfigurationManager.isOwnProfileEditingAllowed() && persistedProfile.pkiDn.equals(getCurrentUser().pkiDn)) {
            throw new ValidationException("Cannot edit your own invitation");
        }

        persistedProfile.invitation.expirationDate = profile.invitationExpiration;
        persistedProfile.updatedBy = getFullName();
        return  userDao.update(persistedProfile);
    }

    public UserProfile acceptGroupInvitationByPendingUser(UserProfile userProfile) throws ApplicationException {

        Invitation invitation = userProfile.invitation;
        if (dateUtil.isDateInPast(invitation.expirationDate)) {
            throw new ApplicationException(EXPIRED_INVITATION);
        }

        // Add Authorized if it's missing
        if (!roleManager.isRoleRefFound(AUTHORIZED_ROLE_ID, userProfile.roleRefs)) {
            userProfile.roleRefs.add(roleManager.getAuthRoleRef());
        }

        invitation.acceptedDate = new Date();

        userProfile.userProfileStatus = EUserStatus.PENDING.toString();
        invitation.status = EInvitationStatus.PENDING_MNG_APPROVAL.toString();

        userProfile.createdDate = new Date();
        userProfile.updatedDate = new Date();
        userProfile.updatedBy = getFullName();
        userProfile.businessIntelligenceId = userManager.getBusinessIntelligenceId(userProfile.pkiDn);

        return userDao.update(userProfile);

    }

    public UserProfile getProfileByGroupInvitationId(String groupInvitationId) {
        String pkiDn = getCurrentUser().pkiDn;
        UserProfile userProfile;

        // Check whether the user already submitted and awaiting approval,
        // or if user is already approved and tries to go to the invitation link again
        UserProfile pendingUser = userDao.findPendingOrActiveUserByGroupInvitationId(groupInvitationId, pkiDn);
        if (pendingUser == null) {
            userProfile = createProfileByGroupInvitation(groupInvitationId, pkiDn);
        } else {
            userProfile = pendingUser;
        }
        return userProfile;
    }

    public EmailMessage sendUserInvitationDecisionEmail(String userProfileId, boolean isSingleInvite) throws ApplicationException {

        UserProfile userProfile = userDao.findById(userProfileId);
        if (null == userProfile) {
            throw new ApplicationException(UserEmailManager.UNABLE_TO_SEND);
        }

        String managerId = userProfile.createdById;
        if (StringUtil.isEmptyOrNull(managerId) || "Token".equals(managerId)) {
            throw new ApplicationException(UNABLE_TO_NOTIFY_MANAGER);
        }

        UserProfile managerProfile = userDao.findById(managerId);
        if (null == managerProfile) {
            throw new ApplicationException(UNABLE_TO_NOTIFY_MANAGER);
        }

        EmailMessage message;
        try {
            message = userEmailManager.buildUserInvitationDecision(userProfile, managerProfile, isSingleInvite);
        } catch (Exception e) {
            logger.error(e.getMessage());
            throw new ApplicationException(UserEmailManager.UNABLE_TO_SEND);
        }
        return message;
    }

    private UserProfile createProfileByGroupInvitation(String invitationId, String pkiDn) {

        GroupInvitation groupInvitation = groupInvitationDao.findById(invitationId);

        Invitation profileInvitation = new Invitation();
        profileInvitation.id = invitationId;
        profileInvitation.expirationDate = groupInvitation.expirationDate;

        List<PhoneNumber> phoneNumbers = new ArrayList<>();
        PhoneNumber phoneNumber = new PhoneNumber();
        phoneNumber.phoneNumberType = EPhoneNumberType.WORK;
        phoneNumber.value = "";
        phoneNumbers.add(phoneNumber);

        // Check whether there is a blank profile.
        UserProfile newUserProfile = userDao.getPendingUserByGroupInvitationId(invitationId, pkiDn);

        if (newUserProfile == null) {
            // insert a blank profile record...
            newUserProfile = new UserProfile();
        }
        UserProfileTemplate profileTemplate = groupInvitation.userProfileTemplate;
        newUserProfile.managedByNodeRef = profileTemplate.managedByNodeRef;
        newUserProfile.nodeTypeRef = profileTemplate.nodeTypeRef;
        newUserProfile.roleRefs = profileTemplate.roleRefs;
        newUserProfile.assignableRoleRefs = profileTemplate.assignableRoleRefs;
        newUserProfile.isAllAssignableRoles = profileTemplate.isAllAssignableRoles;
        newUserProfile.scopeNodeRefs = profileTemplate.scopeNodeRefs;
        newUserProfile.currentNodeRef = profileTemplate.currentNodeRef;
        newUserProfile.userProfileStatus = EUserStatus.PENDING.toString();
        newUserProfile.invitation = profileInvitation;
        newUserProfile.pkiDn = pkiDn;
        newUserProfile.phoneNumbers = phoneNumbers;
        newUserProfile.isSystemProfile = false;
        newUserProfile.profileExpirationDate = profileTemplate.profileExpirationDate;
        newUserProfile.updatedDate = new Date();

        if (newUserProfile.getId() != null) {
            newUserProfile.updatedBy = getFullName();
            newUserProfile = userDao.update(newUserProfile);
        } else {
            newUserProfile = userDao.insert(newUserProfile);

        }

        return newUserProfile;

    }

    public EmailMessage sendActivatedByManagerEmail(@NotNull String userProfileId) throws ApplicationException {
        UserProfile userProfile = userDao.findById(userProfileId);
        if (null == userProfile) {
            throw new ApplicationException(UserEmailManager.UNABLE_TO_SEND);
        }

        EmailMessage message;
        try {
            message = userEmailManager.notifyOfManagerActivatedProfile(userProfile);
        } catch (Exception e) {
            logger.error(e.getMessage());
            throw new ApplicationException(UserEmailManager.UNABLE_TO_SEND);
        }

        return message;
    }

    public EmailMessage sendManagerDeniedEmail(@NotNull String userProfileId) throws ApplicationException {
        UserProfile userProfile = userDao.findById(userProfileId);
        if (null == userProfile) {
            throw new ApplicationException(UserEmailManager.UNABLE_TO_SEND);
        }

        EmailMessage message;
        try {
            message = userEmailManager.notifyOfManagerDeclinedInvitation(userProfile);
        } catch (Exception e) {
            logger.error(e.getMessage());
            throw new ApplicationException(UserEmailManager.UNABLE_TO_SEND);
        }
        return message;
    }


    public EmailMessage sendManagerApprovedEmail(@NotNull String userProfileId) throws ApplicationException {
        UserProfile userProfile = userDao.findById(userProfileId);
        if (null == userProfile) {
            throw new ApplicationException(UserEmailManager.UNABLE_TO_SEND);
        }
        EmailMessage message;

        try {
            message = userEmailManager.notifyOfManagerApprovedInvitation(userProfile);
        } catch (Exception e) {
            logger.error(e.getMessage());
            throw new ApplicationException(UserEmailManager.UNABLE_TO_SEND);
        }
        return message;
    }

    public InvitationDashboardInfo getInvitationDashboardStats() {
        final boolean CHECK_INVITATION_EXPIRATION_DATE = true;
        final boolean CHECK_EXPIRED = true;
        final boolean CHECK_NOT_EXPIRED = false;
        InvitationDashboardInfo info = new InvitationDashboardInfo();
        UserProfile currentUserProfile = userDao.findById(getCurrentUser().id);
        Date now = new Date();

        info.expiredSingleInvitationProfiles = userDao.getCntUserProfilesWithProfileStatusAndInvitationStatus(currentUserProfile.currentNodeRef, ENodeScope.VISIBLE, EUserStatus.PENDING, EInvitationStatus.PENDING_USER_ACCEPTANCE.toString(), CHECK_INVITATION_EXPIRATION_DATE, CHECK_EXPIRED, now);
        info.pendingSingleInvitationProfiles = userDao.getCntUserProfilesWithProfileStatusAndInvitationStatus(currentUserProfile.currentNodeRef, ENodeScope.VISIBLE, EUserStatus.PENDING, EInvitationStatus.PENDING_USER_ACCEPTANCE.toString(), CHECK_INVITATION_EXPIRATION_DATE, CHECK_NOT_EXPIRED, now);

        info.expiredGroupInvitationProfiles = userDao.getCntUserProfilesWithProfileStatusAndInvitationStatus(currentUserProfile.currentNodeRef, ENodeScope.VISIBLE, EUserStatus.PENDING, EInvitationStatus.PENDING_MNG_APPROVAL.toString(), CHECK_INVITATION_EXPIRATION_DATE, CHECK_EXPIRED, now);
        info.pendingGroupInvitationProfiles = userDao.getCntUserProfilesWithProfileStatusAndInvitationStatus(currentUserProfile.currentNodeRef, ENodeScope.VISIBLE, EUserStatus.PENDING, EInvitationStatus.PENDING_MNG_APPROVAL.toString(), CHECK_INVITATION_EXPIRATION_DATE, CHECK_NOT_EXPIRED, now);
        info.pendingGroupInvitationProfiles += userDao.getCntUserProfilesWithProfileStatusAndInvitationStatus(currentUserProfile.currentNodeRef, ENodeScope.VISIBLE, EUserStatus.PENDING, EInvitationStatus.PENDING_MNG_APPROVAL.toString(), CHECK_INVITATION_EXPIRATION_DATE, CHECK_EXPIRED, now);

        info.declinedGroupInvitationProfiles = userDao.getCntUserProfilesWithProfileStatusAndInvitationStatus(currentUserProfile.currentNodeRef, ENodeScope.VISIBLE, EUserStatus.DENIED, EInvitationStatus.MNG_DECLINED.toString(), CHECK_INVITATION_EXPIRATION_DATE, CHECK_NOT_EXPIRED, now);
        info.declinedGroupInvitationProfiles += userDao.getCntUserProfilesWithProfileStatusAndInvitationStatus(currentUserProfile.currentNodeRef, ENodeScope.VISIBLE, EUserStatus.EXPIRED, EInvitationStatus.MNG_DECLINED.toString(), CHECK_INVITATION_EXPIRATION_DATE, CHECK_EXPIRED, now);
        /*Group Invitations - User Declined profiles never show in the UI b/c we don't save
        name, email, phone, etc fields for these profiles so we aren't including them in the count*/
        /*info.declinedGroupInvitationProfiles += userDao.getCntUserProfilesWithProfileStatusAndInvitationStatus(currentUserProfile.currentNodeRef, NodeScope.VISIBLE, UserStatus.DENIED, InvitationStatus.USER_DECLINED.toString(), CHECK_INVITATION_EXPIRATION_DATE, CHECK_NOT_EXPIRED, now);
        info.declinedGroupInvitationProfiles += userDao.getCntUserProfilesWithProfileStatusAndInvitationStatus(currentUserProfile.currentNodeRef, NodeScope.VISIBLE, UserStatus.EXPIRED, InvitationStatus.USER_DECLINED.toString(), CHECK_INVITATION_EXPIRATION_DATE, CHECK_EXPIRED, now);*/

        info.calculateTotal();

        return info;
    }

    public List<GroupInvitation> getGroupInvitationsForNodeId(String id) {
        return groupInvitationDao.getGroupInvitationsForNodeId(id);
    }

    private void validateGroupInvitationFields(GroupInvitation groupInvitation) throws ValidationException {
        if (StringUtil.isEmptyOrNull(groupInvitation.name)) {
            throw new ValidationException("Invitation Name is required");
        } else if (StringUtil.isEmptyOrNull(groupInvitation.reason)) {
            throw new ValidationException("Access Reason is required");
        } else if (groupInvitation.userProfileTemplate.profileExpirationDate == null) {
            throw new ValidationException("Profile Expiration Date is required");
        } else if (StringUtil.isEmptyOrNull(groupInvitation.userProfileTemplate.nodeTypeRef.getId())) {
            throw new ValidationException("Organization Level is required");
        } else if (ListUtil.isEmpty(groupInvitation.userProfileTemplate.scopeNodeRefs)) {
            throw new ValidationException("Organization is required");
        }
    }

    @Override
    public void processDataReferenceUpdate(DataReferenceUpdate dataReferenceUpdate) {
        switch (dataReferenceUpdate.getRefObjectName()) {
            case "OrganizationRef":
                OrganizationRef organizationRef = jsonUtil.tryDeserialize(dataReferenceUpdate.getObject(), OrganizationRef.class);
                groupInvitationDao.updateOrganizationRefs(organizationRef);
                break;
            case "RoleRef":
                RoleRef roleRef = jsonUtil.tryDeserialize(dataReferenceUpdate.getObject(), RoleRef.class);
                if (dataReferenceUpdate.getEntityDeleted()) {
                    groupInvitationDao.deleteAssignableRoleRefs(roleRef);
                } else {
                    groupInvitationDao.updateAssignableRoleRefs(roleRef);
                }
                break;
        }
    }
}
