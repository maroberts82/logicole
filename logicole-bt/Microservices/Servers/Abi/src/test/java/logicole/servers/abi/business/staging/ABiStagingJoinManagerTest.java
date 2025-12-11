package logicole.servers.abi.business.staging;

import logicole.common.datamodels.CurrentUserBT;
import logicole.common.datamodels.abi.staging.ABiManagerBuilder;
import logicole.common.datamodels.abi.staging.AbiCatalogStaging;
import logicole.common.datamodels.abi.staging.join.InitiateJoinSettings;
import logicole.common.datamodels.abi.staging.join.JoinRecordCommand;
import logicole.common.datamodels.abi.staging.join.JoinStagingRecordsState;
import logicole.common.general.logging.ILogger;
import logicole.servers.abi.dao.staging.AbiCatalogStagingDao;
import logicole.servers.abi.dao.staging.AbiStagingJoinDao;
import logicole.servers.abi.dao.staging.MmcProductIdentifierMapDao;
import org.bson.types.ObjectId;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.List;

import static org.mockito.Matchers.any;
import static org.mockito.Matchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class ABiStagingJoinManagerTest {

    @Mock
    private ILogger log;
    @Mock
    private AbiStagingJoinDao abiStagingJoinDao;
    @Mock
    private CurrentUserBT currentUserBT;
    @Mock
    private ApprovalManager approvalManager;
    @Mock
    private AbiCatalogStagingDao abiCatalogStagingDao;
    @Mock
    private AbiUpdateRecordManager abiUpdateRecordManager;
    @Mock
    private MmcProductIdentifierMapDao mmcProductIdentifierMapDao;

    @InjectMocks
    private AbiStagingJoinManager mgr;

    @Test
    public void testGetMergePossibilitiesByMmc() {
        // TODO: FIX THIS LATER
        //        mgr.getMergePossibilitiesByMmc();
    }

    @Test
    public void testUndoMerge() {
        String arg = "";
        List<AbiCatalogStaging> childrenRecords = new ArrayList<>();
        when(abiStagingJoinDao.undoMerge(arg)).thenReturn(childrenRecords);

        mgr.undoMerge(arg);

        verify(abiStagingJoinDao).undoMerge(arg);
    }

    @Test
    public void testGetMergedRecordList() {
        String arg = "";
        List<AbiCatalogStaging> childrenRecords = new ArrayList<>();


        mgr.getMergedRecordList(arg);

        verify(abiStagingJoinDao).getMergedRecordList(arg);
    }

    @Test
    public void testInitiateJoinRecordProcessMasterNotExists() {
        InitiateJoinSettings settings = new InitiateJoinSettings();
        settings.recordIdsToJoin = new ArrayList<>();
        settings.recordIdsToJoin.add((new ObjectId()).toString());
        settings.recordIdsToJoin.add((new ObjectId()).toString());
        settings.preferredRecordId = settings.recordIdsToJoin.get(0);

        when(abiStagingJoinDao.findById(anyString()))
                .thenReturn(mock(AbiCatalogStaging.class))
                .thenReturn(mock(AbiCatalogStaging.class));
        AbiCatalogStaging fullRecord1 = new AbiCatalogStaging();
        fullRecord1.mmcProductIdentifiers.add(100);
        fullRecord1.siteCount = 10;
        fullRecord1.equipmentCount = 10;
        AbiCatalogStaging fullRecord2 = new AbiCatalogStaging();
        fullRecord2.mmcProductIdentifiers.add(200);
        fullRecord2.siteCount = 20;
        fullRecord2.equipmentCount = 20;
        AbiCatalogStaging masterRecord = new AbiCatalogStaging();
        masterRecord.mmcProductIdentifiers.add(100);

        JoinStagingRecordsState result = mgr.initiateJoinRecordProcess(settings);

        Assert.assertNotNull(result);
        verify(abiStagingJoinDao, times(2)).findById(anyString());

    }

    @Test
    public void testProcessJoinRecordCommandSaveMasterNotExist() {
        JoinRecordCommand joinRecordCommand = new JoinRecordCommand();
        joinRecordCommand.masterRecord = new AbiCatalogStaging();
        joinRecordCommand.masterRecord._id = null;
        joinRecordCommand.childRecords = new ArrayList<>();
        joinRecordCommand.childRecords.add(new ObjectId().toString());
        joinRecordCommand.childRecords.add(new ObjectId().toString());
        joinRecordCommand.mode = "SAVE";
        ABiManagerBuilder builder = new ABiManagerBuilder();

        AbiCatalogStaging updatedMasterRecordDO = new AbiCatalogStaging();
        updatedMasterRecordDO.setId(new ObjectId().toString());
        List<AbiCatalogStaging> mergingRecordList = new ArrayList<>();
        AbiCatalogStaging a = new AbiCatalogStaging();
        a.setId(new ObjectId().toString());
        mergingRecordList.add(a);


        AbiCatalogStaging finalMasterRecord = new AbiCatalogStaging();
        when(abiStagingJoinDao.insert(any(AbiCatalogStaging.class))).thenReturn(updatedMasterRecordDO);
        finalMasterRecord.setId(new ObjectId().toString());

        builder.recordToUpdate = joinRecordCommand.masterRecord;
        AbiCatalogStaging result = mgr.processSaveJoinRecordCommand(builder);

        Assert.assertNotNull(result);
    }

    @Test
    public void testProcessJoinRecordCommandSaveMasterExists() {
        JoinRecordCommand joinRecordCommand = new JoinRecordCommand();
        joinRecordCommand.masterRecord = new AbiCatalogStaging();
        joinRecordCommand.masterRecord._id = new ObjectId();
        joinRecordCommand.childRecords = new ArrayList<>();
        joinRecordCommand.childRecords.add(new ObjectId().toString());
        joinRecordCommand.childRecords.add(new ObjectId().toString());
        joinRecordCommand.mode = "SAVE";

        ABiManagerBuilder builder = new ABiManagerBuilder();

        AbiCatalogStaging updatedMasterRecordDO = new AbiCatalogStaging();
        updatedMasterRecordDO.setId(new ObjectId().toString());
        AbiCatalogStaging existingMasterRecordDO = new AbiCatalogStaging();
        existingMasterRecordDO.setId(new ObjectId().toString());


        AbiCatalogStaging finalMasterRecord = new AbiCatalogStaging();
        when(abiStagingJoinDao.insert(any(AbiCatalogStaging.class))).thenReturn(updatedMasterRecordDO);
        finalMasterRecord.setId(new ObjectId().toString());

        builder.recordToUpdate = joinRecordCommand.masterRecord;
        AbiCatalogStaging result = mgr.processSaveJoinRecordCommand(builder);

        Assert.assertNotNull(result);
    }


    @Test
    public void testGetJoinStagingRecordsState() {
        String masterRecordId = new ObjectId().toString();
        JoinStagingRecordsState state = mock(JoinStagingRecordsState.class);

        JoinStagingRecordsState result = mgr.getJoinStagingRecordsState(masterRecordId);

    }

    @Test
    public void testDeleteMergeInitiatedRecord() {
        String masterRecordId = new ObjectId().toString();
        mgr.deleteMergeInitiatedRecord(masterRecordId);
    }
}
