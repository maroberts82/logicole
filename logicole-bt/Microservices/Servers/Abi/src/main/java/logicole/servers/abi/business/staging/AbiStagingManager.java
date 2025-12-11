package logicole.servers.abi.business.staging;

import logicole.common.datamodels.abi.ABiCatalogRecordRef;
import logicole.common.datamodels.abi.BusinessRef;
import logicole.common.datamodels.abi.PackagingDetail;
import logicole.common.datamodels.abi.AbiCatalogBase;
import logicole.common.datamodels.abi.staging.EABiUploadType;
import logicole.common.datamodels.abi.staging.AbiCatalogStaging;
import logicole.common.datamodels.abi.staging.AbiCatalogStatistics;
import logicole.common.datamodels.abi.staging.AbiDownloadFile;
import logicole.common.datamodels.abi.staging.EAbiFileType;
import logicole.common.datamodels.abi.staging.ApprovalRequestResult;
import logicole.common.datamodels.abi.staging.ApprovalResult;
import logicole.common.datamodels.abi.staging.FieldValidationStatus;
import logicole.common.datamodels.abi.staging.ESearchAndReplaceType;
import logicole.common.datamodels.abi.staging.StagingRequest;
import logicole.common.datamodels.abi.staging.StagingRequestQueueRecord;
import logicole.common.datamodels.abi.staging.StagingRequestResponse;
import logicole.common.datamodels.abi.types.EnterpriseProductIdentifierTypeConstants;
import logicole.common.datamodels.abi.types.StagingRequestType;
import logicole.common.datamodels.ref.ReferenceObject;
import logicole.common.general.event.BusinessEvent;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.exception.FatalProcessingException;
import logicole.common.general.exception.ValidationException;
import logicole.common.general.jms.JmsClient;
import logicole.common.general.util.DateUtil;
import logicole.common.general.util.JSONUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.abi.business.PostProcessManager;
import logicole.servers.abi.business.dataquality.DataQualityValidationsManager;
import logicole.servers.abi.dao.staging.AbiCatalogStagingDao;
import logicole.servers.abi.dao.staging.AbiDownloadFileDao;
import logicole.servers.abi.dao.staging.AbiTaskHistoryDao;
import logicole.servers.abi.dao.staging.EnterpriseProductIdentifierTypeDao;
import logicole.servers.abi.dao.staging.StagingRequestQueueDao;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.io.IOException;
import java.util.*;

@ApplicationScoped
public class AbiStagingManager extends BaseManager {

    @Inject
    private AbiCatalogStagingDao abiCatalogStagingDao;
    @Inject
    private StagingRequestQueueDao stagingRequestQueueDao;
    @Inject
    private AbiDownloadFileDao abiDownloadFileDao;
    @Inject
    private DataQualityValidationsManager dataQualityValidationsManager;
    @Inject
    private EnterpriseProductIdentifierTypeDao enterpriseProductIdentifierTypeDao;
    @Inject
    private ApprovalManager approvalManager;
    @Inject
    private JmsClient jmsClient;
    @Inject
    private DateUtil dateUtil;
    @Inject
    private AbiTaskHistoryDao abiTaskHistoryDao;
    @Inject
    private PostProcessManager postProcessManager;

    @PostConstruct
    public void setBaseDao() {
        baseMongoDao = abiCatalogStagingDao;
    }

    public AbiCatalogStatistics getStatistics() {
        return abiCatalogStagingDao.getStatistics();
    }

    public List<AbiCatalogStaging> searchRecords(String mode, String matchOption, String filterData) {
        return abiCatalogStagingDao.searchRecords(mode, matchOption, filterData);
    }

    public AbiCatalogStaging createNewRecord(AbiCatalogStaging recordRequestingApproval) {
        postProcessManager.postProcessRecord(recordRequestingApproval);
        logger.info("*** AbiStagingManager.createNewRecord: " + recordRequestingApproval.enterpriseProductIdentifier);
        return abiCatalogStagingDao.insert(recordRequestingApproval);
    }

    public AbiCatalogStaging findRecordById(String recordId) {
        return abiCatalogStagingDao.findById(recordId);
    }

    public AbiCatalogStaging findRecordByEpi(String recordEpi) {
        return abiCatalogStagingDao.getByEnterpriseProductIdentifier(recordEpi);
    }

