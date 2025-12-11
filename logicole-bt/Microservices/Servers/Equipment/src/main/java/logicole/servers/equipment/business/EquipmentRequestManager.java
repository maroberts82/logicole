package logicole.servers.equipment.business;

import logicole.common.datamodels.Attachment;
import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.asset.classification.Modality;
import logicole.common.datamodels.asset.classification.ModalityDocumentation;
import logicole.common.datamodels.asset.classification.ModalityRef;
import logicole.common.datamodels.asset.minimumessentialcharacteristics.MinimumEssentialCharacteristicsRef;
import logicole.common.datamodels.equipment.record.EquipmentRecord;
import logicole.common.datamodels.equipment.request.*;
import logicole.common.datamodels.equipment.workflow.definition.CustomCriteria;
import logicole.common.datamodels.equipment.workflow.definition.LevelDefinitionReview;
import logicole.common.datamodels.equipment.workflow.definition.WorkflowDefinition;
import logicole.common.datamodels.equipment.workflow.definition.WorkflowDefinitionRef;
import logicole.common.datamodels.equipment.workflow.definition.WorkflowLevelDefinition;
import logicole.common.datamodels.equipment.workflow.process.*;
import logicole.common.datamodels.equipment.workflow.state.StateRule;
import logicole.common.datamodels.notification.EmailMessage;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.ref.DataReferenceUpdate;
import logicole.common.datamodels.user.CurrentUser;
import logicole.common.datamodels.user.UserProfile;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.util.ListUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.common.servers.nifi.NifiManager;
import logicole.servers.equipment.dao.*;
import logicole.servers.equipment.datamodel.dmlss.DmlssEquipmentRequest;
import org.apache.commons.lang3.BooleanUtils;
import org.bson.types.ObjectId;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.mail.MessagingException;
import javax.validation.constraints.NotNull;

import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

@ApplicationScoped
public class EquipmentRequestManager extends BaseManager {

    private static final String MODALITY_CONSULTANT_ROLE_ID = "618d3b20fdd89641c5b89ceb";
    private static final String MODALITY_CONSULTANT_REVIEW = "Modality Consultant";

    @Inject
    private DeviceDao deviceDao;
    @Inject
    private EquipmentOptionCategoryDao equipmentOptionCategoryDao;
    @Inject
    private EquipmentMountingTypeDao equipmentMountingTypeDao;
    @Inject
    private EquipmentRequestReasonDao equipmentRequestReasonDao;
    @Inject
    private EquipmentManufacturerDao equipmentManufacturerDao;
    @Inject
    private EquipmentTraineeTypeDao equipmentTraineeTypeDao;
    @Inject
    private TraineeLocationTypeDao traineeLocationTypeDao;
    @Inject
    private SiteNerCustomerDao siteNerCustomerDao;
    @Inject
    private EquipmentRequestDao equipmentRequestDao;
    @Inject
    private WorkflowHistoryManager workflowHistoryManager;
    @Inject
    private EquipmentRequestTypeDao equipmentRequestTypeDao;
    @Inject
    private CriticalCodeDao criticalCodeDao;
    @Inject
    private LiteratureTypeDao literatureTypeDao;
    @Inject
    private WorkflowBuilderHelper workflowBuilderHelper;
    @Inject
    private WorkflowProcessingManager workflowProcessingManager;
    @Inject
    private WorkflowProcessingDao workflowProcessingDao;
    @Inject
    private CheckNerResultDao checkNerResultDao;
    @Inject
    private NifiManager nifiManager;
    @Inject
    private EquipmentRecordManager equipmentRecordManager;
    @Inject
    private EquipmentRequestFilterManager equipmentRequestFilterManager;
    @Inject
    private StateRuleValidatorDao stateRuleValidatorDao;
    @Inject
    private StringUtil stringUtil;
    @Inject
    private EquipmentRequestToDmlssMapper equipmentRequestToDmlssMapper;
    @Inject
    private RequestPrioritizationDao requestPrioritizationDao;
    @Inject
    private EquipmentRequestNotificationManager nerNotificationManager;
    @Inject
    private ConfigurationManagerFactory configurationDataManager;
    @Inject
    private RequestValidator requestValidator;
    @Inject
    private WorkflowDefinitionDao workflowDefinitionDao;


    private EquipmentConfigurationManager equipmentConfigurationManager;

    @PostConstruct
    public void setBaseDao() {
        baseMongoDao = equipmentRequestDao;
        equipmentConfigurationManager = configurationDataManager.buildConfigurationManager();
    }

    public List<Device> getDevices() {
        return deviceDao.findCodeAndText();
    }

    public List<Device> getAllDeviceCodes() {
        return deviceDao.getAllDeviceCodes();
    }

    public List<Device> getDevicesByDeviceCodes(List<String> deviceCodes) {
        return deviceDao.getDevicesByDeviceCodes(deviceCodes);
    }

    public List<EquipmentRequestReason> getEquipmentRequestReasons() {
        return equipmentRequestReasonDao.findAll();
    }

    public List<EquipmentManufacturer> getEquipmentManufacturers() {
        return equipmentManufacturerDao.findCodeAndText();
    }

    public List<EquipmentOptionCategory> getEquipmentOptionCategories() {
        return equipmentOptionCategoryDao.findAll();
    }

    public List<EquipmentMountingType> getEquipmentMountingTypes() {
        return equipmentMountingTypeDao.findAll();
    }

    public List<EquipmentTraineeType> getEquipmentTraineeTypes() {
        return equipmentTraineeTypeDao.findAll();
    }

    public List<TraineeLocationType> getTraineeLocationTypes() {
        return traineeLocationTypeDao.findAll();
    }

    public List<SiteNerCustomer> getNerCustomers(String orgName) {
        return siteNerCustomerDao.getCustomersBySiteDodaac(orgName);
    }

