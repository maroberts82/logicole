package logicole.servers.equipment.business;

import logicole.common.datamodels.equipment.request.EquipmentRequest;
import logicole.common.datamodels.equipment.workflow.WorkflowBuilder;
import logicole.common.datamodels.equipment.workflow.process.Review;
import logicole.common.datamodels.equipment.workflow.process.EReviewStatus;
import logicole.common.datamodels.equipment.workflow.process.WorkflowLevelProcessing;
import logicole.common.datamodels.equipment.workflow.process.WorkflowProcessing;
import logicole.common.datamodels.notification.EmailMessage;
import logicole.common.datamodels.user.UserProfile;
import logicole.common.general.configuration.ConfigurationManager;
import logicole.common.general.constants.StringConstants;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.exception.ValidationException;
import logicole.common.general.util.DateUtil;
import logicole.common.general.util.FileUtil;
import logicole.common.general.util.NumberUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.mail.MessagingException;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;

@ApplicationScoped
public class EquipmentRequestNotificationManager extends BaseManager {

    private static final String NER_AWAITING_EXPERT_REVIEW_TEMPLATE_FILE_NAME = "NERAwaitingExpertReview.html";
    private static final String NER_AWAITING_MGR_REVIEW_TEMPLATE_FILE_NAME = "NERAwaitingManagerReview.html";
    private static final String NER_STATUS_CHANGE_TEMPLATE_FILE_NAME = "NERStatusChange.html";
    private static final String NER_NEW_CUSTOMER_TEMPLATE_FILE_NAME = "NERNewCustomer.html";

    private static final String NER_AWAITING_REVIEW_SUBJECT = "LogiCole - Equipment Request: @ - Ready for Review";
    private static final String NER_STATUS_CHANGED_SUBJECT = "LogiCole - Equipment Request: @ - Status Changed";
    private static final String NER_REVIEW_RECALLED_SUBJECT = "LogiCole - Equipment Request: @ - Review Recalled";
    private static final String NER_CUSTOMER_CHANGED_SUBJECT = "LogiCole - Equipment Request: @ - Customer Deleted";

    private static final String TEMPLATE_REPLACE_TOKEN = "@";
    private static final String TEMPLATE_VAR_CURR_ORG = "@CURR_ORG";
    private static final String TEMPLATE_VAR_CUSTOMER = "@CUSTOMER";
    private static final String TEMPLATE_VAR_DESCRIPTION = "@DESCRIPTION";
    private static final String TEMPLATE_VAR_EXPERT = "@EXPERT";
    private static final String TEMPLATE_VAR_LC_URL = "@LC_URL";
    private static final String TEMPLATE_VAR_LEVEL = "@LEVEL";
    private static final String TEMPLATE_VAR_NOMENCLATURE = "@NOMENCLATURE";
    private static final String TEMPLATE_VAR_NUMBER = "@NUMBER";
    private static final String TEMPLATE_VAR_REVIEWING_ORG = "@REVIEWING_ORG";
    private static final String TEMPLATE_VAR_REVIEW_STATUS = "@REVIEW_STATUS";
    private static final String TEMPLATE_VAR_STATUS = "@STATUS";
    private static final String TEMPLATE_VAR_SUBMISSION_DATE = "@SUBMISSION_DATE";
    private static final String TEMPLATE_VAR_SUBMITTER = "@SUBMITTER";
    private static final String TEMPLATE_VAR_SUBMITTING_ORG = "@SUBMITTING_ORG";
    private static final String TEMPLATE_VAR_TITLE = "@TITLE";
    private static final String TEMPLATE_VAR_TOTAL = "@TOTAL";

    @Inject
    private ConfigurationManager configurationManager;
    @Inject
    private WorkflowBuilderHelper workflowBuilderHelper;
    @Inject
    FileUtil fileUtil;

    String appHost = null;

    String getAppHost() {
        if (null == appHost) {
            setAppHost(configurationManager.getAppBaseUrl());
        }
        return appHost;
    }

    void setAppHost(String appHost) {
        this.appHost = appHost;
    }

    //Sending emails separately in-case a user has a bad email, then only theirs will fail to send and it will not
    // impact everyone else.

