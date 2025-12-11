package logicole.servers.abi.business.delta;

import logicole.common.datamodels.CurrentUserBT;
import logicole.common.datamodels.abi.CriticalItemCategoryRef;
import logicole.common.datamodels.abi.AbiCatalogBase;
import logicole.common.datamodels.abi.delta.*;
import logicole.common.datamodels.abi.staging.AbiCatalogStaging;
import logicole.common.datamodels.abi.staging.FieldValidationStatus;
import logicole.common.datamodels.abi.staging.RecordStatusType;
import logicole.common.general.exception.ObjectNotFoundException;
import logicole.common.general.logging.ILogger;
import logicole.common.general.util.ObjectMapper;
import logicole.servers.abi.business.ABiConfigurationManager;
import logicole.servers.abi.business.DataModelManager;
import logicole.servers.abi.business.staging.AbiStagingManager;
import logicole.servers.abi.business.staging.ApprovalManager;
import logicole.servers.abi.business.staging.FindRecordManager;
import logicole.servers.abi.business.staging.UpdateManager;
import logicole.servers.abi.dao.delta.ABiDeltaRecordDao;
import logicole.servers.abi.dao.delta.ABiDeltaStagingRecordDao;
import logicole.servers.abi.dao.staging.AbiCatalogStagingDao;
import org.bson.types.ObjectId;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.mockito.Matchers.any;
import static org.mockito.Matchers.anyString;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class ABiDeltaManagerTest {

    @Mock
    private ILogger logger;
    @Mock
    private CurrentUserBT currentUserBT;
    @Mock
    private ABiDeltaRecordDao abiDeltaRecordDao;
    @Mock
    private AbiCatalogStagingDao abiCatalogStagingDao;
    @Mock
    private ObjectMapper objectMapper;
    @Mock
    private ApprovalManager approvalManager;
    @Mock
    private UpdateManager updateManager;
    @Mock
    private FindRecordManager findRecordManager;
    @Mock
    private AbiStagingManager abiStagingManager;
    @Mock
    private DeltaRequestQueueManager deltaRequestQueueManager;
    @Mock
    private ABiDeltaStagingRecordDao abiDeltaStagingRecordDao;
    @Mock
    private DeltaRequestTaskHistoryManager deltaRequestTaskHistoryManager;
    @Mock
    private FindRecordManager findRecordUtility;
    @Mock
    private DataModelManager dataModelManager;
    @Mock
    private ABiConfigurationManager abiConfigurationManager;

    @InjectMocks
    private ABiDeltaManager mgr;

    @Test
    public void testSetBaseDao() {
        mgr.setBaseDao();
    }

    @Test
    public void testSearchRecords() {
        String filterData = "syringe";
        List<DeltaRecord> dbRecords = new ArrayList<>();
        when(abiDeltaRecordDao.searchRecords(filterData)).thenReturn(dbRecords);
        List<DeltaRecord> returnRecords = new ArrayList<>();

        List<DeltaRecord> results = mgr.searchDeltaRecords(filterData);

        Assert.assertNotNull(results);
        verify(abiDeltaRecordDao).searchRecords(filterData);
    }

    @Test
    public void testUpdateRecordFound() {
        DeltaRecord updatedRecord = mock(DeltaRecord.class);

        DeltaRecord inputRecord = new DeltaRecord();
        inputRecord.setId(new ObjectId().toString());
        DeltaRecord existingRecordDO = mock(DeltaRecord.class);
        DeltaRecord returnRecord = mock(DeltaRecord.class);
        this.logger.error("test");

        try {
            DeltaRecord result = mgr.updateRecord(updatedRecord);

            Assert.assertNotNull(result);
            verify(abiDeltaRecordDao, atLeastOnce()).findById(anyString());

        } catch (ObjectNotFoundException e) {
            this.logger.error("test");
        }
    }

    @Test(expected = ObjectNotFoundException.class)
    public void testUpdateRecordNotFound() throws ObjectNotFoundException {
        DeltaRecord updatedRecord = mock(DeltaRecord.class);

        DeltaRecord inputRecord = new DeltaRecord();
        inputRecord.setId(new ObjectId().toString());
        DeltaRecord returnRecord = mock(DeltaRecord.class);

        DeltaRecord result = mgr.updateRecord(updatedRecord);

        Assert.assertNotNull(result);
        verify(abiDeltaRecordDao, atLeastOnce()).findById(anyString());
    }

    @Test
    public void testGetDeltaUpdateInformationChanges() {
        String deltaRecordId = "ABC";

        DeltaRecord deltaDO = new DeltaRecord();
        deltaDO.age = null;
        when(abiDeltaRecordDao.findById(deltaRecordId)).thenReturn(deltaDO);
        AbiCatalogStaging stagingDO = new AbiCatalogStaging();
        stagingDO.age = "17";
        when(findRecordManager.findExistingStagingRecord(deltaDO)).thenReturn(stagingDO);
        List<Field> fields = getAllModelFields(AbiCatalogStaging.class);
        when(updateManager.getAllModelFields(AbiCatalogStaging.class)).thenReturn(fields);

        DeltaUpdateInformation result = mgr.getDeltaUpdateInformation(deltaRecordId);

        Assert.assertNotNull(result);
        verify(abiDeltaRecordDao).findById(deltaRecordId);
        verify(findRecordManager).findExistingStagingRecord(deltaDO);
        verify(updateManager).getAllModelFields(AbiCatalogStaging.class);
    }

    @Test
    public void testGetDeltaUpdateInformationNoChanges() {
        String deltaRecordId = "ABC";

        DeltaRecord deltaDO = new DeltaRecord();
        deltaDO.age = "17";
        deltaDO.catalogSource = "GHX";
        when(abiDeltaRecordDao.findById(deltaRecordId)).thenReturn(deltaDO);
        AbiCatalogStaging stagingDO = new AbiCatalogStaging();
        stagingDO.age = "17";
        when(findRecordManager.findExistingStagingRecord(deltaDO)).thenReturn(stagingDO);
        List<Field> fields = getAllModelFields(AbiCatalogBase.class);
        DeltaRecord deltaRecord = mock(DeltaRecord.class);

        DeltaUpdateInformation result = mgr.getDeltaUpdateInformation(deltaRecordId);

        Assert.assertNotNull(result);
        verify(abiDeltaRecordDao).findById(deltaRecordId);
        verify(findRecordManager).findExistingStagingRecord(deltaDO);
        verify(updateManager).getAllModelFields(AbiCatalogStaging.class);
    }

    @Test
    public void testUpdateStagingRecord() {
        String stagingRecordId = "ABC";
        DeltaRecord updatedRecord = new DeltaRecord();

        AbiCatalogStaging stagingRecordDO = new AbiCatalogStaging();
        when(abiCatalogStagingDao.findById(stagingRecordId)).thenReturn(stagingRecordDO);

        List<AbiCatalogStaging> childList = new ArrayList<>();
        childList.add(new AbiCatalogStaging());
        childList.add(new AbiCatalogStaging());

        boolean result = mgr.updateStagingRecord(stagingRecordId, updatedRecord);

        verify(abiCatalogStagingDao).findById(stagingRecordId);
        verify(abiDeltaRecordDao).deleteById(updatedRecord.getId());
    }

    @Test
    public void insertStagingRecordTest() {
        DeltaRecord deltaRecord = new DeltaRecord();

        boolean result = mgr.insertStagingRecord(deltaRecord);
        verify(abiCatalogStagingDao).insert(any());
        verify(abiDeltaRecordDao).deleteById(deltaRecord.getId());
    }

    @Test
    public void testDiscardDeltaRecord() {
        String deltaRecordId = "100";
        boolean result = mgr.discardDeltaRecord(deltaRecordId);

        verify(abiDeltaRecordDao).deleteById(deltaRecordId);

    }

    @Test
    public void testProcessMoveToStagingScriptPro1() {
        DeltaRequestQueueRecord requestRecord = new DeltaRequestQueueRecord();
        requestRecord.deltaRecordId = "t";

        DeltaRecord deltaRecordDO = new DeltaRecord();
        deltaRecordDO.catalogSource = "scriptpro";
        when(abiDeltaRecordDao.findById(anyString())).thenReturn(deltaRecordDO);
        AbiCatalogStaging stagingRecordDO = mock(AbiCatalogStaging.class);
        FieldValidationStatus fieldValidationStatus = mock(FieldValidationStatus.class);
        fieldValidationStatus.recordHasValidationErrors = true;
        when(approvalManager.getApprovalStatus(anyObject())).thenReturn(fieldValidationStatus);
        String result = mgr.processMoveToStaging(requestRecord);

        Assert.assertNotNull(result);

        verify(abiDeltaRecordDao).findById(anyString());
    }

    @Test
    public void testProcessMoveToStagingGhx1() {
        DeltaRequestQueueRecord requestRecord = new DeltaRequestQueueRecord();
        requestRecord.deltaRecordId = "t";

        DeltaRecord deltaRecordDO = new DeltaRecord();
        deltaRecordDO.catalogSource = "ghx";
        when(abiDeltaRecordDao.findById(anyString())).thenReturn(deltaRecordDO);
        AbiCatalogStaging stagingRecordDO = mock(AbiCatalogStaging.class);
        FieldValidationStatus fieldValidationStatus = mock(FieldValidationStatus.class);
        fieldValidationStatus.recordHasValidationErrors = true;
        when(approvalManager.getApprovalStatus(anyObject())).thenReturn(fieldValidationStatus);
        String result = mgr.processMoveToStaging(requestRecord);

        Assert.assertNotNull(result);

        verify(abiDeltaRecordDao).findById(anyString());
        verify(approvalManager).getApprovalStatus(anyObject());
    }

    @Test
    public void testProcessMoveToStagingGhx2() {
        DeltaRequestQueueRecord requestRecord = new DeltaRequestQueueRecord();
        requestRecord.deltaRecordId = "t";

        DeltaRecord deltaRecordDO = new DeltaRecord();
        deltaRecordDO.catalogSource = "ghx";
        when(abiDeltaRecordDao.findById(anyString())).thenReturn(deltaRecordDO);
        AbiCatalogStaging stagingRecordDO = new AbiCatalogStaging();
        stagingRecordDO.inUseIndicator = "Y";
        FieldValidationStatus fieldValidationStatus = mock(FieldValidationStatus.class);
        fieldValidationStatus.recordHasValidationErrors = true;
        when(approvalManager.getApprovalStatus(anyObject())).thenReturn(fieldValidationStatus);

        String result = mgr.processMoveToStaging(requestRecord);

        Assert.assertNotNull(result);
        verify(abiDeltaRecordDao).findById(anyString());

    }

    @Test
    public void testProcessMoveToStagingGhx3() {
        DeltaRequestQueueRecord requestRecord = new DeltaRequestQueueRecord();
        requestRecord.deltaRecordId = "t";

        DeltaRecord deltaRecordDO = new DeltaRecord();
        deltaRecordDO.catalogSource = "ghx";
        when(abiDeltaRecordDao.findById(anyString())).thenReturn(deltaRecordDO);
        FieldValidationStatus fieldValidationStatus = mock(FieldValidationStatus.class);
        fieldValidationStatus.recordHasValidationErrors = true;
        when(approvalManager.getApprovalStatus(anyObject())).thenReturn(fieldValidationStatus);
        String result = mgr.processMoveToStaging(requestRecord);

        Assert.assertNotNull(result);
        verify(abiDeltaRecordDao).findById(anyString());
        ;
        verify(approvalManager).getApprovalStatus(anyObject());
    }

    @Test
    public void testProcessMoveToStagingGhx4() {
        DeltaRequestQueueRecord requestRecord = new DeltaRequestQueueRecord();
        requestRecord.deltaRecordId = "t";

        DeltaRecord deltaRecordDO = new DeltaRecord();
        deltaRecordDO.catalogSource = "ghx";
        when(abiDeltaRecordDao.findById(anyString())).thenReturn(deltaRecordDO);
        AbiCatalogStaging stagingRecordDO = new AbiCatalogStaging();
        stagingRecordDO.inUseIndicator = "Y";
        stagingRecordDO.recordStatus = RecordStatusType.UNVERIFIED;
        FieldValidationStatus fieldValidationStatus = mock(FieldValidationStatus.class);
        fieldValidationStatus.recordHasValidationErrors = true;
        when(approvalManager.getApprovalStatus(anyObject())).thenReturn(fieldValidationStatus);
        String result = mgr.processMoveToStaging(requestRecord);

        Assert.assertNotNull(result);
        verify(abiDeltaRecordDao).findById(anyString());
        verify(approvalManager).getApprovalStatus(anyObject());
    }

    @Test
    public void testProcessMoveToStagingGhx5() {
        DeltaRequestQueueRecord requestRecord = new DeltaRequestQueueRecord();
        requestRecord.deltaRecordId = "t";

        DeltaRecord deltaRecordDO = new DeltaRecord();
        deltaRecordDO.catalogSource = "ghx";
        when(abiDeltaRecordDao.findById(anyString())).thenReturn(deltaRecordDO);
        AbiCatalogStaging stagingRecordDO = new AbiCatalogStaging();
        stagingRecordDO.inUseIndicator = "Y";
        stagingRecordDO.recordStatus = RecordStatusType.INCOMPLETE;
        FieldValidationStatus fieldValidationStatus = mock(FieldValidationStatus.class);
        fieldValidationStatus.recordHasValidationErrors = true;
        when(approvalManager.getApprovalStatus(anyObject())).thenReturn(fieldValidationStatus);
        String result = mgr.processMoveToStaging(requestRecord);

        Assert.assertNotNull(result);
        verify(abiDeltaRecordDao).findById(anyString());
        verify(approvalManager).getApprovalStatus(anyObject());
    }

    @Test
    public void testProcessMoveToStagingGhx6() {
        DeltaRequestQueueRecord requestRecord = new DeltaRequestQueueRecord();
        requestRecord.deltaRecordId = "t";

        DeltaRecord deltaRecordDO = new DeltaRecord();
        deltaRecordDO.catalogSource = "ghx";
        when(abiDeltaRecordDao.findById(anyString())).thenReturn(deltaRecordDO);
        AbiCatalogStaging stagingRecordDO = new AbiCatalogStaging();
        stagingRecordDO.inUseIndicator = "Y";
        stagingRecordDO.recordStatus = RecordStatusType.INCOMPLETE;
        FieldValidationStatus fieldValidationStatus = mock(FieldValidationStatus.class);
        fieldValidationStatus.recordHasValidationErrors = false;
        when(approvalManager.getApprovalStatus(anyObject())).thenReturn(fieldValidationStatus);
        String result = mgr.processMoveToStaging(requestRecord);

        Assert.assertNotNull(result);
        verify(abiDeltaRecordDao).findById(anyString());
        verify(approvalManager).getApprovalStatus(anyObject());
    }

    @Test
    public void testInsertRecord() {
        DeltaStagingRecord processedRecord = new DeltaStagingRecord();
        mgr.insertRecord(processedRecord);
    }

    @Test
    public void testGetDeltaRecordCounts() {
        mgr.getDeltaRecordCounts();
        verify(abiDeltaStagingRecordDao).countAll();
        verify(abiDeltaRecordDao).countAll();
    }

    @Test
    public void testUpdateCriticalItemCategoryRefs() {
        CriticalItemCategoryRef ref = mock(CriticalItemCategoryRef.class);
        mgr.updateCriticalItemCategoryRefs(ref);
        verify(abiDeltaStagingRecordDao).updateCriticalItemCategoryRefs(ref);
        verify(abiDeltaRecordDao).updateCriticalItemCategoryRefs(ref);

    }
    private List<Field> getAllModelFields(Class aClass) {
        List<Field> fields = new ArrayList<>();
        do {
            Collections.addAll(fields, aClass.getDeclaredFields());
            aClass = aClass.getSuperclass();
        } while (aClass != null);
        return fields;
    }
}
