package logicole.servers.user.business;

import logicole.common.datamodels.notification.EmailMessage;
import logicole.common.datamodels.user.UserRequirement;
import logicole.common.datamodels.userRequest.UserRequest;
import logicole.common.datamodels.userRequest.EUserRequestEmailType;
import logicole.common.datamodels.userRequest.UserRequestEmailWrapper;
import logicole.common.general.configuration.ConfigurationManager;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.util.EDateFormat;
import logicole.common.general.util.FileUtil;
import logicole.common.servers.business.BaseManager;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.io.IOException;
import java.util.Date;

@ApplicationScoped
public class UserRequestEmailManager extends BaseManager {

    private static final String TEMPLATE_REPLACE_TOKEN = "@";
    private static final String USER_REQUEST_SUBJECT = "LogiCole - User Request: @";

    private static final String COULD_NOT_LOAD = "Could not load ";
    private static final String FROM_CLASS_PATH = " from class path";

    private static final String TEMPLATE_VAR_NAME = "@NAME";
    private static final String TEMPLATE_VAR_TITLE = "@TITLE";
    private static final String TEMPLATE_VAR_MANAGED_BY = "@MANAGED_BY";
    private static final String TEMPLATE_VAR_LC_URL = "@LC_URL";

    private static final String TEMPLATE_VAR_APPROVED_BY = "@APPROVED_BY";
    private static final String TEMPLATE_VAR_APPROVED_ON = "@APPROVED_ON";
    private static final String TEMPLATE_VAR_EXPIRES = "@EXPIRES";
    private static final String TEMPLATE_VAR_EXPIRE = "@EXPIRE";

    private static final String TEMPLATE_VAR_REQUIREMENT = "@REQUIREMENT";

    private EDateFormat dateFormat = EDateFormat.FRIENDLY;

    private String appHost = null;

    @Inject
    private ConfigurationManager configurationManager;
    @Inject
    private UserRequestManager userRequestManager;
    @Inject
    private FileUtil fileUtil;

