package logicole.servers.slep;

import logicole.apis.slep.ISlepMicroserviceApi;
import logicole.common.datamodels.Attachment;
import logicole.common.datamodels.slep.*;
import logicole.common.datamodels.user.Role;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.exception.ValidationException;
import logicole.common.servers.servers.Microservice;
import logicole.servers.slep.business.*;
import logicole.servers.slep.business.inventory.InventoryManager;
import logicole.servers.slep.business.project.ProjectManager;

import java.util.List;
import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.ws.rs.QueryParam;

@ApplicationScoped
public class SlepMicroservice extends Microservice implements ISlepMicroserviceApi {
    @Inject
    private LotNumberManager lotManager;

    @Inject
	private CommonManager commonManager;
    
    @Inject
    private ProjectManager projectManager;
    
    @Inject
    private InventoryManager inventoryManager;
    
    @Inject
    private CatalogManager catalogManager;
    
    @Inject
    private DodaacManager dodaacManager;
    
    @Inject
    private SlepUserManager userManager;
    
    @Inject
    private ETLManager etlManager;
    
    public SlepMicroservice(){
    	super ("Slep");
    }

	@PostConstruct
	@Override
	protected void postConstruct(){
		manager = lotManager;
	}

	@Override
	public List<SlepLotNumber> getLotNumberList(boolean includeAction, APIFetchListFilter filter) throws ApplicationException {
	    lotManager.validateFilter(filter);
		
		return lotManager.getLotNumberList(filter, includeAction);
	}

	@Override
	public SlepLotNumber getLotNumberDetails(String nsn, String lotNum) throws ApplicationException {
		return lotManager.getLotNumberDetails(nsn, lotNum);
	}

	@Override
	public SlepLotNumber addLotNumber(SlepLotNumber lotNum) throws ApplicationException {
		lotManager.addLotNumber(lotNum);
		
		return null;
	}

	@Override
	public SlepLotNumber editLotNumber(SlepLotNumber lotNum) throws ApplicationException {
		lotManager.editLotNumber(lotNum);
		return null;
	}

	@Override
	public void approvalProcessLotNumber(SlepLotNumber lotNum) throws ApplicationException {
		lotManager.approvalProcessLotNumber(lotNum);
	}
	
	@Override
	public Integer updateLotNumbers(List<SlepLotNumber> lotNumList) throws ApplicationException {
		return lotManager.updateLotNumbers(lotNumList);
	}
	
	@Override
	public List<SlepLotNumber> getLotNumbersWithCatalog(String catalogId) {
	    return lotManager.getLotNumbersWithCatalog(catalogId);
	}
	
	@Override
	public void updateLotNumberCatalogRef(SlepLotNumber lot) {
	    lotManager.updateLotNumberCatalogRef(lot);
	}
	
	@Override
	public List<SlepLotStatus> getLotNumberStatusList(Boolean isFdaStatus) throws ApplicationException {
		return commonManager.getLotNumberStatusList(isFdaStatus);
	}

	@Override
	public List<String> getManufacturerList() throws ApplicationException {
		return commonManager.getManufacturerList();
	}
	
	@Override
	public void addManufacturer(String manufacturerName) throws ApplicationException {
		commonManager.addManufacturer(manufacturerName);
	}
	
	@Override
    public List<SlepCustomer> getCustomerList(APIFetchListFilter filter) throws ApplicationException {
        commonManager.validateCustomerFilter(filter);
	    
	    return commonManager.getCustomerList(filter);
    }

	@Override
	public List<SlepProject> getProjectList(@QueryParam("includeAction") boolean includeAction,
											boolean hasEditPermission,
											APIFetchListFilter filter) throws ApplicationException {
		projectManager.validateProjectFilter(filter);

		return projectManager.getProjectList(filter, includeAction, hasEditPermission);
	}
	
	@Override
	public SlepProject getProjectDetails(@QueryParam("projectId") String projectId, APIFetchListFilter projectLotNumfilter) throws ApplicationException {
		projectManager.validateProjectLotNumberFilter(projectLotNumfilter);

		return projectManager.getProjectDetails(projectId, projectLotNumfilter);
	}
	
	@Override
	public List<SlepLotNumber> getAddableLotNumbers4Project() {
		return projectManager.getAddableLotNumbers();
	}
	
	@Override
	public void addProject(SlepProject project) throws ApplicationException {
		projectManager.addProject(project);
	}
	
