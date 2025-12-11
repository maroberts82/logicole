package logicole.servers.abi.business.staging;

import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import logicole.common.datamodels.abi.staging.AbiCatalogRecord;
import logicole.common.datamodels.abi.staging.AbiCatalogStaging;
import logicole.common.general.logging.ILogger;
import logicole.common.general.util.ObjectMapper;
import logicole.common.servers.persistence.UpdateInformation;
import logicole.servers.abi.dao.staging.AbiCatalogRecordDao;
import logicole.servers.abi.dao.staging.AbiCatalogStagingDao;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.*;

@RunWith(MockitoJUnitRunner.class)
public class ABiStagingMoveRecordsManagerTest {

    @Mock
    private AbiCatalogStagingDao AbiCatalogStagingDao;
    @Mock
    private AbiCatalogRecordDao abiCatalogRecordDao;
    @Mock
    private ApprovalManager approvalManager;
    @Mock
    private AbiUpdateRecordManager abiUpdateRecordManager;
    @Mock
    private FindRecordManager findRecordManager;
    @Mock
    private ObjectMapper objectMapper;
    @Mock
    private ILogger logger;

    @InjectMocks
    @Spy
    private AbiStagingMoveRecordsManager mgr;


    @Test
    public void testMoveStagingRecordsToProduction() {
        AbiCatalogStaging recordWithUpdates = new AbiCatalogStaging();
        recordWithUpdates.setId("60a6b01ec026e468b36a3966");
        Set<AbiCatalogRecord> productionRecords = new HashSet<>();
        AbiCatalogRecord productionRecord = new AbiCatalogRecord();
        productionRecord.setId("60a6b01ec026e468b36a3966");
        productionRecord.enterpriseProductIdentifier = "1";

        productionRecords.add(productionRecord);
        when(findRecordManager.findExistingProductionRecords(recordWithUpdates)).thenReturn(productionRecords);

        UpdateInformation<AbiCatalogRecord> updateInformation = mock( UpdateInformation.class);
        updateInformation.changedFields = new ArrayList<>();
        for (AbiCatalogRecord currentRecord: productionRecords) {
            doReturn(updateInformation).when(mgr).updateRecord(currentRecord, recordWithUpdates);
        }

        mgr.addOrUpdateProductionRecord(recordWithUpdates);
    }


}
