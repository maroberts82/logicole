package logicole.servers.abi;

import io.swagger.annotations.ApiOperation;
import logicole.apis.abi.IAbiStagingMicroserviceApi;
import logicole.common.datamodels.abi.ABiCatalogRecordRef;
import logicole.common.datamodels.abi.AbiTempData;
import logicole.common.datamodels.abi.CriticalItemCategoryRef;
import logicole.common.datamodels.abi.ExceptionInformation;
import logicole.common.datamodels.abi.ManufacturerSiteCatalogRecords;
import logicole.common.datamodels.abi.MmcNsnMap;
import logicole.common.datamodels.abi.PackageUnit;
import logicole.common.datamodels.abi.staging.ABiManagerBuilder;
import logicole.common.datamodels.abi.staging.ABiManagerItemResearchUploadFileBuilder;
import logicole.common.datamodels.abi.staging.ABiManagerUploadFileBuilder;
import logicole.common.datamodels.abi.staging.AbiCatalogStaging;
import logicole.common.datamodels.abi.staging.AbiCatalogStagingRecordWrapper;
import logicole.common.datamodels.abi.staging.AbiCatalogStatistics;
import logicole.common.datamodels.abi.staging.AbiDownloadFile;
import logicole.common.datamodels.abi.staging.ApprovalRequestResult;
import logicole.common.datamodels.abi.staging.ApprovalResult;
import logicole.common.datamodels.abi.staging.ChangedField;
import logicole.common.datamodels.abi.staging.FieldValidationStatus;
import logicole.common.datamodels.abi.staging.MoveRecordsResponse;
import logicole.common.datamodels.abi.staging.ProcessingMessage;
import logicole.common.datamodels.abi.staging.ESearchAndReplaceType;
import logicole.common.datamodels.abi.staging.StagingRequest;
import logicole.common.datamodels.abi.staging.StagingRequestQueueRecord;
import logicole.common.datamodels.abi.staging.StagingRequestResponse;
import logicole.common.datamodels.abi.staging.StagingRequestWrapper;
import logicole.common.general.exception.ApplicationException;
import logicole.common.servers.servers.Microservice;
import logicole.servers.abi.business.PostProcessManager;
import logicole.servers.abi.business.SiteCatalogNoABiRecordWorksheetManager;
import logicole.servers.abi.business.TempDataManager;
import logicole.servers.abi.business.referencedata.ABiCollectionManager;
import logicole.servers.abi.business.staging.AbiStagingLookupManager;
import logicole.servers.abi.business.staging.AbiStagingManager;
import logicole.servers.abi.business.staging.AbiTaskHistoryManager;
import logicole.servers.abi.business.staging.AbiUpdateRecordManager;
import logicole.servers.abi.business.staging.DataUploadUpdateManager;
import logicole.servers.abi.business.staging.GhxItemMasterSpreadsheetManager;
import logicole.servers.abi.business.staging.business.*;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.ws.rs.QueryParam;
import java.io.IOException;
import java.util.List;
import java.util.Map;

