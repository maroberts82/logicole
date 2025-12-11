package logicole.servers.abi.business.staging;

import logicole.common.datamodels.abi.*;
import logicole.common.datamodels.abi.staging.*;
import logicole.common.datamodels.abi.types.StagingRequestType;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.ref.ReferenceObject;
import logicole.common.datamodels.user.CurrentUserBtRef;
import logicole.common.general.jms.JmsClient;
import logicole.common.general.logging.ILogger;
import logicole.common.general.util.DateUtil;
import logicole.common.general.util.JSONUtil;
import logicole.common.servers.business.RequestData;
import logicole.common.servers.business.SearchHelper;
import logicole.common.servers.persistence.BusinessEventHistoryDao;
import logicole.common.servers.persistence.ConfigurationDao;
import logicole.common.servers.rest.MicroserviceRequestUtil;
import logicole.servers.abi.business.PostProcessManager;
import logicole.servers.abi.business.dataquality.DataQualityValidationsManager;
import logicole.servers.abi.dao.staging.AbiCatalogStagingDao;
import logicole.servers.abi.dao.staging.AbiDownloadFileDao;
import logicole.servers.abi.dao.staging.AbiTaskHistoryDao;
import logicole.servers.abi.dao.staging.StagingRequestQueueDao;
import logicole.servers.abi.dao.taxonomy.ABiTaxonomyDao;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.mockito.stubbing.Answer;

import java.util.*;

