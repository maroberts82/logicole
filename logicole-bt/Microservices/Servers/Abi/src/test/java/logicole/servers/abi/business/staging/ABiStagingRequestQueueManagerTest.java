package logicole.servers.abi.business.staging;

import static org.mockito.Mockito.*;

import logicole.common.datamodels.abi.delta.GHXRecord;
import logicole.common.datamodels.abi.delta.ScriptProRecord;
import logicole.common.datamodels.abi.staging.*;
import logicole.common.datamodels.abi.types.StagingRequestType;
import logicole.common.datamodels.filemanager.FileManager;
import logicole.common.datamodels.product.ProductSeqIdInfo;
import logicole.common.general.configuration.ConfigurationManager;
import logicole.common.general.logging.ILogger;
import logicole.common.general.util.DateUtil;
import logicole.servers.abi.business.ABiFileManager;
import logicole.servers.abi.business.EnterpriseCatalogLookupDataManager;
import logicole.servers.abi.business.delta.DeltaRequestQueueManager;
import logicole.servers.abi.business.staging.business.ABiStagingRequestQueueManager;
import logicole.servers.abi.business.staging.business.PackagingWorksheetManager;
import logicole.servers.abi.business.staging.business.StagingOfflineEditingManager;
import logicole.servers.abi.dao.delta.ABiDeltaStagingRecordDao;
import logicole.servers.abi.dao.packageunit.PackageUnitDao;
import logicole.servers.abi.dao.staging.*;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.io.IOException;
import java.util.*;


@RunWith(MockitoJUnitRunner.class)
//@Ignore
public class ABiStagingRequestQueueManagerTest {
    @Mock
    private ILogger logger;
    @Mock
    private AbiCatalogStagingDao abiCatalogStagingDao;
    @Mock
    private DateUtil dateUtil;
    @Mock
    private StagingRequestQueueDao stagingRequestQueueDao;
    @Mock
    private ConfigurationManager cfgMgr;
    @Mock
    private AbiDownloadFileDao abiDownloadFileDao;
    @Mock
    private AbiTaskHistoryManager abiTaskHistoryManager;

    @Mock
    private AbiTaskHistoryManager aBiTaskHistoryManager;
    @Mock
    private StagingOfflineEditingManager stagingOfflineEditingManager;
    @Mock
    private PackagingWorksheetManager packagingWorksheetManager;
    @Mock
    private ABiFileManager aBiFileManager;
    @Mock
    private ABiDeltaStagingRecordDao abiDeltaStagingRecordDao;
    @Mock
    private DeltaRequestQueueManager deltaRequestQueueManager;
    @Mock
    private ABiStagingUtility aBiSpreadsheetUtility;
    @Mock
    private MmcNsnMapDao mmcNsnMapDao;
    @Mock
    private PackageUnitDao packageUnitDao;
    @Mock
    private UnspscCriticalItemCategoryMapDao unspscCriticalItemCategoryMapDao;
    @Mock
    private EnterpriseCatalogLookupDataManager enterpriseCatalogLookupDataManager;

    @InjectMocks
    private ABiStagingRequestQueueManager mgr;

    @Test
    public void testProcessStagingRequest() {
        StagingRequest stagingRequest = new StagingRequest();
        stagingRequest.requestId = "req10";
        stagingRequest.requestType = StagingRequestType.BUILD_GHX_ITEM_MASTER_SPREADSHEET;
        ABiManagerUploadFileBuilder builder = new ABiManagerUploadFileBuilder();
        StagingRequestQueueRecord requestRecord = new StagingRequestQueueRecord();

        List<ProductSeqIdInfo> productSeqIdInfoList = new ArrayList();
        for (int i = 1; i < 8; i++) {
            ProductSeqIdInfo info = mock(ProductSeqIdInfo.class);
            info.productSeqId = i;
            info.orderCost = 100.00;
            info.siteCount = i * 5;
            productSeqIdInfoList.add(info);
        }
        AbiCatalogStaging stagingRecord1 = mock(AbiCatalogStaging.class);
        AbiCatalogStaging stagingRecord2 = new AbiCatalogStaging();
        stagingRecord2.implant = "yes";
        AbiCatalogStaging stagingRecord3 = new AbiCatalogStaging();
        stagingRecord3.implant = "no";
        FileManager fmf = mock(FileManager.class);
        fmf.uploadDateTime = new Date();
        fmf.nodeId = "id";
        long size = 32;
        fmf.fileSize = size;
        builder.stagingRequest = stagingRequest;

        //mgr.processStagingRequest(builder);

        //verify(stagingRequestQueueDao).insert(anyObject());
    }

