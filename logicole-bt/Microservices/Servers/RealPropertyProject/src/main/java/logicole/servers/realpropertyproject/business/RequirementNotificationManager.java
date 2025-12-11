package logicole.servers.realpropertyproject.business;

import logicole.common.datamodels.notification.EmailMessage;
import logicole.common.datamodels.realpropertyproject.Requirement;
import logicole.common.datamodels.realpropertyproject.workflow.RequirementLevelProcess;
import logicole.common.datamodels.realpropertyproject.workflow.RequirementReview;
import logicole.common.datamodels.realpropertyproject.workflow.ReviewUser;
import logicole.common.general.configuration.ConfigurationManager;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.util.DateUtil;
import logicole.common.general.util.FileUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@ApplicationScoped
public class RequirementNotificationManager extends BaseManager {

    private static final String WF_AWAITING_MGR_REVIEW_TEMPLATE_FILE_NAME = "WFAwaitingManagerReview.html";
    private static final String WF_REVIEW_RESULT_CHANGE_TEMPLATE_FILE_NAME = "WFReviewResultChange.html";

    private static final String WF_AWAITING_REVIEW_SUBJECT = "LogiCole - REQUIREMENT: @ - Ready for Review";
    private static final String WF_REVIEW_RESULT_CHANGE_SUBJECT = "LogiCole - REQUIREMENT: @ - Review is Done";

    private static final String TEMPLATE_REPLACE_TOKEN = "@";
    private static final String TEMPLATE_VAR_TITLE = "@TITLE";
    private static final String TEMPLATE_VAR_NUMBER = "@NUMBER";
    private static final String TEMPLATE_VAR_LEVEL = "@LEVEL";
    private static final String TEMPLATE_VAR_REVIEWING_ORG = "@REVIEWING_ORG";
    private static final String TEMPLATE_VAR_REQUESTER_NAME = "@REQUESTER_NAME";
    private static final String TEMPLATE_VAR_REQUESTER_PHONENUM = "@REQUESTER_PHONENUM";
    private static final String TEMPLATE_VAR_REVIEW_REQUEST_DATE = "@REVIEW_REQUEST_DATE";
    private static final String TEMPLATE_VAR_REVIEW_DISPLAY_NAME = "@REVIEW_DISPLAY_NAME";

    private static final String TEMPLATE_VAR_DESCRIPTION = "@DESCRIPTION";
    private static final String TEMPLATE_VAR_REQUIREMENT_TYPE = "@REQUIREMENT_TYPE";
    private static final String TEMPLATE_VAR_REQUIREMENT_SITE_NAME = "@REQUIREMENT_SITE_NAME";
    private static final String TEMPLATE_VAR_REQUIREMENT_FACILITY_NAME = "@REQUIREMENT_FACILITY_NAME";

    private static final String TEMPLATE_VAR_LC_URL = "@LC_URL";
    @Inject
    FileUtil fileUtil;
    String appHost = null;
    @Inject
    private ConfigurationManager configurationManager;

    String getAppHost() {
        if (null == appHost) {
            setAppHost(configurationManager.getAppBaseUrl());
        }
        return appHost;
    }

    void setAppHost(String appHost) {
        this.appHost = appHost;
    }

    List<EmailMessage> buildMany(String emailTemplate, String subject, List<ReviewUser> profileList) {
        List<EmailMessage> messages = new ArrayList<>();

        for (ReviewUser userProfile : profileList) {
            if (!StringUtil.isEmptyOrNull(userProfile.email)) {
                EmailMessage message = new EmailMessage();

                message.to.add(userProfile.email);
                message.subject = subject;
                String emailString = emailTemplate;
                emailString = emailString.replaceAll("@NAME", userProfile.firstName + " " + userProfile.lastName);

                message.subject = subject;
                message.body = emailString;

                messages.add(message);
            }
        }

        return messages;
    }

    String getTemplate(String templateName) {
        String emailTemplate;
        try {
            emailTemplate = fileUtil.getClasspathFileString(templateName);
        } catch (IOException e) {
            throw new ApplicationException("Could not load " + templateName + " from class path", e);
        }
        return emailTemplate;
    }


    private RequirementReview getReview(RequirementLevelProcess workflowProcess, String reviewId) {


        return workflowProcess.reviews.stream()
                .filter(review -> reviewId.equals(review.reviewId))
                .findAny()
                .orElse(null);
    }

    private List<ReviewUser> getReceiverList(RequirementReview review) {
        List<ReviewUser> userList = new ArrayList<>();
        if (review.reviewer == null) {
            userList = review.candidateReviewers;
        } else {
            userList.add(review.reviewer);
        }

        // filter out record without email address
        return userList.stream().filter(user -> !StringUtil.isEmptyOrNull(user.email)).collect(Collectors.toList());
    }