    public FieldValidationStatus validateRecord(AbiCatalogStaging stagingRecord) {
        FieldValidationStatus status = new FieldValidationStatus();
        status.recordHasValidationErrors = false;

        if (!dataQualityValidationsManager.enterpriseProductIdentifierIsSpecified(stagingRecord)) {
            status.recordHasValidationErrors = true;
            status.messageList.add("Enterprise Product Identifier is a required field.");
        }
        if (!dataQualityValidationsManager.enterpriseProductIdentifierTypeIsSpecified(stagingRecord)) {
            status.recordHasValidationErrors = true;
            status.messageList.add("Enterprise Product Identifier Type is a required field.");
        } else if (!dataQualityValidationsManager.enterpriseProductIdentifierTypeIsValid(stagingRecord)) {
            status.recordHasValidationErrors = true;
            status.messageList.add("Enterprise Product Identifier must be one of the following: " +
                    String.join(", ", enterpriseProductIdentifierTypeDao.getEnterpriseProductIdentifierTypeList()));
        } else if (!dataQualityValidationsManager.enterpriseProductIdentifierFormatIsValid(stagingRecord)) {
            status.recordHasValidationErrors = true;
            switch (stagingRecord.enterpriseProductIdentifierType) {
                case EnterpriseProductIdentifierTypeConstants.GTIN:
                    status.messageList.add(String.format("Enterprise Product Identifier of type GTIN (%s) must be 14 numeric characters.",
                            stagingRecord.enterpriseProductIdentifier));
                    break;
                case EnterpriseProductIdentifierTypeConstants.NDC:
                    status.messageList.add(String.format("Enterprise Product Identifier of type NDC (%s) must be 11 numeric characters.",
                            stagingRecord.enterpriseProductIdentifier));
                    break;
                default:
                    break;
            }
        }

        if (!dataQualityValidationsManager.manufacturerIsSpecified(stagingRecord)) {
            status.recordHasValidationErrors = true;
            status.messageList.add("Manufacturer is a required field.");
        }

        if (!dataQualityValidationsManager.ndcIsSpecified(stagingRecord) &&
                !dataQualityValidationsManager.manufacturerCatalogNumberIsSpecified(stagingRecord)) {
            status.recordHasValidationErrors = true;
            status.messageList.add("Either an NDC or Manufacturer Catalog Number is required.");
        } else if (dataQualityValidationsManager.ndcIsSpecified(stagingRecord) &&
                !dataQualityValidationsManager.ndcIsValidFormat(stagingRecord)) {
            status.recordHasValidationErrors = true;
            status.messageList.add(String.format("NDC (%s) must be 11 numeric characters.", stagingRecord.ndc));
        }

        if (!dataQualityValidationsManager.commodityTypeIsSpecified(stagingRecord)) {
            status.recordHasValidationErrors = true;
            status.messageList.add("Commodity Type is a required field.");
        }

        if (!dataQualityValidationsManager.clinicalDescriptionIsSpecified(stagingRecord)) {
            status.recordHasValidationErrors = true;
            status.messageList.add("Clinical Description is a required field.");
        }

        if (!dataQualityValidationsManager.shortItemDescriptionIsSpecified(stagingRecord)) {
            status.recordHasValidationErrors = true;
            status.messageList.add("Short Item Description is a required field.");
        }

        if (!dataQualityValidationsManager.longItemDescriptionIsSpecified(stagingRecord)) {
            status.recordHasValidationErrors = true;
            status.messageList.add("Long Item Description is a required field.");
        }

        List<PackagingDetail> packaging = stagingRecord.packaging;
        if ((packaging != null) && (!packaging.isEmpty())) {
            for (int i = 0; i < packaging.size(); i++) {
                PackagingDetail pd = packaging.get(i);
                if ((dataQualityValidationsManager.gtinIsSpecified(pd)) &&
                        (!dataQualityValidationsManager.gtinIsValidFormat(pd))) {
                    status.recordHasValidationErrors = true;
                    status.messageList.add(String.format("Packaging Level %d: GTIN (%s) must be 14 numeric characters.", (i + 1), pd.gtin));
                }
                if (dataQualityValidationsManager.nsnIsSpecified(pd)) {
                    for (int j = 0; j < pd.nsn.size(); j++) {
                        String nsn = pd.nsn.get(j);
                        if (!dataQualityValidationsManager.nsnIsValidFormat(nsn)) {
                            status.recordHasValidationErrors = true;
                            status.messageList.add(String.format("Packaging Level %d: NSN %d (%s) must be 13 numeric characters.", (i + 1), (j + 1), nsn));
                        }
                    }
                }
            }
        }
        return status;
    }