    @Test
    public void testProcessGhxUpload() {
        boolean exceptionThrown = false;
        try {
            StagingRequestQueueRecord requestRecord = mock(StagingRequestQueueRecord.class);
            List<GHXRecord> records = buildGhxTestRecords();
            when(aBiFileManager.convertJsonToGHXObject(requestRecord)).thenReturn(records);
            mgr.processGhxUpload(requestRecord);
        } catch (IOException e) {
            exceptionThrown = true;
        }
        Assert.assertFalse(exceptionThrown);
    }

    @Test
    public void testProcessScriptProUpload() {
        boolean exceptionThrown = false;
        StagingRequestQueueRecord requestRecord = mock(StagingRequestQueueRecord.class);
        List<ScriptProRecord> scriptProRecords = buildScriptProTestRecords();
        when(aBiFileManager.convertJsonToScriptProObject(requestRecord)).thenReturn(scriptProRecords);
        mgr.processScriptProUpload(requestRecord);
    }

    @Test
    public void testBuildStagingEditingSpreadsheet() {
        boolean exceptionThrown = false;
        try {
            StagingRequestQueueRecord requestRecord = mock(StagingRequestQueueRecord.class);
            requestRecord.argumentList = new ArrayList<>();
            requestRecord.argumentList.add("a");
            requestRecord.argumentList.add("b");
            requestRecord.argumentList.add("c");
            mgr.buildStagingEditingSpreadsheet(requestRecord);
        } catch (IOException ioe) {
            exceptionThrown = true;
        }
        Assert.assertFalse(exceptionThrown);
    }

    @Test
    public void testBuildPackagingWorksheet() {
        boolean exceptionThrown = false;
        try {
            StagingRequestQueueRecord requestRecord = mock(StagingRequestQueueRecord.class);
            requestRecord.argumentList = new ArrayList<>();
            requestRecord.argumentList.add("a");
            requestRecord.argumentList.add("b");
            requestRecord.argumentList.add("c");
            mgr.buildPackagingWorksheet(requestRecord);
        } catch (IOException ioe) {
            exceptionThrown = true;
        }
        Assert.assertFalse(exceptionThrown);
    }

