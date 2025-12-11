package logicole.servers.slep.business;

import java.util.List;
import java.util.stream.Collectors;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

import logicole.common.datamodels.slep.APIFetchListFilter;
import logicole.common.datamodels.slep.SlepInventory;
import logicole.common.datamodels.slep.SlepInventoryETL;
import logicole.common.datamodels.slep.SlepLotNumber;
import logicole.common.datamodels.slep.SlepLotNumberETL;
import logicole.common.datamodels.slep.SlepProject;
import logicole.common.datamodels.slep.SlepProjectETL;
import logicole.common.general.exception.ApplicationException;
import logicole.common.servers.business.BaseManager;
import logicole.servers.slep.business.inventory.InventoryManager;
import logicole.servers.slep.business.project.ProjectManager;

@ApplicationScoped
public class ETLManager extends BaseManager {

	@Inject 
	private LotNumberManager lotManager;
	
	@Inject 
	private ProjectManager projectManager;
	
	@Inject 
	private InventoryManager inventoryManager;

	
	public List<SlepLotNumberETL> getLotNumbers(APIFetchListFilter filter) throws ApplicationException {
		lotManager.validateFilter(filter);
		List<SlepLotNumber> lots = lotManager.getLotNumberList(filter, false, true);
		return lots.stream().map( SlepLotNumberETL:: new).collect( Collectors.toList() );
	}
	
	public List<SlepProjectETL> getProjects(APIFetchListFilter filter) throws ApplicationException {
		projectManager.validateProjectFilter(filter);
		List<SlepProject> projects = projectManager.getProjectDOList(filter);
		return projects.stream().map( SlepProjectETL :: new).collect( Collectors.toList() );
	}
	
	public List<SlepInventoryETL> getInventories(APIFetchListFilter filter) throws ApplicationException {
		inventoryManager.validateFilter(filter);
		List<SlepInventory> inventories = inventoryManager.getInventoryList(filter, true);
		return inventories.stream().map( SlepInventoryETL :: new).collect( Collectors.toList() );
	}
}