    List<EmailMessage> buildMany(String emailTemplate, String subject, Map<String, UserProfile> profileHash) throws MessagingException {
        List<EmailMessage> messages = new ArrayList<>();

        for (Map.Entry<String, UserProfile> entry : profileHash.entrySet()) {
            EmailMessage message = new EmailMessage();
            UserProfile userProfile = entry.getValue();

            message.to.add(userProfile.email);
            message.subject = subject;
            String emailString = emailTemplate;
            emailString = emailString.replaceAll("@NAME", userProfile.firstName + " " + userProfile.lastName);

            message.subject = subject;
            message.body = emailString;

            messages.add(message);
        }

        return messages;
    }

    String getTemplate(String templateName) throws ApplicationException {
        String emailTemplate;
        try {
            emailTemplate = fileUtil.getClasspathFileString(templateName);
        } catch (IOException e) {
            throw new ApplicationException("Could not load " + templateName + " from class path", e);
        }
        return emailTemplate;
    }


    UserProfile getSubmitterProfile(EquipmentRequest ner) {
        UserProfile userProfile = new UserProfile();
        userProfile.email = ner.requestInformation.submitter.email;
        userProfile.firstName = ner.requestInformation.submitter.firstName;
        userProfile.lastName = ner.requestInformation.submitter.lastName;
        return userProfile;
    }

    String getEquipDescription(EquipmentRequest nerDO) {
        String description = "";
        if (!StringUtil.isEmptyOrNull(nerDO.requestInformation.equipment.description)) {
            description = "<li>New Equipment Description: <b>" + nerDO.requestInformation.equipment.description + "</b></li>";
        }
        return description;
    }

    String getNomenclature(EquipmentRequest nerDO) {
        String name = "";
        if (!StringUtil.isEmptyOrNull(nerDO.requestInformation.equipment.nomenclature)) {
            name = "<li>Nomenclature: <b>" + nerDO.requestInformation.equipment.nomenclature + "</b></li>";
        }
        return name;
    }

    String getTotalCost(EquipmentRequest nerDO) {
        String totalStr = "$0.00";
        if (null != nerDO.totalRequisitionCost) {
            totalStr = NumberUtil.formatFloatToCurrency(nerDO.totalRequisitionCost);
            totalStr = Matcher.quoteReplacement(totalStr);  // Escapes $ needed for string replace
        }
        return totalStr;
    }

    List<EmailMessage> notifySubmitter(WorkflowBuilder workflowBuilder, String newStatus) throws ApplicationException {
        HashMap<String, UserProfile> submitterProfileHash = new HashMap<>();
        UserProfile userProfile = getSubmitterProfile(workflowBuilder.request);
        submitterProfileHash.put(userProfile.email, userProfile);
        List<EmailMessage> messages = null;
        try {
            messages = notifyOfStatusChange(submitterProfileHash, workflowBuilder.request, workflowBuilder.wfProcessing, newStatus);
            workflowBuilder.request.notificationStatus = StringConstants.OK;

        } catch (MessagingException | ValidationException e) {
            this.logger.error(StringConstants.UNABLE_TO_SEND_EMAIL);
            workflowBuilder.request.notificationStatus = StringConstants.FAILED;
        }
        return messages;
    }

    List<EmailMessage> notifyManagerOfChange(EquipmentRequest ner, Map<String, UserProfile> profileHash) throws MessagingException, ValidationException, ApplicationException {
        String emailTemplate = getTemplate(NER_NEW_CUSTOMER_TEMPLATE_FILE_NAME);

        emailTemplate = emailTemplate.replaceFirst(TEMPLATE_VAR_TITLE, ner.requestInformation.requestTitle);
        emailTemplate = emailTemplate.replaceFirst(TEMPLATE_VAR_NUMBER, ner.requestInformation.requestNumber);
        emailTemplate = emailTemplate.replaceFirst(TEMPLATE_VAR_SUBMITTER, ner.requestInformation.submitter.firstName + " " + ner.requestInformation.submitter.lastName);
        emailTemplate = emailTemplate.replaceFirst(TEMPLATE_VAR_SUBMITTING_ORG, ner.requestInformation.submitter.nodeRef.name);
        emailTemplate = emailTemplate.replaceFirst(TEMPLATE_VAR_SUBMISSION_DATE, DateUtil.getFriendlyDateTimeString(ner.getModifiedDate()));
        emailTemplate = emailTemplate.replaceFirst(TEMPLATE_VAR_LC_URL, getAppHost());

        String subject = NER_CUSTOMER_CHANGED_SUBJECT.replaceFirst(TEMPLATE_REPLACE_TOKEN, ner.requestInformation.requestTitle);

        return buildMany(emailTemplate, subject, profileHash);
    }

