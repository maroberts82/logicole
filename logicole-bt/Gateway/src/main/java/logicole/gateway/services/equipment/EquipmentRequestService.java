package logicole.gateway.services.equipment;


import logicole.apis.equipment.IEquipmentRequestMicroserviceApi;
import logicole.common.datamodels.Attachment;
import logicole.common.datamodels.asset.classification.Consultant;
import logicole.common.datamodels.asset.classification.Modality;
import logicole.common.datamodels.asset.classification.Nomenclature;
import logicole.common.datamodels.asset.lookup.MilitaryStandard1691;
import logicole.common.datamodels.asset.management.EAssetType;
import logicole.common.datamodels.asset.minimumessentialcharacteristics.MinimumEssentialCharacteristics;
import logicole.common.datamodels.asset.minimumessentialcharacteristics.MinimumEssentialCharacteristicsRef;
import logicole.common.datamodels.equipment.record.EquipmentRecord;
import logicole.common.datamodels.equipment.request.*;
import logicole.common.datamodels.equipment.workflow.WorkflowBuilder;
import logicole.common.datamodels.equipment.workflow.definition.CustomCriteria;
import logicole.common.datamodels.equipment.workflow.definition.LevelDefinitionReview;
import logicole.common.datamodels.equipment.workflow.definition.WorkflowDefinition;
import logicole.common.datamodels.equipment.workflow.definition.WorkflowDefinitionRef;
import logicole.common.datamodels.equipment.workflow.definition.WorkflowLevelDefinition;
import logicole.common.datamodels.equipment.workflow.process.*;
import logicole.common.datamodels.equipment.workflow.state.StateRule;
import logicole.common.datamodels.filemanager.FileManager;
import logicole.common.datamodels.notification.EmailMessage;
import logicole.common.datamodels.organization.Organization;
import logicole.common.datamodels.organization.OrganizationConstants;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.product.SiteCatalogRecord;
import logicole.common.datamodels.ref.DataReferenceUpdate;
import logicole.common.datamodels.system.InitializationRoutineRef;
import logicole.common.datamodels.system.InitializationRoutineResult;
import logicole.common.datamodels.user.CurrentUser;
import logicole.common.datamodels.user.RoleRef;
import logicole.common.datamodels.user.UserProfile;
import logicole.common.general.constants.StringConstants;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.exception.FatalProcessingException;
import logicole.common.general.exception.ObjectNotFoundException;
import logicole.common.general.exception.ValidationException;
import logicole.common.general.util.JSONUtil;
import logicole.common.general.util.ListUtil;
import logicole.common.general.util.ObjectMapper;
import logicole.common.general.util.string.StringUtil;
import logicole.gateway.common.BaseGatewayService;
import logicole.gateway.services.asset.AssetClassificationService;
import logicole.gateway.services.asset.AssetLookupService;
import logicole.gateway.services.asset.MinimumEssentialCharacteristicsService;
import logicole.gateway.services.equipment.EquipmentRequestWorkflow.ECompletionOptions;
import logicole.gateway.services.equipment.EquipmentRequestWorkflow.RequestCompletionLogic;
import logicole.gateway.services.equipment.EquipmentRequestWorkflow.StateRuleValidator;
import logicole.gateway.services.equipment.EquipmentRequestWorkflow.WorkflowBuilderFactory;
import logicole.gateway.services.filemanager.FileManagerAdminService;
import logicole.gateway.services.organization.OrganizationService;
import logicole.gateway.services.product.ProductService;
import logicole.gateway.services.system.NotificationService;
import logicole.gateway.services.user.UserService;
import org.apache.commons.lang3.BooleanUtils;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.mail.MessagingException;
import javax.validation.constraints.NotNull;
import javax.ws.rs.QueryParam;
import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;


@ApplicationScoped
public class EquipmentRequestService extends BaseGatewayService<IEquipmentRequestMicroserviceApi> {

    private static final String LEVEL_MANAGE = "Manage";
    private static final String ERROR_MSG_REQUEST_DELETED = "The request has been removed.";
    private static final String ERROR_MSG_REQUEST_UPDATED = "The request has been updated, click refresh to view the latest updates.";
    private static final String MODALITY_CONSULTANT_ROLE_ID = "618d3b20fdd89641c5b89ceb";
    @Inject
    FileManagerAdminService fileManagerAdminService;
    @Inject
    NotificationService notificationService;
    @Inject
    OrganizationService organizationService;
    @Inject
    MinimumEssentialCharacteristicsService minimumEssentialCharacteristicsService;
    @Inject
    ProductService productService;
    @Inject
    UserService userService;
    @Inject
    AssetLookupService assetLookupService;
    @Inject
    private ObjectMapper objectMapper;
    @Inject
    private WorkflowBuilderFactory workflowBuilderFactory;
    @Inject
    private RequestCompletionLogic requestCompletionLogic;
    @Inject
    private StateRuleValidator stateRuleValidator;
    @Inject
    private AssetClassificationService assetClassificationService;
    @Inject
    JSONUtil jsonUtil;


    private Integer maxUploadSize;
    private List<Device> devices = new ArrayList<>();
    private List<EquipmentManufacturer> manufacturers = new ArrayList<>();
    private List<EquipmentRequestReason> requestReasons = new ArrayList<>();
    private List<EquipmentOptionCategory> optionCategories = new ArrayList<>();
    private List<EquipmentMountingType> mountingTypes = new ArrayList<>();
    private List<EquipmentTraineeType> traineeTypes = new ArrayList<>();
    private List<TraineeLocationType> locationTypes = new ArrayList<>();

    @Override
    protected void addInitializationRoutines() {
        addInitializationRoutine("5fc851c9-5816-44f4-bb37-c6e728bfba85", this::resyncEquipmentRequestWorkflowProcess);
    }

    public EquipmentRequestService() {
        super("EquipmentRequest");
    }

    public CurrentUser getCurrentUser() {
        return currentUserBT.getCurrentUser();
    }

    public List<RequestTable> getEquipmentRequests(@QueryParam("filterId") String filterId,
                                                   @QueryParam("isCompleted") boolean isCompleted) {
        List<RequestTable> equipmentRequests = new ArrayList<>();
        List<String> organizationIds = new ArrayList<>();
        List<RoleRef> userRoles = userService.getCurrentProfileRoleRefs();
        if (filterId.equals(RequestParameter.REVIEW_ALL)) {
            organizationIds = this.getOrganizationIdsBelow(false);
        } else if (filterId.equals(RequestParameter.REVIEW_BELOW_ORGS)) {
            organizationIds = this.getOrganizationIdsBelow(true);
        }

        String organizationId = currentUserBT.getCurrentUser().profile.currentNodeRef.getId();
        String agencyId = "";
        if (!organizationId.equals(OrganizationConstants.DEV_ORG_ID)
                && !organizationId.equals(OrganizationConstants.ROOT_ORG_ID)) {
            agencyId = organizationService.getAncestorOrgOfOrgType(organizationId, OrganizationConstants.AGENCY_ORG_TYPE_ID).getId();
        }

        OrgIdsRoles orgIdsRoles = new OrgIdsRoles();
        orgIdsRoles.organizationIds = organizationIds;
        orgIdsRoles.userRoles = userRoles;

        equipmentRequests.addAll(microservice.getEquipmentRequests(filterId, isCompleted, agencyId, orgIdsRoles));

        return equipmentRequests;
    }

    private List<String> getOrganizationIdsBelow(boolean isRemoveCurrentNodeId) {
        String currentOrgId = getCurrentUser().profile.currentNodeRef.id;

        List<Organization> orgsBelow = organizationService.findLogisticsDescendants(currentOrgId);
        List<String> organizationIdList = new ArrayList<>(orgsBelow.size());
        organizationIdList
                .addAll(orgsBelow.stream().map(Organization::getId).collect(Collectors.toList()));

        if (isRemoveCurrentNodeId && !organizationIdList.isEmpty()) {
            organizationIdList.remove(currentOrgId);
        }

        return organizationIdList;
    }

