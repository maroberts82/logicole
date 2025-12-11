package logicole.servers.workorder.business;

import logicole.common.datamodels.asset.schedule.ScheduleRef;
import logicole.common.datamodels.ref.DataReferenceUpdate;
import logicole.common.datamodels.workorder.WorkOrder;
import logicole.common.general.logging.ILogger;
import logicole.common.general.util.JSONUtil;
import logicole.servers.workorder.dao.WorkOrderDao;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.MockitoJUnitRunner;

import java.io.IOException;

import static org.mockito.Mockito.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class WorkOrderManagerTest {

    @Mock
    private WorkOrderDao workOrderDao;
    @Mock
    private JSONUtil jsonUtil;
    @Mock
    private ILogger logger;

    @Spy
    @InjectMocks
    private WorkOrderManager spy;

    private JSONUtil testJsonUtil = new JSONUtil();

    @Test
    public void processScheduleRefUpdate_test1_update() throws IOException {
        // Verify expected behavior when processing a ScheduleRef "update"
        WorkOrder workOrder1 = new WorkOrder();
        WorkOrder workOrder2 = new WorkOrder();

        ScheduleRef existingScheduleRef = new ScheduleRef();
        existingScheduleRef.id = "5fa57b8f8083f9e6c6542f09";
        existingScheduleRef.scheduleIdentifier = "scheduleIdentifier";

        workOrder1.scheduleRef = existingScheduleRef;
        workOrder2.scheduleRef = existingScheduleRef;

        ScheduleRef newScheduleRef = new ScheduleRef();
        newScheduleRef.id = existingScheduleRef.getId();
        newScheduleRef.scheduleIdentifier = "scheduleIdentifier_UPDATED";

        String newScheduleRefString = testJsonUtil.serialize(newScheduleRef);
        DataReferenceUpdate dataReferenceUpdate = new DataReferenceUpdate("ScheduleRef", newScheduleRefString, false);
        ScheduleRef scheduleRefDeserialized =
                testJsonUtil.deserialize(dataReferenceUpdate.getObject(), ScheduleRef.class);

        when(jsonUtil.deserialize(any(), any())).thenReturn(scheduleRefDeserialized);
        when(workOrderDao.updateScheduleRef(any(ScheduleRef.class))).thenReturn(1);
        doNothing().when(logger).info(any(), any(), any(), any());

        spy.processScheduleRefUpdate(dataReferenceUpdate);

        verify(workOrderDao, times(1)).updateScheduleRef(scheduleRefDeserialized);
        verify(workOrderDao, times(0)).deleteScheduleRef(scheduleRefDeserialized);
    }

    @Test
    public void processScheduleRefUpdate_test2_delete() throws IOException {
        // Verify expected behavior when processing a ScheduleRef "delete"
        WorkOrder workOrder1 = new WorkOrder();
        WorkOrder workOrder2 = new WorkOrder();

        ScheduleRef existingScheduleRef = new ScheduleRef();
        existingScheduleRef.id = "5fa57b8f8083f9e6c6542f09";
        existingScheduleRef.scheduleIdentifier = "scheduleIdentifier";

        workOrder1.scheduleRef = existingScheduleRef;
        workOrder2.scheduleRef = existingScheduleRef;


        String existingScheduleRefString = testJsonUtil.serialize(existingScheduleRef);
        DataReferenceUpdate dataReferenceUpdate = new DataReferenceUpdate(
                "ScheduleRef", existingScheduleRefString, true);
        ScheduleRef scheduleRefDeserialized =
                testJsonUtil.deserialize(dataReferenceUpdate.getObject(), ScheduleRef.class);

        when(jsonUtil.deserialize(any(), any())).thenReturn(scheduleRefDeserialized);
        when(workOrderDao.deleteScheduleRef(any(ScheduleRef.class))).thenReturn(1);
        doNothing().when(logger).info(any(), any(), any(), any());

        spy.processScheduleRefUpdate(dataReferenceUpdate);

        verify(workOrderDao, times(0)).updateScheduleRef(scheduleRefDeserialized);
        verify(workOrderDao, times(1)).deleteScheduleRef(scheduleRefDeserialized);
    }

}