    List<EmailMessage> notifyOfStatusChange(Map<String, UserProfile> profileHash, EquipmentRequest ner, WorkflowProcessing workflowProcessing, String newStatus) throws MessagingException, ApplicationException {

        String name = getNomenclature(ner);
        String description = getEquipDescription(ner);
        String total = getTotalCost(ner);

        String emailTemplate = getTemplate(NER_STATUS_CHANGE_TEMPLATE_FILE_NAME);

        emailTemplate = emailTemplate.replaceFirst(TEMPLATE_VAR_TITLE, ner.requestInformation.requestTitle);
        emailTemplate = emailTemplate.replaceFirst(TEMPLATE_VAR_NUMBER, ner.requestInformation.requestNumber);
        emailTemplate = emailTemplate.replaceFirst(TEMPLATE_VAR_STATUS, newStatus);
        emailTemplate = emailTemplate.replaceFirst(TEMPLATE_VAR_CURR_ORG, workflowProcessing.currentNodeRef.name);
        WorkflowLevelProcessing workflowLevelProcessing = workflowBuilderHelper.getLevel(workflowProcessing);
        emailTemplate = emailTemplate.replaceFirst(TEMPLATE_VAR_LEVEL, workflowLevelProcessing.levelName);
        emailTemplate = emailTemplate.replaceFirst(TEMPLATE_VAR_SUBMITTER, ner.requestInformation.submitter.firstName + " " + ner.requestInformation.submitter.lastName);
        emailTemplate = emailTemplate.replaceFirst(TEMPLATE_VAR_SUBMITTING_ORG, ner.requestInformation.submitter.nodeRef.name);
        emailTemplate = emailTemplate.replaceFirst(TEMPLATE_VAR_CUSTOMER, ner.requestInformation.customer == null ? "" : ner.requestInformation.customer.customerName);
        emailTemplate = emailTemplate.replaceFirst(TEMPLATE_VAR_SUBMISSION_DATE, DateUtil.getFriendlyDateTimeString(workflowProcessing.submissionDate));
        emailTemplate = emailTemplate.replaceFirst(TEMPLATE_VAR_NOMENCLATURE, name);
        emailTemplate = emailTemplate.replaceFirst(TEMPLATE_VAR_DESCRIPTION, description);
        emailTemplate = emailTemplate.replaceFirst(TEMPLATE_VAR_TOTAL, total);
        emailTemplate = emailTemplate.replaceFirst(TEMPLATE_VAR_LC_URL, getAppHost());

        String subject = NER_STATUS_CHANGED_SUBJECT.replaceFirst(TEMPLATE_REPLACE_TOKEN, ner.requestInformation.requestTitle);

        return buildMany(emailTemplate, subject, profileHash);
    }

    List<EmailMessage> notifyAwaitingManagerReview(Map<String, UserProfile> profileHash, EquipmentRequest nerDO, WorkflowProcessing workflowProcessing) throws MessagingException, ApplicationException {

        String name = getNomenclature(nerDO);
        String description = getEquipDescription(nerDO);
        String total = getTotalCost(nerDO);

        String emailTemplate = getTemplate(NER_AWAITING_MGR_REVIEW_TEMPLATE_FILE_NAME);
        emailTemplate = emailTemplate.replaceFirst(TEMPLATE_VAR_TITLE, nerDO.requestInformation.requestTitle);
        emailTemplate = emailTemplate.replaceFirst(TEMPLATE_VAR_NUMBER, nerDO.requestInformation.requestNumber);
        emailTemplate = emailTemplate.replaceFirst(TEMPLATE_VAR_REVIEWING_ORG, workflowProcessing.currentNodeRef.name);
        WorkflowLevelProcessing workflowLevelProcessing = workflowBuilderHelper.getLevel(workflowProcessing);
        emailTemplate = emailTemplate.replaceFirst(TEMPLATE_VAR_LEVEL, workflowLevelProcessing.levelName);
        emailTemplate = emailTemplate.replaceFirst(TEMPLATE_VAR_SUBMITTER, nerDO.requestInformation.submitter.firstName + " " + nerDO.requestInformation.submitter.lastName);
        emailTemplate = emailTemplate.replaceFirst(TEMPLATE_VAR_SUBMITTING_ORG, nerDO.requestInformation.submitter.nodeRef.name);
        emailTemplate = emailTemplate.replaceFirst(TEMPLATE_VAR_CUSTOMER, nerDO.requestInformation.customer == null ? "" : nerDO.requestInformation.customer.customerName);
        emailTemplate = emailTemplate.replaceFirst(TEMPLATE_VAR_SUBMISSION_DATE, DateUtil.getFriendlyDateTimeString(workflowProcessing.submissionDate));
        emailTemplate = emailTemplate.replaceFirst(TEMPLATE_VAR_NOMENCLATURE, name);
        emailTemplate = emailTemplate.replaceFirst(TEMPLATE_VAR_DESCRIPTION, description);
        emailTemplate = emailTemplate.replaceFirst(TEMPLATE_VAR_TOTAL, total);
        emailTemplate = emailTemplate.replaceFirst(TEMPLATE_VAR_LC_URL, getAppHost());

        String subject = NER_AWAITING_REVIEW_SUBJECT.replaceFirst(TEMPLATE_REPLACE_TOKEN, nerDO.requestInformation.requestTitle);

        return buildMany(emailTemplate, subject, profileHash);
    }