    @Test
    public void testGetCategoryForRequestType() {
        String result = null;

        result = mgr.getCategoryForRequestType(StagingRequestType.BUILD_GHX_ITEM_MASTER_SPREADSHEET);
        Assert.assertNotNull(result);
        Assert.assertNotEquals("Unknown", result);

        result = mgr.getCategoryForRequestType(StagingRequestType.PROCESS_PACKAGING_WORKSHEET_UPLOAD);
        Assert.assertNotNull(result);
        Assert.assertNotEquals("Unknown", result);

        result = mgr.getCategoryForRequestType(StagingRequestType.PROCESS_HCPCS_IMPLANT_UPLOAD);
        Assert.assertNotNull(result);
        Assert.assertNotEquals("Unknown", result);

        result = mgr.getCategoryForRequestType(StagingRequestType.BUILD_MMC_EXCEPTION_REPORT);
        Assert.assertNotNull(result);
        Assert.assertNotEquals("Unknown", result);

        result = mgr.getCategoryForRequestType(StagingRequestType.RUN_APPLY_STAGING_CHANGES_TO_PRODUCTION);
        Assert.assertNotNull(result);
        Assert.assertNotEquals("Unknown", result);

        result = mgr.getCategoryForRequestType(StagingRequestType.UPDATE_STAGING_IMPLANT_ATTRIBUTES);
        Assert.assertNotNull(result);
        Assert.assertNotEquals("Unknown", result);

        result = mgr.getCategoryForRequestType(StagingRequestType.BUILD_STAGING_EDITING_SPREADSHEET);
        Assert.assertNotNull(result);
        Assert.assertNotEquals("Unknown", result);

        result = mgr.getCategoryForRequestType(StagingRequestType.PROCESS_STAGING_FILE_UPLOAD);
        Assert.assertNotNull(result);
        Assert.assertNotEquals("Unknown", result);

        result = mgr.getCategoryForRequestType(StagingRequestType.BUILD_SITE_CATALOG_NO_ABI_RECORD_WORKSHEET);
        Assert.assertNotNull(result);
        Assert.assertNotEquals("Unknown", result);

        result = mgr.getCategoryForRequestType(StagingRequestType.UPDATE_COMMODITY_TYPE_ATTRIBUTES);
        Assert.assertNotNull(result);
        Assert.assertNotEquals("Unknown", result);

        result = mgr.getCategoryForRequestType(StagingRequestType.UPDATE_GENERIC_ID_UNSPSC_MAP_ATTRIBUTE);
        Assert.assertNotNull(result);
        Assert.assertNotEquals("Unknown", result);

        result = mgr.getCategoryForRequestType(StagingRequestType.UPDATE_UNSPSC_CRITICAL_ITEM_CATEGORY_MAP_ATTRIBUTE);
        Assert.assertNotNull(result);
        Assert.assertNotEquals("Unknown", result);

        result = mgr.getCategoryForRequestType(StagingRequestType.PROCESS_ECRI_UPLOAD);
        Assert.assertNotNull(result);
        Assert.assertNotEquals("Unknown", result);

        result = mgr.getCategoryForRequestType(StagingRequestType.PROCESS_MMC_NSN_MAP_UPLOAD);
        Assert.assertNotNull(result);
        Assert.assertNotEquals("Unknown", result);

        result = mgr.getCategoryForRequestType(StagingRequestType.APPLY_NSNS_TO_PACKAGING_RECORDS);
        Assert.assertNotNull(result);
        Assert.assertNotEquals("Unknown", result);

        result = mgr.getCategoryForRequestType(StagingRequestType.UPLOAD_ABI_FILE);
        Assert.assertNotNull(result);
        Assert.assertNotEquals("Unknown", result);

        result = mgr.getCategoryForRequestType(StagingRequestType.APPLY_STAGING_CHANGES_TO_PRODUCTION_SUBTASK);
        Assert.assertNotNull(result);
        Assert.assertNotEquals("Unknown", result);

        result = mgr.getCategoryForRequestType(StagingRequestType.PROCESS_ITEM_RESEARCH_UPLOAD);
        Assert.assertNotNull(result);
        Assert.assertNotEquals("Unknown", result);
    }

    @Test
    public void testDoesRequestAlreadyExist() {
        StagingRequest stagingRequest = mock(StagingRequest.class);
        mgr.doesRequestAlreadyExist(stagingRequest);
    }

    @Test
    public void testStartSiteCatalogNoAbiRecordWorksheet() {
        StagingRequestQueueRecord requestRecord = mock(StagingRequestQueueRecord.class);
        requestRecord.requestType = StagingRequestType.BUILD_SITE_CATALOG_NO_ABI_RECORD_WORKSHEET;
        mgr.startSiteCatalogNoABiRecordWorksheet(requestRecord);
    }

    @Test
    public void testCreateStagingRequestQueueRecord() {
        StagingRequestQueueRecord requestRecord = mock(StagingRequestQueueRecord.class);
        mgr.createStagingRequestQueueRecord(requestRecord);
    }

    @Test
    public void testUpdateStagingRequestQueue() {
        StagingRequestQueueRecord requestRecord = mock(StagingRequestQueueRecord.class);
        mgr.updateStagingRequestQueue(requestRecord);
    }

    @Test
    public void testLogMessages() {
        List<ProcessingMessage> processingMessages = new ArrayList<>();
        processingMessages.add(mock(ProcessingMessage.class));
        processingMessages.add(mock(ProcessingMessage.class));
        mgr.logMessages(processingMessages);
    }