    public ApprovalRequestResult requestApprovalForRecord(AbiCatalogStaging recordToApprove) {
        FieldValidationStatus status = validateRecord(recordToApprove);
        if (!status.recordHasValidationErrors) {
            status = approvalManager.getApprovalStatus(recordToApprove);
        }
        ApprovalRequestResult approvalRequestResult = new ApprovalRequestResult();
        if (!status.recordHasValidationErrors) {
            approvalRequestResult.approvalCanBeRequested = true;
        } else {
            approvalRequestResult.approvalCanBeRequested = false;
            approvalRequestResult.messageList.addAll(status.messageList);
        }
        approvalRequestResult.recordRequestingApproval = recordToApprove;
        approvalRequestResult.recordHasValidationErrors = (!approvalRequestResult.messageList.isEmpty());

        return approvalRequestResult;
    }

    public ApprovalResult approveRecord(AbiCatalogStaging recordToApprove) {
        FieldValidationStatus status = validateRecord(recordToApprove);
        if (!status.recordHasValidationErrors) {
            status = approvalManager.getApprovalStatus(recordToApprove);
        }
        ApprovalResult approvalResult = new ApprovalResult();
        approvalResult.isApproved = (status.messageList.isEmpty());
        approvalResult.messageList.addAll(status.messageList);
        approvalResult.approvedRecord = recordToApprove;
        approvalResult.recordHasValidationErrors = (!approvalResult.messageList.isEmpty());

        return approvalResult;
    }

    public StagingRequestResponse updateGenericIdUnspscMapAttributes() {
        StagingRequestResponse response = new StagingRequestResponse();
        if (stagingRequestQueueDao.isRequestTypeQueued(StagingRequestType.UPDATE_GENERIC_ID_UNSPSC_MAP_ATTRIBUTE)) {
            response.notes = "An Update Staging GenericId to UNSPSC Map Attribute Request is already being processed.";
        } else {
            response.stagingRequestId = UUID.randomUUID().toString();
            StagingRequest request = StagingRequest.create(response.stagingRequestId, StagingRequestType.UPDATE_GENERIC_ID_UNSPSC_MAP_ATTRIBUTE);
            sendRequest(request);
            response.notes = "An Update Staging GenericId to UNSPSC Map Attribute Request was queued for processing.";
        }
        return response;
    }

    public StagingRequestResponse updateUnspscCriticalItemCategoryMapAttributes() {
        StagingRequestResponse response = new StagingRequestResponse();
        if (stagingRequestQueueDao.isRequestTypeQueued(StagingRequestType.UPDATE_UNSPSC_CRITICAL_ITEM_CATEGORY_MAP_ATTRIBUTE)) {
            response.notes = "An Update Staging CriticalItemCategory to UNSPSC Map Attribute Request is already being processed.";
        } else {
            response.stagingRequestId = UUID.randomUUID().toString();
            StagingRequest request = StagingRequest.create(response.stagingRequestId, StagingRequestType.UPDATE_UNSPSC_CRITICAL_ITEM_CATEGORY_MAP_ATTRIBUTE);
            sendRequest(request);
            response.notes = "An Update Staging CriticalItemCategory to UNSPSC Map Attribute Request was queued for processing.";
        }
        return response;
    }

    public StagingRequestResponse applyNsnsToPackagingRecords() {
        StagingRequestResponse response = new StagingRequestResponse();
        if (stagingRequestQueueDao.isRequestTypeQueued(StagingRequestType.APPLY_NSNS_TO_PACKAGING_RECORDS)) {
            response.notes = "An Apply NSNs to Packaging Records Request is already being processed.";
        } else {
            response.stagingRequestId = UUID.randomUUID().toString();
            StagingRequest request = StagingRequest.create(response.stagingRequestId, StagingRequestType.APPLY_NSNS_TO_PACKAGING_RECORDS);
            sendRequest(request);
            response.notes = "An Apply NSNs to Packaging Records Request was queued for processing.";
        }
        return response;
    }

    public StagingRequestResponse promoteApprovalCandidates(String catalogSource) {
        StagingRequestResponse response = new StagingRequestResponse();
        if (stagingRequestQueueDao.isRequestTypeQueued(StagingRequestType.PROMOTE_APPROVAL_CANDIDATES)) {
            response.notes = "A Promote Approval Candidates Request is already being processed.";
        } else {
            response.stagingRequestId = UUID.randomUUID().toString();
            List<String> argumentList = new ArrayList<>();
            argumentList.add(catalogSource);
            StagingRequest request = StagingRequest.create(response.stagingRequestId, StagingRequestType.PROMOTE_APPROVAL_CANDIDATES, argumentList);
            sendRequest(request);
            response.notes = "A Promote Approval Candidates Request was queued for processing.";
        }
        return response;
    }

