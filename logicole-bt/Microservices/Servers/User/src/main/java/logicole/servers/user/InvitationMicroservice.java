package logicole.servers.user;

import logicole.apis.user.IInvitationMicroserviceApi;
import logicole.common.datamodels.notification.EmailMessage;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.user.AdminProfileUpdate;
import logicole.common.datamodels.user.EUserStatus;
import logicole.common.datamodels.user.GroupInvitation;
import logicole.common.datamodels.user.GroupInvitationProfileTableData;
import logicole.common.datamodels.user.InvitationDashboardInfo;
import logicole.common.datamodels.user.UserProfile;
import logicole.common.datamodels.user.UserProfileWrapper;
import logicole.common.general.exception.ApplicationException;
import logicole.common.servers.servers.Microservice;
import logicole.servers.user.business.InvitationManager;

import java.util.List;
import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.ws.rs.QueryParam;

@ApplicationScoped
public class InvitationMicroservice extends Microservice implements IInvitationMicroserviceApi {

    @Inject
    private InvitationManager invitationManager;

    public InvitationMicroservice() {
        super("User Invitation");
    }

    @PostConstruct
    @Override
    protected void postConstruct(){
        manager = invitationManager;
    }

    @Override
    public UserProfile acceptGroupInvitation(UserProfile userProfile) throws ApplicationException {
        return invitationManager.acceptGroupInvitationByPendingUser(userProfile);
    }

    @Override
    public UserProfile acceptInvitationByPendingUser(UserProfile userProfile) throws ApplicationException {
        return invitationManager.acceptInvitationByPendingUser(userProfile);
    }

    @Override
    public UserProfile approveInvitationByManager(UserProfile userProfile) {
        return invitationManager.approveInvitationByManager(userProfile);
    }

    @Override
    public GroupInvitation createInvitation(GroupInvitation groupInvitation) throws ApplicationException {
        return invitationManager.createInvitation(groupInvitation);
    }

    @Override
    public UserProfile denyGroupInvitationByManager(@QueryParam("userProfileId") String userProfileId, @QueryParam("reason") String reason) throws ApplicationException {
        return invitationManager.denyGroupInvitationByManager(userProfileId, reason);
    }

    @Override
    public boolean denyGroupInvitationByUser(String userProfileId) {
        return invitationManager.denyGroupInvitationByUser(userProfileId);
    }

    @Override
    public UserProfile denySingleInvitationByAdmin(@QueryParam("invitationId") String invitationId, @QueryParam("reason") String reason) {
        return invitationManager.denySingleInvitationByAdmin(invitationId, reason);
    }

    @Override
    public boolean denySingleInvitationByUser(String invitationId) {
        return invitationManager.denySingleInvitationByUser(invitationId);
    }

    @Override
    public List<GroupInvitation> getAllGroupInvitations(OrganizationRef organizationRef) {
        return invitationManager.getAllGroupInvitations(organizationRef);
    }

    @Override
    public GroupInvitation getGroupInvitation(String invitationId) {
        return invitationManager.getGroupInvitation(invitationId);
    }

    @Override
    public Integer getGroupInvitationCounts(@QueryParam("groupInvitationId") String
                                                    groupInvitationId, @QueryParam("status") EUserStatus userProfileStatus) {
        return invitationManager.getGroupInvitationCounts(groupInvitationId, userProfileStatus);
    }

    @Override
    public String getGroupInvitationUrl(String invitationId) throws ApplicationException {
        return invitationManager.getGroupInvitationUrl(invitationId);
    }

    @Override
    public List<GroupInvitationProfileTableData> getProfilesByGroupInvitationId(String groupInvitationId) {
        return invitationManager.getProfilesByGroupInvitationId(groupInvitationId);
    }

    public UserProfile getProfileByInvitationId(String invitationId) {
        return invitationManager.getProfileByInvitationId(invitationId);
    }

    public UserProfileWrapper resendInvitation(String invitationId) throws ApplicationException {
        return invitationManager.resendInvitation(invitationId);
    }

    public GroupInvitation updateGroupInvitation(@QueryParam("isUserRequestFeatureFlagActive") boolean isUserRequestFeatureFlagActive,
                                                 GroupInvitation groupInvitation) throws ApplicationException {
        return invitationManager.updateGroupInvitation(isUserRequestFeatureFlagActive, groupInvitation);
    }

    public GroupInvitation saveGroupInvitationAssignableRoles(GroupInvitation groupInvitation) throws ApplicationException {
        return invitationManager.saveGroupInvitationAssignableRoles(groupInvitation);
    }

    public List<GroupInvitation> findAtLevelAndNotManagedHere(String levelId, String currentNodeId) {
        return invitationManager.findAtLevelAndNotManagedHere(levelId, currentNodeId);
    }

    public UserProfile updateProfileInvitationByAdmin(AdminProfileUpdate profile) {
        return invitationManager.updateProfileInvitationByAdmin(profile);
    }

    public UserProfile getProfileByGroupInvitationId(String groupInvitationId) {
        return invitationManager.getProfileByGroupInvitationId(groupInvitationId);
    }

    public EmailMessage sendUserInvitationDecisionEmail(String userProfileId, boolean isSingleInvite) throws ApplicationException {
        return invitationManager.sendUserInvitationDecisionEmail(userProfileId, isSingleInvite);
    }

    public EmailMessage sendActivatedByManagerEmail(@QueryParam("userProfileId") String userProfileId) throws ApplicationException {
        return invitationManager.sendActivatedByManagerEmail(userProfileId);
    }

    public EmailMessage sendManagerDeniedEmail(@QueryParam("userProfileId") String userProfileId) throws ApplicationException {
        return invitationManager.sendManagerDeniedEmail(userProfileId);
    }

    public EmailMessage sendManagerApprovedEmail(@QueryParam("userProfileId") String userProfileId) throws ApplicationException {
        return invitationManager.sendManagerApprovedEmail(userProfileId);
    }

    public InvitationDashboardInfo getInvitationDashboardStats() {
        return invitationManager.getInvitationDashboardStats();
    }

    @Override
    public List<GroupInvitation> getGroupInvitationsForNodeId(String id) {
        return invitationManager.getGroupInvitationsForNodeId(id);
    }

}
