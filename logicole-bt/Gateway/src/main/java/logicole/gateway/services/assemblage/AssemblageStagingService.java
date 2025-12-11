package logicole.gateway.services.assemblage;

import logicole.apis.assemblage.IAssemblageStagingMicroserviceApi;
import logicole.common.datamodels.assemblage.AuthoritativeAssemblage;
import logicole.common.datamodels.assemblage.AuthoritativeAssemblageInfo;
import logicole.common.datamodels.assemblage.AuthoritativeAssemblageProduct;
import logicole.common.datamodels.assemblage.CriticalRef;
import logicole.common.datamodels.assemblage.EWorkflowActionName;
import logicole.common.datamodels.assemblage.MoveStageAuthoritativeAssemblageResponse;
import logicole.common.datamodels.assemblage.postgres.NsnProductDetail;
import logicole.common.datamodels.assemblage.postgres.PostGresProduct;
import logicole.common.datamodels.general.search.SearchCriterion;
import logicole.common.datamodels.notification.ENotificationType;
import logicole.common.datamodels.system.ApplicationNotificationWrapper;
import logicole.common.datamodels.user.CurrentUser;
import logicole.common.datamodels.user.RoleRef;
import logicole.common.datamodels.user.UserProfile;
import logicole.common.datamodels.workflow.WorkflowStepSummary;
import logicole.common.datamodels.general.search.ESearchEngine;
import logicole.common.datamodels.general.search.SearchInput;
import logicole.common.datamodels.general.search.SearchResult;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.util.DateUtil;
import logicole.common.general.util.EDateTimeFormat;
import logicole.common.general.util.string.StringUtil;
import logicole.gateway.common.BaseGatewayService;
import logicole.gateway.services.assemblage.workflow.WorkflowService;
import logicole.gateway.services.organization.OrganizationService;
import logicole.gateway.services.system.NotificationService;
import logicole.gateway.services.user.UserService;
import logicole.gateway.services.system.SystemService;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;
import javax.validation.constraints.NotNull;

@ApplicationScoped
public class AssemblageStagingService extends BaseGatewayService<IAssemblageStagingMicroserviceApi> {
    private static final String ELASTIC_MESSAGE = "Elastic search is not supported now";
    @Inject
    private WorkflowService workflowService;
    @Inject
    SystemService systemService;
    private static final String AUTHORITATIVE_SOURCE_CODE_LC = "LC";
    @Inject
    NotificationService notificationService;
    @Inject
    private OrganizationService organizationService;
    @Inject
    private UserService userService;
    @Inject
    private AssemblageService assemblageService;
    @Inject
    private DateUtil dateUtil;
    @Inject
    private PostGresService postGresService;

    public AssemblageStagingService() {
        super("AssemblageStaging");
    }

    private static final String SET_APPROVER_ROLE_ID = "60a7ccc199ad142590f8ece7";
    private static final String SET_BUILDER_ROLE_ID = "60a6b67eb3cddf224ca645d6";

    private static final String UNMANAGED_PATH = "unmanagedPath";
    private static final String JMAR_UPLOAD_RELATIVE_PATH = "jmarUploadRelativePath";

    public CurrentUser getCurrentUser() {
        return currentUserBT.getCurrentUser();
    }

    public AuthoritativeAssemblage create(AuthoritativeAssemblage authoritativeAssemblage) {
        workflowService.create(authoritativeAssemblage);
        return authoritativeAssemblage;
    }

    public AuthoritativeAssemblage edit(AuthoritativeAssemblage authoritativeAssemblage) {
        workflowService.edit(authoritativeAssemblage);
        return authoritativeAssemblage;
    }

    public AuthoritativeAssemblage sendForApproval(AuthoritativeAssemblage authoritativeAssemblage) {
        if (authoritativeAssemblage.rejectComments.length() > 0) {
            authoritativeAssemblage.rejectComments = "";
            microservice.removeRejectComments(authoritativeAssemblage);
        }

        workflowService.sendForApproval(authoritativeAssemblage);

        sendAssemblageStagingNotification(authoritativeAssemblage, EWorkflowActionName.SENT_FOR_APPROVAL.displayText);

        return authoritativeAssemblage;
    }

    public AuthoritativeAssemblage recall(AuthoritativeAssemblage authoritativeAssemblage) {
        return workflowService.recall(authoritativeAssemblage);
    }

    public AuthoritativeAssemblage approve(AuthoritativeAssemblage authoritativeAssemblage) {
        workflowService.approve(authoritativeAssemblage);
        sendAssemblageStagingNotification(authoritativeAssemblage, EWorkflowActionName.APPROVED.displayText);

        return authoritativeAssemblage;
    }