@ApplicationScoped
public class AbiStagingMicroservice extends Microservice implements IAbiStagingMicroserviceApi {
    @Inject
    private AbiStagingManager abiStagingManager;
    @Inject
    private AbiUpdateRecordManager abiUpdateRecordManager;
    @Inject
    private ABiStagingRequestQueueManager aBiStagingRequestQueueManager;
    @Inject
    private GhxItemMasterSpreadsheetManager ghxItemMasterSpreadsheetManager;
    @Inject
    private DataUploadUpdateManager dataUploadUpdateManager;
    @Inject
    private MmcExceptionReportManager mmcExceptionReportManager;
    @Inject
    private ABiStagingUpdateProductionManager abiStagingUpdateProductionManager;
    @Inject
    private ABiStagingUpdateAttributesManager abiStagingUpdateAttributesManager;
    @Inject
    private StagingUploadUpdateManager stagingUploadUpdateManager;
    @Inject
    private ABiStagingUpdateCommodityTypeManager abiStagingUpdateCommodityTypeManager;
    @Inject
    private ABiStagingUpdateGenericIdUnspscMapManager abiStagingUpdateGenericIdUnspscMapManager;
    @Inject
    private ABiStagingUpdateUnspscCriticalItemCategoryMapManager abiStagingUpdateUnspscCriticalItemCategoryMapManager;
    @Inject
    private EcriUploadManager ecriUploadManager;
    @Inject
    private PackagingNsnManager packagingNsnManager;
    @Inject
    private PromoteApprovalCandidatesManager promoteApprovalCandidatesManager;
    @Inject
    private ApplyCasingExceptionsManager applyCasingExceptionsManager;
    @Inject
    private AbiStagingLookupManager abiStageLookupManager;
    @Inject
    private AbiTaskHistoryManager abiTaskHistoryManager;
    @Inject
    private TempDataManager tempDataManager;
    @Inject
    private ABiCollectionManager aBiCollectionManager;
    @Inject
    private PostProcessManager postProcessManager;

    @Inject
    private SiteCatalogNoABiRecordWorksheetManager siteCatalogNoABiRecordWorksheetManager;

    public AbiStagingMicroservice() {
        super("ABi Staging");
    }

    @PostConstruct
    @Override
    protected void postConstruct(){
        manager = abiStagingManager;
    }

    @Override
    @ApiOperation(value = "Gets Staging Catalog Statistics")
    public AbiCatalogStatistics getStatistics() {
        return abiStagingManager.getStatistics();
    }

    @Override
    @ApiOperation(value = "Search for ABi Catalog Staging Records.")
    public List<AbiCatalogStaging> searchRecords(
            @QueryParam("mode") String mode, @QueryParam("matchOption") String matchOption, @QueryParam("filterData") String filterData) {
        return abiStagingManager.searchRecords(mode, matchOption, filterData);
    }

    @Override
    @ApiOperation(value = "validates staging record prior to save/approval/request approval.")
    public FieldValidationStatus validateRecord(AbiCatalogStaging record) {
        return abiStagingManager.validateRecord(record);
    }

    @Override
    @ApiOperation(value = "Mark an ABi Catalog Record as awaiting approval")
    public ApprovalRequestResult requestApprovalForRecord(AbiCatalogStaging recordRequestingApproval) {
        return abiStagingManager.requestApprovalForRecord(recordRequestingApproval);
    }

    @Override
    @ApiOperation(value = "Update a modified ABi Catalog Staging Record")
    public AbiCatalogStaging updateRecord(List<String> fieldsToIgnore, ABiManagerBuilder aBiManagerBuilder) {
        return abiUpdateRecordManager.updateRecord(fieldsToIgnore, aBiManagerBuilder);
    }

    @Override
    @ApiOperation(value = "Create a new ABi Catalog Staging Record")
    public AbiCatalogStaging createNewRecord(AbiCatalogStaging abiCatalogStaging) {
        return abiStagingManager.createNewRecord(abiCatalogStaging);
    }

    @Override
    @ApiOperation(value = "Finds the ABi catalog staging record by given Id")
    public AbiCatalogStaging findRecordById(String recordId) {
        return abiStagingManager.findRecordById(recordId);
    }

    @Override
    @ApiOperation(value = "Mark an ABi Catalog Record as approved")
    public ApprovalResult approveRecord(AbiCatalogStaging recordToApprove) {
        return abiStagingManager.approveRecord(recordToApprove);
    }

    @Override
    @ApiOperation(value = "Delete an ABI Catalog Staging Record")


    public Integer deleteRecord(AbiCatalogStaging recordToDelete) {
        return abiStagingManager.deleteRecord(recordToDelete);
    }

    @Override
    @ApiOperation(value = "gets a list of all staging requests.")
    public List<StagingRequestQueueRecord> getStagingRequests(Boolean showSubtasks) {
        return abiStagingManager.getStagingRequests(showSubtasks);
    }