    public EquipmentRequest saveUnsubmittedRequest(@NotNull EquipmentRequest request) throws ApplicationException {
        if (!StringUtil.isEmptyOrNull(request.getId())) {
            EquipmentRequest equipmentRequest;
            equipmentRequest = getEquipmentRequest(request.getId());
            if (null != equipmentRequest && !StringUtil.isEmptyOrNull(equipmentRequest.workflowProcessingRef.id)) {
                throw new ApplicationException("Another user already submitted this request.");
            }
        }

        return saveRequest(request);
    }

    public EquipmentRequest saveRequest(@NotNull EquipmentRequest request) {

        generateRequestSequenceNumber(request);
        request.notes.stream().filter(note -> StringUtil.isEmptyOrNull(note.noteId)).forEach(note -> note.noteId = stringUtil.getUUID());
        request.updatedBy = getFullName();
        request.updatedDate = new Date();

        EquipmentRequest persisted = equipmentRequestDao.findById(request.getId());
        if (persisted == null) {
            equipmentRequestDao.insert(request);
        } else {
            recallModalityReviewIfModalityChanged(persisted, request);
            equipmentRequestDao.update(request);
        }

        return request;
    }

    public boolean checkIfMecRefExistsInActiveEquipmentRequests(String mecId) {
        List<EquipmentRequest> activeRecordsWithMecRef = equipmentRequestDao.getEquipmentRequestsByMecId(mecId);
        boolean activeRequestFound = false;
        if (!ListUtil.isEmpty(activeRecordsWithMecRef)) {
            for (EquipmentRequest request : activeRecordsWithMecRef) {
                if (request.workflowProcessingRef != null && !StringUtil.isEmptyOrNull(request.workflowProcessingRef.getId())) {
                    WorkflowProcessing workflowProcess = workflowProcessingManager.getWorkflowProcessById(request.workflowProcessingRef.getId());
                    if (workflowProcess != null && !StringUtil.isEmptyOrNull(workflowProcess.currentStatus)
                            && workflowProcess.currentStatus.equals(EWorkflowLevelStatus.ACTIVE.toString())) {
                        activeRequestFound = true;
                        break;
                    }
                }
            }
        }
        return activeRequestFound;
    }

    public String getFullName() {
        return getCurrentUser().fullName;
    }

    public void generateRequestSequenceNumber(@NotNull EquipmentRequest request) {
        if (request.requestInformation.requestNumber == null || request.requestInformation.requestNumber.equals("")) {
            request.requestInformation.requestNumber = stringUtil.getUniqueIdentifier();
        }
    }

    private void recallModalityReviewIfModalityChanged(EquipmentRequest persisted, EquipmentRequest request) {
        ModalityRef oldModalityRef = (persisted.acquisitionInformation != null && persisted.acquisitionInformation.modalityRef != null) ?
                persisted.acquisitionInformation.modalityRef : new ModalityRef();

        ModalityRef newModalityRef = (request.acquisitionInformation != null && request.acquisitionInformation.modalityRef != null) ?
                request.acquisitionInformation.modalityRef : new ModalityRef();

        if ((StringUtil.isEmptyOrNull(oldModalityRef.getId()) && !StringUtil.isEmptyOrNull(newModalityRef.getId()))
                || (!StringUtil.isEmptyOrNull(oldModalityRef.getId()) && !oldModalityRef.getId().equals(newModalityRef.getId()))) {
            workflowProcessingManager.recallReviewByRequestIdAndReview(persisted.getId(), MODALITY_CONSULTANT_REVIEW);
        }
    }

    public EquipmentRequest getEquipmentRequest(String id) {
        return equipmentRequestDao.findById(id);
    }

    public List<Attachment> removeAttachment(String requestId, @NotNull String fileId) {
        EquipmentRequest equipmentRequest = getEquipmentRequest(requestId);

        // Request was not saved in the db yet
        if (equipmentRequest == null) {
            return null;
        }

        int attachmentIndex = 0;
        Attachment removeAttachment = null;

        List<Attachment> attachments = equipmentRequest.attachments;
        for (Attachment attachment : attachments) {
            if (attachment.fileRef != null && attachment.fileRef.fileId.equalsIgnoreCase(fileId)) {
                removeAttachment = attachment;
                // If the attachment is in the suggested source remove it from there too.
                for (SuggestedSource source : equipmentRequest.requestInformation.suggestedSources) {
                    if (source.justificationLetter != null && source.justificationLetter.fileRef.fileId.equalsIgnoreCase(fileId)) {
                        source.justificationLetter = null;
                    }
                }
                break;
            } else {
                attachmentIndex++;
            }
        }

        List<Attachment> returnAttach = new ArrayList<>();
        if (null != removeAttachment) {
            attachments.remove(attachmentIndex);
            equipmentRequest.updatedBy = getFullName();
            equipmentRequest.updatedDate = new Date();
            returnAttach = (equipmentRequestDao.save(equipmentRequest)).attachments;
        }

        return returnAttach;
    }

    public Attachment saveAttachment(String requestId, Attachment attachmentToSave) {
        EquipmentRequest equipmentRequest = getEquipmentRequest(requestId);
        Attachment returnVal = new Attachment();


        if (null != equipmentRequest) {
            boolean attachmentFound = false;
            //This is updating the existing attachment with a new description
            for (int i = 0; i < equipmentRequest.attachments.size(); i++) {
                if (attachmentToSave.fileRef.fileId.equals(equipmentRequest.attachments.get(i).fileRef.fileId)) {
                    equipmentRequest.attachments.set(i, attachmentToSave);
                    attachmentFound = true;
                    break;
                }
            }
            //This is adding the attachment to the array if it doesn't already exist
            if (!attachmentFound) {
                equipmentRequest.attachments.add(attachmentToSave);
            }
            equipmentRequest = equipmentRequestDao.save(equipmentRequest);


            // Return the updated attachment
            for (int i = 0; i < equipmentRequest.attachments.size(); i++) {
                if (attachmentToSave.fileRef.fileId.equals(equipmentRequest.attachments.get(i).fileRef.fileId)) {
                    returnVal = equipmentRequest.attachments.get(i);
                    break;
                }
            }

        }

        return returnVal;
    }