    public AuthoritativeAssemblage reject(AuthoritativeAssemblage authoritativeAssemblage) {
        microservice.addRejectComments(authoritativeAssemblage);

        workflowService.reject(authoritativeAssemblage);

        sendAssemblageStagingNotification(authoritativeAssemblage, EWorkflowActionName.REJECTED.displayText);


        return authoritativeAssemblage;
    }

    public AuthoritativeAssemblage publish(AuthoritativeAssemblage authoritativeAssemblage) {
        return workflowService.published(authoritativeAssemblage);
    }

    public List<WorkflowStepSummary> buildWorkflowStepSummary(AuthoritativeAssemblage authoritativeAssemblage) {
        List<WorkflowStepSummary> workflowStepSummaryList = new ArrayList<>();
        if (authoritativeAssemblage.workflowState != null && authoritativeAssemblage.workflowState.workflowDefinitionRef != null) {
            workflowStepSummaryList = workflowService.buildWorkflowStepSummary(authoritativeAssemblage);
        }
        return workflowStepSummaryList;
    }

    public AuthoritativeAssemblage saveAuthoritativeAssemblageToStage(@NotNull AuthoritativeAssemblageInfo authoritativeAssemblageInfo) {
        AuthoritativeAssemblage insertedAuthoritativeAssemblage;
        AuthoritativeAssemblage authoritativeAssemblage = authoritativeAssemblageInfo.authoritativeAssemblage;
        if (authoritativeAssemblage.getId() == null) {
            if (authoritativeAssemblage.managedByNodeRef == null || StringUtil.isEmptyOrNull(authoritativeAssemblage.managedByNodeRef.id)) {
                authoritativeAssemblage.managedByNodeRef = currentUserBT.getCurrentUser().profile.currentNodeRef;
            }
            authoritativeAssemblage.authoritativeSourceRef = systemService.getAuthoritativeSourceRefByCode(AUTHORITATIVE_SOURCE_CODE_LC);
            authoritativeAssemblage.createdBy = currentUserBT.getCurrentUser().profile.getFullName();
            insertedAuthoritativeAssemblage = microservice.addAuthoritativeAssemblageToStage(authoritativeAssemblage);
        } else {
            insertedAuthoritativeAssemblage = microservice.updateAuthoritativeAssemblageToStage(authoritativeAssemblage);
            microservice.deleteAuthoritativeAssemblageStagingItems(authoritativeAssemblage.getId());
        }
        if (!authoritativeAssemblageInfo.items.isEmpty()) {
            List<AuthoritativeAssemblageProduct> products = authoritativeAssemblageInfo.items;
            products.forEach(p -> p.authoritativeAssemblageRef.id = insertedAuthoritativeAssemblage.getId());
            microservice.addAuthoritativeAssemblageProductsToStage(products);
        }
        return insertedAuthoritativeAssemblage;
    }

    public List<AuthoritativeAssemblageProduct> getAuthoritativeAssemblageProductsInStageByIdIn(String id) {
        return microservice.getAuthoritativeAssemblageProductsInStageByIdIn(id);
    }

    public SearchResult<AuthoritativeAssemblage> getAuthoritativeAssemblageStagingSearchResults(SearchInput searchInput) {
        if (ESearchEngine.ELASTIC.equals(microservice.getAuthoritativeAssemblageStagingSearchEngine())) {
            throw new ApplicationException(ELASTIC_MESSAGE);
        } else {
            boolean hasBuilderRole = false;
            String associatedOrganization = "";
            CurrentUser currentUser = this.currentUserBT.getCurrentUser();

            for (RoleRef roleRef : currentUser.profile.roleRefs) {
                if (roleRef.getId().equals(SET_BUILDER_ROLE_ID)) {
                    hasBuilderRole = true;
                    break;
                }
            }

            if(!hasBuilderRole)
            {
                String milServiceId = organizationService.getOrganization(currentUser.profile.currentNodeRef.id).milServiceId;
                associatedOrganization = "AF".equals(milServiceId) ? "DF" : milServiceId;

                SearchCriterion filterForAssociatedOrganization = new SearchCriterion();
                filterForAssociatedOrganization.propName = "associatedOrganization";
                filterForAssociatedOrganization.propValues = new String[]{associatedOrganization};
                searchInput.searchCriteria.add(filterForAssociatedOrganization);
            }

            return microservice.getAuthoritativeAssemblageStagingSearchResults(searchInput);
        }
    }