    @Override
    @ApiOperation(value = "gets the list of ABI files that can be downloaded.")
    public List<AbiDownloadFile> getDownloadFiles() {
        return abiStagingManager.getDownloadFiles();
    }

    @Override
    @ApiOperation(value = "Download an ABi file")
    public AbiDownloadFile getDownloadFileInfo(@QueryParam("id") String id) {
        return abiStagingManager.getDownloadFileInfo(id);
    }

    @Override
    @ApiOperation(value = "Generates a new GHX Consolidation Spreadsheet for later download.")
    public StagingRequestResponse generateGHXItemMasterSpreadsheet() {
        return abiStagingManager.generateGHXItemMasterSpreadsheet();
    }

    @Override
    @ApiOperation(value = "Generates a new MMC Exception Report for later download.")
    public StagingRequestResponse generateMmcExceptionReport() {
        return abiStagingManager.generateMmcExceptionReport();
    }

    @Override
    @ApiOperation(value = "runs the Process to apply In-Use Staging changes to Production records.")
    public StagingRequestResponse applyStagingChangesToProduction(@QueryParam("startIndex") Integer startIndex,
                                                                  @QueryParam("finalEndIndex") Integer finalEndIndex,
                                                                  @QueryParam("chunkSize") Integer chunkSize) {
        return abiStagingManager.applyStagingChangesToProduction(startIndex, finalEndIndex, chunkSize);
    }

    @Override
    @ApiOperation(value = "runs the Process to update the implant attribute from the hcpcsImplant collection on staging records.")
    public StagingRequestResponse updateCommodityTypeAttributes() {
        return abiStagingManager.updateCommodityTypeAttributes();
    }

    @Override
    @ApiOperation(value = "runs the Process to update the UNSPSC attributes from the genericIdUnspscMap collection on staging records.")
    public StagingRequestResponse updateGenericIdUnspscMapAttributes() {
        return abiStagingManager.updateGenericIdUnspscMapAttributes();
    }

    @Override
    @ApiOperation(value = "runs the Process to update the UNSPSC attributes from the unspscCriticalItemCategoryMap collection on staging records.")
    public StagingRequestResponse updateUnspscCriticalItemCategoryMapAttributes() {
        return abiStagingManager.updateUnspscCriticalItemCategoryMapAttributes();
    }

    @Override
    @ApiOperation(value = "runs the Process to update nsns on packaging for GHX and In Use ScriptPro records  from the genericIdUnspscMap collection on staging records.")
    public StagingRequestResponse applyNsnsToPackagingRecords() {
        return abiStagingManager.applyNsnsToPackagingRecords();
    }

    @Override
    @ApiOperation(value = "runs the Promote Approval Candidates request against the staging records.")
    public StagingRequestResponse promoteApprovalCandidates(@QueryParam("catalogSource") String catalogSource) {
        return abiStagingManager.promoteApprovalCandidates(catalogSource);
    }

    @Override
    @ApiOperation(value = "runs the Apply Casing Exceptions request against the staging records")
    public StagingRequestResponse applyCasingExceptions() {
        return abiStagingManager.applyCasingExceptions();
    }

    @Override
    @ApiOperation(value = "updates the attributes for staging implant.")
    public StagingRequestResponse updateStagingImplantAttributes() {
        return abiStagingManager.updateStagingImplantAttributes();
    }

    @Override
    @ApiOperation(value = "Return a list of Staging Records as specified in the idList.  The searchType will determine " +
            "which fields in the record will be projected.")
    public List<AbiCatalogStaging> getRecordsInIdList(@QueryParam("searchType") ESearchAndReplaceType searchType,
                                                      List<String> idList) {
        return abiStagingManager.getRecordsInIdList(searchType, idList);
    }

    @Override
    @ApiOperation(value = "inserts the file into he Abi file collection")
    public void insertAbiDownloadFile(AbiDownloadFile fileRecord) {
        abiStagingManager.insertAbiDownloadFile(fileRecord);
    }

