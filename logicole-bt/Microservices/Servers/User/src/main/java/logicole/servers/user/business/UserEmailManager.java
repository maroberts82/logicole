package logicole.servers.user.business;

import logicole.common.datamodels.notification.EmailMessage;
import logicole.common.datamodels.user.*;
import logicole.common.general.configuration.ConfigurationManager;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.util.EDateFormat;
import logicole.common.general.util.FileUtil;
import logicole.common.general.util.ListUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.validation.constraints.NotNull;
import java.io.IOException;
import java.util.Date;
import java.util.List;

@ApplicationScoped
public class UserEmailManager extends BaseManager {

    static final String ACCEPT_TEMPLATE_FILE_NAME = "AcceptInvitation.html";
    static final String INVITATION_UPDATE_TEMPLATE_FILE_NAME = "InvitationUpdate.html";
    static final String INVITATION_ACTIVATED_TEMPLATE_FILE_NAME = "ActivatedInvitation.html";
    static final String INVITATION_DENIED_TEMPLATE_FILE_NAME = "DeniedInvitation.html";
    static final String INVITATION_APPROVED_TEMPLATE_FILE_NAME = "ApprovedInvitation.html";

    static final String PKIDN_UPDATE_NOTIFICATION_FILE_NAME = "PkiDnUpdateNotification.html";
    static final String PKIDN_UPDATE_SUCCESS_NOTIFICATION_FILE_NAME = "PkiDnUpdateSuccessNotification.html";
    static final String PKIDN_CANCEL_SUCCESS_NOTIFICATION_FILE_NAME = "PkiDnCancelSuccessNotification.html";

    static final String BI_ROLES_ADDED_FILE_NAME = "BusinessIntelligenceRolesAddedToProfile.html";

    static final String UNABLE_TO_SEND = "Unable to send email.";
    static final String TEMPLATE_REPLACE_TOKEN = "@";
    static final String SINGLE_INVITATION_SUBJECT = "LogiCole - Single Invitation: @";
    static final String GROUP_INVITATION_SUBJECT = "LogiCole - Group Invitation: @";
    static final String TEMPLATE_VAR_GROUP_INVITE_INSTRUCTIONS = "@GROUP_INVITE_INSTRUCTIONS";
    static final String TEMPLATE_VAR_DATE_OF_ACTION = "@DATE_OF_ACTION";
    static final String TEMPLATE_VAR_USERS_NAME = "@USERS_NAME";
    static final String TEMPLATE_VAR_USERS_DECISION = "@USERS_DECISION";
    static final String TEMPLATE_VAR_NAME = "@NAME";
    static final String TEMPLATE_VAR_TITLE = "@TITLE";
    static final String TEMPLATE_VAR_MANAGED_BY = "@MANAGED_BY";
    static final String TEMPLATE_VAR_LC_URL = "@LC_URL";
    static final String TEMPLATE_VAR_APPROVED_BY = "@APPROVED_BY";
    static final String TEMPLATE_VAR_APPROVED_ON = "@APPROVED_ON";
    static final String TEMPLATE_VAR_EXPIRES = "@EXPIRES";
    static final String TEMPLATE_VAR_EXPIRE = "@EXPIRE";
    static final String TEMPLATE_VAR_DENIED_BY = "@DENIED_BY";
    static final String TEMPLATE_VAR_DENIED_ON = "@DENIED_ON";
    static final String TEMPLATE_VAR_REASON = "@REASON";
    private static final String COULD_NOT_LOAD = "Could not load ";
    private static final String FROM_CLASS_PATH = " from class path";
    private static final String NAME = "@NAME";
    private static final String NO_LOAD_CLASS_PATH = "Could not load %s from class path.";
    private static final String COULD_NOT_SEND = "Could not send email message";
    String appHost = null;

    @Inject
    private ConfigurationManager configurationManager;
    @Inject
    private FileUtil fileUtil;

    public EmailMessage buildSingleInvitationEmail(UserProfile userProfileDO, String invitationStatus, String invitationURL) throws ApplicationException {

        EmailMessage emailMessage = new EmailMessage();
        emailMessage.to.add(userProfileDO.email);
        emailMessage.subject = SINGLE_INVITATION_SUBJECT.replaceFirst(TEMPLATE_REPLACE_TOKEN, invitationStatus);
        String invitationString;

        Date expirationDate = userProfileDO.invitation.expirationDate;
        String expirationDateStr = EDateFormat.FRIENDLY.format(expirationDate);

        invitationString = getTemplateString(ACCEPT_TEMPLATE_FILE_NAME);
        invitationString = invitationString.replaceAll(NAME, userProfileDO.firstName + " " + userProfileDO.lastName);
        invitationString = invitationString.replaceAll("@LINKURL", invitationURL);
        invitationString = invitationString.replaceAll(TEMPLATE_VAR_EXPIRE, expirationDateStr);

        emailMessage.body = invitationString;
        return emailMessage;
    }