    public EquipRequestDashboardInfo getEquipRequestDashboardInfo() {
        CurrentUser currentUser = getCurrentUser();
        return microservice.getEquipRequestDashboardInfo(currentUser);
    }

    public List<Device> getDevices() {
        // TODO: Add to equipment cache
        if (devices.isEmpty()) {
            devices = microservice.getDevices();
        }
        return devices;
    }

    public List<EquipmentRequestReason> getEquipmentRequestReasons() {
        // TODO: Add to equipment cache
        if (requestReasons.isEmpty()) {
            requestReasons = microservice.getEquipmentRequestReasons();
        }
        return requestReasons;
    }

    public List<EquipmentManufacturer> getEquipmentManufacturers() {
        // TODO: Add to equipment cache
        if (manufacturers.isEmpty()) {
            manufacturers = microservice.getEquipmentManufacturers();
        }
        return manufacturers;
    }

    public List<EquipmentOptionCategory> getEquipmentOptionCategories() {
        // TODO: Add to equipment cache
        if (optionCategories.isEmpty()) {
            optionCategories = microservice.getEquipmentOptionCategories();
        }
        return optionCategories;
    }

    public List<EquipmentMountingType> getEquipmentMountingTypes() {
        // TODO: Add to equipment cache
        if (mountingTypes.isEmpty()) {
            mountingTypes = microservice.getEquipmentMountingTypes();
        }
        return mountingTypes;
    }

    public List<EquipmentTraineeType> getEquipmentTraineeTypes() {
        // TODO: Add to equipment cache
        if (traineeTypes.isEmpty()) {
            traineeTypes = microservice.getEquipmentTraineeTypes();
        }
        return traineeTypes;
    }

    public List<TraineeLocationType> getTraineeLocationTypes() {
        // TODO: Add to equipment cache
        if (locationTypes.isEmpty()) {
            locationTypes = microservice.getTraineeLocationTypes();
        }
        return locationTypes;
    }

    public Boolean getRequestHasConsultants(
            @NotNull String nomenclatureCode,
            @NotNull String assetType,
            @NotNull OrganizationRef site) {
        String organizationId = site.getId();
        Organization agencyOrg = new Organization();
        if (!organizationId.equals(OrganizationConstants.DEV_ORG_ID)
                && !organizationId.equals(OrganizationConstants.ROOT_ORG_ID)) {
            agencyOrg = organizationService.getAncestorOrgOfOrgType(organizationId, OrganizationConstants.AGENCY_ORG_TYPE_ID);
        }

        Nomenclature nomenclature = new Nomenclature();
        if (agencyOrg != null && !StringUtil.isEmptyOrNull(agencyOrg.getId())) {
            nomenclature = assetClassificationService.getNomenclatureByCodeTypeAndOrg(nomenclatureCode, assetType, agencyOrg.getRef());
        }

        return (nomenclature != null && nomenclature.modalityRef != null && StringUtil.isEmptyOrNull(nomenclature.modalityRef.id))
                ? assetClassificationService.getHasConsultantsByModalityAndOrg(nomenclature.modalityRef.id, organizationId)
                : false;
    }

    public Nomenclature getNomenclatureByCodeTypeAndOrg(@NotNull String nomenclatureCode, @NotNull String assetType, @NotNull OrganizationRef site) {
        String organizationId = site.getId();
        Organization agencyOrg = new Organization();
        if (!organizationId.equals(OrganizationConstants.DEV_ORG_ID)
                && !organizationId.equals(OrganizationConstants.ROOT_ORG_ID)) {
            agencyOrg = organizationService.getAncestorOrgOfOrgType(organizationId, OrganizationConstants.AGENCY_ORG_TYPE_ID);
        }

        Nomenclature nomenclature = new Nomenclature();
        if (agencyOrg != null && !StringUtil.isEmptyOrNull(agencyOrg.getId())) {
            nomenclature = assetClassificationService.getNomenclatureByCodeTypeAndOrg(nomenclatureCode, assetType, agencyOrg.getRef());
        }
        return nomenclature;
    }

    public boolean checkIfMecRefExistsInActiveEquipmentRequests(@QueryParam("mecId") String mecId) {
        return microservice.checkIfMecRefExistsInActiveEquipmentRequests(mecId);
    }

    public AcquisitionInformation buildModalityDocumentationList(@QueryParam("deviceCode") String deviceCode) {
        String organizationId = getCurrentUser().profile.currentNodeRef.getId();
        Organization agencyOrg = new Organization();
        if (!organizationId.equals(OrganizationConstants.DEV_ORG_ID)
                && !organizationId.equals(OrganizationConstants.ROOT_ORG_ID)) {
            agencyOrg = organizationService.getAncestorOrgOfOrgType(organizationId, OrganizationConstants.AGENCY_ORG_TYPE_ID);
        }

        Nomenclature nomenclature = new Nomenclature();
        if (agencyOrg != null && !StringUtil.isEmptyOrNull(agencyOrg.getId()) && !StringUtil.isEmptyOrNull(deviceCode)) {
            nomenclature = assetClassificationService.getNomenclatureByCodeTypeAndOrg(deviceCode, EAssetType.MEDICAL_EQUIPMENT.toString(), agencyOrg.getRef());
        }

        Modality modality = new Modality();
        if (nomenclature != null && nomenclature.modalityRef != null && !StringUtil.isEmptyOrNull(nomenclature.modalityRef.getId())) {
            modality = assetClassificationService.getModalityById(nomenclature.modalityRef.getId());
        }
        return microservice.buildModalityDocumentationList(modality);
    }

    public Organization getOrganization(String organizationId) {
        return organizationService.getOrganization(organizationId);
    }

    public List<Device> getAllDeviceCodes() {
        return microservice.getAllDeviceCodes();
    }

    public List<Device> getDevicesByMec(@NotNull String mecId) {
        List<String> deviceCodes;
        MinimumEssentialCharacteristics mec = minimumEssentialCharacteristicsService.getMinimumEssentialCharacteristicById(mecId);
        if (mec != null) {
            deviceCodes = mec.deviceCodes;
        } else {
            return new ArrayList<>();
        }
        return microservice.getDevicesByDeviceCodes(deviceCodes);
    }

    public List<MinimumEssentialCharacteristics> getAllMinimumEssentialCharacteristics() {
        return minimumEssentialCharacteristicsService.getAllMinimumEssentialCharacteristics();
    }

    public List<MinimumEssentialCharacteristics> getMinimumEssentialCharacteristicsByDeviceCode(
            @QueryParam("deviceCode") String deviceCode) {
        return minimumEssentialCharacteristicsService.getMinimumEssentialCharacteristicsByDeviceCode(deviceCode);
    }

    public MilitaryStandard1691 getMilitaryStandard1691ById(@NotNull String id) {
        return assetLookupService.getMilitaryStandard1691ById(id);
    }

    public MilitaryStandard1691 getMilitaryStandard1691ByJsn(@NotNull String jsn) {
        return assetLookupService.getMilitaryStandard1691ByJsn(jsn);
    }

    public List<SiteNerCustomer> getNerCustomers() {
        String orgId = getCurrentUser().profile.currentNodeRef.id;
        Organization organization = organizationService.getOrganization(orgId);
        return microservice.getNerCustomers(organization.getOrganizationIdentifier());
    }

    public EquipmentRequest saveUnsubmittedRequest(EquipmentRequest request) throws ApplicationException {
        stateRuleValidator.validateRequest("saveUnsubmittedRequest", request);
        setRequestSubmitter(request);
        return microservice.saveUnsubmittedRequest(request);
    }