    public MoveStageAuthoritativeAssemblageResponse moveStagingAuthoritativeAssemblagesToProduction(List<String> idList) {
        MoveStageAuthoritativeAssemblageResponse response = new MoveStageAuthoritativeAssemblageResponse();
        idList.forEach(id -> {
            AuthoritativeAssemblage authoritativeAssemblage = microservice.findStageAuthoritativeAssemblageById(id);
            if (authoritativeAssemblage != null) {
                microservice.publishAuthoritativeAssemblageToProduction(authoritativeAssemblage);
                markAuthoritativeAssemblageAsPublished(authoritativeAssemblage);
                markOutOfDateInstances(authoritativeAssemblage);
                response.idsThatWereMoved.add(id);
            } else {
                response.idsThatWereNotMoved.add(id);
            }
        });
        return response;
    }

    public MoveStageAuthoritativeAssemblageResponse moveApprovedStagingAuthoritativeAssemblagesToProduction() {
        MoveStageAuthoritativeAssemblageResponse response = microservice.moveApprovedStagingAuthoritativeAssemblagesToProduction();
        response.idsThatWereMoved.forEach(id -> {
            AuthoritativeAssemblage authoritativeAssemblage = microservice.findStageAuthoritativeAssemblageById(id);
            if (authoritativeAssemblage != null) {
                markAuthoritativeAssemblageAsPublished(authoritativeAssemblage);
                markOutOfDateInstances(authoritativeAssemblage);
            }
        });
        return response;
    }

    protected void markAuthoritativeAssemblageAsPublished(AuthoritativeAssemblage authoritativeAssemblage) {
        authoritativeAssemblage.publishedDate = new Date();
        publish(authoritativeAssemblage);
    }

    protected void markOutOfDateInstances(AuthoritativeAssemblage authoritativeAssemblage) {
        microservice.markOutOfDateInstances(authoritativeAssemblage);
    }

    private void sendAssemblageStagingNotification(AuthoritativeAssemblage authoritativeAssemblage, String action) {
        List<UserProfile> usersToNotify  = getUsersToNotify(authoritativeAssemblage, action);
        UserProfile currentProfile = currentUserBT.getCurrentUser().profile;

        Map<String, String> notificationData = new HashMap<>();
        notificationData.put("@USER_NAME", currentUserBT.getCurrentUser().getRef().fullName);
        notificationData.put("@UPDATED_DATE", DateUtil.getFriendlyDateString(new Date()));
        notificationData.put("@IDENTIFIER", authoritativeAssemblage.identifier);
        notificationData.put("@INCREMENT", authoritativeAssemblage.increment);
        notificationData.put("@SUB_ASSEMBLAGE", authoritativeAssemblage.subAssemblage);

        notificationData.put("@ACTION", action);
        notificationData.put("@STATUS", authoritativeAssemblage.workflowState.currentStep.name);
        notificationData.put("@REASON", (authoritativeAssemblage.rejectComments != null
                && !StringUtil.isBlankOrNull(authoritativeAssemblage.rejectComments)) ? authoritativeAssemblage.rejectComments : "");
        sendNotification(usersToNotify, currentProfile, ENotificationType.ASSEMBLAGE_STAGING_WORKFLOW, notificationData);
    }

    private List<UserProfile> getUsersToNotify(AuthoritativeAssemblage authoritativeAssemblage, String action)
    {
        List<UserProfile> usersToNotify = new ArrayList<>();

        if(action.equals(EWorkflowActionName.SENT_FOR_APPROVAL.displayText))
        {
            String associatedOrganizationCode = "DF".equals(authoritativeAssemblage.associatedOrganization) ? "AF" : authoritativeAssemblage.associatedOrganization;

            List<String> organizationId = organizationService.getOrganizationIdsByMilServiceIdAndType(associatedOrganizationCode, "Service");

            if(!organizationId.isEmpty())
            {
                usersToNotify = userService.getUsersAtNodeWithRole(organizationId.get(0), SET_APPROVER_ROLE_ID);
            }
        }
        else
        {
            String builderId = authoritativeAssemblage.workflowState.workflowStepHistories.get(0).currentUserBtRef.id;
            UserProfile builderProfile = userService.getUserProfileById(builderId);
            usersToNotify.add(builderProfile);
        }

        return usersToNotify;
    }