    public EquipmentRequest saveRequestCustomerInfo(@NotNull EquipmentRequest request) {
        EquipmentRequest equipmentRequest = equipmentRequestDao.findById(request.getId());

        RequestInformation riIn = request.requestInformation;
        RequestInformation requestInformation = equipmentRequest.requestInformation;

        requestInformation.customer = riIn.customer;
        requestInformation.requestor = riIn.requestor;

        setCommonRequestData(request, equipmentRequest, "Customer information updated");
        equipmentRequestDao.update(equipmentRequest);
        return equipmentRequest;
    }

    void setCommonRequestData(EquipmentRequest requestIn, EquipmentRequest equipmentRequest, String section) {
        String levelName = null;
        equipmentRequest.attachments = requestIn.attachments;
        equipmentRequest.catalogItem = requestIn.catalogItem;
        equipmentRequest.notes = requestIn.notes;
        equipmentRequest.totalOtherCost = requestIn.totalOtherCost;
        equipmentRequest.totalRequisitionCost = requestIn.totalRequisitionCost;
        equipmentRequest.updatedBy = getFullName();
        equipmentRequest.updatedDate = new Date();
        if (null != equipmentRequest.workflowProcessingRef.id) {
            WorkflowProcessing workflowProcessing = workflowProcessingManager.getWorkflowProcessById(equipmentRequest.workflowProcessingRef.id);
            WorkflowLevelProcessing workflowLevelProcessing = workflowBuilderHelper.getLevel(workflowProcessing);
            levelName = workflowLevelProcessing.levelName;
        }
        workflowHistoryManager.addHistory(equipmentRequest, levelName, "DataChange", section);
    }

    public EquipmentRequest saveRequestEquipmentInfo(@NotNull EquipmentRequest request) {
        EquipmentRequest equipmentRequest = equipmentRequestDao.findById(request.getId());

        RequestInformation riIn = request.requestInformation;
        RequestInformation requestInformation = equipmentRequest.requestInformation;
        AcquisitionInformation acquisitionInformationIn = request.acquisitionInformation;
        MaintenanceInformation maintenanceInformationIn = request.maintenanceInformation;
        MaintenanceInformation maintenanceInformation = equipmentRequest.maintenanceInformation;

        // This is to set the facility information because some data is determined by the requirements
        saveFacilities(request);
        recallModalityReviewIfModalityChanged(equipmentRequest, request);

        requestInformation.equipment = riIn.equipment;
        requestInformation.products = riIn.products;
        requestInformation.catalogItem = riIn.catalogItem;
        requestInformation.quantityRequested = riIn.quantityRequested;
        requestInformation.replacedItems = riIn.replacedItems;
        requestInformation.equipmentRequirements = riIn.equipmentRequirements;

        equipmentRequest.acquisitionInformation = acquisitionInformationIn;

        //This field is determined by the item selected so if the item is saved this field needs to be saved also
        maintenanceInformation.acceptanceInspection = maintenanceInformationIn.acceptanceInspection;

        setCommonRequestData(request, equipmentRequest, "Equipment information updated");

        equipmentRequestDao.update(equipmentRequest);

        return equipmentRequest;
    }

    public EquipmentRequest saveFacilities(@NotNull EquipmentRequest request) {
        EquipmentRequest equipmentRequest = equipmentRequestDao.findById(request.getId());

        equipmentRequest.facilityInformation = request.facilityInformation;
        setCommonRequestData(request, equipmentRequest, "Facilities information updated");

        equipmentRequestDao.update(equipmentRequest);

        return equipmentRequest;
    }

    public EquipmentRequest saveRequestExtraItems(@NotNull EquipmentRequest request) {
        EquipmentRequest equipmentRequest = equipmentRequestDao.findById(request.getId());

        RequestInformation riIn = request.requestInformation;
        RequestInformation requestInformation = equipmentRequest.requestInformation;

        requestInformation.extraItems = riIn.extraItems;

        setCommonRequestData(request, equipmentRequest, "Supplementary items updated");

        equipmentRequestDao.update(equipmentRequest);

        return equipmentRequest;
    }

    public EquipmentRequest saveRequestInfo(@NotNull EquipmentRequest request) {
        EquipmentRequest equipmentRequest = equipmentRequestDao.findById(request.getId());

        RequestInformation riIn = request.requestInformation;
        RequestInformation requestInformation = equipmentRequest.requestInformation;

        requestInformation.requestTitle = riIn.requestTitle;
        requestInformation.requestNumber = riIn.requestNumber;
        requestInformation.requestType = riIn.requestType;
        requestInformation.requestReason = riIn.requestReason;
        requestInformation.criticalCode = riIn.criticalCode;
        requestInformation.missionImpact = riIn.missionImpact;
        requestInformation.description = riIn.description;
        requestInformation.requestedDeliveryDate = riIn.requestedDeliveryDate;
        requestInformation.requestedDeliveryDateReason = riIn.requestedDeliveryDateReason;
        requestInformation.replacedItems = riIn.replacedItems;

        setCommonRequestData(request, equipmentRequest, "Request information updated");

        equipmentRequestDao.update(equipmentRequest);

        return equipmentRequest;
    }

    public EquipmentRequest saveRequestSourceOfSupply(@NotNull EquipmentRequest request) {
        EquipmentRequest equipmentRequest = equipmentRequestDao.findById(request.getId());

        RequestInformation riIn = request.requestInformation;
        RequestInformation requestInformation = equipmentRequest.requestInformation;

        requestInformation.suggestedSources = riIn.suggestedSources;
        //If a justification letter was added or removed this will save it in the attachments array
        equipmentRequest.attachments = request.attachments;

        setCommonRequestData(request, equipmentRequest, "Suggested sources updated");

        equipmentRequestDao.update(equipmentRequest);

        return equipmentRequest;
    }

    public EquipmentRequest saveRequestTraining(@NotNull EquipmentRequest request) {
        EquipmentRequest equipmentRequest = equipmentRequestDao.findById(request.getId());

        RequestInformation riIn = request.requestInformation;
        RequestInformation requestInformation = equipmentRequest.requestInformation;

        requestInformation.training = riIn.training;

        setCommonRequestData(request, equipmentRequest, "Training information updated");

        equipmentRequestDao.update(equipmentRequest);
        return equipmentRequest;
    }