    private void setRequestSubmitter(@NotNull EquipmentRequest request) {
        if (request.requestInformation.submitter.userId == null
                || request.requestInformation.submitter.userId.equals("")) {
            UserProfile currUserProfile = userService.getUserProfile();
            request.requestInformation.submitter.userId = currUserProfile.getId();
            request.requestInformation.submitter.firstName = currUserProfile.firstName;
            request.requestInformation.submitter.lastName = currUserProfile.lastName;
            request.requestInformation.submitter.phoneNumber = currUserProfile.phoneNumbers
                    .get(0).value;
            request.requestInformation.submitter.email = currUserProfile.email;
            request.requestInformation.submitter.nodeRef = currUserProfile.currentNodeRef;
        }
    }

    public EquipmentRequest saveRequest(EquipmentRequest request) throws ApplicationException {
        stateRuleValidator.validateRequest("saveRequest", request);
        return microservice.saveRequest(request);
    }

    public List<Review> buildReviews(@QueryParam("requestId") String requestId)
            throws ObjectNotFoundException , MessagingException {
        EquipmentRequest equipmentRequest = getEquipmentRequest(requestId);
        WorkflowProcessing workflowProcessing;
        List<Review> reviewList = new ArrayList<>();
        if (null == equipmentRequest.workflowProcessingRef.id) {
            throw new ObjectNotFoundException("Workflow was not found");
        } else {
            workflowProcessing = getWorkflowProcessById(equipmentRequest.workflowProcessingRef.id);
        }
        List<String> definitionRolesList = getDefinitionRolesList(workflowProcessing);

        List<UserProfile> profiles = userService.getUsersWithRoleRefs(definitionRolesList, workflowProcessing.currentNodeRef, new ArrayList<>());

        List<Consultant> modalityConsultants = new ArrayList<>();
        boolean isModalityAssociatedWithRequest = false;

        String organizationId = workflowProcessing.currentNodeRef.getId();
        Organization agencyOrg = new Organization();
        if (!organizationId.equals(OrganizationConstants.DEV_ORG_ID)
                && !organizationId.equals(OrganizationConstants.ROOT_ORG_ID)) {
            agencyOrg = organizationService.getAncestorOrgOfOrgType(organizationId, OrganizationConstants.AGENCY_ORG_TYPE_ID);
        }

        Nomenclature nomenclature = new Nomenclature();
        if (agencyOrg != null && !StringUtil.isEmptyOrNull(agencyOrg.getId())) {
            nomenclature = assetClassificationService.getNomenclatureByCodeTypeAndOrg(
                    equipmentRequest.requestInformation.equipment.deviceCode, EAssetType.MEDICAL_EQUIPMENT.toString(), agencyOrg.getRef());
        }

        if (nomenclature != null && nomenclature.modalityRef != null && !StringUtil.isEmptyOrNull(nomenclature.modalityRef.getId())) {
            isModalityAssociatedWithRequest = true;
            modalityConsultants = assetClassificationService.getActiveConsultantsByModality(nomenclature.modalityRef.getId());
        }

        if (!workflowProcessing.isCompleted) {
            reviewList = buildReviewUsers(workflowProcessing, profiles, modalityConsultants, isModalityAssociatedWithRequest);
        }
        return reviewList;
    }

    public List<WorkflowSmeReviewSummary> getWorkflowSmeReviewSummaryList(@QueryParam("requestId") String requestId)
            throws ObjectNotFoundException {
        EquipmentRequest equipmentRequest = getEquipmentRequest(requestId);
        WorkflowProcessing workflowProcessing;
        List<WorkflowSmeReviewSummary> workflowSmeSummaryList = new ArrayList<>();
        if (null == equipmentRequest.workflowProcessingRef.id) {
            throw new ObjectNotFoundException("Workflow was not found");
        } else {
            workflowProcessing = getWorkflowProcessById(equipmentRequest.workflowProcessingRef.id);
        }

        for (WorkflowLevelProcessing level : workflowProcessing.levels) {
            for (Review review : level.reviews) {
                WorkflowSmeReviewSummary workflowSmeReviewSummary = new WorkflowSmeReviewSummary();
                workflowSmeReviewSummary.smeAreaName = review.reviewDisplayName;

                if (EReviewStatus.NEW.toString().equals(review.reviewStatus)) {
                    continue;
                }

                if (StringUtil.isBlankOrNull(review.selectedUserId)) {
                    workflowSmeReviewSummary.userName = "Any";
                    if (EReviewStatus.SKIPPED.toString().equals(review.reviewStatus)) {
                        workflowSmeReviewSummary.userName = "";
                    }
                } else {
                    UserProfile selectedUserProfile = userService.getUserProfileById(review.selectedUserId);
                    if (selectedUserProfile != null) {
                        workflowSmeReviewSummary.userName = String.format("%s, %s", selectedUserProfile.lastName, selectedUserProfile.firstName);
                    }else{
                        workflowSmeReviewSummary.userName = "Unknown user";
                    }
                }

                if (EReviewStatus.SUBMITTED.toString().equals(review.reviewStatus)) {
                    workflowSmeReviewSummary.reviewStatus = review.reviewResult.text;

                    for (WorkflowHistory workflowHistory : workflowProcessing.history) {
                        if (workflowHistory.section.equals(String.format("%s Review", review.reviewDisplayName))) {
                            workflowSmeReviewSummary.userName = workflowHistory.user;
                            workflowSmeReviewSummary.date = workflowHistory.when;
                        }
                    }
                } else {
                    workflowSmeReviewSummary.reviewStatus = review.reviewStatus;
                }

                workflowSmeSummaryList.add(workflowSmeReviewSummary);
            }
        }

        return workflowSmeSummaryList;
    }

    private List<String> getDefinitionRolesList(WorkflowProcessing workflowProcessing) {
        int currentLevelId = workflowProcessing.currentLevelId;
        WorkflowDefinition workflowDefinition = getWorkflowDefinitionById(
                workflowProcessing.workflowDefinitionRef.id);
        WorkflowLevelDefinition levelDefinition = workflowDefinition.levelDefinitions
                .get(currentLevelId);
        List<LevelDefinitionReview> reviewDefinitionElementsList = levelDefinition.levelDefinitionReviews;
        return getRoles(reviewDefinitionElementsList);
    }

    public EquipmentRequest getEquipmentRequest(@QueryParam("id") String id) {
        return microservice.getEquipmentRequest(id);
    }

    private WorkflowLevelProcessing getCurrentLevel(WorkflowProcessing workflowProcessing) {
        List<WorkflowLevelProcessing> levels = workflowProcessing.levels;
        WorkflowLevelProcessing levelFound = null;
        for (WorkflowLevelProcessing level : levels) {
            if (level.levelId.equals(workflowProcessing.currentLevelId)) {
                levelFound = level;
                break;
            }
        }
        return levelFound;
    }

    private List<String> getRoles(List<LevelDefinitionReview> list) {
        List<String> roleList = new ArrayList<>();
        for (LevelDefinitionReview item : list) {
            roleList.add(item.roleId);
        }
        return roleList;
    }

