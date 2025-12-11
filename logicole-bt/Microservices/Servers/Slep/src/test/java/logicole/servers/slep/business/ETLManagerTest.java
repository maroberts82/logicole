package logicole.servers.slep.business;

import static org.mockito.Mockito.when;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.MockitoJUnitRunner;

import logicole.common.datamodels.slep.APIFetchListFilter;
import logicole.common.datamodels.slep.ProjectStatus;
import logicole.common.datamodels.slep.SlepInventory;
import logicole.common.datamodels.slep.SlepInventoryETL;
import logicole.common.datamodels.slep.SlepLotNumber;
import logicole.common.datamodels.slep.SlepLotNumberETL;
import logicole.common.datamodels.slep.SlepProject;
import logicole.common.datamodels.slep.SlepProjectETL;
import logicole.common.general.exception.ApplicationException;
import logicole.servers.slep.business.inventory.InventoryManager;
import logicole.servers.slep.business.project.ProjectManager;


@RunWith(MockitoJUnitRunner.class)
public class ETLManagerTest {
	@Mock
	private LotNumberManager lotManager;
	
	@Mock 
	private ProjectManager projectManager;
	
	@Mock 
	private InventoryManager inventoryManager;
	

	@InjectMocks
    private ETLManager etlManager;
	
	private final static ProjectStatus INITIATED_STATUS = new ProjectStatus(1, "Initiated");
	
	@Before
	public void setUp() throws Exception {
		MockitoAnnotations.initMocks(this);
	}
	 
	
	@Test
    public void testGetLotNumbers() throws ApplicationException{
		List<SlepLotNumber> lotNumberDOs = new ArrayList<>();
		lotNumberDOs.add(new SlepLotNumber());
		
		APIFetchListFilter filter = mock(APIFetchListFilter.class);
		when(lotManager.getLotNumberList(filter, false, true)).thenReturn(lotNumberDOs);
		
		List<SlepLotNumberETL> result = etlManager.getLotNumbers(filter);
		
		Assert.assertNotNull(result);
        verify(lotManager).getLotNumberList(filter, false, true);
    }
	
	@Test
    public void testGetProjects() throws ApplicationException{
		List<SlepProject> projectDOs = new ArrayList<>();
		SlepProject projectInfo  = new SlepProject();
		projectInfo.projectStatusRef = new ProjectStatus();
		projectInfo.projectStatusRef.statusDescription = INITIATED_STATUS.statusDescription;
		projectDOs.add(projectInfo);
		
		APIFetchListFilter filter = mock(APIFetchListFilter.class);
		when(projectManager.getProjectDOList(filter)).thenReturn(projectDOs);
		
		List<SlepProjectETL> result = etlManager.getProjects(filter);
		
		Assert.assertNotNull(result);
        verify(projectManager).getProjectDOList(filter);
        
    }
	
	@Test
    public void testInventories() throws ApplicationException{
		List<SlepInventory> inventoryDOs = new ArrayList<>();
		inventoryDOs.add(new SlepInventory());
		
		APIFetchListFilter filter = mock(APIFetchListFilter.class);
		when(inventoryManager.getInventoryList(filter, true)).thenReturn(inventoryDOs);
	
		List<SlepInventoryETL> result = etlManager.getInventories(filter);	
       
		Assert.assertNotNull(result);
        verify(inventoryManager).getInventoryList(filter, true);
    }
}