    public StagingRequestResponse applyCasingExceptions() {
        StagingRequestResponse response = new StagingRequestResponse();
        if (stagingRequestQueueDao.isRequestTypeQueued(StagingRequestType.APPLY_CASING_EXCEPTIONS)) {
            response.notes = "An Apply Casing Exceptions Request is already being processed.";
        } else {
            response.stagingRequestId = UUID.randomUUID().toString();
            StagingRequest request = StagingRequest.create(response.stagingRequestId, StagingRequestType.APPLY_CASING_EXCEPTIONS);
            sendRequest(request);
            response.notes = "An Apply Casing Exceptions Request was queued for processing.";
        }
        return response;
    }

    public StagingRequestResponse updateStagingImplantAttributes() {
        StagingRequestResponse response = new StagingRequestResponse();
        if (stagingRequestQueueDao.isRequestTypeQueued(StagingRequestType.UPDATE_STAGING_IMPLANT_ATTRIBUTES)) {
            response.notes = "An Update Staging Implant Attribute Request is already being processed.";
        } else {
            response.stagingRequestId = UUID.randomUUID().toString();
            StagingRequest request = StagingRequest.create(response.stagingRequestId, StagingRequestType.UPDATE_STAGING_IMPLANT_ATTRIBUTES);
            sendRequest(request);
            response.notes = "An Update Staging Implant Attribute Request was queued for processing.";
        }
        return response;
    }

    public StagingRequestResponse updateCommodityTypeAttributes() {
        StagingRequestResponse response = new StagingRequestResponse();
        if (stagingRequestQueueDao.isRequestTypeQueued(StagingRequestType.UPDATE_COMMODITY_TYPE_ATTRIBUTES)) {
            response.notes = "An Update Staging Commodity Type Attribute Request is already being processed.";
        } else {
            response.stagingRequestId = UUID.randomUUID().toString();
            StagingRequest request = StagingRequest.create(response.stagingRequestId, StagingRequestType.UPDATE_COMMODITY_TYPE_ATTRIBUTES);
            sendRequest(request);
            response.notes = "An Update Staging Commodity Type Attribute Request was queued for processing.";
        }
        return response;
    }

    public Integer deleteRecord(AbiCatalogStaging recordToDelete) {
        int numDeleted = 0;

        boolean okayToDelete = false;
        if (recordToDelete != null) {
            if ((!StringUtil.isEmptyOrNull(recordToDelete.catalogSource)) && (recordToDelete.catalogSource.equalsIgnoreCase("MergeInitiated"))) {
                okayToDelete = true;
            } else {
                okayToDelete = StringUtil.isEmptyOrNull(recordToDelete.preferredProductIndicator) || recordToDelete.preferredProductIndicator.equalsIgnoreCase("N");
                if (recordToDelete.mmcPreferredProductIdentifier != null) {
                    okayToDelete = false;
                }
                if (recordToDelete.siteCount != null && recordToDelete.siteCount > 0) {
                    okayToDelete = false;
                }
                if (recordToDelete.equipmentCount != null && recordToDelete.equipmentCount > 0) {
                    okayToDelete = false;
                }
            }
        }

        if (okayToDelete) {
            abiCatalogStagingDao.deleteById(recordToDelete.getId());
            numDeleted = 1;
        }

        return numDeleted;
    }

    public List<StagingRequestQueueRecord> getStagingRequests(Boolean showSubtasks) {
        return stagingRequestQueueDao.getStagingRequests(showSubtasks);
    }

    public List<AbiDownloadFile> getDownloadFiles() {
        return abiDownloadFileDao.findAll();
    }


    public AbiDownloadFile getDownloadFileInfo(String id) {
        return abiDownloadFileDao.findById(id);
    }

    public StagingRequestResponse generateGHXItemMasterSpreadsheet() {
        StagingRequestResponse response = new StagingRequestResponse();
        if (stagingRequestQueueDao.isRequestTypeQueued(StagingRequestType.BUILD_GHX_ITEM_MASTER_SPREADSHEET)) {
            response.notes = "A Build GHX Item Master Spreadsheet Request is already being processed.";
        } else {
            response.stagingRequestId = UUID.randomUUID().toString();
            StagingRequest request = StagingRequest.create(response.stagingRequestId, StagingRequestType.BUILD_GHX_ITEM_MASTER_SPREADSHEET);
            sendRequest(request);

            response.notes = "Build GHX Item Master Spreadsheet Request was queued for processing.";
        }
        return response;
    }