    private List<Review> buildReviewUsers(WorkflowProcessing wfp, List<UserProfile> profiles,
                                          List<Consultant> modalityConsultants, boolean isModalityAssociatedWithRequest) throws MessagingException {
        WorkflowBuilder workflowBuilder = workflowBuilderFactory.rebuildLogic(wfp.requestId);
        WorkflowLevelProcessing currentLevel = getCurrentLevel(wfp);
        List<Review> reviews = new ArrayList<>();
        List<Review> allReviews;
        if (null != currentLevel) {
            allReviews = currentLevel.reviews;

            // Build Reviewers
            for (Review review : allReviews) {
                List<ReviewUser> reviewProfiles = new ArrayList<>();
                UserProfile selectedReviewer = StringUtil.isEmptyOrNull(review.selectedUserId) ? null : userService.getUserProfileById(review.selectedUserId);
                boolean reviewerFound = false;
                if (!ListUtil.isEmpty(profiles)) {
                    for (UserProfile userProfile : profiles) {
                        List<String> userRoleIds = userProfile.roleRefs.stream().map(RoleRef::getId)
                                .collect(Collectors.toList());
                        if (userRoleIds.contains(review.roleId)) {
                            if (MODALITY_CONSULTANT_ROLE_ID.equals(review.roleId)) {
                                Consultant consultant = getConsultantByUserId(modalityConsultants, userProfile.getId());
                                if (consultant != null) {
                                    ReviewUser reviewProfile = objectMapper
                                            .getObject(ReviewUser.class, userProfile);
                                    reviewProfile.email = consultant.email;
                                    reviewProfiles.add(reviewProfile);
                                }
                            } else {
                                ReviewUser reviewProfile = objectMapper
                                        .getObject(ReviewUser.class, userProfile);
                                reviewProfiles.add(reviewProfile);
                            }

                            if (selectedReviewer != null && selectedReviewer.pkiDn.equals(userProfile.pkiDn)) {
                                reviewerFound = true;
                                if (!review.selectedUserId.equals(userProfile.getId())) {
                                    review = microservice.updateReviewSelectedUserByRequestId(wfp.requestId, review.selectedUserId, userProfile.getId(), review.reviewDisplayName);
                                }
                            }
                        }
                    }
                }

                // If reviewer is not found, recall that review if the status is Pending/Rework/Hold
                if (selectedReviewer != null && !reviewerFound &&
                        (EReviewStatus.REWORK.toString().equals(review.reviewStatus)
                                || EReviewStatus.PENDING.toString().equals(review.reviewStatus)
                                || EReviewStatus.HOLD.toString().equals(review.reviewStatus))) {
                    String comment = String.format("Review has been recalled from %s as they have no active reviewer profile under %s.",
                            selectedReviewer.getFullName(), currentLevel.nodeRef.name);
                    workflowBuilder.reviewUser = selectedReviewer;
                    workflowBuilder.reviews = currentLevel.reviews;
                    ReviewWrapper updatedReview = microservice.submitReviewStatus(EReviewStatus.RECALLED.displayText, review.reviewDisplayName, review.selectedUserId, comment, workflowBuilder);
                    review = updatedReview.review;
                }

                // Add any profiles found
                review.reviewUsers = reviewProfiles;

                // If there is no modality associated with the request, do not add the review
                if (MODALITY_CONSULTANT_ROLE_ID.equals(review.roleId) && BooleanUtils.isNotTrue(isModalityAssociatedWithRequest)) {
                    continue;
                } else {
                    reviews.add(review);
                }
            }
        }
        return reviews;
    }

    private Consultant getConsultantByUserId(List<Consultant> modalityConsultants, String userId) {
        Consultant consultant = null;
        for (Consultant modalityConsultant : modalityConsultants) {
            if (userId.equals(modalityConsultant.userProfileRef.getId())) {
                consultant = modalityConsultant;
                break;
            }
        }
        return consultant;
    }

    public EquipmentRequest saveRequestCustomerInfo(EquipmentRequest request)
            throws ApplicationException {
        stateRuleValidator.validateRequest("saveRequestCustomerInfo", request);
        return microservice.saveRequestCustomerInfo(request);
    }

    public EquipmentRequest saveRequestEquipmentInfo(EquipmentRequest request)
            throws ApplicationException {
        stateRuleValidator.validateRequest("saveRequestEquipmentInfo", request);
        return microservice.saveRequestEquipmentInfo(request);
    }

    public EquipmentRequest saveRequestExtraItems(EquipmentRequest request)
            throws ApplicationException {
        stateRuleValidator.validateRequest("saveRequestExtraItems", request);
        return microservice.saveRequestExtraItems(request);
    }

    public EquipmentRequest saveRequestInfo(EquipmentRequest request) throws ApplicationException {
        stateRuleValidator.validateRequest("saveRequestInfo", request);
        return microservice.saveRequestInfo(request);
    }

    public EquipmentRequest saveRequestSourceOfSupply(EquipmentRequest request)
            throws ApplicationException {
        stateRuleValidator.validateRequest("saveRequestSourceOfSupply", request);
        return microservice.saveRequestSourceOfSupply(request);
    }

    public EquipmentRequest saveRequestTraining(EquipmentRequest request)
            throws ApplicationException {
        stateRuleValidator.validateRequest("saveRequestTraining", request);
        return microservice.saveRequestTraining(request);
    }

    public EquipmentRequest saveRequestSafety(EquipmentRequest request)
            throws ApplicationException {
        stateRuleValidator.validateRequest("saveSafety", request);
        return microservice.saveRequestSafety(request);
    }

    public EquipmentRequest saveRequestTechnology(EquipmentRequest request)
            throws ApplicationException {
        stateRuleValidator.validateRequest("saveTechnology", request);
        return microservice.saveRequestTechnology(request);
    }

    public List<EquipmentRequestType> getEquipmentRequestTypes() {
        return microservice.getEquipmentRequestTypes();
    }

    public List<RequestCriticality> getCriticalCodes() {
        Organization organization = organizationService
                .getOrganization(getCurrentUser().profile.currentNodeRef.id);
        String milServiceId = organization.milServiceId;
        return microservice.getCriticalCodes(milServiceId);
    }

    public EquipmentRequest saveFacilities(EquipmentRequest request) throws ApplicationException {
        stateRuleValidator.validateRequest("saveFacilities", request);
        return microservice.saveFacilities(request);
    }

    public List<LiteratureType> getLiteratureTypes() {
        return microservice.getLiteratureTypes();
    }

    public Review addReviewComment(@QueryParam("requestId") String requestId,
                                   @QueryParam("reviewDisplayName") String reviewDisplayName,
                                   String comment) throws ApplicationException {

        WorkflowBuilder workflowBuilder = workflowBuilderFactory.rebuildLogic(requestId);
        stateRuleValidator.validate("addReviewComment", workflowBuilder);

        return microservice.addReviewComment(reviewDisplayName, comment, workflowBuilder);
    }

    public Review removeReviewComment(@QueryParam("requestId") String requestId,
                                      @QueryParam("reviewDisplayName") String reviewDisplayName,
                                      @QueryParam("commentId") String commentId) throws ApplicationException {
        WorkflowBuilder workflowBuilder = workflowBuilderFactory.rebuildLogic(requestId);
        stateRuleValidator.validate("removeReviewComment", workflowBuilder);

        return microservice.removeReviewComment(reviewDisplayName, commentId, workflowBuilder);
    }

    public EquipmentRequest submitForProcessing(EquipmentRequest request) throws ApplicationException {
        WorkflowBuilder workflowBuilder = workflowBuilderFactory.buildLogic(request);
        workflowBuilder.request = microservice.submitForProcessing(workflowBuilder);
        workflowBuilder.wfProcessing = microservice.getWorkflowProcessById(workflowBuilder.request.workflowProcessingRef.id);

        String wfpNodeId = getCurrentWfPNodeId(workflowBuilder);
        Map<String, UserProfile> managerProfileMap = getProfileHashViaNodeAndRole(wfpNodeId, workflowBuilder.wfProcessing.currentOwnerRole);

        try {
            // Notify managers
            notifyAwaitingManagerReview(managerProfileMap, workflowBuilder.request.getId());
            workflowBuilder.request.notificationStatus = StringConstants.OK;
        } catch (Exception e) {
            this.logger.error(StringConstants.UNABLE_TO_SEND_EMAIL);
            workflowBuilder.request.notificationStatus = StringConstants.FAILED;
        }

        return workflowBuilder.request;
    }

    private String getCurrentWfPNodeId(WorkflowBuilder wfBuilder) {
        return wfBuilder.wfProcessing.currentNodeRef.id;
    }

    private Map<String, UserProfile> getProfileHashViaNodeAndRole(String nodeId, String roleId) {
        Map<String, UserProfile> profileMap = new HashMap<>();
        List<UserProfile> profiles = userService.getUsersAtNodeWithRole(nodeId, roleId);
        for (UserProfile userProfile : profiles) {
            if (!StringUtil.isBlankOrNull(userProfile.email)) {
                profileMap.put(userProfile.email, userProfile);
            }
        }
        return profileMap;
    }