    public List<EmailMessage> notifyAwaitingManagerReview(Requirement requirement, RequirementLevelProcess workflowProcess, String reviewId) {
        if (workflowProcess == null) {
            throw new ApplicationException("Unable to find current level, try refreshing.");
        }
        RequirementReview review = getReview(workflowProcess, reviewId);
        if (review == null) {
            throw new ApplicationException("Unable to find review, try refreshing.");
        }

        String emailTemplate = getTemplate(WF_AWAITING_MGR_REVIEW_TEMPLATE_FILE_NAME);

        emailTemplate = emailTemplate.replaceFirst(TEMPLATE_VAR_TITLE, requirement.title);
        emailTemplate = emailTemplate.replaceFirst(TEMPLATE_VAR_NUMBER, requirement.requirementNumber);
        emailTemplate = emailTemplate.replaceFirst(TEMPLATE_VAR_REVIEWING_ORG, requirement.requirementWorkflowProcess.currentOrganizationRef.name);
        emailTemplate = emailTemplate.replaceFirst(TEMPLATE_VAR_LEVEL, workflowProcess.stepName);

        emailTemplate = emailTemplate.replaceFirst(TEMPLATE_VAR_REQUESTER_NAME, requirement.requesterName);
        emailTemplate = emailTemplate.replaceFirst(TEMPLATE_VAR_REQUESTER_PHONENUM, requirement.requesterPhoneNumber);
        emailTemplate = emailTemplate.replaceFirst(TEMPLATE_VAR_REVIEW_REQUEST_DATE, DateUtil.getFriendlyDateTimeString(review.dateUpdated));
        emailTemplate = emailTemplate.replaceFirst(TEMPLATE_VAR_REVIEW_DISPLAY_NAME, review.reviewDisplayName);

        emailTemplate = emailTemplate.replaceFirst(TEMPLATE_VAR_DESCRIPTION, requirement.description);
        emailTemplate = emailTemplate.replaceFirst(TEMPLATE_VAR_REQUIREMENT_TYPE, requirement.typeRef.code);
        emailTemplate = emailTemplate.replaceFirst(TEMPLATE_VAR_REQUIREMENT_SITE_NAME, requirement.siteRef.name);
        emailTemplate = emailTemplate.replaceFirst(TEMPLATE_VAR_REQUIREMENT_FACILITY_NAME, getFacilityName(requirement));

        emailTemplate = emailTemplate.replaceFirst(TEMPLATE_VAR_LC_URL, getAppHost());

        String subject = WF_AWAITING_REVIEW_SUBJECT.replaceFirst(TEMPLATE_REPLACE_TOKEN, requirement.title);

        List<ReviewUser> users = getReceiverList(review);
        return buildMany(emailTemplate, subject, users);
    }

    public List<EmailMessage> notifyReviewResultChange(Requirement requirement, RequirementLevelProcess workflowProcess, String reviewId) {
        if (workflowProcess == null) {
            throw new ApplicationException("Unable to find current level, try refreshing.");
        }
        RequirementReview review = getReview(workflowProcess, reviewId);
        if (review == null) {
            throw new ApplicationException("Unable to find review, try refreshing.");
        }

        String emailTemplate = getTemplate(WF_AWAITING_MGR_REVIEW_TEMPLATE_FILE_NAME);

        emailTemplate = emailTemplate.replaceFirst(TEMPLATE_VAR_TITLE, requirement.title);
        emailTemplate = emailTemplate.replaceFirst(TEMPLATE_VAR_NUMBER, requirement.requirementNumber);
        emailTemplate = emailTemplate.replaceFirst(TEMPLATE_VAR_REVIEWING_ORG, requirement.requirementWorkflowProcess.currentOrganizationRef.name);
        emailTemplate = emailTemplate.replaceFirst(TEMPLATE_VAR_LEVEL, workflowProcess.stepName);
        emailTemplate = emailTemplate.replaceFirst(TEMPLATE_VAR_REVIEW_DISPLAY_NAME, review.reviewDisplayName);
        emailTemplate = emailTemplate.replaceFirst(TEMPLATE_VAR_REVIEW_REQUEST_DATE, DateUtil.getFriendlyDateTimeString(review.dateUpdated));

        emailTemplate = emailTemplate.replaceFirst(TEMPLATE_VAR_DESCRIPTION, requirement.description);
        emailTemplate = emailTemplate.replaceFirst(TEMPLATE_VAR_REQUIREMENT_TYPE, requirement.typeRef.code);
        emailTemplate = emailTemplate.replaceFirst(TEMPLATE_VAR_REQUIREMENT_SITE_NAME, requirement.siteRef.name);
        emailTemplate = emailTemplate.replaceFirst(TEMPLATE_VAR_REQUIREMENT_FACILITY_NAME, getFacilityName(requirement));

        emailTemplate = emailTemplate.replaceFirst(TEMPLATE_VAR_LC_URL, getAppHost());

        String subject = WF_REVIEW_RESULT_CHANGE_SUBJECT.replaceFirst(TEMPLATE_REPLACE_TOKEN, requirement.title);

        List<ReviewUser> users = Arrays.asList(review.issuer);
        return buildMany(emailTemplate, subject, users);

    }
    
    private String getFacilityName(Requirement requirement) {
    	String name = "";
    	if ( requirement.facilityRef != null ) {
    		name = requirement.facilityRef.name;
    	}
    	else {
    		name =  requirement.interimFacilityNumber;
    	}
    	
    	return name;
    }
}