    public StagingRequestResponse generateMmcExceptionReport() {
        StagingRequestResponse response = new StagingRequestResponse();
        if (stagingRequestQueueDao.isRequestTypeQueued(StagingRequestType.BUILD_MMC_EXCEPTION_REPORT)) {
            response.notes = "An MMC Exception Report Request is already being processed.";
        } else {
            response.stagingRequestId = UUID.randomUUID().toString();
            StagingRequest request = StagingRequest.create(response.stagingRequestId, StagingRequestType.BUILD_MMC_EXCEPTION_REPORT);
            sendRequest(request);

            response.notes = "Build MMC Exception Report Request was queued for processing.";
        }
        return response;
    }

    public StagingRequestResponse applyStagingChangesToProduction(Integer startIndex, Integer finalEndIndex, Integer chunkSize) {
        StagingRequestResponse response = new StagingRequestResponse();
        if ((stagingRequestQueueDao.isRequestTypeQueued(StagingRequestType.RUN_APPLY_STAGING_CHANGES_TO_PRODUCTION)) ||
                (stagingRequestQueueDao.isRequestTypeQueued(StagingRequestType.RUN_APPLY_STAGING_CHANGES_TO_PRODUCTION))) {
            response.notes = "An Apply Staging Changes to Production Request is already being processed.";
        } else {
            response.stagingRequestId = UUID.randomUUID().toString();
            StagingRequest request = StagingRequest.create(response.stagingRequestId, StagingRequestType.RUN_APPLY_STAGING_CHANGES_TO_PRODUCTION);
            if (startIndex == null) {
                startIndex = 0;
            }
            if (chunkSize == null) {
                chunkSize = 2000;
            }

            request.argumentList = new ArrayList<>();
            request.argumentList.add(startIndex.toString());
            request.argumentList.add(finalEndIndex.toString());
            request.argumentList.add(chunkSize.toString());
            sendRequest(request);
            response.notes = "An Apply Staging Changes to Production Request was queued for processing.";
        }
        return response;
    }

    public void sendRequest(StagingRequest request) {
        try {
            JSONUtil ju = new JSONUtil();
            String requestJSON = ju.serialize(request);
            BusinessEvent event = new BusinessEvent();
            event.name = request.requestType;
            event.parameterJson = requestJSON;
            jmsClient.sendTextMessageToQueue(requestJSON, "ABiStagingRequestBroker", JmsClient.BUSINESS_EVENT, null);
        } catch (IOException ex) {
            throw new FatalProcessingException("Error: Could not send request: " + ex.getMessage(), ex);
        }
    }

    public boolean isModeValid(String mode) {
        boolean isValid;
        mode = StringUtil.safeToUppercase(mode);
        switch (mode) {
            case "IN_USE":
            case "MERGED":
            case "PENDING_APPROVAL":
            case "APPROVED":
            case "PUBLISHED":
            case "ALL":
            case "INCOMPLETE":
            case "MERGING":
            case "INCOMPLETE_IN_USE":
                isValid = true;
                break;
            default:
                isValid = false;
        }
        return isValid;
    }


    public boolean isMatchOptionValid(String matchOption) {
        boolean isValid;
        matchOption = StringUtil.safeToUppercase(matchOption);
        switch (matchOption) {
            case "CONTAINS":
            case "BEGINS_WITH":
            case "ENDS_WITH":
                isValid = true;
                break;
            default:
                isValid = false;
        }
        return isValid;
    }

    public List<AbiCatalogStaging> getRecordsInIdList(ESearchAndReplaceType searchType, List<String> idList) {
        List<String> projectFields = buildProjectionFieldsList(searchType);

        return abiCatalogStagingDao.getRecordsInIdList(idList, projectFields);
    }

    public Long getInUseRecordsCount() {
        return abiCatalogStagingDao.getInUseRecordCount();
    }

    private List<String> buildProjectionFieldsList(ESearchAndReplaceType searchType) {
        List<String> projectionFields = new ArrayList<>();

        projectionFields.add("id");
        projectionFields.add("enterpriseProductIdentifier");
        projectionFields.addAll(buildSearchFieldsList(searchType));
        projectionFields.add("catalogSource");
        projectionFields.add("recordStatus");
        projectionFields.add("inUseIndicator");
        return projectionFields;
    }