    String getTemplateString(String templateName) throws ApplicationException {
        String templateString;
        try {
            templateString = fileUtil.getClasspathFileString(templateName);
        } catch (IOException e) {
            throw new ApplicationException(COULD_NOT_LOAD + templateName + FROM_CLASS_PATH, e);
        }
        return templateString;
    }


    public EmailMessage buildUpdateEmailNotification(UserProfile userProfileDO, String userEmail, String resetId,
                                                     EPkiDnUpdateStatus updateStatus) throws ApplicationException {

        EmailMessage emailMessage = new EmailMessage();
        emailMessage.to.add(userEmail);
        String resetString = null;
        String userName = userProfileDO.firstName + " " + userProfileDO.lastName;

        if (updateStatus == EPkiDnUpdateStatus.ACTIVE) {
            emailMessage.subject = "LogiCole PKI DN Update request received.";
            Date expirationDate = userProfileDO.pkiDnUpdate.expirationDate;
            String expirationDateStr = EDateFormat.FRIENDLY.format(expirationDate);
            String urlString = getPkiDnUrl(resetId);
            resetString = getTemplateString(PKIDN_UPDATE_NOTIFICATION_FILE_NAME);

            resetString = resetString.replaceAll(NAME, userName);
            resetString = resetString.replaceAll(TEMPLATE_VAR_LC_URL, urlString);
            resetString = resetString.replaceAll(TEMPLATE_VAR_EXPIRE, expirationDateStr);

        } else if (updateStatus == EPkiDnUpdateStatus.COMPLETED) {
            emailMessage.subject = "LogiCole PKI DN successfully updated.";
            resetString = getTemplateString(PKIDN_UPDATE_SUCCESS_NOTIFICATION_FILE_NAME);
            resetString = resetString.replaceAll(NAME, userName);

        } else if (updateStatus == EPkiDnUpdateStatus.CANCELLED) {
            emailMessage.subject = "LogiCole PKI DN Update successfully cancelled.";
            resetString = getTemplateString(PKIDN_CANCEL_SUCCESS_NOTIFICATION_FILE_NAME);
            resetString = resetString.replaceAll(NAME, userName);
        }

        emailMessage.body = resetString;
        return emailMessage;
    }

    public String getPkiDnUrl(@NotNull String resetId) throws ApplicationException {
        String urlString = String.format("%s?updateId=%s", configurationManager.getPkiDnUpdateURL(), resetId);
        return urlString;
    }

    public EmailMessage buildUserInvitationDecision(UserProfile userProfileDO, UserProfile managerProfileDO, boolean isSingleInvite) throws ApplicationException {
        validateCanBuildEmail(userProfileDO);

        EmailMessage message = new EmailMessage();
        message.to.add(managerProfileDO.email);
        String invitationString;

        String managersName = StringUtil.getFullNameInEmailFormat(managerProfileDO.firstName, managerProfileDO.lastName);
        String usersName = StringUtil.getFullNameInEmailFormat(userProfileDO.firstName, userProfileDO.lastName);
        Date dateOfAction = new Date();
        String dateOfActionStr = EDateFormat.FRIENDLY.format(dateOfAction);
        String invitationStatus = userProfileDO.invitation.status;

        if (isSingleInvite) {
            message.subject = SINGLE_INVITATION_SUBJECT.replaceFirst(TEMPLATE_REPLACE_TOKEN, invitationStatus);
        } else {
            message.subject = GROUP_INVITATION_SUBJECT.replaceFirst(TEMPLATE_REPLACE_TOKEN, invitationStatus);
        }

        try {
            invitationString = fileUtil.getClasspathFileString(INVITATION_UPDATE_TEMPLATE_FILE_NAME);
        } catch (IOException e) {
            this.logger.error(NO_LOAD_CLASS_PATH, INVITATION_UPDATE_TEMPLATE_FILE_NAME);
            throw new ApplicationException(COULD_NOT_LOAD + INVITATION_UPDATE_TEMPLATE_FILE_NAME + FROM_CLASS_PATH, e);
        }
        String groupInviteInstructions = " ";
        if (!isSingleInvite && EInvitationStatus.USER_ACCEPTED.toString().equals(invitationStatus)) {
            groupInviteInstructions = "Login to LogiCole to review the user's profile, and then, Approve or Decline the profile.";
        }
        invitationString = invitationString.replaceFirst(TEMPLATE_VAR_GROUP_INVITE_INSTRUCTIONS, groupInviteInstructions);

        invitationString = invitationString.replaceFirst(TEMPLATE_VAR_DATE_OF_ACTION, dateOfActionStr);
        invitationString = invitationString.replaceFirst(TEMPLATE_VAR_USERS_NAME, usersName);

        if (EInvitationStatus.USER_ACCEPTED.toString().equals(invitationStatus)) {
            invitationString = invitationString.replaceFirst(TEMPLATE_VAR_USERS_DECISION, "Accepted");
        } else {
            invitationString = invitationString.replaceFirst(TEMPLATE_VAR_USERS_DECISION, "Declined");
        }

        String urlString = getAppHost();
        invitationString = addCommonItemsToTemplate(invitationString, managersName, null, null, urlString);

        message.body = invitationString;

        return message;
    }