    @ApiOperation(value = "Search a word in fields of the staging record, as specified by the searchType.  " +
            "Can match whole word only, or match entire attribute.")
    public List<AbiCatalogStaging> searchForWordInStagingRecords(@QueryParam("searchType") ESearchAndReplaceType searchType,
                                                                 @QueryParam("searchString") String searchString,
                                                                 @QueryParam("matchEntireAttribute") Boolean matchEntireAttribute) {
        return abiStagingManager.searchForWordInStagingRecords(searchType, searchString, matchEntireAttribute);
    }

    @Override
    @ApiOperation(value = "Replace a word in fields of the staging record, as specified by the searchType.  " +
            "Can match whole word only, or match entire attribute.")
    public List<String> replaceWordInStagingRecords(@QueryParam("searchType") ESearchAndReplaceType searchType,
                                                    @QueryParam("oldString") String oldString,
                                                    @QueryParam("newString") String newString,
                                                    @QueryParam("matchEntireAttribute") Boolean matchEntireAttribute) throws ApplicationException {
        return abiStagingManager.replaceWordInStagingRecords(searchType, oldString, newString, matchEntireAttribute);
    }

    @Override
    @ApiOperation(value = "Generates a staging record spreadsheet that can be used for offline editing.")
    public StagingRequestResponse generateStagingEditingSpreadsheet(@QueryParam("mode") String mode,
                                                                    @QueryParam("matchOption") String matchOption,
                                                                    @QueryParam("filterData") String filterData) {
        return abiStagingManager.generateStagingEditingSpreadsheet(mode, matchOption, filterData);
    }

    @Override
    @ApiOperation(value = "Generates a Packaging Worksheet that can be used for offline editing.")
    public StagingRequestResponse generatePackagingWorksheet(@QueryParam("mode") String mode,
                                                             @QueryParam("matchOption") String matchOption,
                                                             @QueryParam("filterData") String filterData) {
        return abiStagingManager.generatePackagingWorksheet(mode, matchOption, filterData);
    }

    @Override
    @ApiOperation(value = "Generates a spreadsheet identifying site catalog records without matching staging record.")
    public StagingRequestResponse generateSiteCatalogNoABiRecordWorksheet(@QueryParam("minimumGroupSize") Integer minimumGroupSize,
                                                                          @QueryParam("minimumOrderSum") Integer minimumOrderSum,
                                                                          @QueryParam("mmcExists") Boolean mmcExists,
                                                                          @QueryParam("manufacturerNameRange") String manufacturerNameRange) {
        return abiStagingManager.generateSiteCatalogNoABiRecordWorksheet(minimumGroupSize, minimumOrderSum, mmcExists, manufacturerNameRange);
    }

    @Override
    @ApiOperation(value = "deletes a staging request and returns the number of requests deleted.")
    public boolean deleteStagingRequest(@QueryParam("stagingRequestId") String stagingRequestId) {
        return abiStagingManager.deleteStagingRequest(stagingRequestId);
    }

    @Override
    @ApiOperation(value = "deletes an ABi file identified by fileType and filename, and returns the number of files deleted.")
    public Integer deleteABiFile(@QueryParam("id") String id) {
        return abiStagingManager.deleteABiFile(id);
    }

    @Override
    @ApiOperation(value = "checks to see if the enterprise product identifier exist")
    public boolean doesEnterpriseProductIdentifierExist(String enterpriseProductIdentifier) {
        return abiStagingManager.doesEnterpriseProductIdentifierExist(enterpriseProductIdentifier);
    }

    @Override
    @ApiOperation(value = "gets a count of staging requests older than the specified number of days.")
    public Long getPriorStagingRequestCount(@QueryParam("olderThanDays") Integer olderThanDays) {
        return abiStagingManager.getPriorStagingRequestCount(olderThanDays);
    }

    @Override
    @ApiOperation(value = "deletes staging requests older than the specified number of days.")
    public Long deletePriorStagingRequests(@QueryParam("olderThanDays") Integer olderThanDays) {
        return abiStagingManager.deletePriorStagingRequests(olderThanDays);
    }