    private void notifyAwaitingManagerReview(Map<String, UserProfile> managerProfileMap,
                                             @QueryParam("requestId") String requestId)
            throws MessagingException, ValidationException, ApplicationException {
        List<EmailMessage> emails = microservice.notifyAwaitingManagerReview(managerProfileMap, requestId);
        notificationService.sendEmails(emails);
    }

    public void notifyNextLevelManagers(Map<String, UserProfile> mngrProfileHash, WorkflowBuilder workflowBuilder)
            throws MessagingException, ValidationException, ApplicationException {
        NerNotificationWrapper nerNotificationWrapper = new NerNotificationWrapper();
        nerNotificationWrapper.profileHash = mngrProfileHash;
        nerNotificationWrapper.workflowBuilder = workflowBuilder;
        List<EmailMessage> emails = microservice.notifyNextLevelManagers(nerNotificationWrapper);
        notificationService.sendEmails(emails);
    }

    private void notifyOfStatusChange(Map<String, UserProfile> managerProfileMap,
                                      @QueryParam("requestId") String requestId, @QueryParam("status") String status)
            throws MessagingException, ValidationException, ApplicationException {
        List<EmailMessage> emails = microservice.notifyOfStatusChange(managerProfileMap, requestId, status);
        notificationService.sendEmails(emails);
    }

    private void notifySubmitter(WorkflowBuilder workflowBuilder, String newStatus)
            throws ApplicationException {
        List<EmailMessage> emails = microservice.notifySubmitter(workflowBuilder, newStatus);
        notificationService.sendEmails(emails);
    }

    public EquipmentRequest reactivateRequest(EquipmentRequest request)
            throws ApplicationException {
        WorkflowBuilder workflowBuilder = workflowBuilderFactory.rebuildLogic(request.getId());
        stateRuleValidator.validate("reActivateRequest", workflowBuilder);

        return microservice.reactivateRequest(workflowBuilder);
    }

    public Review submitReviewStatus(@QueryParam("requestId") String requestId,
                                     @QueryParam("status") String status,
                                     @QueryParam("reviewDisplayName") String reviewDisplayName,
                                     @QueryParam("selectedUserId") String selectedUserId,
                                     @QueryParam("comment") String comment)
            throws ApplicationException, MessagingException, ValidationException {

        WorkflowBuilder workflowBuilder = workflowBuilderFactory.rebuildLogic(requestId);
        stateRuleValidator.validate("submitReviewStatus", workflowBuilder);

        workflowBuilder.reviews = buildReviews(workflowBuilder.request.getId());

        ReviewWrapper reviewWrapper;
        if (selectedUserId.equals(StringConstants.ANY) ||
                selectedUserId.equals(StringConstants.NULL) ||
                selectedUserId.equals(StringConstants.UNDEFINED) ||
                StringUtil.isEmptyOrNull(selectedUserId)) {
            workflowBuilder.reviewUser = null;
            reviewWrapper = microservice
                    .submitReviewStatus(status, reviewDisplayName, "", comment,
                            workflowBuilder);
        } else {
            workflowBuilder.reviewUser = userService.getUserProfileById(selectedUserId);
            reviewWrapper = microservice
                    .submitReviewStatus(status, reviewDisplayName, selectedUserId, comment,
                            workflowBuilder);
        }
        notificationService.sendEmails(reviewWrapper.messages);
        return reviewWrapper.review;
    }

    public WorkflowDefinition getWorkflowDefinitionByService(
            @QueryParam("service") String service) {
        return microservice.getWorkflowDefinitionByService(service);
    }

    public WorkflowDefinition getWorkflowDefinitionById(@QueryParam("id") String id) {
        return microservice.getWorkflowDefinitionById(id);
    }

    public EquipmentRequest saveWorkflowProcess(EquipmentRequest request)
            throws ApplicationException {
        WorkflowBuilder workflowBuilder = workflowBuilderFactory.rebuildLogic(request);
        return microservice.saveWorkflowProcess(workflowBuilder);
    }

    public WorkflowProcessing getWorkflowProcessById(@QueryParam("id") String id) {
        return microservice.getWorkflowProcessById(id);
    }

    public EquipmentRequest submitForHigherLevelApproval(EquipmentRequest request)
            throws ApplicationException {
        WorkflowBuilder workflowBuilder = workflowBuilderFactory.rebuildLogic(request);
        microservice.validateRequest(workflowBuilder);
        stateRuleValidator.validate("submitForHigherLevelApproval", workflowBuilder);
        RequestCompletionOptions requestCompletionOptions = requestCompletionLogic
                .getRequestCompletionOptions(workflowBuilder);

        if (!requestCompletionOptions.completionOptions
                .contains(ECompletionOptions.SUBMIT_FOR_HIGHER_APPROVAL.toString())) {
            throw new ApplicationException(
                    "Request is not in a state that allows submit for higher level approval");
        }

        if (requestCompletionOptions.higherApprovalLevel == null) {
            throw new ApplicationException("There is no higher approver configured at this time.");
        }

        Integer reviewLevel = requestCompletionOptions.higherApprovalLevel;
        workflowBuilderFactory.forceUpCurrentLevel(workflowBuilder);
        String currentNodeId = getCurrentUser().profile.currentNodeRef.id;
        Organization nexLevelNode = getNextLevelNode(currentNodeId);

        workflowBuilderFactory.moveToNextLevel(nexLevelNode, workflowBuilder);
        workflowBuilderFactory.skipToLevel(workflowBuilder, reviewLevel);
        workflowBuilder.request = microservice.saveWorkflowProcess(workflowBuilder);

        try {
            String wfpNodeId = getCurrentWfPNodeId(workflowBuilder);
            Map<String, UserProfile> managerProfileMap = workflowBuilderFactory
                    .getProfileHashViaNodeAndRole(wfpNodeId,
                            workflowBuilder.wfProcessing.currentOwnerRole);
            notifyNextLevelManagers(managerProfileMap, workflowBuilder);
            workflowBuilder.request.notificationStatus = StringConstants.OK;
        } catch (MessagingException | ValidationException e) {
            this.logger.error(StringConstants.UNABLE_TO_SEND_EMAIL);
            workflowBuilder.request.notificationStatus = StringConstants.FAILED;
        }
        return workflowBuilder.request;
    }

    public boolean getCustomCriteriaMet(List<CustomCriteria> customCriteria, String requestId) {
        return microservice.getCustomCriteriaMet(customCriteria, requestId);
    }

    public Organization getNextLevelNode(String currentNodeId) {
        return organizationService.getParentOrganization(currentNodeId);
    }

    public EquipmentRequest approveRequest(EquipmentRequest request) throws ValidationException {
        WorkflowBuilder workflowBuilder = workflowBuilderFactory.rebuildLogic(request.getId());
        stateRuleValidator.validate("approveRequest", workflowBuilder);
        EquipmentRequestWrapper requestAndEmails = microservice.approveRequest(workflowBuilder);
        notificationService.sendEmails(requestAndEmails.messages);

        return requestAndEmails.equipmentRequest;
    }

    public EquipmentRecord verifyEcn(@QueryParam("ecn") String ecn,
                                     @QueryParam("customerID") String customerId) throws ApplicationException {

        String nodeId = getCurrentUser().profile.currentNodeRef.id;
        Organization organization = organizationService.getOrganization(nodeId);
        String organizationId = organization.nodeIdentifier;

        return microservice.verifyEcn(ecn, customerId, organizationId);
    }

    public List<SiteCatalogRecord> searchSiteEquipmentCatalog(
            @QueryParam("searchString") String searchString) {
        String currentNodeId = getCurrentUser().profile.currentNodeRef.id;
        Organization organization = organizationService.getOrganization(currentNodeId);
        String siteId = organization.nodeIdentifier;

        return productService.getEquipmentByPartialMatch(siteId, searchString);
    }