    public EmailMessage buildUserRequestEmail(String name, String email, UserRequestEmailWrapper userRequestEmailWrapper) {
        UserRequest userRequest = userRequestManager.getUserRequestById(userRequestEmailWrapper.userRequestId);
        EmailMessage emailMessage = new EmailMessage();

        emailMessage.to.add(email);

        String userRequestBody;
        if (EUserRequestEmailType.USER_REQUEST_SENT_TO_CANDIDATE.equals(userRequestEmailWrapper.userRequestEmailType)
                || EUserRequestEmailType.USER_REQUEST_RETURNED_TO_CANDIDATE.equals(userRequestEmailWrapper.userRequestEmailType)
                || EUserRequestEmailType.USER_REQUEST_REJECTED.equals(userRequestEmailWrapper.userRequestEmailType)
                || EUserRequestEmailType.USER_REQUEST_CANCELLED.equals(userRequestEmailWrapper.userRequestEmailType)) {

            emailMessage.subject = USER_REQUEST_SUBJECT.replaceFirst(TEMPLATE_REPLACE_TOKEN,
                    userRequestEmailWrapper.userRequestEmailType.subject);
            userRequestBody = getTemplateString(userRequestEmailWrapper.userRequestEmailType.fileName);
            userRequestBody = getCommonEmailBodyString(userRequest, userRequestBody, name);
        } else if (EUserRequestEmailType.USER_REQUEST_WITHDRAWN_FROM_CANDIDATE.equals(userRequestEmailWrapper.userRequestEmailType)) {

            emailMessage.subject = USER_REQUEST_SUBJECT.replaceFirst(TEMPLATE_REPLACE_TOKEN,
                    userRequestEmailWrapper.userRequestEmailType.subject);
            userRequestBody = getTemplateString(userRequestEmailWrapper.userRequestEmailType.fileName);
            userRequestBody = userRequestBody.replaceAll(TEMPLATE_VAR_NAME, name);
        } else if (EUserRequestEmailType.USER_REQUEST_ACTIVATED.equals(userRequestEmailWrapper.userRequestEmailType)) {

            emailMessage.subject = USER_REQUEST_SUBJECT.replaceFirst(TEMPLATE_REPLACE_TOKEN,
                    userRequestEmailWrapper.userRequestEmailType.subject);

            userRequestBody = getTemplateString(userRequestEmailWrapper.userRequestEmailType.fileName);
            userRequestBody = userRequestBody.replaceAll(TEMPLATE_VAR_NAME, name);
            userRequestBody = userRequestBody.replaceAll(TEMPLATE_VAR_TITLE, userRequest.profileName);
            userRequestBody = userRequestBody.replaceAll(TEMPLATE_VAR_APPROVED_BY, getCurrentUser().fullName);
            userRequestBody = userRequestBody.replaceAll(TEMPLATE_VAR_APPROVED_ON, dateFormat.format(new Date()));
            userRequestBody = userRequestBody.replaceAll(TEMPLATE_VAR_MANAGED_BY,
                    userRequest.managedByNodeRef.name);
            userRequestBody = userRequestBody.replaceAll(TEMPLATE_VAR_EXPIRES,
                    dateFormat.format(userRequest.profileExpirationDate));
                userRequestBody = userRequestBody.replaceAll(TEMPLATE_VAR_LC_URL, getAppHost());
        } else if(EUserRequestEmailType.USER_REQUEST_REQUIREMENT_ADDED.equals(userRequestEmailWrapper.userRequestEmailType)
                || EUserRequestEmailType.USER_REQUEST_REQUIREMENT_UPDATED.equals(userRequestEmailWrapper.userRequestEmailType)
                || EUserRequestEmailType.USER_REQUEST_REQUIREMENT_REWORK.equals(userRequestEmailWrapper.userRequestEmailType)) {

            emailMessage.subject = USER_REQUEST_SUBJECT.replaceFirst(TEMPLATE_REPLACE_TOKEN,
                    userRequestEmailWrapper.userRequestEmailType.subject);
            userRequestBody = getTemplateString(userRequestEmailWrapper.userRequestEmailType.fileName);
            userRequestBody = getCommonEmailBodyString(userRequest, userRequestBody, name);
            userRequestBody = userRequestBody.replaceAll(TEMPLATE_VAR_REQUIREMENT, getRequirementHTML(userRequestEmailWrapper.requirement));
        } else {
            throw new ApplicationException("Invalid User Request Email Type");
        }

        emailMessage.body = userRequestBody;

        return emailMessage;
    }

    private String getTemplateString(String templateName) {
        String templateString;
        try {
            templateString = fileUtil.getClasspathFileString(templateName);
        } catch (IOException e) {
            throw new ApplicationException(COULD_NOT_LOAD + templateName + FROM_CLASS_PATH, e);
        }
        return templateString;
    }

    private String getCommonEmailBodyString(UserRequest userRequest, String emailBody, String name) {
        String expirationDateStr = (userRequest.expirationDate != null) ? EDateFormat.FRIENDLY.format(userRequest.expirationDate) : "";
        emailBody = emailBody.replaceAll(TEMPLATE_VAR_NAME, name);
        emailBody = emailBody.replaceAll("@LINKURL", getUserRequestUrl(userRequest.getId()));
        emailBody = emailBody.replaceAll(TEMPLATE_VAR_EXPIRE, expirationDateStr);

        return emailBody;
    }

    private String getUserRequestUrl(String userRequestId) {
        String urlString = String.format("%s?userRequestId=%s", configurationManager.getUserRequestURL(), userRequestId);
        return urlString;
    }

    private String getAppHost() {
        if (appHost == null) {
            appHost = configurationManager.getAppBaseUrl();
        }
        return appHost;
    }

    private String getRequirementHTML(UserRequirement requestRequirement) {
        return "<li>Name: <b>" + requestRequirement.name + "</b></li>";
    }
}