    @Override
    public void adjustEcriEquipmentCount(String ecriGuid, Integer adjustment) {
        abiStagingManager.adjustEcriEquipmentCount(ecriGuid, adjustment);
    }

    @Override
    public List<String> syncEquipmentRecordCounts(Map<String, Integer> ecriProductCounts){
        return abiStagingManager.syncEquipmentRecordCounts(ecriProductCounts);
    }

    @Override
    public boolean doesRequestAlreadyExist(StagingRequest stagingRequest) {
        return aBiStagingRequestQueueManager.doesRequestAlreadyExist(stagingRequest);
    }

    @Override
    public ABiManagerUploadFileBuilder buildGhxItemMasterSpreadsheet(StagingRequestWrapper wrapper) throws IOException, ApplicationException {
        return ghxItemMasterSpreadsheetManager.buildGHXItemMasterSpreadsheet(
                wrapper.requestRecord, wrapper.aBiManagerUploadFileBuilder.productSeqIdInfoList);
    }

    @Override
    public void processGhxUpload(StagingRequestQueueRecord requestRecord) throws IOException {
        aBiStagingRequestQueueManager.processGhxUpload(requestRecord);
    }

    @Override
    public void processScriptProUpload(StagingRequestQueueRecord requestRecord) {
        aBiStagingRequestQueueManager.processScriptProUpload(requestRecord);
    }

    @Override
    public ABiManagerUploadFileBuilder processMmcNsnMapUpload(StagingRequestQueueRecord requestRecord) throws ApplicationException {
        return dataUploadUpdateManager.processDataUploadFile(requestRecord);
    }

    @Override
    public ABiManagerItemResearchUploadFileBuilder processItemResearchUpload(StagingRequestQueueRecord requestRecord) throws ApplicationException {
        return dataUploadUpdateManager.processItemResearchUpload(requestRecord);
    }

    @Override
    public Integer updateSiteCountForEnterpriseProductIdentifier(@QueryParam("enterpriseProductIdentifier") String enterpriseProductIdentifier, @QueryParam("siteCount") Integer siteCount) throws ApplicationException {
        return aBiCollectionManager.updateSiteCountForEnterpriseProductIdentifier(enterpriseProductIdentifier, siteCount);
    }

    @Override
    public ABiManagerUploadFileBuilder buildMmcExceptionReport(StagingRequestQueueRecord requestRecord) throws ApplicationException, IOException {
        return mmcExceptionReportManager.buildMmcExceptionReport(requestRecord);
    }

    @Override
    public ABiManagerUploadFileBuilder runApplyStagingChangesToProduction(StagingRequestQueueRecord requestRecord) throws IOException, ApplicationException {
        return abiStagingUpdateProductionManager.applyStagingChangesToProduction(requestRecord);
    }

    @Override
    public List<MoveRecordsResponse> runApplyStagingChangesToProductionSubtask(StagingRequestQueueRecord requestRecord) throws IOException {
        return abiStagingUpdateProductionManager.applyStagingChangesToProductionSubtask(requestRecord);
    }

    @Override
    public ABiManagerUploadFileBuilder updateStagingImplantAttributesForRequest(StagingRequestQueueRecord requestRecord) throws IOException, ApplicationException {
        return abiStagingUpdateAttributesManager.updateImplantAttributes(requestRecord);
    }

    @Override
    public ABiManagerUploadFileBuilder buildStagingEditingSpreadsheet(StagingRequestQueueRecord requestRecord) throws IOException, ApplicationException {
        return aBiStagingRequestQueueManager.buildStagingEditingSpreadsheet(requestRecord);
    }

    @Override
    public ABiManagerUploadFileBuilder buildPackagingWorksheet(StagingRequestQueueRecord requestRecord) throws IOException, ApplicationException {
        return aBiStagingRequestQueueManager.buildPackagingWorksheet(requestRecord);
    }