    public EquipmentRequest deleteRequest(@QueryParam("requestId") String requestId)
            throws ApplicationException {
        EquipmentRequest equipmentRequest = microservice.getEquipmentRequest(requestId);

        if (null == equipmentRequest) {
            throw new ApplicationException(ERROR_MSG_REQUEST_DELETED);
        }
        if (null != equipmentRequest.workflowProcessingRef.id) {
            throw new ApplicationException(ERROR_MSG_REQUEST_UPDATED);
        }

        stateRuleValidator.validateRequest("deleteRequest", equipmentRequest);

        return microservice.deleteRequest(equipmentRequest);
    }

    public EquipmentRequest saveRequestMaintenance(EquipmentRequest request)
            throws ApplicationException {
        stateRuleValidator.validateRequest("saveMaintenance", request);
        return microservice.saveRequestMaintenance(request);
    }

    public EquipmentRequest rejectRequest(String processComment, @QueryParam("requestId") String requestId) throws ApplicationException {
        WorkflowBuilder workflowBuilder = workflowBuilderFactory.rebuildLogic(requestId);
        stateRuleValidator.validate("rejectRequest", workflowBuilder);
        return microservice.rejectRequest(processComment, workflowBuilder);
    }

    public EquipmentRequest holdRequest(String processComment,
                                        @QueryParam("requestId") String requestId) throws ApplicationException {
        WorkflowBuilder workflowBuilder = workflowBuilderFactory.rebuildLogic(requestId);
        stateRuleValidator.validate("holdRequest", workflowBuilder);
        workflowBuilder.request = microservice.holdRequest(workflowBuilder);
        workflowBuilder.wfProcessing = addProcessComment(requestId,
                processComment);
        return workflowBuilder.request;
    }

    public WorkflowProcessing addProcessComment(@QueryParam("requestId") String requestId,
                                                String comment) throws ApplicationException {
        WorkflowBuilder workflowBuilder = workflowBuilderFactory.rebuildLogic(requestId);
        stateRuleValidator.validate("addProcessComment", workflowBuilder);
        return microservice.addProcessComment(comment, workflowBuilder);
    }

    public WorkflowProcessing removeProcessComment(@QueryParam("requestId") String requestId,
                                                   @QueryParam("commentId") String commentId) throws ApplicationException {
        WorkflowBuilder workflowBuilder = workflowBuilderFactory.rebuildLogic(requestId);
        stateRuleValidator.validate("removeProcessComment", workflowBuilder);
        return microservice.removeProcessComment(commentId, workflowBuilder);
    }

    public RequestCompletionOptions getRequestCompletionOptions(
            @QueryParam("requestId") String requestId) {
        WorkflowBuilder workflowBuilder = workflowBuilderFactory.rebuildLogic(requestId);

        RequestCompletionOptions requestCompletionOptions;
        WorkflowLevelProcessing workflowLevelProcessing = workflowBuilderFactory
                .getLevel(workflowBuilder.wfProcessing);

        Integer currentLevelId = workflowLevelProcessing.levelId;
        WorkflowLevelDefinition levelDef = workflowBuilderFactory
                .getWorkflowLevelDefinition(currentLevelId, workflowBuilder);

        boolean allowSubmitHigherLevelApproval = levelDef.rules.allowForceUp;

        requestCompletionOptions = requestCompletionLogic.
                getLevelRequestCompletionOptions(workflowLevelProcessing,
                        workflowBuilder.user.currentNodeRef.id, workflowBuilder,
                        allowSubmitHigherLevelApproval);

        return requestCompletionOptions;
    }

    public EquipmentRequest reworkRequest(String processComment, String requestId)
            throws ApplicationException, MessagingException, ValidationException {
        WorkflowBuilder workflowBuilder = workflowBuilderFactory.rebuildLogic(requestId);
        stateRuleValidator.validate("reworkRequest", workflowBuilder);

        int currentLevelId = 0;
        if (workflowBuilder.wfProcessing != null) {
            currentLevelId = workflowBuilder.wfProcessing.currentLevelId;

            if (currentLevelId == 0) {
                returnToRequestor(workflowBuilder);
            } else {
                returnToPreviousLevel(workflowBuilder, currentLevelId);
            }
        }
        workflowBuilder.request = microservice.reworkRequest(workflowBuilder);
        workflowBuilder.wfProcessing = addProcessComment(requestId,
                processComment);

        if (currentLevelId > 0) {
            // Notify managers
            String wfpNodeId = getCurrentWfPNodeId(workflowBuilder);
            Map<String, UserProfile> managerProfileMap = workflowBuilderFactory
                    .getProfileHashViaNodeAndRole(wfpNodeId,
                            workflowBuilder.wfProcessing.currentOwnerRole);
            notifyNextLevelManagers(managerProfileMap, workflowBuilder);
        } else {
            // Notify submitter
            notifySubmitter(workflowBuilder, "sent back for rework");
        }
        return workflowBuilder.request;
    }

    public WorkflowProcessing reSendToPrioritization(String requestId) throws ApplicationException {
        EquipmentRequest request = microservice.getEquipmentRequest(requestId);
        WorkflowProcessing workflowProcessing = microservice.getWorkflowProcessById(request.workflowProcessingRef.id);
        WorkflowDefinition workflowDefinition = microservice.getWorkflowDefinitionById(workflowProcessing.workflowDefinitionRef.id);
        UserProfile currentUser = getCurrentUser().profile;
        WorkflowBuilder workflowBuilder = new WorkflowBuilder(request, workflowProcessing, workflowDefinition, currentUser, null, null);
        WorkflowLevelDefinition wfLevelDef = workflowBuilderFactory.getWorkflowLevelDefinition(workflowProcessing.currentLevelId, workflowBuilder);
        if (wfLevelDef.rules.allowReSendToPrioritization) {
            workflowProcessing = microservice.reSendToPrioritization(workflowBuilder);
        } else {
            throw new ApplicationException("Action not allowed");
        }
        return workflowProcessing;
    }

    private void returnToRequestor(WorkflowBuilder workflowBuilder) {
        WorkflowLevelProcessing levelProcessing = workflowBuilderFactory
                .getLevel(workflowBuilder.wfProcessing);
        levelProcessing.status = EWorkflowLevelStatus.REWORK.toString();
        workflowBuilder.wfProcessing.currentStatus = EWorkflowLevelStatus.REWORK.toString();

        workflowBuilderFactory.addHistory(levelProcessing.levelName, LEVEL_MANAGE,
                "Request sent to submitter for rework", workflowBuilder.wfProcessing);
    }


    private void returnToPreviousLevel(WorkflowBuilder workflowBuilder, int currentLevelId) {
        WorkflowProcessing workflowProcessing = workflowBuilder.wfProcessing;
        WorkflowLevelProcessing wfLevelProcessing = workflowBuilderFactory
                .getLevel(workflowBuilder.wfProcessing);

        wfLevelProcessing.status = EWorkflowLevelStatus.REWORK.toString();
        workflowBuilderFactory
                .addHistory(wfLevelProcessing.levelName, LEVEL_MANAGE, "Request sent for rework",
                        workflowBuilder.wfProcessing);

        // start at the first level below current level
        boolean found = false;
        boolean keepGoing = true;
        int id = currentLevelId - 1;

        while (keepGoing) {
            workflowProcessing.currentLevelId = id;
            wfLevelProcessing = workflowBuilderFactory.getLevel(workflowProcessing);
            WorkflowLevelDefinition levelDef = workflowBuilderFactory
                    .getWorkflowLevelDefinition(id, workflowBuilder);

            boolean allowSubmitHigherLevelApproval = levelDef.rules.allowForceUp;
            String nodeId = wfLevelProcessing.nodeRef.id;
            Organization nextReviewNode = requestCompletionLogic
                    .findPreviousReviewNode(null, nodeId);
            boolean usersAssigned = requestCompletionLogic
                    .areUsersAssignedToNodeWithRole(null, nextReviewNode, levelDef);

            if (allowSubmitHigherLevelApproval && usersAssigned) {
                workflowBuilderFactory
                        .updateCurrentLevel(id, EWorkflowLevelStatus.ACTIVE, "Request activated",
                                workflowBuilder);
                found = true;
            }

            id--;

            if (id < 0 || found) {
                keepGoing = false;
            }
        }
    }