    @Test
    public void testStartPackagingWorksheet() {
        StagingRequestQueueRecord requestRecord = mock(StagingRequestQueueRecord.class);
        requestRecord.requestType = StagingRequestType.BUILD_PACKAGING_WORKSHEET;
        mgr.startPackagingWorksheet(requestRecord);
    }

    @Test
    public void testGetMmcNsnList() {
        List<Integer> mmcProductIdentifiers = new ArrayList();
        mmcProductIdentifiers.add(11111);
        Integer packageQuantity = 3;
        mgr.getMmcNsnList(packageQuantity, mmcProductIdentifiers);
    }

    @Test
    public void testGetPackageUnitByCode() {
        mgr.getPackageUnitByCode("ea");
    }

    @Test
    public void testLogStagingRequestMessage() {
        mgr.logStagingRequestMessage("Information", "111222", "this is a test");
    }

    @Test
    public void testUpdateStagingRequestRecord() {
        StagingRequestQueueRecord stagingRequest = mock(StagingRequestQueueRecord.class);
        mgr.updateStagingRequestRecord(stagingRequest);
    }

    @Test
    public void testUpdateStatus() {
        StagingRequestQueueRecord requestRecord = mock(StagingRequestQueueRecord.class);
        String notes = "Spanky McFardle is the lead singer of Spanky and Our Gang";
        String status = "Completed";

        mgr.updateStatus(requestRecord, notes, status);
    }

    @Test
    public void testFindByStagingRequestId() {
        mgr.findByStagingRequestId("11122");
    }


    private List<GHXRecord> buildGhxTestRecords() {
        List<GHXRecord> records = new ArrayList<>();
        GHXRecord record = mock(GHXRecord.class);
        record.GHX_UOM1 = "EA";
        record.GHX_QOE1 = "13";
        record.GHX_ATTR_PROPERTIES = "nice;clean;juicy;tart";
        record.GHX_ATTR_BRAND_NAME = "Banky;B.McFardle;Spankster";
        record.GHX_ATTR_LOCATION = "North;South;East;West;Everywhere";
        record.GHX_ATTR_COMPOSITION = "Relaxed;Tense";
        record.GHX_ATTR_OTHER = "Other;Stuff;Goes;Here";
        records.add(record);
        return records;
    }

    private List<ScriptProRecord> buildScriptProTestRecords() {
        List<ScriptProRecord> scriptProRecords = new ArrayList<>();
        ScriptProRecord scriptProRecord = mock(ScriptProRecord.class);
        scriptProRecord.additionalDesc = "aaa;bbb;ccc";
        scriptProRecord.deaSchedule = "2";
        scriptProRecord.brandName = "Spanky";
        scriptProRecord.barcode = "EF1111222";
        scriptProRecord.barcode2 = "EF11112";
        scriptProRecord.barcode3 = "EF1111";
        scriptProRecords.add(scriptProRecord);

        scriptProRecord.additionalDesc = "aaa;bbb;ccc";
        scriptProRecord.deaSchedule = "3";
        scriptProRecord.brandName = "Spanky";
        scriptProRecord.barcode = "EF1111222";
        scriptProRecord.barcode2 = "EF11112";
        scriptProRecord.barcode3 = "EF1111";
        scriptProRecords.add(scriptProRecord);

        scriptProRecord.additionalDesc = "aaa;bbb;ccc";
        scriptProRecord.deaSchedule = "4";
        scriptProRecord.brandName = "Spanky";
        scriptProRecord.barcode = "EF1111222";
        scriptProRecord.barcode2 = "EF11112";
        scriptProRecord.barcode3 = "EF1111";
        scriptProRecords.add(scriptProRecord);

        scriptProRecord.additionalDesc = "aaa;bbb;ccc";
        scriptProRecord.deaSchedule = "5";
        scriptProRecord.brandName = "Spanky";
        scriptProRecord.barcode = "EF1111222";
        scriptProRecord.barcode2 = "EF11112";
        scriptProRecord.barcode3 = "EF1111";
        scriptProRecord.offMarket = "YES";
        scriptProRecords.add(scriptProRecord);

        return scriptProRecords;
    }
}