    @Override
    public ABiManagerUploadFileBuilder processStagingFileUpload(StagingRequestQueueRecord requestRecord) throws IOException, ApplicationException {
        return stagingUploadUpdateManager.processIncomingRequest(requestRecord);
    }

    @Override
    public ABiManagerUploadFileBuilder updateCommodityTypeAttributesForRequest(StagingRequestQueueRecord requestRecord) throws IOException, ApplicationException {
        return abiStagingUpdateCommodityTypeManager.updateCommodityTypeAttributes(requestRecord);
    }

    @Override
    public ABiManagerUploadFileBuilder updateGenericIdUnspscMapAttributesForRequest(StagingRequestQueueRecord requestRecord) throws IOException, ApplicationException {
        return abiStagingUpdateGenericIdUnspscMapManager.updateGenericIdUnspscMapAttributes(requestRecord);
    }

    @Override
    public ABiManagerUploadFileBuilder updateUnspscCriticalItemCategoryMapAttributesForRequest(StagingRequestQueueRecord requestRecord) throws IOException, ApplicationException {
        return abiStagingUpdateUnspscCriticalItemCategoryMapManager.updateUnspscCriticalItemCategoryMapAttributes(requestRecord);
    }

    @Override
    public ABiManagerUploadFileBuilder processIncomingRequest(StagingRequestQueueRecord requestRecord) throws IOException, ApplicationException {
        return ecriUploadManager.processIncomingRequest(requestRecord);
    }

    @Override
    public ABiManagerUploadFileBuilder applyNsnsToPackagingRecordsForRequest(StagingRequestQueueRecord requestRecord) throws IOException, ApplicationException {
        return packagingNsnManager.applyNsnsToPackagingRecords(requestRecord);
    }

    @Override
    public ABiManagerUploadFileBuilder promoteApprovalCandidatesForRequest(StagingRequestQueueRecord requestRecord) throws IOException, ApplicationException {
        return promoteApprovalCandidatesManager.promoteApprovalCandidates(requestRecord);
    }

    @Override
    public ABiManagerUploadFileBuilder applyCasingExceptionsForRequest(StagingRequestQueueRecord requestRecord) throws IOException, ApplicationException {
        return applyCasingExceptionsManager.applyCasingExceptions(requestRecord);
    }

    @Override
    public String startSiteCatalogNoABiRecordWorksheet(StagingRequestQueueRecord requestRecord) {
        return aBiStagingRequestQueueManager.startSiteCatalogNoABiRecordWorksheet(requestRecord);
    }

    @Override
    public StagingRequestQueueRecord createStagingRequestQueueRecod(StagingRequestQueueRecord requestRecord) {
        return aBiStagingRequestQueueManager.createStagingRequestQueueRecord(requestRecord);
    }

    @Override
    public void logMessages(List<ProcessingMessage> all) {
        aBiStagingRequestQueueManager.logMessages(all);
    }

    @Override
    public String startPackagingWorksheet(StagingRequestQueueRecord requestRecord) {
        return aBiStagingRequestQueueManager.startPackagingWorksheet(requestRecord);
    }

    @Override
    public AbiCatalogStaging findAbiCatalogStagingRecordById(String id) {
        return abiStagingManager.findRecordById(id);
    }

    @Override
    public AbiCatalogStaging findAbiCatalogStagingRecordByEpi(String epi) {
        return abiStagingManager.findRecordByEpi(epi);
    }

    @Override
    public List<MmcNsnMap> getMmcNsnList(Integer packageQuantity, List<Integer> mmcProductIdentifierList) {
        return aBiStagingRequestQueueManager.getMmcNsnList(packageQuantity, mmcProductIdentifierList);
    }

    @Override
    public PackageUnit getPackageUnitByCode(String packageUnit) {
        return aBiStagingRequestQueueManager.getPackageUnitByCode(packageUnit);
    }

    @Override
    public List<ChangedField> updateAbiCatalogStagingRecord(AbiCatalogStagingRecordWrapper wrapper) {
        return abiUpdateRecordManager.updateRecordIgnoreFields(wrapper);
    }