    private void sendNotification(List<UserProfile> usersToNotify, UserProfile submitter, ENotificationType nType,
                                  Map<String, String> notificationData) {
        ApplicationNotificationWrapper wrapper = new ApplicationNotificationWrapper();
        wrapper.usersToNotify.addAll(usersToNotify);
        wrapper.notificationType = nType;
        wrapper.messageData = notificationData;
        wrapper.submitterProfile = submitter;
        wrapper.emailAddresses = notificationService.findEmailAddressesToNotify(usersToNotify);
        wrapper = microservice.getAssemblageStagingNotifications(wrapper);
        notificationService.sendEmail(wrapper.emailMessage);
    }

    public List<AuthoritativeAssemblage> getAuthoritativeAssemblagesByKeyFields(List<String> idList) {
        List<AuthoritativeAssemblage> assemblagesToSearchFor;
        List<AuthoritativeAssemblage> selectedAssemblages = new ArrayList<>();


        if(!idList.isEmpty())
        {
            idList.forEach(id -> {
                AuthoritativeAssemblage authoritativeAssemblage = microservice.findStageAuthoritativeAssemblageById(id);
                if (authoritativeAssemblage != null) {
                    selectedAssemblages.add(authoritativeAssemblage);
                }
            });

            assemblagesToSearchFor = selectedAssemblages;
        }
        else
        {
            assemblagesToSearchFor = microservice.getApprovedAuthoritativeAssemblagesInStage();
        }


        return assemblageService.getAuthoritativeAssemblagesByKeyFields(assemblagesToSearchFor);
    }

    public byte[] buildJmarFiles(@NotNull List<String> idsThatWereMoved) throws IOException {

        String dateTime = dateUtil.getDateTimeStampForFilename();

        StringBuilder authoritativeAssemblageFile = new StringBuilder(addAuthoritativeAssemblageHeader());
        StringBuilder authoritativeAssemblageProductsFile = new StringBuilder(addAuthoritativeAssemblageProductsHeader());

        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        ZipOutputStream exportZipOut = new ZipOutputStream(bos);

        idsThatWereMoved.forEach(id -> {

            AuthoritativeAssemblage authoritativeAssemblage = microservice.findStageAuthoritativeAssemblageById(id);

            if (authoritativeAssemblage != null) {

                List<AuthoritativeAssemblageProduct> products = microservice.getAuthoritativeAssemblageProductsInStageByIdIn(authoritativeAssemblage.getId());

                authoritativeAssemblageFile.append(buildAuthoritativeAssemblage(authoritativeAssemblage, products.size()).toUpperCase());
                authoritativeAssemblageProductsFile.append(buildAuthoritativeAssemblageProducts(authoritativeAssemblage, products).toUpperCase());
            }
        });

        addFileToZip(exportZipOut, "RMA_ASSEMBLAGE_" + dateTime + ".txt", authoritativeAssemblageFile);
        addFileToZip(exportZipOut, "RMA_ASSEMBLAGE_COMPONENT_" + dateTime + ".txt", authoritativeAssemblageProductsFile);

        exportZipOut.close();

        byte[] jmarFiles = bos.toByteArray();
        writeToJmarShare(jmarFiles);

        return jmarFiles;
    }

    protected void writeToJmarShare(byte[] fileContents) {
        String unmanagedPath = microservice.getAssemblageConfigurationValue(UNMANAGED_PATH);
        String jmarUploadRelativePath = microservice.getAssemblageConfigurationValue(JMAR_UPLOAD_RELATIVE_PATH);
        String outputFileDir = unmanagedPath + jmarUploadRelativePath;

        String dateTimeStampForFileName = StringUtil.stripNonAlphaNumericCharacters(EDateTimeFormat.FRIENDLY.format(new Date()));

        String uploadedFileName = outputFileDir + "logicoleJmar_"+ dateTimeStampForFileName + ".zip";

        try (OutputStream fileOutput = new FileOutputStream(new File(uploadedFileName))) {
            fileOutput.write(fileContents);
            fileOutput.flush();
        } catch (IOException e) {
            logger.error(e.getMessage());
        }
    }


    private String addAuthoritativeAssemblageHeader() {
        return "ASSM_ID|BRANCH_OF_SVC_CD|ASSM_STD_DESC|STATUS_DT|ITEM_ID|TOTAL_COMP_CNT|BOM_USAGE_CD|PLATEFORM_TYPE_CD|PLATEFORM_DESCRIPTION_TX|" +
               "TYCOM_TYPE_CD|ASSEMBLAGE_UTC|ASSM_CAPABILITY_TX|STATUS_CD|LEVEL_OF_CARE\n";
    }

