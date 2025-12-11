package logicole.apis.abi;

import logicole.common.api.IMicroserviceApi;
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

import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.MediaType;
import java.io.IOException;
import java.util.List;
import java.util.Map;

@Path("/staging")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface IAbiStagingMicroserviceApi extends IMicroserviceApi {

    @GET
    @Path("/getStatistics")
    AbiCatalogStatistics getStatistics();

    @GET
    @Path("/searchRecords")
    List<AbiCatalogStaging> searchRecords(@QueryParam("mode") String mode,
                                          @QueryParam("matchOption") String matchOption,
                                          @QueryParam("filterData") String filterData);

    @POST
    @Path("/validateRecord")
    FieldValidationStatus validateRecord(AbiCatalogStaging record);

    @POST
    @Path("/requestApprovalForRecord")
    ApprovalRequestResult requestApprovalForRecord(AbiCatalogStaging recordRequestingApproval);

    @POST
    @Path("/updateRecord")
    AbiCatalogStaging updateRecord(@QueryParam("fieldsToIgnore") List<String> fieldsToIgnore, ABiManagerBuilder aBiManagerBuilder);

    @POST
    @Path("/createRecord")
    AbiCatalogStaging createNewRecord(AbiCatalogStaging recordRequestingApproval);

    @POST
    @Path("/findRecordById")
    AbiCatalogStaging findRecordById(String recordId);

    @POST
    @Path("/approveRecord")
    ApprovalResult approveRecord(AbiCatalogStaging recordToApprove);

    @POST
    @Path("/deleteRecord")
    Integer deleteRecord(AbiCatalogStaging recordToDelete);

    @GET
    @Path("/getStagingRequests")
    List<StagingRequestQueueRecord> getStagingRequests(@QueryParam("showSubtasks") Boolean showSubtasks);

    @GET
    @Path("/getDownloadFiles")
    List<AbiDownloadFile> getDownloadFiles();

    @GET
    @Path("/downloadABiFile")
    AbiDownloadFile getDownloadFileInfo(@QueryParam("id") String id);

    @GET
    @Path("/generateGHXItemMasterSpreadsheet")
    StagingRequestResponse generateGHXItemMasterSpreadsheet();

    @GET
    @Path("/generateMmcExceptionReport")
    StagingRequestResponse generateMmcExceptionReport();

    @GET
    @Path("/applyStagingChangesToProduction")
    StagingRequestResponse applyStagingChangesToProduction(@QueryParam("startIndex") Integer startIndex,
                                                           @QueryParam("finalEndIndex") Integer finalEndIndex,
                                                           @QueryParam("chunkSize") Integer chunkSize);

    @GET
    @Path("/updateCommodityTypeAttributes")
    StagingRequestResponse updateCommodityTypeAttributes();

    @GET
    @Path("/updateGenericIdUnspscMapAttributes")
    StagingRequestResponse updateGenericIdUnspscMapAttributes();

    @GET
    @Path("/updateUnspscCriticalItemCategoryMapAttributes")
    StagingRequestResponse updateUnspscCriticalItemCategoryMapAttributes();

    @GET
    @Path("/applyNsnsToPackagingRecords")
    StagingRequestResponse applyNsnsToPackagingRecords();

    @GET
    @Path("/promoteApprovalCandidates")
    StagingRequestResponse promoteApprovalCandidates(@QueryParam("catalogSource") String catalogSource);

    @GET
    @Path("/applyCasingExceptions")
    StagingRequestResponse applyCasingExceptions();

    @GET
    @Path("/updateStagingImplantAttributes")
    StagingRequestResponse updateStagingImplantAttributes();

    @GET
    @Path("/generateStagingEditingSpreadsheet")
    StagingRequestResponse generateStagingEditingSpreadsheet(@QueryParam("mode") String mode,
                                                             @QueryParam("matchOption") String matchOption,
                                                             @QueryParam("filterData") String filterData);

    @GET
    @Path("/generatePackagingWorksheet")
    StagingRequestResponse generatePackagingWorksheet(@QueryParam("mode") String mode,
                                                      @QueryParam("matchOption") String matchOption,
                                                      @QueryParam("filterData") String filterData);

    @POST
    @Path("/getRecordsInIdList")
    List<AbiCatalogStaging> getRecordsInIdList(@QueryParam("searchType") ESearchAndReplaceType searchType,
                                               List<String> idList);

    @POST
    @Path("/insertAbiDownloadFile")
    void insertAbiDownloadFile(AbiDownloadFile fileRecord);

    @GET
    @Path("/searchForWordInStagingRecords")
    List<AbiCatalogStaging> searchForWordInStagingRecords(@QueryParam("searchType") ESearchAndReplaceType searchType,
                                                          @QueryParam("searchString") String searchString,
                                                          @QueryParam("matchEntireAttribute") Boolean matchEntireAttribute);

    @GET
    @Path("/replaceWordInStagingRecords")
    List<String> replaceWordInStagingRecords(@QueryParam("searchType") ESearchAndReplaceType searchType,
                                             @QueryParam("oldString") String oldString,
                                             @QueryParam("newString") String newString,
                                             @QueryParam("matchEntireAttribute") Boolean matchEntireAttribute) throws ApplicationException;

    @GET
    @Path("/generateSiteCatalogNoABiRecordWorksheet")
    StagingRequestResponse generateSiteCatalogNoABiRecordWorksheet(@QueryParam("minimumGroupSize") Integer minimumGroupSize,
                                                                   @QueryParam("minimumOrderSum") Integer minimumOrderSum,
                                                                   @QueryParam("mmcExists") Boolean mmcExists,
                                                                   @QueryParam("manufacturerNameRange") String manufacturerNameRange);

    @GET
    @Path("/deleteStagingRequest")
    boolean deleteStagingRequest(@QueryParam("stagingRequestId") String stagingRequestId);

    @GET
    @Path("/deleteABiFile")
    Integer deleteABiFile(@QueryParam("id") String id) throws IOException;

    @POST
    @Path("/doesEnterpriseProductIdentifierExist")
    boolean doesEnterpriseProductIdentifierExist(String enterpriseProductIdentifier);

    @GET
    @Path("/getPriorStagingRequestCount")
    Long getPriorStagingRequestCount(@QueryParam("olderThanDays") Integer olderThanDays);

    @GET
    @Path("/deletePriorStagingRequests")
    Long deletePriorStagingRequests(@QueryParam("olderThanDays") Integer olderThanDays);

    @GET
    @Path("/adjustEcriEquipmentCount")
    void adjustEcriEquipmentCount(@QueryParam("ecriGuid") String ecriGuid, @QueryParam("adjustment") Integer adjustment);

    @POST
    @Path("/syncEquipmentRecordCounts")
    List<String> syncEquipmentRecordCounts(Map<String, Integer> ecriProductCounts);

    @POST
    @Path("/doesRequestAlreadyExist")
    boolean doesRequestAlreadyExist(StagingRequest stagingRequest);

    @POST
    @Path("/buildGhxItemMasterSpreadsheet")
    ABiManagerUploadFileBuilder buildGhxItemMasterSpreadsheet(StagingRequestWrapper wrapper) throws IOException, ApplicationException;

    @POST
    @Path("/processGhxUpload")
    void processGhxUpload(StagingRequestQueueRecord requestRecord) throws IOException;

    @POST
    @Path("/processScriptProUpload")
    void processScriptProUpload(StagingRequestQueueRecord requestRecord);

    @POST
    @Path("/processMmcNsnMapUpload")
    ABiManagerUploadFileBuilder processMmcNsnMapUpload(StagingRequestQueueRecord requestRecord) throws ApplicationException;

    @POST
    @Path("/processItemResearchUpload")
    ABiManagerItemResearchUploadFileBuilder processItemResearchUpload(StagingRequestQueueRecord requestRecord) throws ApplicationException;

    @POST
    @Path("/updateSiteCountForEnterpriseProductIdentifier")
    Integer updateSiteCountForEnterpriseProductIdentifier(@QueryParam("enterpriseProductIdentifier") String enterpriseProductIdentifier, @QueryParam("siteCount") Integer siteCount) throws ApplicationException;


    @POST
    @Path("/buildMmcExceptionReport")
    ABiManagerUploadFileBuilder buildMmcExceptionReport(StagingRequestQueueRecord requestRecord) throws ApplicationException, IOException;

    @POST
    @Path("/runApplyStagingChangesToProduction")
    ABiManagerUploadFileBuilder runApplyStagingChangesToProduction(StagingRequestQueueRecord requestRecord) throws IOException, ApplicationException;

    @POST
    @Path("/runApplyStagingChangesToProductionSubtask")
    List<MoveRecordsResponse> runApplyStagingChangesToProductionSubtask(StagingRequestQueueRecord requestRecord) throws IOException;

    @POST
    @Path("/updateStagingImplantAttributesForRequest")
    ABiManagerUploadFileBuilder updateStagingImplantAttributesForRequest(StagingRequestQueueRecord requestRecord) throws IOException, ApplicationException;

    @POST
    @Path("/buildStagingEditingSpreadsheet")
    ABiManagerUploadFileBuilder buildStagingEditingSpreadsheet(StagingRequestQueueRecord requestRecord) throws IOException, ApplicationException;

    @POST
    @Path("/buildPackagingWorksheet")
    ABiManagerUploadFileBuilder buildPackagingWorksheet(StagingRequestQueueRecord requestRecord) throws IOException, ApplicationException;

    @POST
    @Path("/processStagingFileUpload")
    ABiManagerUploadFileBuilder processStagingFileUpload(StagingRequestQueueRecord requestRecord) throws IOException, ApplicationException;

    @POST
    @Path("/updateCommodityTypeAttributesForRequest")
    ABiManagerUploadFileBuilder updateCommodityTypeAttributesForRequest(StagingRequestQueueRecord requestRecord) throws IOException, ApplicationException;

    @POST
    @Path("/updateGenericIdUnspscMapAttributesForRequest")
    ABiManagerUploadFileBuilder updateGenericIdUnspscMapAttributesForRequest(StagingRequestQueueRecord requestRecord) throws IOException, ApplicationException;

    @POST
    @Path("/updateUnspscCriticalItemCategoryMapAttributesForRequest")
    ABiManagerUploadFileBuilder updateUnspscCriticalItemCategoryMapAttributesForRequest(StagingRequestQueueRecord requestRecord) throws IOException, ApplicationException;

    @POST
    @Path("/processIncomingRequest")
    ABiManagerUploadFileBuilder processIncomingRequest(StagingRequestQueueRecord requestRecord) throws IOException, ApplicationException;

    @POST
    @Path("/applyNsnsToPackagingRecordsForRequest")
    ABiManagerUploadFileBuilder applyNsnsToPackagingRecordsForRequest(StagingRequestQueueRecord requestRecord) throws IOException, ApplicationException;

    @POST
    @Path("/promoteApprovalCandidatesForRequest")
    ABiManagerUploadFileBuilder promoteApprovalCandidatesForRequest(StagingRequestQueueRecord requestRecord) throws IOException, ApplicationException;

    @POST
    @Path("/applyCasingExceptionsForRequest")
    ABiManagerUploadFileBuilder applyCasingExceptionsForRequest(StagingRequestQueueRecord requestRecord) throws IOException, ApplicationException;

    @POST
    @Path("/startSiteCatalogNoABiRecordWorksheet")
    String startSiteCatalogNoABiRecordWorksheet(StagingRequestQueueRecord requestRecord);

    @POST
    @Path("/createStagingRequestQueueRecod")
    StagingRequestQueueRecord createStagingRequestQueueRecod(StagingRequestQueueRecord requestRecord);

    @POST
    @Path("/logMessages")
    void logMessages(List<ProcessingMessage> all);

    @POST
    @Path("/startPackagingWorksheet")
    String startPackagingWorksheet(StagingRequestQueueRecord requestRecord);

    @GET
    @Path("findAbiCatalogStagingRecordById")
    AbiCatalogStaging findAbiCatalogStagingRecordById(@QueryParam("id") String id);

    @GET
    @Path("findAbiCatalogStagingRecordByEpi")
    AbiCatalogStaging findAbiCatalogStagingRecordByEpi(@QueryParam("epi") String epi);

    @POST
    @Path("getMmcNsnList")
    List<MmcNsnMap> getMmcNsnList(@QueryParam("packageQuantity") Integer packageQuantity, List<Integer> mmcProductIdentifierList);

    @GET
    @Path("getPackageUnitByCode")
    PackageUnit getPackageUnitByCode(@QueryParam("packageUnit") String packageUnit);

    @POST
    @Path("updateAbiCatalogStagingRecord")
    List<ChangedField> updateAbiCatalogStagingRecord(AbiCatalogStagingRecordWrapper wrapper);

    @GET
    @Path("getGudidIdentifierTypeList")
    List<String> getGudidIdentifierTypeList();

    @GET
    @Path("getNetContentTextList")
    List<String> getNetContentTextList();

    @GET
    @Path("getPackageUnitList")
    List<PackageUnit> getPackageUnitList();

    @POST
    @Path("applyNsnsToPackagingRecord")
    void applyNsnsToPackagingRecord(AbiCatalogStaging recordToUpdate);

    @POST
    @Path("updateStagingRequestQueue")
    void updateStagingRequestQueue(StagingRequestQueueRecord requestRecord);


    @POST
    @Path("buildSiteCatalogNoABiRecordWorksheet")
    List<String> buildSiteCatalogNoABiRecordWorksheet(@QueryParam("requestId") String requestId,
                                                      @QueryParam("category") String category,
                                                      @QueryParam("minimumGroupSize") Integer minimumGroupSize,
                                                      @QueryParam("minimumOrderSize") Integer minimumOrderSize,
                                                      @QueryParam("mmcExists") Boolean mmcExists,
                                                      @QueryParam("reportName") String reportName,
                                                      List<ManufacturerSiteCatalogRecords> mfrSiteCatRecList) throws IOException;

    @GET
    @Path("getAbiTempData")
    AbiTempData getAbiTempData(@QueryParam("tempDataId") String tempDataId);

    @GET
    @Path("deleteAbiTempData")
    Integer deleteAbiTempData(@QueryParam("tempDataId") String tempDataId);

    @POST
    @Path("logErrorToTaskHistory")
    void logErrorToTaskHistory(@QueryParam("category") String category,
                               @QueryParam("stagingRequestId") String stagingRequestId,
                               ExceptionInformation exceptionInfo);

    @POST
    @Path("logStagingRequestMessage")
    void logStagingRequestMessage(@QueryParam("category") String category,
                                  @QueryParam("requestId") String requestId,
                                  String message);

    @GET
    @Path("getCategoryForRequestType")
    String getCategoryForRequestType(@QueryParam("requestType") String requestType);

    @GET
    @Path("/getInUseRecordsCount")
    Long getInUseRecordsCount();

    @POST
    @Path("sendRequest")
    void sendRequest(StagingRequest request);

    @GET
    @Path("/getAbiCatalogStagingRecordByEnterpriseProductIdentifier")
    AbiCatalogStaging getAbiCatalogStagingRecordByEnterpriseProductIdentifier(@QueryParam("enterpriseProductIdentifier") String enterpriseProductIdentifier);

    @GET
    @Path("getAbiStagingCatalogRecordRefListforCriticalItems")
    List<ABiCatalogRecordRef> getAbiStagingCatalogRecordRefListforCriticalItems();

    @POST
    @Path("updateCriticalItemCategoryRefs")
    void updateCriticalItemCategoryRefs(CriticalItemCategoryRef ref);

    @GET
    @Path("applyCasingAndSubstitutionRules")
    String applyCasingAndSubstitutionRules(@QueryParam("text") String text);
}
