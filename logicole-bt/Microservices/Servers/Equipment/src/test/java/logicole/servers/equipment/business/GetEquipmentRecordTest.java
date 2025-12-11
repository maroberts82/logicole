package logicole.servers.equipment.business;

import logicole.common.datamodels.equipment.record.EquipmentRecord;
import logicole.common.general.logging.ILogger;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.List;

import static org.mockito.Mockito.*;


@RunWith(MockitoJUnitRunner.class)
public class GetEquipmentRecordTest extends EquipmentRecordBaseTest {

    private static String dodaac = "dodaac";
    private static int meId = 1;
    private static int systemId = 11;

    @Mock
    protected ILogger logger;

    @Test
    public void test0() {
        List<EquipmentRecord> doList = new ArrayList<>();

        when(equipmentRecordDao.getDmlssEquipmentRecord(dodaac, meId)).thenReturn(doList);

        equipmentRecordManager.getDmlssEquipmentRecord(dodaac, meId);

        verify(equipmentRecordDao).getDmlssEquipmentRecord(dodaac, meId);
    }

    @Test
    public void test1() {
        List<EquipmentRecord> doList = new ArrayList<>();
        EquipmentRecord EquipmentRecord = mock(EquipmentRecord.class);
        doList.add(EquipmentRecord);

        when(equipmentRecordDao.getDmlssEquipmentRecord(dodaac, meId)).thenReturn(doList);

        equipmentRecordManager.getDmlssEquipmentRecord(dodaac, meId);

        verify(equipmentRecordDao).getDmlssEquipmentRecord(dodaac, meId);
    }

    @Test
    public void test2() {
        EquipmentRecordManager equipmentRecordManagerSpy = Mockito.spy(equipmentRecordManager);

        List<EquipmentRecord> doList = new ArrayList<>();
        EquipmentRecord EquipmentRecord = mock(EquipmentRecord.class);
        doList.add(EquipmentRecord);
        EquipmentRecord er = mock(EquipmentRecord.class);
        er.systemId = systemId;

        when(equipmentRecordDao.getDmlssEquipmentRecord(dodaac, meId)).thenReturn(doList);
        EquipmentRecord equipmentRecord = new EquipmentRecord();
        equipmentRecord.systemId = systemId;

        equipmentRecordManagerSpy.getDmlssEquipmentRecord(dodaac, meId);

        verify(equipmentRecordDao).getDmlssEquipmentRecord(dodaac, meId);
    }
}


