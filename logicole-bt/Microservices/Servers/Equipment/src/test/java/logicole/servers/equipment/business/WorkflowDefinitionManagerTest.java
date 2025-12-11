package logicole.servers.equipment.business;

import logicole.common.datamodels.equipment.workflow.definition.WorkflowDefinition;
import logicole.common.general.util.DateUtil;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.junit.MockitoJUnitRunner;

import java.text.ParseException;
import java.util.ArrayList;
import java.util.List;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.junit.Assert.*;

@RunWith(MockitoJUnitRunner.class)
public class WorkflowDefinitionManagerTest extends WorkflowProcessingBaseTest {

    @Test
    public void getWorkflowDefinitionByServiceEmptyTest() {
    
        List<WorkflowDefinition> wfDefinitions = new ArrayList<>();
        
        when(workflowDefinitionDao.findByServiceName(serviceName)).thenReturn(wfDefinitions);
        
        WorkflowDefinition result = wfdmSpy.getWorkflowDefinitionByService(serviceName);
        
        assertNull(result);
    }
    
    @Test
    public void getWorkflowDefinitionByServiceDateInFutureTest() throws ParseException {
        
        List<WorkflowDefinition> wfDefinitions = new ArrayList<>();
        wfDefinitionDO.effectiveDate = DateUtil.convertStrToDate("01/01/2025  00:00:01");
        wfDefinitions.add(wfDefinitionDO);
        
        when(workflowDefinitionDao.findByServiceName(serviceName)).thenReturn(wfDefinitions);
        
        WorkflowDefinition result = wfdmSpy.getWorkflowDefinitionByService(serviceName);
        
        assertNull(result);
    }
    
    @Test
    public void getWorkflowDefinitionByServiceTest() throws ParseException {
        
        List<WorkflowDefinition> wfDefinitions = new ArrayList<>();
        wfDefinitionDO.effectiveDate = DateUtil.convertStrToDate("01/01/2019  00:00:01");
        wfDefinitions.add(wfDefinitionDO);
        
        when(workflowDefinitionDao.findByServiceName(serviceName)).thenReturn(wfDefinitions);
        
        WorkflowDefinition result = wfdmSpy.getWorkflowDefinitionByService(serviceName);
        
        assertNotNull(result);
    }
    
    @Test
    public void getWorkflowDefinitionByIdTest() {
        String wfDefinitionId = "57800ed6768bbb531eecd249";
        
        when(workflowDefinitionDao.findById(wfDefinitionId)).thenReturn(wfDefinitionDO);
    
        WorkflowDefinition result = wfdmSpy.getWorkflowDefinitionById(wfDefinitionId);

        assertNotNull(result);
        verify(workflowDefinitionDao).findById(wfDefinitionId);
    }
}