    public EquipmentRequest saveSafety(@NotNull EquipmentRequest request) {
        EquipmentRequest equipmentRequest = equipmentRequestDao.findById(request.getId());

        equipmentRequest.safetyInformation = request.safetyInformation;
        setCommonRequestData(request, equipmentRequest, "Safety information updated");

        equipmentRequestDao.update(equipmentRequest);

        return equipmentRequest;
    }

    public EquipmentRequest saveRequestTechnology(@NotNull EquipmentRequest request) {
        EquipmentRequest equipmentRequest = equipmentRequestDao.findById(request.getId());

        equipmentRequest.technologyInformation = request.technologyInformation;
        setCommonRequestData(request, equipmentRequest, "Technology information updated");

        equipmentRequestDao.update(equipmentRequest);

        return equipmentRequest;
    }

    public AcquisitionInformation buildModalityDocumentationList(Modality modality) {
        AcquisitionInformation acquisitionInformation = new AcquisitionInformation();

        if (!StringUtil.isEmptyOrNull(modality.getId())) {
            acquisitionInformation.modalityRef = modality.getRef();
            acquisitionInformation.acquisitionRequirements = new ArrayList<>();

            if (!ListUtil.isEmpty(modality.documentationRequirements)) {
                for (ModalityDocumentation doc : modality.documentationRequirements) {
                    AcquisitionRequirement acquisitionRequirement = new AcquisitionRequirement();
                    acquisitionRequirement.name = doc.name;
                    acquisitionRequirement.required = true;
                    if (!StringUtil.isEmptyOrNull(doc.location)) {
                        acquisitionRequirement.location = doc.location;
                    }
                    acquisitionInformation.acquisitionRequirements.add(acquisitionRequirement);
                }
            }
        }

        return acquisitionInformation;
    }

    public List<EquipmentRequestType> getEquipmentRequestTypes() {
        return equipmentRequestTypeDao.findAll();
    }

    public List<RequestCriticality> getCriticalCodes(String milServiceId) {
        String serviceAgencyCode = milServiceId;
        if (!StringUtil.isEmptyOrNull(serviceAgencyCode)) {
            serviceAgencyCode = serviceAgencyCode.trim();
        }
        List<RequestCriticality> recordsFound;
        if (!StringUtil.isEmptyOrNull(serviceAgencyCode)) {
            recordsFound = criticalCodeDao.findByServiceAgencyCode(serviceAgencyCode);
        } else {
            //Using army for now if milServiceId is not found; aka, DoD level
            recordsFound = criticalCodeDao.findByServiceAgencyCode("DA");
        }

        return recordsFound;
    }

    public List<LiteratureType> getLiteratureTypes() {
        return literatureTypeDao.findAll();
    }

    public boolean getCustomCriteriaMet(List<CustomCriteria> customCriteria, String requestId) {
        return equipmentRequestDao.getCustomCriteriaMet(customCriteria, requestId);
    }

    public EquipmentRequest sendEquipmentRequestToDmlss(EquipmentRequest equipmentRequest) throws ApplicationException {
        DmlssEquipmentRequest dmlssNer = equipmentRequestToDmlssMapper.mapNer(equipmentRequest);
        String stringRequest = jsonToString(dmlssNer);
        nifiManager.sendEquipmentRequestToDmlss(stringRequest);
        return equipmentRequest;
    }

    private <T> String jsonToString(T obj) throws ApplicationException {
        String req;
        com.fasterxml.jackson.databind.ObjectMapper jmapper = new com.fasterxml.jackson.databind.ObjectMapper();
        try {
            req = jmapper.writeValueAsString(obj);
        } catch (IOException e) {
            throw new ApplicationException("Error converting request to json");
        }
        return req;
    }


    public EquipmentRecord verifyEcn(@NotNull String ecn, @NotNull String customerId, String organizationId) throws ApplicationException {
        EquipmentRecord equipmentRecordToReturn;
        EquipmentRecord equipmentRecord = equipmentRecordManager.getSiteEquipmentRecordByEcnAndCustomerId(ecn, customerId, organizationId);

        //If that ecn doesn't belong to the customer
        if (null == equipmentRecord) {
            throw new ApplicationException(ecn + " is not a valid ECN for " + customerId);
        } else if (equipmentRecord.deleteInd.equals("Y")) {
            throw new ApplicationException("This equipment item is inactive. Only active equipment can be replaced.");
        } else {
            equipmentRecordToReturn = equipmentRecord;
        }

        return equipmentRecordToReturn;
    }

    public EquipmentRequest deleteRequest(EquipmentRequest equipmentRequest) {
        equipmentRequestDao.deleteById(equipmentRequest.getId());
        return null;
    }

    public EquipmentRequest saveRequestMaintenance(@NotNull EquipmentRequest request) {
        EquipmentRequest equipmentRequest = equipmentRequestDao.findById(request.getId());

        RequestInformation riIn = request.requestInformation;
        RequestInformation riDo = equipmentRequest.requestInformation;

        equipmentRequest.maintenanceInformation = request.maintenanceInformation;
        riDo.extraItems = riIn.extraItems;
        riDo.training = riIn.training;
        setCommonRequestData(request, equipmentRequest, "Maintenance information updated");

        return equipmentRequestDao.update(equipmentRequest);
    }

    public List<StateRule> loadStateRules() {
        return stateRuleValidatorDao.findAll();
    }

