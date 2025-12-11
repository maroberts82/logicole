package logicole.servers.abi.business.production;

import static junit.framework.TestCase.assertNotNull;
import static junit.framework.TestCase.assertEquals;
import static junit.framework.TestCase.assertTrue;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

import logicole.common.datamodels.abi.staging.AbiCatalogRecord;
import logicole.common.datamodels.ehr.product.EhrSearchCriteria;
import logicole.common.general.exception.ObjectNotFoundException;
import logicole.servers.abi.business.ABiFileManager;
import logicole.servers.abi.dao.production.AbiCatalogDao;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.*;

@RunWith(MockitoJUnitRunner.class)
public class ABiCatalogManagerTest {

    @Mock
    private AbiCatalogDao abiCatalogDao;

    @Spy
    @InjectMocks
    private ABiCatalogManager spy;


    String ecriGuid;
    Integer adjustment;
    EhrSearchCriteria ehrSearchCriteria;

    List<AbiCatalogRecord> records;
    AbiCatalogRecord record1;
    AbiCatalogRecord record2;

    Map<String, Integer> ecriProductCounts;



    @Before
    public void before() {
        setup();
    }

    private void setup() {

        // Setup test data
        ecriGuid = "test1";
        adjustment = 1;

        ehrSearchCriteria = new EhrSearchCriteria();

        records = new ArrayList<AbiCatalogRecord>();
        record1 = new AbiCatalogRecord();
        record2 = new AbiCatalogRecord();

        record1.ecriGuid = "test1";
        record1.equipmentCount = 1;
        record2.ecriGuid = "test2";
        record2.equipmentCount = 2;

        records.add(record1);
        records.add(record2);

        ecriProductCounts = new TreeMap<String, Integer>();
        ecriProductCounts.put("test1", 3);
        ecriProductCounts.put("test2", 2);
        ecriProductCounts.put("test3", 1);



    }

    @Test
    public void testAdjustEcriEquipmentCount() throws ObjectNotFoundException {

        // Run the method
          adjustment = spy.adjustEcriEquipmentCount(ecriGuid, adjustment);

        // Verify
          assertEquals(adjustment.intValue(), 1);
    }

    @Test
    public void syncEquipmentRecordCounts() throws ObjectNotFoundException {

        // Setup expected behavior
        when(abiCatalogDao.getEcriEquipmentRecordCounts()).thenReturn(records);

        // Run the method
        List<String> results = spy.syncEquipmentRecordCounts(ecriProductCounts);

        // Verify
        assertTrue(results.size() > 0);

    }



    @Test
    public void testFindByEHRSearchCriteria() throws ObjectNotFoundException {

        // Setup expected behavior
        when(abiCatalogDao.findByEHRSearchCriteria(any(EhrSearchCriteria.class))).thenReturn(records);

        // Run the method
        List<AbiCatalogRecord> recordList = spy.findByEHRSearchCriteria(ehrSearchCriteria);

        // Verify
        assertEquals(records, recordList);
    }


}