    private List<String> buildSearchFieldsList(ESearchAndReplaceType searchType) {
        List<String> searchFields = new ArrayList<>();

        switch (searchType) {
            case Descriptions:
                searchFields.add("shortItemDescription");
                searchFields.add("longItemDescription");
                searchFields.add("fullDescription");
                searchFields.add("clinicalDescription");
                break;
            case ManufacturerName:
                searchFields.add("manufacturer");
                break;
            case ProductNoun:
                searchFields.add("productNoun");
                break;
            case ProductType:
                searchFields.add("productType");
                break;
        }
        return searchFields;
    }

    public void insertAbiDownloadFile(AbiDownloadFile fileRecord) {
        abiDownloadFileDao.insert(fileRecord);
    }


    public List<AbiCatalogStaging> searchForWordInStagingRecords(ESearchAndReplaceType searchType,
                                                                 String searchString,
                                                                 Boolean matchEntireAttribute) {
        List<String> searchFields = buildSearchFieldsList(searchType);
        List<String> projectFields = buildProjectionFieldsList(searchType);

        return abiCatalogStagingDao.searchForWordInStagingRecords(searchFields, searchString, matchEntireAttribute, projectFields);
    }

    public List<String> replaceWordInStagingRecords(ESearchAndReplaceType searchType,
                                                    String oldString,
                                                    String newString,
                                                    Boolean matchEntireAttribute) throws ApplicationException {
        List<String> searchFields = buildSearchFieldsList(searchType);
        return abiCatalogStagingDao.replaceWordInStagingRecords(searchFields, oldString, newString, matchEntireAttribute);
    }

    public StagingRequestResponse generateStagingEditingSpreadsheet(String mode, String matchOption, String filterData) {
        StagingRequestResponse response = new StagingRequestResponse();
        if (stagingRequestQueueDao.isRequestTypeQueued(StagingRequestType.BUILD_STAGING_EDITING_SPREADSHEET)) {
            response.notes = "A Build Staging Editing Spreadsheet Request is already being processed.";
        } else {
            response.stagingRequestId = UUID.randomUUID().toString();
            List<String> argumentList = buildArgumentList(mode, matchOption, filterData);
            StagingRequest request = StagingRequest.create(response.stagingRequestId, StagingRequestType.BUILD_STAGING_EDITING_SPREADSHEET, argumentList);
            sendRequest(request);

            response.notes = "Build Staging Editing Spreadsheet Request was queued for processing.";
        }
        return response;
    }

    private List<String> buildArgumentList(String... arguments) {
        List<String> argumentList = new ArrayList<>();
        Collections.addAll(argumentList, arguments);
        return argumentList;
    }

    public StagingRequestResponse generatePackagingWorksheet(String mode, String matchOption, String filterData) {
        StagingRequestResponse response = new StagingRequestResponse();
        if (stagingRequestQueueDao.isRequestTypeQueued(StagingRequestType.BUILD_PACKAGING_WORKSHEET)) {
            response.notes = "A Build Packaging Worksheet Request is already being processed.";
        } else {
            response.stagingRequestId = UUID.randomUUID().toString();
            List<String> argumentList = buildArgumentList(mode, matchOption, filterData);
            StagingRequest request = StagingRequest.create(response.stagingRequestId, StagingRequestType.BUILD_PACKAGING_WORKSHEET, argumentList);
            sendRequest(request);

            response.notes = "Build Packaging Worksheet Request was queued for processing.";
        }
        return response;
    }