    public EquipRequestDashboardInfo getEquipRequestDashboardInfo(CurrentUser currentUser) {
        EquipRequestDashboardInfo equipRequestDashboardInfo = new EquipRequestDashboardInfo();
        List<String> emptyOrgIds = new ArrayList<>();
        List<RequestTable> requests;
        requests = equipmentRequestFilterManager.getEquipmentRequests(RequestParameter.MY_REQUESTS, false,
                currentUser.profile.roleRefs, emptyOrgIds, "");
        equipRequestDashboardInfo.myRequestsQty = requests.size();

        requests = equipmentRequestFilterManager.getEquipmentRequests(RequestParameter.MY_ORGS_REQUESTS, false,
                currentUser.profile.roleRefs, emptyOrgIds, "");
        equipRequestDashboardInfo.myOrganizationQty = requests.size();

        requests = equipmentRequestFilterManager.getEquipmentRequests(RequestParameter.MY_ACTION_REQUIRED, false,
                currentUser.profile.roleRefs, emptyOrgIds, "");
        equipRequestDashboardInfo.actionRequiredQty = requests.size();

        requests = equipmentRequestFilterManager.getEquipmentRequests(RequestParameter.REVIEW_ALL, false,
                currentUser.profile.roleRefs, emptyOrgIds, "");
        equipRequestDashboardInfo.underReviewQty = requests.size();

        return equipRequestDashboardInfo;
    }

    // Used by the Equipment Testing page only
    public EquipmentRequest sendEquipmentRequestToDmlssbyId(String requestId) throws ApplicationException {
        EquipmentRequest equipRequestIn = equipmentRequestDao.findById(requestId);
        return sendEquipmentRequestToDmlss(equipRequestIn);
    }

    // Used by the Equipment Testing page only
    public EquipmentRequest sendEquipmentRequestToDMLSSByReqNum(String reqNum) throws ApplicationException {
        EquipmentRequest equipRequestIn = equipmentRequestDao.findByRequestNumber(reqNum);
        return sendEquipmentRequestToDmlss(equipRequestIn);
    }

    // Used by the Equipment Testing page currently
    public EquipmentRequest getEquipmentRequestByReqNum(String reqNum) {
        return equipmentRequestDao.findByRequestNumber(reqNum);
    }

    public List<RequestPrioritization> getPrioritizedRequestPrioritization() {
        String orgId = requestData.getCurrentUserRef().currentOrgId;
        List<RequestPrioritization> returnList = new ArrayList<>();

        List<RequestPrioritization> persistedRequestPrioritizationList = requestPrioritizationDao.getPrioritized(orgId);
        Collections.sort(persistedRequestPrioritizationList);
        persistedRequestPrioritizationList.addAll(getUnprioritizedRequestPrioritization());

        if (!ListUtil.isEmpty(persistedRequestPrioritizationList)) {
            List<String> persistedRequestIds = persistedRequestPrioritizationList.stream()
                    .map(persistedRequestPrioritization -> persistedRequestPrioritization.equipmentRequestId)
                    .collect(Collectors.toList());

            List<EquipmentRequest> persistedRequestList = equipmentRequestDao.findByIds(persistedRequestIds);

            persistedRequestPrioritizationList.forEach(persistedPrioritization -> persistedRequestList.forEach(persistedRequest -> {
                if (persistedRequest.getId().equals(persistedPrioritization.equipmentRequestId)) {
                    // Fields that can change during the NER's lifecycle
                    persistedPrioritization.equipmentRequestTitle = persistedRequest.requestInformation.requestTitle;
                    persistedPrioritization.criticalCode = persistedRequest.requestInformation.criticalCode;
                    persistedPrioritization.requestTotal = new MonetaryValue(persistedRequest.totalRequisitionCost);
                    persistedPrioritization.nomenclature = persistedRequest.requestInformation.equipment.nomenclature;

                    if (persistedRequest.requestInformation.customer != null) {
                        if (!StringUtil.isEmptyOrNull(persistedRequest.requestInformation.customer.customerId) && !StringUtil.isEmptyOrNull(persistedRequest.requestInformation.customer.customerName)) {
                            persistedPrioritization.customer = persistedRequest.requestInformation.customer.customerId + " - " + persistedRequest.requestInformation.customer.customerName;
                        }
                    }

                    if (!StringUtil.isEmptyOrNull(persistedRequest.workflowProcessingRef.dmlssStatus)) {
                        persistedPrioritization.requestDmlssStatus = persistedRequest.workflowProcessingRef.dmlssStatus;
                    } else {
                        persistedPrioritization.requestDmlssStatus = "";
                    }

                    returnList.add(persistedPrioritization);
                }
            }));

            List<WorkflowProcessing> persistedWorkflowProcessingList = workflowProcessingManager.getByRequestIds(persistedRequestIds);

            returnList.forEach(returnListPrioritization -> persistedWorkflowProcessingList.forEach(persistedWorkflowProcessing -> {
                if (persistedWorkflowProcessing.getId().equals(returnListPrioritization.equipmentRequestId)) {
                    // Field that can change during the NER's lifecycle
                    returnListPrioritization.requestStatus = persistedWorkflowProcessing.currentStatus;
                }
            }));
        }

        return returnList;
    }

    private void refreshSequenceNumbers() {
        String orgId = requestData.getCurrentUserRef().currentOrgId;
        List<RequestPrioritization> requestPrioritizations = requestPrioritizationDao.getPrioritized(orgId);

        if (!ListUtil.isEmpty(requestPrioritizations)) {
            for (int i = 0; i < requestPrioritizations.size(); i++) {
                requestPrioritizations.get(i).sequence = i;
            }
            requestPrioritizationDao.updateAll(requestPrioritizations);
        }
    }

    public List<RequestPrioritization> getUnprioritizedRequestPrioritization() {
        String orgId = requestData.getCurrentUserRef().currentOrgId;
        return requestPrioritizationDao.getUnPrioritized(orgId);
    }

    public int updatePrioritizedRequests(List<RequestPrioritization> items) {
        return requestPrioritizationDao.updateAll(items);
    }

    public RequestPrioritization getRequestPrioritizationByRequestId(String requestId) {
        RequestPrioritization requestPrioritization = new RequestPrioritization();
        RequestPrioritization persistedRequestPrioritization = requestPrioritizationDao.getRequestPrioritizationByRequestId(requestId);

        if (persistedRequestPrioritization != null) {
            requestPrioritization = persistedRequestPrioritization;
        }
        return requestPrioritization;
    }