import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class ABiStagingManagerTest {
    @Mock
    protected ILogger logger;
    @Mock
    protected JSONUtil jsonUtil;
    @Mock
    protected RequestData requestData;
    @Mock
    private MicroserviceRequestUtil microserviceRequestUtil;
    @Mock
    protected BusinessEventHistoryDao businessEventHistoryDao;
    @Mock
    protected ConfigurationDao configurationDao;
    @Mock
    private SearchHelper searchHelper;

    @Mock
    private AbiCatalogStagingDao abiCatalogStagingDao;
    @Mock
    private DataQualityValidationsManager dataQualityValidationsManager;
    @Mock
    private ApprovalManager approvalManager;
    @Mock
    private StagingRequestQueueDao stagingRequestQueueDao;
    @Mock
    private AbiDownloadFileDao abiDownloadFileDao;
    @Mock
    private ABiTaxonomyDao aBiTaxonomyDao;
    @Mock
    private DateUtil dateUtil;
    @Mock
    private AbiTaskHistoryDao abiTaskHistoryDao;
    @Mock
    private JmsClient jmsClient;
    @Mock
    private PostProcessManager postProcessManager;

    @InjectMocks
    private AbiStagingManager mgr;


    @Before
    public void before() {
        CurrentUserBtRef currentUserBtRef = new CurrentUserBtRef();
        currentUserBtRef.fullName = "Spanky McFardle, Esquire";
        currentUserBtRef.currentOrgId = "McFardle Industries";
        currentUserBtRef.pkiDn = "pkidn.for.spanky";
        currentUserBtRef.orgTypeId = "commercial";
        currentUserBtRef.correlationId = "spanky.corr";
        currentUserBtRef.organizationRef = new OrganizationRef();
//        when(requestData.hasCurrentUserRef()).thenReturn(true);
//        when(requestData.getCurrentUserRef()).thenReturn(currentUserBtRef);
    }

    @Test
    public void getStatisticsTest() {
        mgr.getStatistics();

        verify(abiCatalogStagingDao).getStatistics();
    }

    @Test
    public void searchRecordsTest() {
        String mode = "ALL";
        String matchOption = "CONTAINS";
        String filterData = "fd";

        List<AbiCatalogStaging> dbRecords = new ArrayList<>();
        when(abiCatalogStagingDao.searchRecords(mode, matchOption, filterData)).thenReturn(dbRecords);

        mgr.searchRecords(mode, matchOption, filterData);

        verify(abiCatalogStagingDao).searchRecords(mode, matchOption, filterData);
    }

    @Test
    public void testSearchRecordsBadMode() {
        String mode = "BAD";
        String matchOption = "BAD";
        String filterData = "BAD";

        List<AbiCatalogStaging> dbRecords = new ArrayList<>();
        when(abiCatalogStagingDao.searchRecords(mode, matchOption, filterData)).thenReturn(dbRecords);

        mgr.searchRecords(mode, matchOption, filterData);
        verify(abiCatalogStagingDao).searchRecords(mode, matchOption, filterData);
    }

    @Test
    public void testSearchRecordsBadMatchOption() {
        String mode = "ALL";
        String matchOption = "BAD";
        String filterData = "BAD";

        List<AbiCatalogStaging> dbRecords = new ArrayList<>();
        when(abiCatalogStagingDao.searchRecords(mode, matchOption, filterData)).thenReturn(dbRecords);

        mgr.searchRecords(mode, matchOption, filterData);
        verify(abiCatalogStagingDao).searchRecords(mode, matchOption, filterData);
    }

    @Test
    public void testRequestApprovalForRecordSuccess() {
        AbiCatalogStaging recordToApprove = mock(AbiCatalogStaging.class);
        FieldValidationStatus status = mock(FieldValidationStatus.class);
        status.messageList = new ArrayList<>();

        when(dataQualityValidationsManager.enterpriseProductIdentifierIsSpecified(recordToApprove)).thenReturn(Boolean.TRUE);
        when(dataQualityValidationsManager.enterpriseProductIdentifierTypeIsSpecified(recordToApprove)).thenReturn(Boolean.TRUE);
        when(dataQualityValidationsManager.enterpriseProductIdentifierTypeIsValid(recordToApprove)).thenReturn(Boolean.TRUE);
        when(dataQualityValidationsManager.enterpriseProductIdentifierFormatIsValid(recordToApprove)).thenReturn(Boolean.TRUE);
        when(dataQualityValidationsManager.manufacturerIsSpecified(recordToApprove)).thenReturn(Boolean.TRUE);
        when(dataQualityValidationsManager.ndcIsSpecified(recordToApprove)).thenReturn(Boolean.TRUE);
        when(dataQualityValidationsManager.ndcIsSpecified(recordToApprove)).thenReturn(Boolean.TRUE);
        when(dataQualityValidationsManager.ndcIsValidFormat(recordToApprove)).thenReturn(Boolean.TRUE);
        when(dataQualityValidationsManager.commodityTypeIsSpecified(recordToApprove)).thenReturn(Boolean.TRUE);
        when(dataQualityValidationsManager.clinicalDescriptionIsSpecified(recordToApprove)).thenReturn(Boolean.TRUE);
        when(dataQualityValidationsManager.shortItemDescriptionIsSpecified(recordToApprove)).thenReturn(Boolean.TRUE);
        when(dataQualityValidationsManager.longItemDescriptionIsSpecified(recordToApprove)).thenReturn(Boolean.TRUE);

        when(approvalManager.getApprovalStatus(recordToApprove)).thenReturn(status);
        ApprovalRequestResult approvalRequestResult = new ApprovalRequestResult();
        approvalRequestResult.messageList.addAll(status.messageList);
        approvalRequestResult.recordRequestingApproval = null;

        ApprovalRequestResult result = mgr.requestApprovalForRecord(recordToApprove);

        Assert.assertNotNull(result);
        Assert.assertTrue(result.approvalCanBeRequested);
        Assert.assertNotNull(result.recordRequestingApproval);
        verify(approvalManager).getApprovalStatus(recordToApprove);
    }

    @Test
    public void testGetStagingRequests() {
        List<StagingRequestQueueRecord> stagingRequests = new ArrayList();
        stagingRequests.add(mock(StagingRequestQueueRecord.class));
        when(stagingRequestQueueDao.getStagingRequests(any())).thenReturn(stagingRequests);
        List<StagingRequestQueueRecord> returnRecords = new ArrayList();
        returnRecords.add(mock(StagingRequestQueueRecord.class));

        List<StagingRequestQueueRecord> results = mgr.getStagingRequests(true);

        Assert.assertNotNull(results);

        verify(stagingRequestQueueDao).getStagingRequests(any());

    }

    @Test
    public void getDownloadFiles() {
        List<AbiDownloadFile> downloadFilesList = new ArrayList();
        downloadFilesList.add(mock(AbiDownloadFile.class));
        when(abiDownloadFileDao.findAll()).thenReturn(downloadFilesList);

        List<AbiDownloadFile> returnList = new ArrayList();
        returnList.add(mock(AbiDownloadFile.class));

        List<AbiDownloadFile> result = mgr.getDownloadFiles();

        Assert.assertNotNull(result);

        verify(abiDownloadFileDao).findAll();
    }

    @Test
    public void testApproveRecord() {
        AbiCatalogStaging record = buildRecord();
        FieldValidationStatus fieldValidationStatus = new FieldValidationStatus();
        AbiCatalogStaging doRecord = mock(AbiCatalogStaging.class);

        mgr.approveRecord(record);
    }

    @Test
    public void testFindRecordById() {
        String id = "10";

        AbiCatalogStaging record = mock(AbiCatalogStaging.class);
        when(abiCatalogStagingDao.findById(anyString())).thenReturn(record);

        AbiCatalogStaging result = mgr.findRecordById(id);

        Assert.assertNotNull(result);

        verify(abiCatalogStagingDao).findById(id);
    }

    private AbiCatalogStaging buildRecord() {
        AbiCatalogStaging record = new AbiCatalogStaging();
        List<PackagingDetail> packaging = new ArrayList<>();
        PackagingDetail pd = new PackagingDetail();
        packaging.add(pd);
        record.packaging = packaging;
        record.commodityType = "C";
        record.enterpriseProductIdentifier = "E";
        record.unspscCode = 1;
        record.packagingDescription = "P";

        pd.enterprisePackageIdentifier = "P";
        pd.packageUnitDescription = "D";
        pd.packageUnit = "U";
        return record;
    }

    @Test
    public void testRequestApprovalForRecordFailure() {
        AbiCatalogStaging recordToApprove = mock(AbiCatalogStaging.class);
        FieldValidationStatus status = mock(FieldValidationStatus.class);
        status.recordHasValidationErrors = true;
        status.messageList = new ArrayList();
        status.messageList.add("cannot be approved");

        when(dataQualityValidationsManager.enterpriseProductIdentifierIsSpecified(recordToApprove)).thenReturn(Boolean.TRUE);
        when(dataQualityValidationsManager.enterpriseProductIdentifierTypeIsSpecified(recordToApprove)).thenReturn(Boolean.TRUE);
        when(dataQualityValidationsManager.enterpriseProductIdentifierTypeIsValid(recordToApprove)).thenReturn(Boolean.TRUE);
        when(dataQualityValidationsManager.enterpriseProductIdentifierFormatIsValid(recordToApprove)).thenReturn(Boolean.TRUE);
        when(dataQualityValidationsManager.manufacturerIsSpecified(recordToApprove)).thenReturn(Boolean.TRUE);
        when(dataQualityValidationsManager.ndcIsSpecified(recordToApprove)).thenReturn(Boolean.TRUE);
        when(dataQualityValidationsManager.ndcIsSpecified(recordToApprove)).thenReturn(Boolean.TRUE);
        when(dataQualityValidationsManager.ndcIsValidFormat(recordToApprove)).thenReturn(Boolean.TRUE);
        when(dataQualityValidationsManager.commodityTypeIsSpecified(recordToApprove)).thenReturn(Boolean.TRUE);
        when(dataQualityValidationsManager.clinicalDescriptionIsSpecified(recordToApprove)).thenReturn(Boolean.TRUE);
        when(dataQualityValidationsManager.shortItemDescriptionIsSpecified(recordToApprove)).thenReturn(Boolean.TRUE);
        when(dataQualityValidationsManager.longItemDescriptionIsSpecified(recordToApprove)).thenReturn(Boolean.TRUE);

        when(approvalManager.getApprovalStatus(recordToApprove)).thenReturn(status);

        ApprovalRequestResult result = mgr.requestApprovalForRecord(recordToApprove);

        Assert.assertNotNull(result);
        Assert.assertFalse(result.approvalCanBeRequested);
        Assert.assertNotNull(result.recordRequestingApproval);
        verify(approvalManager).getApprovalStatus(recordToApprove);
    }

    @Test
    public void testRequestApprovalForRecordFailureNullMessageList() {
        AbiCatalogStaging recordToApprove = mock(AbiCatalogStaging.class);
        FieldValidationStatus status = mock(FieldValidationStatus.class);
        status.recordHasValidationErrors = false;
        status.messageList = null;

        when(dataQualityValidationsManager.enterpriseProductIdentifierIsSpecified(recordToApprove)).thenReturn(Boolean.TRUE);
        when(dataQualityValidationsManager.enterpriseProductIdentifierTypeIsSpecified(recordToApprove)).thenReturn(Boolean.TRUE);
        when(dataQualityValidationsManager.enterpriseProductIdentifierTypeIsValid(recordToApprove)).thenReturn(Boolean.TRUE);
        when(dataQualityValidationsManager.enterpriseProductIdentifierFormatIsValid(recordToApprove)).thenReturn(Boolean.TRUE);
        when(dataQualityValidationsManager.manufacturerIsSpecified(recordToApprove)).thenReturn(Boolean.TRUE);
        when(dataQualityValidationsManager.ndcIsSpecified(recordToApprove)).thenReturn(Boolean.TRUE);
        when(dataQualityValidationsManager.ndcIsSpecified(recordToApprove)).thenReturn(Boolean.TRUE);
        when(dataQualityValidationsManager.ndcIsValidFormat(recordToApprove)).thenReturn(Boolean.TRUE);
        when(dataQualityValidationsManager.commodityTypeIsSpecified(recordToApprove)).thenReturn(Boolean.TRUE);
        when(dataQualityValidationsManager.clinicalDescriptionIsSpecified(recordToApprove)).thenReturn(Boolean.TRUE);
        when(dataQualityValidationsManager.shortItemDescriptionIsSpecified(recordToApprove)).thenReturn(Boolean.TRUE);
        when(dataQualityValidationsManager.longItemDescriptionIsSpecified(recordToApprove)).thenReturn(Boolean.TRUE);

        when(approvalManager.getApprovalStatus(recordToApprove)).thenReturn(status);

        ApprovalRequestResult result = mgr.requestApprovalForRecord(recordToApprove);

        Assert.assertNotNull(result);
        Assert.assertTrue(result.approvalCanBeRequested);
        Assert.assertNotNull(result.recordRequestingApproval);
        verify(approvalManager).getApprovalStatus(recordToApprove);
    }

    @Test
    public void testGenerateGHXItemMasterSpreadsheetAlreadyQueued() {
        when(stagingRequestQueueDao.isRequestTypeQueued(StagingRequestType.BUILD_GHX_ITEM_MASTER_SPREADSHEET)).thenAnswer(answerTrue());
        StagingRequestResponse response = mgr.generateGHXItemMasterSpreadsheet();

        Assert.assertNotNull(response);
        Assert.assertEquals(response.notes, "A Build GHX Item Master Spreadsheet Request is already being processed.");
    }

    private static Answer<Boolean> answerTrue() {
        return invocation -> true;
    }

    @Test
    public void deleteStagingRequest() {
        String stagingRequestId = "10";
        when(stagingRequestQueueDao.deleteStagingRequest(stagingRequestId)).thenReturn(true);
        boolean result = mgr.deleteStagingRequest((stagingRequestId));

        Assert.assertEquals(result, true);

        verify(stagingRequestQueueDao).deleteStagingRequest(stagingRequestId);

    }

    @Test
    public void testGetDownloadFileInfo() {
        String id = "10";
        AbiDownloadFile file = mock(AbiDownloadFile.class);
        when(abiDownloadFileDao.findById(id)).thenReturn(file);

        AbiDownloadFile result = mgr.getDownloadFileInfo(id);

        Assert.assertNotNull(result);
        verify(abiDownloadFileDao).findById(id);

    }

    @Test
    public void testDeleteABiFile() {
        String id = "10";
        AbiDownloadFile file = mock(AbiDownloadFile.class);
        file.fileType = EAbiFileType.GhxExport;
        file.fileManagerId = "fmid";
        when(file.getId()).thenReturn(id);

        int numDeleted = mgr.deleteABiFile(id);

        verify(abiDownloadFileDao).deleteById(file.getId());
    }

    @Test
    public void getPriorStagingRequestCountTest() {
        Date date = mock(Date.class);
        Long result = mgr.getPriorStagingRequestCount(10);
    }

    @Test
    public void deletePriorStagingRequestsTest() {
        Date date = mock(Date.class);
        Long result = mgr.deletePriorStagingRequests(10);
    }

    @Test
    public void testSetBaseDao() {
        mgr.setBaseDao();
    }

    @Test
    public void testCreateNewRecord() {
        AbiCatalogStaging record = mock(AbiCatalogStaging.class);
        AbiCatalogStaging result = mgr.createNewRecord(record);
    }

    @Test
    public void testFindRecordByEpi() {
        mgr.findRecordByEpi("spanky");
    }

    @Test
    public void testUpdateGenericIdUnspscMapAttributes() {
        StagingRequestResponse result = mgr.updateGenericIdUnspscMapAttributes();
    }

    @Test
    public void testUpdateUnspscCriticalItemCategoryMapAttributes() {
        StagingRequestResponse result = mgr.updateUnspscCriticalItemCategoryMapAttributes();
    }

    @Test
    public void testApplyNsnsToPackagingRecords() {
        StagingRequestResponse result = mgr.applyNsnsToPackagingRecords();
    }

    @Test
    public void testPromoteApprovalCandidates() {
        StagingRequestResponse result = mgr.promoteApprovalCandidates("GHX");
    }

    @Test
    public void testApplyCasingExceptions() {
        StagingRequestResponse result = mgr.applyCasingExceptions();
    }

    @Test
    public void testUpdateStagingImplantAttributes() {
        StagingRequestResponse result = mgr.updateStagingImplantAttributes();
    }

    @Test
    public void testUpdateCommodityTypeAttributes() {
        StagingRequestResponse result = mgr.updateCommodityTypeAttributes();
    }

    @Test
    public void testDeleteRecord() {
        AbiCatalogStaging recordToDelete = mock(AbiCatalogStaging.class);
        mgr.deleteRecord(recordToDelete);
    }

    @Test
    public void testGenerateMmcExceptionReport() {
        StagingRequestResponse result = mgr.generateMmcExceptionReport();
    }

    @Test
    public void testApplyStagingChangesToProduction() {
        StagingRequestResponse result = mgr.applyStagingChangesToProduction(1, 200, 10);
    }

    @Test
    public void testSendRequest() {
        StagingRequest request = new StagingRequest();
        mgr.sendRequest(request);
    }

    @Test
    public void testIsModeValid() {
        mgr.isModeValid("foo");
    }

    @Test
    public void testIsMatchOptionValid() {
        mgr.isMatchOptionValid("foo");
    }

    @Test
    public void testGetRecordsInIdList() {
        List<String> idList = new ArrayList<>();
        idList.add("spanky");
        List<AbiCatalogStaging> result = mgr.getRecordsInIdList(ESearchAndReplaceType.ProductType, idList);
    }

    @Test
    public void testInsertAbiDownloadFile() {
        AbiDownloadFile file = new AbiDownloadFile();
        mgr.insertAbiDownloadFile(file);
    }

    @Test
    public void testSearchForWordInStagingRecords() {
        List<AbiCatalogStaging> result = mgr.searchForWordInStagingRecords(ESearchAndReplaceType.Descriptions, "fun", true);
    }

    @Test
    public void testReplaceWordInStagingRecords() {
        List<String> result = mgr.replaceWordInStagingRecords(ESearchAndReplaceType.Descriptions, "old",
                "new", true);
    }

    @Test
    public void testGenerateStagingEditingSpreadsheet() {
        StagingRequestResponse result = mgr.generateStagingEditingSpreadsheet("test", "full", "fun");
    }

    @Test
    public void testGeneratePackagingWorksheet() {
        StagingRequestResponse result = mgr.generatePackagingWorksheet("test", "full", "junk");
    }

    @Test
    public void testGenerateSiteCatalogNoAbiRecordWorksheet() {
        StagingRequestResponse result = mgr.generateSiteCatalogNoABiRecordWorksheet(10, 100,
                true, "A-L");
    }

    @Test
    public void testProcessDataUploadFile() {
        mgr.processDataUploadFile(EABiUploadType.ITEM_RESEARCH, "/temp/foo.bar");
    }

    @Test
    public void testUpdateRecordIgnoreFields() {
        AbiCatalogStaging sourceRecord = mock(AbiCatalogStaging.class);
        AbiCatalogBase recordWithUpdates = mock(AbiCatalogBase.class);
        List<String> fieldsToIgnore = new ArrayList<>();
        fieldsToIgnore.add("spanky");
        mgr.updateRecordIgnoreFields(sourceRecord, recordWithUpdates, fieldsToIgnore, true);
    }

    @Test
    public void testDoesEnterpriseProductIdentifierExist() {
        boolean result = mgr.doesEnterpriseProductIdentifierExist("spanky");
    }
    @Test
    public void testAdjustEcriEquipmentCount() {
        mgr.adjustEcriEquipmentCount("spanky", 10);
    }
    @Test
    public void testSyncEquipmentRecordCounts() {
        Map<String, Integer> ecriProductCounts = new HashMap<>();
        ecriProductCounts.put("abc", 1);
        ecriProductCounts.put("def", 3);
        List<String> result = mgr.syncEquipmentRecordCounts(ecriProductCounts);
    }

    @Test
    public void testCreateUploadAbiFileRequest() {
        StagingRequestResponse result = mgr.createUploadAbiFileRequest("spanky", "mcfardle",
                EAbiFileType.GhxExport, "/foo.tmp");
    }

    @Test
    public void testGetAbiCatalogStagingRecordByEnterpriseProductIdentifier() {
        AbiCatalogStaging result = mgr.getAbiCatalogStagingRecordByEnterpriseProductIdentifier("spanky");
    }
    @Test
    public void testGetAbiStagingCatalogRecordRefListForCriticalItems() {
        List<ABiCatalogRecordRef> list = mgr.getAbiStagingCatalogRecordRefListforCriticalItems();
    }

    @Test
    public void testUpdateCriticalItemCategoryRef() {
        CriticalItemCategoryRef ref = new CriticalItemCategoryRef();
        mgr.updateCriticalItemCategoryRef(ref);
    }

    @Test
    public void testGetDistinctManufacturerNames() {
        List<String> result = mgr.getDistinctManufacturerNames();
    }

    @Test
    public void testPopulateBusinessRefsForManufacturer() {
        BusinessRef ref = new BusinessRef();
        mgr.populateBusinessRefsForManufacturer("spanky", ref);
    }
}