    public StagingRequestResponse generateSiteCatalogNoABiRecordWorksheet(Integer minimumGroupSize,
                                                                          Integer minimumOrderAmount,
                                                                          Boolean mmcExists,
                                                                          String manufacturerNameRange) {
        StagingRequestResponse response = new StagingRequestResponse();
        if (stagingRequestQueueDao.isRequestTypeQueued(StagingRequestType.BUILD_SITE_CATALOG_NO_ABI_RECORD_WORKSHEET)) {
            response.notes = "A Build Site Catalog No ABi Record Worksheet Request is already being processed.";
        } else {
            String minimumGroupSizeStr = "2";
            String minimumOrderAmountStr = "1000";
            String mmcExistsStr = "true";
            String mfrNameStart = "A";
            String mfrNameEnd = "C";
            boolean mfrNameSpecialChars = false;

            if (minimumGroupSize != null) {
                minimumGroupSizeStr = minimumGroupSize.toString();
            }
            if (minimumOrderAmount != null) {
                minimumOrderAmountStr = minimumOrderAmount.toString();
            }
            if (mmcExists != null) {
                mmcExistsStr = mmcExists.toString();
            }
            if (manufacturerNameRange != null) {
                String[] parts = manufacturerNameRange.split(",");
                for (String part : parts) {
                    String val = part.trim();
                    if (val.equals("*")) {
                        mfrNameSpecialChars = true;
                    } else {
                        String[] rangeVals = val.split(":");
                        if (rangeVals.length == 2) {
                            mfrNameStart = rangeVals[0].trim();
                            mfrNameEnd = rangeVals[1].trim();
                        }
                    }
                }
            }
            response.stagingRequestId = UUID.randomUUID().toString();
            List<String> argumentList = new ArrayList<>();
            argumentList.add(minimumGroupSizeStr);
            argumentList.add(minimumOrderAmountStr);
            argumentList.add(mmcExistsStr);
            argumentList.add(mfrNameStart);
            argumentList.add(mfrNameEnd);
            argumentList.add(Boolean.toString(mfrNameSpecialChars));

            StagingRequest request = StagingRequest.create(response.stagingRequestId,
                    StagingRequestType.BUILD_SITE_CATALOG_NO_ABI_RECORD_WORKSHEET, argumentList);
            sendRequest(request);

            response.notes = "Build Site Catalog No ABi Record Worksheet Request was queued for processing.";
        }
        return response;
    }

    public boolean deleteStagingRequest(String stagingRequestId) {
        abiTaskHistoryDao.deleteEntriesForRequestId(stagingRequestId);
        return stagingRequestQueueDao.deleteStagingRequest(stagingRequestId);
    }

    public Integer deleteABiFile(String id) {
        int numDeleted;
        abiDownloadFileDao.deleteById(id);
        numDeleted = 1;
        return numDeleted;
    }

    public void processDataUploadFile(EABiUploadType uploadType, String filenameToProcess) throws ValidationException {
        StagingRequestResponse response = new StagingRequestResponse();
        response.stagingRequestId = UUID.randomUUID().toString();
        String stagingRequestType;
        switch (uploadType) {
            case PACKAGING_WORKSHEET:
                stagingRequestType = StagingRequestType.PROCESS_PACKAGING_WORKSHEET_UPLOAD;
                break;
            case HCPCS_IMPLANT:
                stagingRequestType = StagingRequestType.PROCESS_HCPCS_IMPLANT_UPLOAD;
                break;
            case STAGING_EDITING_SPREADSHEET:
                stagingRequestType = StagingRequestType.PROCESS_STAGING_FILE_UPLOAD;
                break;
            case COMMODITY_TYPE:
                stagingRequestType = StagingRequestType.PROCESS_COMMODITY_TYPE_UPLOAD;
                break;
            case GENERIC_ID_UNSPSC_MAP:
                stagingRequestType = StagingRequestType.PROCESS_GENERIC_ID_UNSPSC_MAP_UPLOAD;
                break;
            case ECRI:
                stagingRequestType = StagingRequestType.PROCESS_ECRI_UPLOAD;
                break;
            case MMC_NSN_MAP:
                stagingRequestType = StagingRequestType.PROCESS_MMC_NSN_MAP_UPLOAD;
                break;
            case ITEM_RESEARCH:
                stagingRequestType = StagingRequestType.PROCESS_ITEM_RESEARCH_UPLOAD;
                break;
            default:
                throw new ValidationException("Invalid Staging Request Type: " + uploadType);
        }
        List<String> arguments = new ArrayList<>();
        arguments.add(filenameToProcess);
        StagingRequest request = StagingRequest.create(response.stagingRequestId, stagingRequestType, arguments);
        sendRequest(request);
        response.notes = "Data Upload Update Request for file of type " + uploadType + " was queued for processing.";
    }

    public void updateRecordIgnoreFields(AbiCatalogStaging sourceRecord,
                                         AbiCatalogBase recordWithUpdates,
                                         List<String> fieldsToIgnore, boolean includeNullDestFields) {
        List<String> stagingFieldsToIgnore = new ArrayList<>(Arrays.asList("logger", "_id", "_metadata"));
        if (fieldsToIgnore != null) {
            stagingFieldsToIgnore.addAll(fieldsToIgnore);
        }
        postProcessManager.postProcessRecord(recordWithUpdates);

        logger.info("*** AbiStagingManager.updateRecordIgnoreFields: " + recordWithUpdates.enterpriseProductIdentifier);
        abiCatalogStagingDao.updateRecord(sourceRecord, recordWithUpdates, stagingFieldsToIgnore, includeNullDestFields);
    }