	@Override
	public void editProject(SlepProject project) throws ApplicationException {
		projectManager.editProject(project);
	}
	
	@Override
	public void verifyProject(SlepProject project) throws ApplicationException {
		projectManager.verifyProject(project);
	}
	
	@Override
	public List<SlepProjectStatus> getProjectStatusList() throws ApplicationException {
		return projectManager.getProjectStatusList();
	}
	
	/** Inventory APIs **/
	@Override
	public List<SlepInventory> getInventoryList(APIFetchListFilter filter) throws ApplicationException {
		inventoryManager.validateFilter(filter);

		return inventoryManager.getInventoryList(filter);
	}

	@Override
	public List<InventoryLotNumber> getAddableLotNumbers4Inventory(String dodaacId, String nsn, String lotNumber)
			throws ApplicationException {
		return inventoryManager.getAddableLotNumbers(dodaacId, nsn, lotNumber);
	}

	@Override
	public Long getAddableLotNumbers4InventoryCount(String dodaacId, String nsn, String lotNumber)
			throws ApplicationException {
		return inventoryManager.getAddableLotNumbersCount(dodaacId, nsn, lotNumber);
	}

	@Override
	public void editInventory(SlepInventory siteInventory) throws ApplicationException {
		inventoryManager.editInventory(siteInventory);
	}

	@Override
	public void certifyInventory(String dodaacId) throws ApplicationException {
		inventoryManager.certifyInventory(dodaacId);
	}
	
	/** Catalog APIs **/
	@Override
	public List<SlepCatalog> getCatalogList(APIFetchListFilter filter) throws ValidationException {
	    catalogManager.validateFilter(filter);
	    
	    return catalogManager.getCatalogList(filter);
	}
	
	@Override
	public void addCatalog(SlepCatalog catalog) throws ValidationException {
	    catalogManager.addCatalog(catalog);
	}
	
	@Override
	public void editCatalog(SlepCatalog catalog) throws ValidationException {
	    catalogManager.editCatalog(catalog);
	}
	
	/** DoDAAC APIs  **/
    @Override
    public List<SlepDodaac> getDodaacList(APIFetchListFilter filter) throws ApplicationException {
        dodaacManager.validateFilter(filter);
        return dodaacManager.getDodaacList(filter);
    }
    
    @Override
    public void addDodaac(SlepDodaac catalog) throws ValidationException {
        dodaacManager.addDodaac(catalog);
    }
    
    @Override
    public void editDodaac(SlepDodaac catalog) throws ValidationException {
        dodaacManager.editDodaac(catalog);
    }
    
    @Override
    public List<String> getServiceAgencyList(Boolean isLogicoleInventory) throws ApplicationException {
        return dodaacManager.getServiceAgencyList(isLogicoleInventory);
    }

	@Override
	public List<UserProfileInfo> getUserList(List<AppUserProfile> allUsers) throws ApplicationException {
		return userManager.getUserList(allUsers);
	}

	@Override
	public List<SlepRole> getRoleList(List<Role> slepRoles) throws ApplicationException {
		return userManager.getRoleList(slepRoles);

	}

	@Override
	public UserProfileInfo getUser(AppUserProfile appUserProfile) throws ApplicationException {
		return userManager.getUser(appUserProfile);

	}

	@Override
	public Integer updateUser(UserProfileInfo userInfo) throws ApplicationException {
		return userManager.updateUser(userInfo);

	}

	@Override
	public List<SlepLotNumberETL> getLotNumbers(APIFetchListFilter filter) throws ApplicationException {
		 return etlManager.getLotNumbers(filter);
	}

	@Override
	public List<SlepInventoryETL> getInventories(APIFetchListFilter filter) throws ApplicationException {
		return etlManager.getInventories(filter);
	}

	@Override
	public List<SlepProjectETL> getProjects(APIFetchListFilter filter) throws ApplicationException {
		return etlManager.getProjects(filter);
	}

	@Override
	public Integer getMaxUploadSize() {
    	return projectManager.getMaxUploadSize();
	}

	@Override
	public Attachment saveProjectAttachment(String projectId, Attachment attachmentToSave) {
    	return projectManager.saveAttachment(projectId, attachmentToSave);
	}

	@Override
	public boolean removeProjectAttachment(String projectId, String fileId) {
    	return projectManager.removeAttachment(projectId, fileId);
	}

	@Override
	public List<String> getProjectDocumentTypes() {
    	return projectManager.getDocumentTypes();
	}
}
