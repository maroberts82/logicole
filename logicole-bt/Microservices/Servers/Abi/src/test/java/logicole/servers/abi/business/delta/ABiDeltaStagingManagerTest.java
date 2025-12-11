package logicole.servers.abi.business.delta;

import logicole.common.datamodels.CurrentUserBT;
import logicole.common.datamodels.abi.AbiCatalogBase;
import logicole.common.datamodels.abi.delta.DeltaStagingRecord;
import logicole.common.general.exception.ApplicationException;
import logicole.servers.abi.business.PostProcessManager;
import logicole.servers.abi.business.GhxDataManager;
import logicole.servers.abi.business.ScriptProDataManager;
import logicole.servers.abi.business.staging.FindRecordManager;
import logicole.servers.abi.dao.delta.ABiDeltaStagingRecordDao;
import logicole.servers.abi.dao.staging.MmcProductIdentifierMapDao;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import static org.mockito.Matchers.any;
import static org.mockito.Matchers.anyObject;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class ABiDeltaStagingManagerTest {
//    @Mock
//    private Logger logger;
    @Mock
    private CurrentUserBT currentUserBT;
    @Mock
    private ABiDeltaStagingRecordDao abiDeltaStagingRecordDao;
    @Mock
    private GhxDataManager ghxDataManager;
    @Mock
    private ScriptProDataManager scriptProDataManager;
    @Mock
    private MmcProductIdentifierMapDao mmcProductIdentifierMapDao;
    @Mock
    private FindRecordManager findRecordManager;
    @Mock
    private PostProcessManager postProcessManager;

    @InjectMocks
    private ABiDeltaStagingManager mgr;

    @Test
    public void testSetBaseDao() {
        mgr.setBaseDao();
    }

    @Test
    public void testProcessImportedDeltaRecord() throws ApplicationException {
        DeltaStagingRecord deltaDO = new DeltaStagingRecord();
        deltaDO.catalogSource = "GHX";
        DeltaStagingRecord processedRecord = new DeltaStagingRecord();

        AbiCatalogBase recordToUpdate = new DeltaStagingRecord();

        DeltaStagingRecord result = mgr.processImportedDeltaRecord(deltaDO);
    }
}