    public boolean doesEnterpriseProductIdentifierExist(String enterpriseProductIdentifier) {
        return abiCatalogStagingDao.doesEnterpriseProductIdentifierExist(enterpriseProductIdentifier);
    }

    public Long getPriorStagingRequestCount(Integer olderThanDays) {
        Date priorDate = getPriorDate(olderThanDays);
        return stagingRequestQueueDao.getPriorStagingRequestCount(priorDate);
    }

    public Date getPriorDate(Integer olderThanDays) {
        Date currentDate = Calendar.getInstance().getTime();
        return dateUtil.manipulateDate(currentDate, Calendar.DAY_OF_YEAR, -olderThanDays);
    }

    public Long deletePriorStagingRequests(Integer olderThanDays) {
        Long numDeleted = 0L;
        Date priorDate = getPriorDate(olderThanDays);
        List<String> requestIdList = stagingRequestQueueDao.getPriorStagingRequestIdList(priorDate);
        for (String requestId : requestIdList) {
            if (deleteStagingRequest(requestId)) {
                numDeleted++;
            }
        }
        return numDeleted;
    }

    public void adjustEcriEquipmentCount(String ecriGuid, Integer adjustment) {
        abiCatalogStagingDao.adjustEcriEquipmentCount(ecriGuid, adjustment);
    }

    public List<String> syncEquipmentRecordCounts(Map<String, Integer> ecriProductCounts) {
        List<String> results = new ArrayList<>();

        List<AbiCatalogStaging> abiRecords = abiCatalogStagingDao.getEcriEquipmentRecordCounts();

        for (AbiCatalogStaging abiRecord : abiRecords) {
            String key = abiRecord.ecriGuid;
            Integer abiIntegerCount = abiRecord.equipmentCount;
            int abiCount = abiIntegerCount == null ? 0 : abiIntegerCount;

            int equipmentCount = 0;
            if (ecriProductCounts.containsKey(key)) {
                equipmentCount = ecriProductCounts.get(key);
            }

            if (abiCount != equipmentCount) {
                results.add(String.format("Updated catalog record for Ecri Guid %s from %d to %d", abiRecord.getId(), abiCount, equipmentCount));
                abiCatalogStagingDao.setEquipmentCount(key, equipmentCount);
            }
        }
        return results;
    }

    public StagingRequestResponse createUploadAbiFileRequest(String uploadingRequestId,
                                                             String category,
                                                             EAbiFileType abiFileType,
                                                             String fileName) {
        StagingRequestResponse response = new StagingRequestResponse();
        response.stagingRequestId = UUID.randomUUID().toString();
        List<String> argumentList = new ArrayList<>();
        argumentList.add(uploadingRequestId);
        argumentList.add(category);
        argumentList.add(abiFileType.toString());
        argumentList.add(fileName);

        StagingRequest request = StagingRequest.create(response.stagingRequestId,
                StagingRequestType.UPLOAD_ABI_FILE, argumentList);
        sendRequest(request);

        response.notes = "Upload ABi File was queued for processing.";
        return response;
    }

    public AbiCatalogStaging getAbiCatalogStagingRecordByEnterpriseProductIdentifier(String enterpriseProductIdentifier) {
        return abiCatalogStagingDao.getAbiCatalogStagingRecordByEnterpriseProductIdentifier(enterpriseProductIdentifier);
    }

    public List<ABiCatalogRecordRef> getAbiStagingCatalogRecordRefListforCriticalItems() {
        return abiCatalogStagingDao.getAbiStagingCatalogRecordRefListforCriticalItems();
    }

    public void updateCriticalItemCategoryRef(ReferenceObject criticalItemCategoryRef) {
        abiCatalogStagingDao.updateCriticalItemCategoryRef(criticalItemCategoryRef);
    }

    public List<String> getDistinctManufacturerNames() {
        return abiCatalogStagingDao.getDistinctManufacturerNames();
    }

    public void populateBusinessRefsForManufacturer(String manufacturer, BusinessRef businessRef) {
        abiCatalogStagingDao.populateBusinessRefsForManufacturer(manufacturer, businessRef);
    }

}