    void validateCanBuildEmail(UserProfile userProfileDO) throws ApplicationException {
        if (StringUtil.isEmptyOrNull(userProfileDO.firstName) ||
                StringUtil.isEmptyOrNull(userProfileDO.lastName) ||
                StringUtil.isEmptyOrNull(userProfileDO.profileName) ||
                StringUtil.isEmptyOrNull(getCurrentUser().fullName) ||
                StringUtil.isEmptyOrNull(userProfileDO.managedByNodeRef.name) ||
                StringUtil.isEmptyOrNull(userProfileDO.email)) {
            throw new ApplicationException(UNABLE_TO_SEND);
        }
    }

    public boolean validateEmailAddress(String emailAddress) {

        boolean retval = false;

        if (emailAddress != null && emailAddress.length() >= 6
                && emailAddress.contains("@") && emailAddress.contains(".") && !emailAddress.contains(" ")) {
            retval = true;
        }
        return retval;
    }

    public String addCommonItemsToTemplate(String emailTemplate, String emailToFullName, String profileName, String profileManagedByOrg, String url) {
        if (!StringUtil.isEmptyOrNull(emailTemplate)) {
            emailTemplate = emailTemplate.replaceFirst(TEMPLATE_VAR_NAME, emailToFullName);
        }

        if (!StringUtil.isEmptyOrNull(profileName)) {
            emailTemplate = emailTemplate.replaceFirst(TEMPLATE_VAR_TITLE, profileName);
        }

        if (!StringUtil.isEmptyOrNull(profileManagedByOrg)) {
            emailTemplate = emailTemplate.replaceFirst(TEMPLATE_VAR_MANAGED_BY, profileManagedByOrg);
        }

        if (!StringUtil.isEmptyOrNull(url)) {
            emailTemplate = emailTemplate.replaceFirst(TEMPLATE_VAR_LC_URL, url);
        }

        return emailTemplate;
    }

    public String getAppHost() {
        if (null == appHost) {
            appHost = configurationManager.getAppBaseUrl();
        }
        return appHost;
    }

    public EmailMessage notifyOfManagerActivatedProfile(UserProfile userProfileDO) throws ApplicationException {
        validateCanBuildEmail(userProfileDO);

        EmailMessage emailMessage = new EmailMessage();
        emailMessage.to.add(userProfileDO.email);
        String emailTemplate;

        String name = StringUtil.getFullNameInEmailFormat(userProfileDO.firstName, userProfileDO.lastName);
        String title = userProfileDO.profileName;
        String approvedBy = getCurrentUser().fullName;
        String managedByOrg = userProfileDO.managedByNodeRef.name;
        Date approvedOnDate = new Date();
        Date expirationDate = userProfileDO.profileExpirationDate;
        String approvedOnDateStr = EDateFormat.FRIENDLY.format(approvedOnDate);
        String expirationDateStr = EDateFormat.FRIENDLY.format(expirationDate);
        String subject = SINGLE_INVITATION_SUBJECT.replaceFirst(TEMPLATE_REPLACE_TOKEN, EInvitationStatus.MNG_ACTIVATED.toString());

        emailTemplate = getTemplateString(INVITATION_ACTIVATED_TEMPLATE_FILE_NAME);
        emailTemplate = emailTemplate.replaceFirst(TEMPLATE_VAR_APPROVED_BY, approvedBy);
        emailTemplate = emailTemplate.replaceFirst(TEMPLATE_VAR_APPROVED_ON, approvedOnDateStr);
        emailTemplate = emailTemplate.replaceFirst(TEMPLATE_VAR_EXPIRES, expirationDateStr);
        emailTemplate = addCommonItemsToTemplate(emailTemplate, name, title, managedByOrg, getAppHost());

        emailMessage.subject = subject;
        emailMessage.body = emailTemplate;
        return emailMessage;
    }