    private String addAuthoritativeAssemblageProductsHeader() {
        return "ASSM_ID|BRANCH_OF_SVC_CD|ITEM_ID|SHORT_ITEM_DESC|UOP|UOP_PRICE|ALLOW_QTY|DEFERRED_CD|CRITICAL_CD|ACQ_ADV_CD|SECTION|ASSM_ID_SUBUA|" +
               "ACCT_REQ_CD|TYPE_ITEM_CD|CAT_CD|FUNCTIONAL_IDENTIFIER_CD|SUB_CLASS_CD|CRITICAL_QTY\n";
    }

    private String buildAuthoritativeAssemblage(AuthoritativeAssemblage authoritativeAssemblage, int itemCount) {

        return authoritativeAssemblage.identifier + "|" +
                getBranchOfServiceCode(authoritativeAssemblage.associatedOrganization) + "|" +
                authoritativeAssemblage.description + "|" +
                formatDate(authoritativeAssemblage.publishedDate) + "||" +
                itemCount + "|||||" +
                authoritativeAssemblage.unitTypeCode + "|" +
                authoritativeAssemblage.roleOfCare + "|" +
                authoritativeAssemblage.status + "|" +
                authoritativeAssemblage.levelOfCare + "\n";
    }

    private String buildAuthoritativeAssemblageProducts(AuthoritativeAssemblage authoritativeAssemblage, List<AuthoritativeAssemblageProduct> products) {

        String criticalCode;

        StringBuilder fileContents = new StringBuilder();

        PostGresProduct postGresProduct;

        if (!products.isEmpty()) {

            for (AuthoritativeAssemblageProduct product : products) {

                criticalCode = getCriticalCode(product.criticalRef);
                postGresProduct = postGresService.getProductData(product.productIdentifier);

                fileContents
                    .append(authoritativeAssemblage.identifier).append("|")
                    .append(authoritativeAssemblage.associatedOrganization).append("|")
                    .append(product.productIdentifier).append("|")
                    .append(postGresProduct.itemShortNomenclatureTx).append("|")
                    .append(postGresProduct.packCd).append("|")
                    .append(postGresProduct.packPriceAmt).append("|")
                    .append(product.allowanceQuantity).append("||")
                    .append(criticalCode).append("|")
                    .append(postGresProduct.acqAdvCd).append("||")
                    .append(authoritativeAssemblage.subAssemblage).append("||||||")
                    .append(StringUtil.replaceNullWithEmptyString(product.criticalQuantity)).append("\n");
            }
        }

        return fileContents.toString();
    }

    private String formatDate(Date dateToFormat) {
        String formattedDate;
        try {
            formattedDate = DateUtil.convertStrToDateyyyyMMdd(dateToFormat.toString()).toString();
            if (formattedDate == null) {
                formattedDate = "";
            }
        }
        catch (ParseException parseException) {
            formattedDate = "";
            logger.info("Failed to parse Published Date: " + parseException.getMessage());
        }
        catch (Exception e) {
            formattedDate = "";
            logger.info("Exception occurred. If due to null, Published Date is set to empty string: " + e.getMessage());
        }
        return formattedDate;
    }

    private String getCriticalCode(CriticalRef criticalRef) {

        String criticalCode = "";

        if (criticalRef != null && criticalRef.criticalCode != null) {
            criticalCode = criticalRef.criticalCode;
        }

        return criticalCode;
    }

    private String getBranchOfServiceCode(String associatedOrganization) {
        if ("DF".equalsIgnoreCase(associatedOrganization)) {
            return "AF";
        } else if("DA".equalsIgnoreCase(associatedOrganization)) {
            return "AR";
        } else if("DN".equalsIgnoreCase(associatedOrganization)) {
            return "NV";
        } else {
            return associatedOrganization;
        }
    }

    private void addFileToZip(ZipOutputStream exportZipOut, String fileName, StringBuilder fileToAdd) {

        try {
            if (fileToAdd != null && fileToAdd.length() > 0) {
                ZipEntry zipEntry = new ZipEntry(fileName);
                exportZipOut.putNextEntry(zipEntry);
                exportZipOut.write(fileToAdd.toString().getBytes(), 0, fileToAdd.toString().getBytes().length);
                exportZipOut.closeEntry();
            }
        } catch (IOException e) {
            logger.info("Failed to add file '" + fileName + "' to zip." + e.getMessage(), e);
        }
    }

    public SearchResult<NsnProductDetail> getAssemblageProductSearchItems(String nsn) {
        return postGresService.getAssemblageProductData(nsn);
    }
}