    public EquipmentRequest cancelRequest(String processComment, @QueryParam("requestId") String requestId) throws ApplicationException {
        WorkflowBuilder workflowBuilder = workflowBuilderFactory.rebuildLogic(requestId);
        stateRuleValidator.validate("cancelRequest", workflowBuilder);
        return microservice.cancelRequest(processComment, workflowBuilder);
    }

    public EquipmentRequest retractRequest(@QueryParam("processComment") String processComment,
                                           @QueryParam("requestId") String requestId)
            throws ApplicationException {
        WorkflowBuilder workflowBuilder = workflowBuilderFactory.rebuildLogic(requestId);

        stateRuleValidator.validate("retractRequest", workflowBuilder);

        WorkflowLevelProcessing workflowLevelProcessing = workflowBuilderFactory
                .getLevel(workflowBuilder.wfProcessing);
        String prevWfpNodeId = workflowLevelProcessing.nodeRef.id;
        Map<String, UserProfile> prevManagerProfileMap = getProfileHashViaNodeAndRole(prevWfpNodeId,
                workflowBuilder.wfProcessing.currentOwnerRole);

        String userNodeId = getCurrentUser().profile.currentNodeRef.id;
        int currentLevelId = workflowBuilder.wfProcessing.currentLevelId;
        for (int id = currentLevelId; id >= 0; id--) {
            workflowBuilder.wfProcessing.currentLevelId = id;
            WorkflowLevelProcessing workflowLevelProcessing1 = workflowBuilderFactory
                    .getLevel(workflowBuilder.wfProcessing);
            OrganizationRef nodeRef = workflowLevelProcessing1.nodeRef;
            if (userNodeId.equals(nodeRef.id)) {
                workflowBuilderFactory
                        .updateCurrentLevel(id, EWorkflowLevelStatus.ACTIVE, "Request activated",
                                workflowBuilder);
                break;
            } else {
                String levelStatus = workflowLevelProcessing1.status;
                if (!levelStatus.equals(EWorkflowLevelStatus.SKIPPED.toString())) {
                    workflowLevelProcessing1.status = EWorkflowLevelStatus.RETRACTED.toString();
                    workflowBuilderFactory
                            .addHistory(workflowLevelProcessing1.levelName, LEVEL_MANAGE,
                                    "Request retracted", workflowBuilder.wfProcessing);
                }
            }
        }
        workflowBuilder.request = microservice.retractRequest(workflowBuilder);
        workflowBuilder.wfProcessing = addProcessComment(workflowBuilder.request.getId(),
                processComment);
        try {
            notifyOfStatusChange(prevManagerProfileMap, requestId, "retracted");
            workflowBuilder.request.notificationStatus = StringConstants.OK;
        } catch (Exception e) {
            this.logger.error(StringConstants.UNABLE_TO_SEND_EMAIL);
            workflowBuilder.request.notificationStatus = StringConstants.FAILED;
        }

        return microservice.retractRequest(workflowBuilder);
    }

    public WorkflowProcessing resubmitRequest(@QueryParam("requestId") String requestId)
            throws ApplicationException, MessagingException, ValidationException {
        WorkflowBuilder workflowBuilder = workflowBuilderFactory.rebuildLogic(requestId);
        stateRuleValidator.validate("resubmitRequest", workflowBuilder);

        workflowBuilder.wfProcessing = microservice.resubmitRequest(workflowBuilder);

        String wfpNodeId = getCurrentWfPNodeId(workflowBuilder);
        Map<String, UserProfile> mngrProfileMap = workflowBuilderFactory
                .getProfileHashViaNodeAndRole(wfpNodeId, workflowBuilder.wfProcessing.currentOwnerRole);
        notifyNextLevelManagers(mngrProfileMap, workflowBuilder);

        return workflowBuilder.wfProcessing;
    }

    public EquipmentRequest submitReviewResult(@QueryParam("requestId") String requestId,
                                               @QueryParam("resultCode") Integer resultCode,
                                               @QueryParam("resultText") String resultText,
                                               @QueryParam("reviewDisplayName") String reviewDisplayName,
                                               @QueryParam("comment") String comment) throws ApplicationException {

        WorkflowBuilder workflowBuilder = workflowBuilderFactory.rebuildLogic(requestId);

        return microservice.submitReviewResult(resultCode, resultText, reviewDisplayName, comment,
                workflowBuilder);
    }

    public List<StateRule> loadStateRules() {
        return microservice.loadStateRules();
    }

    public Integer getMaxUploadSize() throws ApplicationException {
        // TODO: Move to equipment cache
        if (null == maxUploadSize) {
            maxUploadSize = fileManagerAdminService.getMaxPostSize();
        }
        return maxUploadSize;
    }

    public FileManager uploadFile(byte[] fileContent, String uploadedFileName)
            throws ApplicationException {
        FileManager uploadedFile;

        try {
            uploadedFile = fileManagerAdminService.uploadManaged(fileContent, uploadedFileName);
        } catch (FatalProcessingException e) {
            throw new ApplicationException("Unable to upload the file");
        }

        return uploadedFile;
    }

    public List<Attachment> removeAttachment(String requestId, String fileId) throws IOException, ApplicationException {
        //This removes the file
        try {
            fileManagerAdminService.removeFile(fileId);
        } catch (FatalProcessingException | ApplicationException e) {
            throw new ApplicationException("Was not able to upload the file");
        }

        return microservice.removeAttachment(requestId, fileId);
    }

    public Attachment saveAttachment(String requestId, Attachment attachmentToSave) {
        return microservice.saveAttachment(requestId, attachmentToSave);
    }

    public EquipmentRequest sendEquipmentRequestToDMLSSById(String objId) throws ApplicationException {
        return microservice.sendEquipmentRequestToDMLSSById(objId);
    }

    public EquipmentRequest sendEquipmentRequestToDMLSSByReqNum(String reqNum) throws ApplicationException {
        return microservice.sendEquipmentRequestToDMLSSByReqNum(reqNum);
    }

    public EquipmentRequest getEquipmentRequestById(String objId) {
        return microservice.getEquipmentRequest(objId);
    }

    public EquipmentRequest getEquipmentRequestByReqNum(String reqNum) throws ApplicationException {
        return microservice.getEquipmentRequestByReqNum(reqNum);
    }

    public Boolean reloadWorkflowStateRules() {
        return stateRuleValidator.reloadRules();
    }

    public void processEquipmentRequestResponse(EquipmentRequestResponse equipmentRequestResponse) {
        microservice.processEquipmentRequestResponse(equipmentRequestResponse);
    }

    public List<RequestPrioritization> getPrioritizedRequestPrioritization() {
        return microservice.getPrioritizedRequestPrioritization();
    }

    public List<RequestPrioritization> getUnprioritizedRequestPrioritization() {
        return microservice.getUnprioritizedRequestPrioritization();
    }

    public int updatePrioritizedRequests(List<RequestPrioritization> items) {
        return microservice.updatePrioritizedRequests(items);
    }

    public RequestPrioritization getRequestPrioritizationByRequestId(String requestId) {
        return microservice.getRequestPrioritizationByRequestId(requestId);
    }

    public Double getValueOfRequestsSentToDmlss(Date startDate, Date endDate) {
        return microservice.getValueOfRequestsSentToDmlss(startDate, endDate);
    }

    public List<RequestPrioritization> sendPrioritizedRequestsToDmlss(List<RequestPrioritization> items) throws ApplicationException {
        return microservice.sendPrioritizedRequestsToDmlss(items);
    }

    public List<EquipmentRequest> getEquipmentRequestsByWorflowProcessing(String id) {
        return microservice.getEquipmentRequestsByWorflowProcessing(id);
    }