    List<EmailMessage> notifyAwaitingExpertReview(Review review, Map<String, UserProfile> profileHash, EquipmentRequest ner, WorkflowProcessing workflowProcessing, String displayName, String reviewStatus) throws ApplicationException, MessagingException  {

        String name = getNomenclature(ner);
        String description = getEquipDescription(ner);
        String total = getTotalCost(ner);

        String emailTemplate = getTemplate(NER_AWAITING_EXPERT_REVIEW_TEMPLATE_FILE_NAME);
        emailTemplate = emailTemplate.replaceFirst(TEMPLATE_VAR_TITLE, ner.requestInformation.requestTitle);
        emailTemplate = emailTemplate.replaceFirst(TEMPLATE_VAR_NUMBER, ner.requestInformation.requestNumber);
        emailTemplate = emailTemplate.replaceFirst(TEMPLATE_VAR_REVIEW_STATUS, reviewStatus);
        emailTemplate = emailTemplate.replaceFirst(TEMPLATE_VAR_EXPERT, displayName);
        emailTemplate = emailTemplate.replaceFirst(TEMPLATE_VAR_REVIEWING_ORG, workflowProcessing.currentNodeRef.name);
        WorkflowLevelProcessing workflowLevelProcessing = workflowBuilderHelper.getLevel(workflowProcessing);
        emailTemplate = emailTemplate.replaceFirst(TEMPLATE_VAR_LEVEL, workflowLevelProcessing.levelName);
        emailTemplate = emailTemplate.replaceFirst(TEMPLATE_VAR_SUBMITTER, ner.requestInformation.submitter.firstName + " " + ner.requestInformation.submitter.lastName);
        emailTemplate = emailTemplate.replaceFirst(TEMPLATE_VAR_SUBMITTING_ORG, ner.requestInformation.submitter.nodeRef.name);
        emailTemplate = emailTemplate.replaceFirst(TEMPLATE_VAR_SUBMISSION_DATE, DateUtil.getFriendlyDateTimeString(workflowProcessing.submissionDate));
        emailTemplate = emailTemplate.replaceFirst(TEMPLATE_VAR_CUSTOMER, ner.requestInformation.customer == null ? "" : ner.requestInformation.customer.customerName);
        emailTemplate = emailTemplate.replaceFirst(TEMPLATE_VAR_NOMENCLATURE, name);
        emailTemplate = emailTemplate.replaceFirst(TEMPLATE_VAR_DESCRIPTION, description);
        emailTemplate = emailTemplate.replaceFirst(TEMPLATE_VAR_TOTAL, total);
        emailTemplate = emailTemplate.replaceFirst(TEMPLATE_VAR_LC_URL, getAppHost());

        String subject = NER_AWAITING_REVIEW_SUBJECT.replaceFirst(TEMPLATE_REPLACE_TOKEN, ner.requestInformation.requestTitle);
        if (reviewStatus.contains(EReviewStatus.RECALLED.toString().toLowerCase())) {
            subject = NER_REVIEW_RECALLED_SUBJECT.replaceFirst(TEMPLATE_REPLACE_TOKEN, ner.requestInformation.requestTitle);
        }

        return buildMany(emailTemplate, subject, profileHash);
    }
}