    public EmailMessage notifyOfManagerDeclinedInvitation(UserProfile userProfileDO) throws ApplicationException {
        validateCanBuildEmail(userProfileDO);

        EmailMessage emailMessage = new EmailMessage();
        emailMessage.to.add(userProfileDO.email);
        String emailTemplate;

        String name = StringUtil.getFullNameInEmailFormat(userProfileDO.firstName, userProfileDO.lastName);
        String title = userProfileDO.profileName;
        String deniedBy = getCurrentUser().fullName;
        String managedByOrg = userProfileDO.managedByNodeRef.name;
        Date deniedDate = new Date();
        String deniedDateStr = EDateFormat.FRIENDLY.format(deniedDate);
        String deniedReason = userProfileDO.invitation.deniedReason;
        String url = getAppHost();
        String subject = GROUP_INVITATION_SUBJECT.replaceFirst(TEMPLATE_REPLACE_TOKEN, EInvitationStatus.MNG_DECLINED.toString());

        emailTemplate = getTemplateString(INVITATION_DENIED_TEMPLATE_FILE_NAME);
        emailTemplate = emailTemplate.replaceFirst(TEMPLATE_VAR_DENIED_BY, deniedBy);
        emailTemplate = emailTemplate.replaceFirst(TEMPLATE_VAR_DENIED_ON, deniedDateStr);
        emailTemplate = emailTemplate.replaceFirst(TEMPLATE_VAR_REASON, deniedReason);

        emailTemplate = addCommonItemsToTemplate(emailTemplate, name, title, managedByOrg, url);

        emailMessage.subject = subject;
        emailMessage.body = emailTemplate;

        return emailMessage;
    }

    public EmailMessage notifyOfManagerApprovedInvitation(UserProfile userProfileDO) throws ApplicationException {
        validateCanBuildEmail(userProfileDO);

        EmailMessage emailMessage = new EmailMessage();
        emailMessage.to.add(userProfileDO.email);
        String emailTemplate;


        String name = StringUtil.getFullNameInEmailFormat(userProfileDO.firstName, userProfileDO.lastName);
        String title = userProfileDO.profileName;
        String createdBy = getCurrentUser().fullName;
        String managedByOrg = userProfileDO.managedByNodeRef.name;
        Date createdDate = new Date();
        Date expirationDate = userProfileDO.profileExpirationDate;
        String createdDateStr = EDateFormat.FRIENDLY.format(createdDate);
        String expirationDateStr = EDateFormat.FRIENDLY.format(expirationDate);
        String subject = GROUP_INVITATION_SUBJECT.replaceFirst(TEMPLATE_REPLACE_TOKEN, EInvitationStatus.MNG_APPROVED.toString());

        try {
            emailTemplate = fileUtil.getClasspathFileString(INVITATION_APPROVED_TEMPLATE_FILE_NAME);
        } catch (IOException e) {
            this.logger.error(NO_LOAD_CLASS_PATH, INVITATION_APPROVED_TEMPLATE_FILE_NAME);
            throw new ApplicationException(COULD_NOT_LOAD + INVITATION_APPROVED_TEMPLATE_FILE_NAME + FROM_CLASS_PATH, e);
        }
        emailTemplate = emailTemplate.replaceFirst(TEMPLATE_VAR_APPROVED_BY, createdBy);
        emailTemplate = emailTemplate.replaceFirst(TEMPLATE_VAR_APPROVED_ON, createdDateStr);
        emailTemplate = emailTemplate.replaceFirst(TEMPLATE_VAR_EXPIRES, expirationDateStr);

        String urlString = getAppHost();
        emailTemplate = addCommonItemsToTemplate(emailTemplate, name, title, managedByOrg, urlString);

        emailMessage.subject = subject;
        emailMessage.body = emailTemplate;
        return emailMessage;
    }