    public List<RequestPrioritization> sendPrioritizedRequestsToDmlss(List<RequestPrioritization> prioritizations) throws ApplicationException {
        requestValidator.validateSendOrCancelPriority(prioritizations);
        updatePrioritizedRequests(prioritizations);
        for (RequestPrioritization item : prioritizations) {
            if (item.selected) {
                EquipmentRequest request = getEquipmentRequest(item.equipmentRequestId);
                workflowProcessingManager.updateDmlssStatus(request.workflowProcessingRef.id,
                        EDmlssStatus.SENT_TO_DMLSS.toString());
                request.workflowProcessingRef = workflowProcessingManager.getWorkflowProcessById(request.workflowProcessingRef.id).getRef();
                request.updatedDate = new Date();
                equipmentRequestDao.save(request);
                this.sendEquipmentRequestToDmlss(request);
            }
        }
        refreshSequenceNumbers();
        return getPrioritizedRequestPrioritization();
    }

    public List<EquipmentRequest> getEquipmentRequestsByWorflowProcessing(String id) {
        return equipmentRequestDao.getEquipmentRequestsByWorflowProcessing(id);
    }

    public void updateEquipmentRequestWorkflowProcessing(String id, WorkflowProcessingRef workflowProcessingRef) {
        equipmentRequestDao.updateEquipmentRequestWorkflowProcessing(id, workflowProcessingRef);
    }

    public void updateMecRefInEquipmentRequests(MinimumEssentialCharacteristicsRef mecRef) {
        equipmentRequestDao.updateMecRefInEquipmentRequests(mecRef);
    }

    public void removeMecRefFromEquipmentRequests(MinimumEssentialCharacteristicsRef mecRef) {
        equipmentRequestDao.removeMecRefFromEquipmentRequests(mecRef);
    }

    public Double getValueOfRequestsSentToDmlss(Date startDate, Date endDate) {
        String orgId = requestData.getCurrentUserRef().currentOrgId;
        return equipmentRequestDao.getValueOfRequestsSentToDmlss(orgId, startDate, endDate);
    }

    public List<RequestPrioritization> cancelPrioritization(List<RequestPrioritization> items) {
        requestValidator.validateSendOrCancelPriority(items);
        updatePrioritizedRequests(items);
        for (RequestPrioritization item : items) {
            if (item.selected) {
                EquipmentRequest request = getEquipmentRequest(item.equipmentRequestId);

                workflowProcessingManager.updateDmlssStatus(request.workflowProcessingRef.id,
                        EDmlssStatus.CANCELLED_AT_PRIORITIZATION.toString());
                request.workflowProcessingRef = workflowProcessingManager.getWorkflowProcessById(request.workflowProcessingRef.id).getRef();
                request.updatedDate = new Date();
                equipmentRequestDao.save(request);
            }
        }
        refreshSequenceNumbers();
        return getPrioritizedRequestPrioritization();
    }

    public List<RequestPrioritization> removeRequestPrioritization(String id) {
        requestValidator.validateRemovePriority(id);
        requestPrioritizationDao.deleteById(id);
        refreshSequenceNumbers();
        return getPrioritizedRequestPrioritization();
    }

    public EquipmentRequest getNewEquipmentRequest() {
        EquipmentRequest request = new EquipmentRequest();
        request._id = new ObjectId();
        return request;
    }

    public List<EquipmentRequest> updateSiteNerCustomer(List<SiteNerCustomer> siteNerCustomerList) {
        List<EquipmentRequest> requestsToUpdate = new ArrayList<>();
        for (SiteNerCustomer newSiteNerCustomer : siteNerCustomerList) {
            List<SiteNerCustomer> existingRecords = siteNerCustomerDao.findExisitingNerCustomer(newSiteNerCustomer);
            Boolean isDeleted = "Y".equalsIgnoreCase(newSiteNerCustomer.deleteInd);
            if (existingRecords.size() == 0 && !isDeleted) {
                siteNerCustomerDao.insert(newSiteNerCustomer);
            } else if (existingRecords.size() > 0) {
                SiteNerCustomer existingRecord = existingRecords.get(0);
                newSiteNerCustomer._id = existingRecord._id;

                if (isDeleted) {
                    siteNerCustomerDao.deleteById(newSiteNerCustomer.getId());
                    requestsToUpdate.addAll(updateNerWithNewCustomerData(newSiteNerCustomer));
                } else if (!newSiteNerCustomer.custodianFirstName.equals(existingRecord.custodianFirstName) ||
                        !newSiteNerCustomer.custodianLastName.equals(existingRecord.custodianLastName) ||
                        !newSiteNerCustomer.custodianPhoneNum.equals(existingRecord.custodianPhoneNum) ||
                        !newSiteNerCustomer.customerId.equals(existingRecord.customerId) ||
                        !newSiteNerCustomer.customerName.equals(existingRecord.customerName) ||
                        !newSiteNerCustomer.customerSerial.equals(existingRecord.customerSerial) ||
                        !newSiteNerCustomer.siteDodaac.equals(existingRecord.siteDodaac)) {
                    SiteNerCustomer updatedCustomer = siteNerCustomerDao.update(newSiteNerCustomer);
                    requestsToUpdate.addAll(updateNerWithNewCustomerData(updatedCustomer));
                }
            }
        }
        return requestsToUpdate;
    }