    @Override
    public List<String> getGudidIdentifierTypeList() {
        return abiStageLookupManager.getGudidIdentifierTypeList();
    }

    @Override
    public List<String> getNetContentTextList() {
        return abiStageLookupManager.getNetContentTextList();
    }

    @Override
    public List<PackageUnit> getPackageUnitList() {
        return abiStageLookupManager.getPackageUnitList();
    }

    @Override
    public void applyNsnsToPackagingRecord(AbiCatalogStaging recordToUpdate) {
        packagingNsnManager.applyNsnsToPackagingRecord(recordToUpdate);
    }

    @Override
    public void updateStagingRequestQueue(StagingRequestQueueRecord requestRecord) {
        aBiStagingRequestQueueManager.updateStagingRequestQueue(requestRecord);
    }






    @Override
    public List<String> buildSiteCatalogNoABiRecordWorksheet(@QueryParam("requestId") String requestId,
                                                             @QueryParam("category") String category,
                                                             @QueryParam("minimumGroupSize") Integer minimumGroupSize,
                                                             @QueryParam("minimumOrderSize") Integer minimumOrderSize,
                                                             @QueryParam("mmcExists") Boolean mmcExists,
                                                             @QueryParam("reportName") String reportName,
                                                             List<ManufacturerSiteCatalogRecords> mfrSiteCatRecList) throws IOException {
        return siteCatalogNoABiRecordWorksheetManager.buildSiteCatalogNoABiRecordWorksheet(requestId, category, minimumGroupSize,
                minimumOrderSize, mmcExists, mfrSiteCatRecList, reportName);
    }

    @Override
    public AbiTempData getAbiTempData(@QueryParam("tempDataId") String tempDataId) {
        return tempDataManager.getAbiTempData(tempDataId);
    }

    @Override
    public Integer deleteAbiTempData(@QueryParam("tempDataId") String tempDataId) {
        tempDataManager.deleteTempData(tempDataId);
        return 1;
    }

    @Override
    public void logErrorToTaskHistory(@QueryParam("category") String category,
                                      @QueryParam("stagingRequestId") String stagingRequestId,
                                      ExceptionInformation exceptionInfo) {
        abiTaskHistoryManager.error(category, stagingRequestId, exceptionInfo);
    }

    @Override
    public void logStagingRequestMessage(@QueryParam("category") String category,
                                         @QueryParam("category") String requestId,
                                         String message) {
        aBiStagingRequestQueueManager.logStagingRequestMessage(category, requestId, message);
/*
    @Override
    public void handleSiteCount(@QueryParam("enterpriseProductIdentifier") String enterpriseProductIdentifier,
                                      @QueryParam("count") Integer count) {
        aBiCollectionManager.error(category, stagingRequestId, message, ex);
    }

 */
}

    @Override
    public String getCategoryForRequestType(@QueryParam("requestType") String requestType) {
        return aBiStagingRequestQueueManager.getCategoryForRequestType(requestType);
    }

    @Override
    public Long getInUseRecordsCount() {
        return abiStagingManager.getInUseRecordsCount();
    }


    @Override
    public void sendRequest(StagingRequest request) {
        abiStagingManager.sendRequest(request);
    }

    @Override
    public AbiCatalogStaging getAbiCatalogStagingRecordByEnterpriseProductIdentifier(String enterpriseProductIdentifier) {
        return abiStagingManager.getAbiCatalogStagingRecordByEnterpriseProductIdentifier(enterpriseProductIdentifier);
    }

    @Override
    public List<ABiCatalogRecordRef> getAbiStagingCatalogRecordRefListforCriticalItems() {
        return abiStagingManager.getAbiStagingCatalogRecordRefListforCriticalItems();
    }

    @Override
    public void updateCriticalItemCategoryRefs(CriticalItemCategoryRef ref) {
        abiStagingManager.updateCriticalItemCategoryRef(ref);
    }

    @Override
    public String applyCasingAndSubstitutionRules(String text) {
        return postProcessManager.applyFormatting(text);
    }
}