    EmailMessage notifyOfPkiDnUpdate(UserProfile userProfileDO, String resetId, EPkiDnUpdateStatus updateStatus) throws ApplicationException {

        validateCanBuildEmail(userProfileDO);

        EmailMessage emailMessage = new EmailMessage();
        emailMessage.to.add(userProfileDO.email);
        String resetTemplateString;

        String subject = "LogiCole PKI DN Update request received";
        String name = StringUtil.getFullNameInEmailFormat(userProfileDO.firstName, userProfileDO.lastName);
        String urlString = null;

        if (updateStatus == EPkiDnUpdateStatus.ACTIVE) {
            Date expirationDate = userProfileDO.pkiDnUpdate.expirationDate;
            String expirationDateStr = EDateFormat.FRIENDLY.format(expirationDate);
            urlString = getPkiDnUrl(resetId);

            resetTemplateString = getTemplateString(PKIDN_UPDATE_NOTIFICATION_FILE_NAME);
            resetTemplateString = resetTemplateString.replaceAll(TEMPLATE_VAR_EXPIRE, expirationDateStr);

        } else if (updateStatus == EPkiDnUpdateStatus.COMPLETED) {
            subject = "LogiCole PKI DN successfully updated";

            resetTemplateString = getTemplateString(PKIDN_UPDATE_SUCCESS_NOTIFICATION_FILE_NAME);
        } else if (updateStatus == EPkiDnUpdateStatus.CANCELLED) {
            subject = "LogiCole PKI DN Update successfully cancelled";

            resetTemplateString = getTemplateString(PKIDN_CANCEL_SUCCESS_NOTIFICATION_FILE_NAME);
        } else {
            throw new ApplicationException("Unable to update PKI DN");
        }


        resetTemplateString = addCommonItemsToTemplate(resetTemplateString, name, null, null, urlString);

        emailMessage.subject = subject;
        emailMessage.body = resetTemplateString;

        return emailMessage;
    }

    public EmailMessage buildBusinessIntelligenceRoleAddedEmail(BusinessIntelligenceRolesEmailWrapper emailWrapper) throws ApplicationException {
        EmailMessage emailMessage = new EmailMessage();
        String emailToAddress = emailWrapper.emailToAddress;

        emailMessage.subject = "Business Intelligence Role Changes";
        emailMessage.to.add(emailToAddress);

        UserProfile userProfile = emailWrapper.userProfile;
        List<String> rolesIncludedInEmail = emailWrapper.rolesIncludedInEmail;
        String profileExpirationDateStr = EDateFormat.FRIENDLY.format(userProfile.profileExpirationDate);
        String profileApprovedOnStr = EDateFormat.FRIENDLY.format(new Date());
        String profileApprovedBy = getCurrentUser().fullName;
        if (!StringUtil.isEmptyOrNull(profileApprovedBy) && profileApprovedBy.equals("Login, Login")) {
            profileApprovedBy = userProfile.getFullName();
        }
        String biRolesString = !ListUtil.isEmpty(rolesIncludedInEmail) ? String.join(", ", rolesIncludedInEmail) : "None";
        String bodyString;

        bodyString = getTemplateString(BI_ROLES_ADDED_FILE_NAME);
        bodyString = bodyString.replaceFirst("@PKI_DN", userProfile.pkiDn);
        bodyString = bodyString.replaceFirst("@BUSINESS_INTELLIGENCE_ID", userProfile.businessIntelligenceId);
        bodyString = bodyString.replaceFirst("@BUSINESS_INTELLIGENCE_ROLES", biRolesString);
        bodyString = bodyString.replaceFirst("@FIRST_NAME", userProfile.firstName);
        bodyString = bodyString.replaceFirst("@LAST_NAME", userProfile.lastName);
        bodyString = bodyString.replaceFirst(TEMPLATE_VAR_TITLE, userProfile.profileName);
        bodyString = bodyString.replaceFirst(TEMPLATE_VAR_APPROVED_BY, profileApprovedBy);
        bodyString = bodyString.replaceFirst(TEMPLATE_VAR_APPROVED_ON, profileApprovedOnStr);
        bodyString = bodyString.replaceFirst(TEMPLATE_VAR_MANAGED_BY, userProfile.managedByNodeRef.name);
        bodyString = bodyString.replaceFirst(TEMPLATE_VAR_EXPIRES, profileExpirationDateStr);
        bodyString = bodyString.replaceFirst(TEMPLATE_VAR_LC_URL, getAppHost());

        emailMessage.body = bodyString;
        return emailMessage;
    }
}