    public void updateEquipmentRequestWorkflowProcessing(String id, WorkflowProcessingRef workflowProcessingRef) {
        microservice.updateEquipmentRequestWorkflowProcessing(id, workflowProcessingRef);
    }

    public void updateMecRefInEquipmentRequests(MinimumEssentialCharacteristicsRef mecRef) {
        microservice.updateMecRefInEquipmentRequests(mecRef);
    }

    public void removeMecRefFromEquipmentRequests(MinimumEssentialCharacteristicsRef mecRef) {
        microservice.removeMecRefFromEquipmentRequests(mecRef);
    }

    public List<RequestPrioritization> cancelPrioritization(List<RequestPrioritization> items) {
        return microservice.cancelPrioritization(items);
    }

    public List<RequestPrioritization> removeRequestPrioritization(String id) {
        return microservice.removeRequestPrioritization(id);
    }

    public EquipmentRequest getNewEquipmentRequest() {
        EquipmentRequest request = microservice.getNewEquipmentRequest();
        setRequestSubmitter(request);
        return request;
    }

    public List<EquipmentRequest> updateSiteNerCustomer(List<SiteNerCustomer> siteNerCustomerList) throws MessagingException, ValidationException {
        List<EquipmentRequest> requestsToUpdate = microservice.updateSiteNerCustomer(siteNerCustomerList);
        for (EquipmentRequest request : requestsToUpdate) {
            Map<String, UserProfile> userProfileMap = new HashMap<>();
            // notify manger of current node
            if (request.workflowProcessingRef.id != null) {
                WorkflowProcessing wfProcessing = getWorkflowProcessById(request.workflowProcessingRef.id);
                userProfileMap.putAll(getProfileHashViaNodeAndRole(wfProcessing.currentNodeRef.id, wfProcessing.currentOwnerRole));
            }

            List<EmailMessage> emails = microservice.notifyUsersOfDeletedCustomer(request.getId(), userProfileMap);
            notificationService.sendEmails(emails);
        }
        return requestsToUpdate;
    }

    public List<String> getDocumentTypes() {
        return microservice.getDocumentTypes();
    }

    public List<WorkflowProcessing> getNERPendingConsultantReviewsByDeviceCodes(List<String> deviceCodes, String orgId) {
        return microservice.getNERPendingConsultantReviewsByDeviceCodes(deviceCodes, orgId);
    }

    public List<WorkflowProcessing> getNERPendingConsultantReviewsByDeviceCodesAndConsultantId(List<String> deviceCodes,
                                                                                               String consultantId, String orgId) {
        return microservice.getNERPendingConsultantReviewsByDeviceCodesAndConsultantId(deviceCodes, consultantId, orgId);
    }

    public void recallReviewsByReviewer(String userId, String reviewDisplayName) {
        microservice.recallReviewsByReviewer(userId, reviewDisplayName);
    }

    public void updateReviewSelectedUser(String oldUserId, String newUserId, String reviewDisplayName) {
        microservice.updateReviewSelectedUser(oldUserId, newUserId, reviewDisplayName);
    }

    @Override
    public void processDataReferenceUpdate(DataReferenceUpdate dataReferenceUpdate) {

        switch (dataReferenceUpdate.getRefObjectName()) {
            case "OrganizationRef":
                OrganizationRef organizationRef = jsonUtil.tryDeserialize(dataReferenceUpdate.getObject(), OrganizationRef.class);

                ensureActiveNersAreInCorrectNodes("checkNers DRU - " + new Date().toString(), organizationRef);

                break;
        }


        super.processDataReferenceUpdate(dataReferenceUpdate);
    }

    private List<CheckNerResult> ensureActiveNersAreInCorrectNodes(String runName, OrganizationRef organizationRef) {
        List<CheckNerResult> results = new ArrayList<>();
        WorkflowDefinition workflowDefinition = workflowBuilderFactory.getWorkflowDefinitionByNodeId(organizationRef.id);

        if (workflowDefinition == null) {
            String message = String.format("There is no workflowDefinition for org node %s (id: %s)", organizationRef.name, organizationRef.id);
            logger.warn("{} - {}", runName, message);
            results.add(microservice.storeCheckNerResult(runName, message));
            return results;
        }

        WorkflowDefinitionRef workflowDefinitionRef = workflowDefinition.getRef();

        Map<Integer, OrganizationRef> organizationRefMap = new HashMap<>();

        OrganizationRef levelOrganizationRef = organizationService.getOrganization(organizationRef.getId()).getRef();
        for (int i = 0; i < workflowDefinition.levelDefinitions.size(); i++) {
            organizationRefMap.put(workflowDefinition.levelDefinitions.get(i).levelId, levelOrganizationRef);
            levelOrganizationRef = getNextLevelNode(levelOrganizationRef.id).getRef();
        }

        EquipmentRequestMoveData equipmentRequestMoveData = new EquipmentRequestMoveData();
        equipmentRequestMoveData.organizationRefMap = organizationRefMap;
        equipmentRequestMoveData.submittingOrganizationRef = organizationRef;
        equipmentRequestMoveData.workflowDefinitionId = workflowDefinitionRef.id;
        equipmentRequestMoveData.runName = runName;

        EquipmentRequestMoveResult equipmentRequestMoveResult = microservice.updateEquipmentRequestInResponseToSubmitterMoving(equipmentRequestMoveData);

        // Rebuild reviewers
        if (!ListUtil.isEmpty(equipmentRequestMoveResult.updatedNerIds)) {
            // Refresh reviewer list for all affected NERs
            equipmentRequestMoveResult.updatedNerIds.forEach(requestId -> {
                try {
                    buildReviews(requestId);
                } catch (MessagingException e) {
                    logger.warn("Error refreshing NER reviewers during organization move for id: {}", requestId);
                }
            });
        }

        return equipmentRequestMoveResult.results;
    }


    public List<CheckNerResult> checkNers() {
        String runName = "CheckNers - " + new Date().toString();
        List<EquipmentRequestRef> activeEquipmentRequestRefs = getActiveEquipmentRequestRefs();

        List<CheckNerResult> results = activeEquipmentRequestRefs.stream()
                .map(activeEquipmentRequestRef -> activeEquipmentRequestRef.submittingNodeRef)
                .distinct()
                .map((o)-> ensureActiveNersAreInCorrectNodes(runName, o))
                .flatMap(Collection::stream)
                .collect(Collectors.toList());

        return results;
    }

    private List<EquipmentRequestRef> getActiveEquipmentRequestRefs() {
        return microservice.getActiveEquipmentRequestRefs();
    }

    public InitializationRoutineResult resyncEquipmentRequestWorkflowProcess(InitializationRoutineRef initializationRoutineRef) {
        logger.debug("Running equipmentRequestService.resyncEquipmentRequestWorkflowProcess as part of an initialization routine");
        resyncEquipmentRequestWorkflowProcess(false);
        logger.debug("Completed equipmentRequestService.resyncEquipmentRequestWorkflowProcess as part of an initialization routine");
        return new InitializationRoutineResult(InitializationRoutineResult.EStatus.Completed);
    }

    public void resyncEquipmentRequestWorkflowProcess(boolean runAsync) {
        if (runAsync) {
            runAsync(microservice::resyncEquipmentRequestWorkflowProcess);
        } else {
            microservice.resyncEquipmentRequestWorkflowProcess();
        }
    }

    public InitializationRoutineResult fireAllEquipmentRequestWorkflowDefinitionDRUs(InitializationRoutineRef initializationRoutineRef) {
        microservice.fireAllEquipmentRequestWorkflowDefinitionDRUs();
        return new InitializationRoutineResult(InitializationRoutineResult.EStatus.Completed);
    }

    public List<CheckNerResult> getCheckNersResults() {
        return microservice.getCheckNersResults();
    }

    public void deleteCheckNersResults(String runName) {
        microservice.deleteCheckNersResults(runName);
    }
}