    public List<EquipmentRequest> updateNerWithNewCustomerData(SiteNerCustomer siteNerCustomer) {
        List<EquipmentRequest> equipmentRequests = equipmentRequestDao.findByCustomer(siteNerCustomer.getId());
        List<EquipmentRequest> requestsToUpdate = new ArrayList<>();
        for (EquipmentRequest equipmentRequest : equipmentRequests) {
            WorkflowProcessing workflowProcessing = new WorkflowProcessing();
            if (equipmentRequest.workflowProcessingRef.id != null) {
                workflowProcessing = workflowProcessingManager.getWorkflowProcessById(equipmentRequest.workflowProcessingRef.id);
            }
            // If the request is still active then update otherwise do nothing
            if ((null != workflowProcessing._id && !workflowProcessing.isCompleted) ||
                    workflowProcessing._id == null) {
                if ("N".equalsIgnoreCase(siteNerCustomer.deleteInd)) {
                    equipmentRequest.requestInformation.customer.id = siteNerCustomer.getId();
                    equipmentRequest.requestInformation.customer.custodianFirstName = siteNerCustomer.custodianFirstName;
                    equipmentRequest.requestInformation.customer.custodianLastName = siteNerCustomer.custodianLastName;
                    equipmentRequest.requestInformation.customer.custodianPhoneNum = siteNerCustomer.custodianPhoneNum;
                    equipmentRequest.requestInformation.customer.customerId = siteNerCustomer.customerId;
                    equipmentRequest.requestInformation.customer.customerName = siteNerCustomer.customerName;
                    equipmentRequest.requestInformation.customer.customerSerial = siteNerCustomer.customerSerial;
                    equipmentRequest.requestInformation.customer.siteDodaac = siteNerCustomer.siteDodaac;
                } else {
                    equipmentRequest.requestInformation.customer = null;
                    // Only return the requests that have been submitted
                    if (null != workflowProcessing._id) {
                        requestsToUpdate.add(equipmentRequest);
                    }
                }
                equipmentRequestDao.update(equipmentRequest);
            }
        }
        return requestsToUpdate;
    }

    public List<EmailMessage> notifyUsersOfDeletedCustomer(String id, Map<String, UserProfile> userProfileMap) throws MessagingException {
        List<EmailMessage> messages = new ArrayList<>();
        EquipmentRequest request = getEquipmentRequest(id);
        if (request != null) {
            messages = nerNotificationManager.notifyManagerOfChange(request, userProfileMap);
        }
        return messages;
    }

    public List<String> getDocumentTypes() {
        return equipmentConfigurationManager.getDocumentTypes();
    }

    public List<WorkflowProcessing> getNERPendingConsultantReviewsByDeviceCodes(List<String> deviceCodes, String orgId) {
        List<String> requestIds = equipmentRequestDao.getEquipmentRequestByDeviceCodesAndOrg(deviceCodes, orgId)
                .stream().map(EquipmentRequest::getId).collect(Collectors.toList());
        return workflowProcessingManager.getWorkflowsByPendingRoleId(requestIds, MODALITY_CONSULTANT_ROLE_ID);
    }

    public List<WorkflowProcessing> getNERPendingConsultantReviewsByDeviceCodesAndConsultantId(List<String> deviceCodes, String consultantId, String orgId) {
        List<String> requestIds = equipmentRequestDao.getEquipmentRequestByDeviceCodesAndOrg(deviceCodes, orgId)
                .stream().map(EquipmentRequest::getId).collect(Collectors.toList());
        return workflowProcessingManager.getWorkflowsByPendingRoleIdAndConsultantId(requestIds, consultantId, MODALITY_CONSULTANT_ROLE_ID);
    }

    @Override
    public void processDataReferenceUpdate(DataReferenceUpdate dataReferenceUpdate) {
        switch (dataReferenceUpdate.getRefObjectName()) {
            case "ModalityRef":
                ModalityRef modalityRef = jsonUtil.tryDeserialize(dataReferenceUpdate.getObject(), ModalityRef.class);
                if (BooleanUtils.isNotTrue(dataReferenceUpdate.getEntityDeleted())) {
                    equipmentRequestDao.updateModalityRefs(modalityRef);
                }
                break;
            case "OrganizationRef":
                OrganizationRef organizationRef = jsonUtil.tryDeserialize(dataReferenceUpdate.getObject(), OrganizationRef.class);
                if (BooleanUtils.isNotTrue(dataReferenceUpdate.getEntityDeleted())) {
                    equipmentRequestDao.updateOrganizationRefs(organizationRef);
                    workflowProcessingDao.updateOrganizationRefs(organizationRef);
                }
                break;
            case "WorkflowProcessingRef":
                WorkflowProcessingRef workflowProcessingRef = jsonUtil.tryDeserialize(dataReferenceUpdate.getObject(), WorkflowProcessingRef.class);
                equipmentRequestDao.updateWorkflowProcessingRefs(workflowProcessingRef);
                break;

            case "WorkflowDefinitionRef":
                WorkflowDefinitionRef workflowDefinitionRef = jsonUtil.tryDeserialize(dataReferenceUpdate.getObject(), WorkflowDefinitionRef.class);
                workflowProcessingDao.updateWorkflowDefinitionRefs(workflowDefinitionRef);
                break;

        }
    }

    public List<EquipmentRequest> getActiveEquipmentRequestsSubmittedByOrg(String orgId) {
        return equipmentRequestDao.getActiveEquipmentRequestsSubmittedByOrg(orgId);
    }

    public List<EquipmentRequestRef> getActiveEquipmentRequestRefs() {
        return equipmentRequestDao.getActiveEquipmentRequests()
                .stream()
                .map(EquipmentRequest::getRef)
                .collect(Collectors.toList());
    }

    public void resyncEquipmentRequestWorkflowProcess() {
        workflowProcessingDao.sendAllRefUpdates();
    }

    public EquipmentRequestMoveResult updateEquipmentRequestInResponseToSubmitterMoving(EquipmentRequestMoveData equipmentRequestMoveData) {
        String runName = equipmentRequestMoveData.runName;
        if (runName == null) runName = "CheckNers - " + new Date().toString();

        EquipmentRequestMoveResult moveResult = new EquipmentRequestMoveResult();

        WorkflowDefinition workflowDefinition = workflowDefinitionDao.findById(equipmentRequestMoveData.workflowDefinitionId);

        if (workflowDefinition == null) {
            moveResult.results.add(storeCheckNerResult(equipmentRequestMoveData.runName, String.format("Could not find a workflow definition with id %s that was used by organization %s (%s)", equipmentRequestMoveData.runName, equipmentRequestMoveData.workflowDefinitionId, equipmentRequestMoveData.submittingOrganizationRef.name, equipmentRequestMoveData.submittingOrganizationRef.id)));
            return moveResult;
        }

        WorkflowDefinitionRef workflowDefinitionRef = workflowDefinition.getRef();

        List<EquipmentRequest> equipmentRequests = getActiveEquipmentRequestsSubmittedByOrg(equipmentRequestMoveData.submittingOrganizationRef.id);

        for (EquipmentRequest equipmentRequest : equipmentRequests) {
            try {
                boolean hasChanged = false;
                WorkflowProcessing workflowProcessing = workflowProcessingDao.findById(equipmentRequest.getId());

                if (workflowProcessing == null) {
                    moveResult.results.add(storeCheckNerResult(runName, String.format("Could not find a workflow processing document for equipment request %s (%s)", equipmentRequest.requestInformation.requestNumber, equipmentRequest.getId())));
                    continue;
                }

                WorkflowLevelProcessing currentWorkflowLevelProcessing = workflowProcessing.getCurrentLevel();

                equipmentRequest.requestInformation.submitter.nodeRef = equipmentRequestMoveData.submittingOrganizationRef;

                if (workflowProcessing.workflowDefinitionRef.equals(workflowDefinitionRef) == false) {
                    moveResult.results.add(storeCheckNerResult(runName, String.format("Changing workflow definition from %s to %s for equipment request %s (%s) submitted by %s (%s)",
                            workflowProcessing.workflowDefinitionRef.id,
                            workflowDefinitionRef.id,
                            equipmentRequest.requestInformation.requestTitle,
                            equipmentRequest.requestInformation.requestNumber,
                            equipmentRequestMoveData.submittingOrganizationRef.name,
                            equipmentRequestMoveData.submittingOrganizationRef.id)));

                    workflowProcessing.workflowDefinitionRef = workflowDefinitionRef;

                    for (WorkflowLevelProcessing workflowLevelProcessing : workflowProcessing.levels) {
                        WorkflowLevelDefinition workflowLevelDefinition = workflowDefinition.levelDefinitions.get(workflowLevelProcessing.levelId);
                        workflowLevelProcessing.levelName = workflowLevelDefinition.name;
                        workflowLevelProcessing.nodeTypeRef = workflowLevelDefinition.nodeTypeRef;
                        if (workflowLevelProcessing.levelId < currentWorkflowLevelProcessing.levelId) {
                            workflowLevelProcessing.nodeRef = equipmentRequestMoveData.organizationRefMap.get(workflowLevelProcessing.levelId);
                        }
                        workflowLevelProcessing.reviews = mapToNewReviews(workflowLevelDefinition.levelDefinitionReviews, workflowLevelProcessing.reviews);
                    }

                    hasChanged = true;
                }

                OrganizationRef correctOrganizationRef = equipmentRequestMoveData.organizationRefMap.get(workflowProcessing.currentLevelId);
                if (correctOrganizationRef.equals(currentWorkflowLevelProcessing.nodeRef) == false) {

                    moveResult.results.add(storeCheckNerResult(runName, String.format("Changing currentNode from %s (%s) to %s (%s) for equipment request %s (%s) submitted by %s (%s)",
                            workflowProcessing.currentNodeRef.name,
                            workflowProcessing.currentNodeRef.id,
                            correctOrganizationRef.name,
                            correctOrganizationRef.id,
                            equipmentRequest.requestInformation.requestTitle,
                            equipmentRequest.requestInformation.requestNumber,
                            equipmentRequestMoveData.submittingOrganizationRef.name,
                            equipmentRequestMoveData.submittingOrganizationRef.id)));

                    currentWorkflowLevelProcessing.nodeRef = correctOrganizationRef;
                    workflowProcessing.currentNodeRef = currentWorkflowLevelProcessing.nodeRef;

                    hasChanged = true;
                }

                if (hasChanged) {
                    workflowProcessingDao.update(workflowProcessing);
                    EquipmentRequest updatedEquipmentRequest = equipmentRequestDao.update(equipmentRequest);
                    moveResult.updatedNerIds.add(updatedEquipmentRequest.getId());
                }
            } catch (Exception e) {
                moveResult.results.add(storeCheckNerResult(runName, String.format("Could not process equipment request %s (%s) due to error %s", equipmentRequest.requestInformation.requestNumber, equipmentRequest.getId(), e.getMessage())));
                logger.error(e);
                continue;
            }
        }
        return moveResult;
    }

    public CheckNerResult storeCheckNerResult(String runName, String result) {
        CheckNerResult checkNerResult = new CheckNerResult(runName, result);
        checkNerResultDao.insert(checkNerResult);
        return checkNerResult;
    }

    public List<CheckNerResult> getCheckNersResults() {
        return checkNerResultDao.findAll();
    }

    public void deleteCheckNersResults(String runName) {
        checkNerResultDao.deleteNerResultsForRunName(runName);
    }


    public void fireAllEquipmentRequestWorkflowDefintionDRUs() {
        workflowDefinitionDao.sendAllRefUpdates();
    }

    private List<Review> mapToNewReviews(List<LevelDefinitionReview> levelDefinitionReviews, List<Review> reviews) {
        List<Review> updatedReviews = new ArrayList<>();
        levelDefinitionReviews.forEach(levelDefinitionReview -> {
            boolean found = false;
            for (Review review : reviews) {
                if (StringUtil.safeEquals(levelDefinitionReview.roleId, review.roleId)) {
                    review.reviewDisplayName = levelDefinitionReview.reviewDisplayName;
                    updatedReviews.add(review);
                    reviews.remove(review);
                    found = true;
                    break;
                }
            }
            if (!found) {
                Review review = new Review();
                review.elementName = levelDefinitionReview.elementName;
                review.roleId = levelDefinitionReview.roleId;
                review.reviewDisplayName = levelDefinitionReview.reviewDisplayName;
                review.reviewStatus = EReviewStatus.NEW.toString();
                review.selectedUserId = "";
                updatedReviews.add(review);
            }
        });
        return updatedReviews;
    }

}
