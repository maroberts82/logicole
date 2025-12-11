package logicole.apis.slep;

import logicole.common.api.IMicroserviceApi;
import logicole.common.datamodels.Attachment;
import logicole.common.datamodels.slep.APIFetchListFilter;
import logicole.common.datamodels.slep.AppUserProfile;
import logicole.common.datamodels.slep.SlepCatalog;
import logicole.common.datamodels.slep.SlepCustomer;
import logicole.common.datamodels.slep.SlepDodaac;
import logicole.common.datamodels.slep.SlepInventory;
import logicole.common.datamodels.slep.SlepInventoryETL;
import logicole.common.datamodels.slep.InventoryLotNumber;
import logicole.common.datamodels.slep.SlepLotNumber;
import logicole.common.datamodels.slep.SlepLotNumberETL;
import logicole.common.datamodels.slep.SlepLotStatus;
import logicole.common.datamodels.slep.SlepProject;
import logicole.common.datamodels.slep.SlepProjectETL;
import logicole.common.datamodels.slep.SlepProjectStatus;
import logicole.common.datamodels.slep.SlepRole;
import logicole.common.datamodels.slep.UserProfileInfo;
import logicole.common.datamodels.user.Role;
import logicole.common.general.exception.ApplicationException;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;

import java.util.List;

@Path("/slep")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface ISlepMicroserviceApi extends IMicroserviceApi  {

	/** Lot Number APIs **/
	@POST
	@Path("/lotNumber/getLotNumberList")
	List<SlepLotNumber> getLotNumberList(@QueryParam("includeAction") boolean includeAction, APIFetchListFilter filter) throws ApplicationException;
	
	@GET
	@Path("/lotNumber/getLotNumberDetails")
	SlepLotNumber getLotNumberDetails(@QueryParam("nsn") String nsn, @QueryParam("lotNum") String lotNum) throws ApplicationException;
	
		
	@POST
	@Path("/lotNumber/addLotNumber")
	SlepLotNumber addLotNumber(SlepLotNumber lotNum) throws ApplicationException;
	
	@POST
	@Path("/lotNumber/editLotNumber")
	SlepLotNumber editLotNumber(SlepLotNumber lotNum) throws ApplicationException;
	
	@POST
	@Path("/lotNumber/approvalProcessLotNumber")
	void approvalProcessLotNumber(SlepLotNumber lotNum) throws ApplicationException;
	
	@POST
	@Path("/lotNumber/updateLotNumbers")
	Integer updateLotNumbers(List<SlepLotNumber> lotNumList) throws ApplicationException;
	
	@POST
	@Path("/lotNumber/getLotNumbersWithCatalog")
	List<SlepLotNumber> getLotNumbersWithCatalog(String catalogId);
	
	@POST
	@Path("/lotNumber/updateLotNumberCatalogRef")
	void updateLotNumberCatalogRef(SlepLotNumber lot);
	
/***/
	
	
	/** commont APIs **/
	@GET
	@Path("/common/getLotNumberStatusList")
	List<SlepLotStatus> getLotNumberStatusList(@QueryParam("isFdaStatus") Boolean isFdaStatus) throws ApplicationException;
	
	@GET
	@Path("/common/getManufacturerList")
	List<String> getManufacturerList()  throws ApplicationException;
	
	@POST
	@Path("/common/addManufacturer")
	void addManufacturer(String manufacturerName) throws ApplicationException;
	
	@POST
    @Path("/common/getCustomerList")
    List<SlepCustomer> getCustomerList(APIFetchListFilter filter) throws ApplicationException;

/***/
	
	/** Project APIs **/
	@POST
	@Path("/project/getProjectList")
	public List<SlepProject> getProjectList(@QueryParam("includeAction") boolean includeAction,
											@QueryParam("hasEditPermission") boolean hasEditPermission,
											APIFetchListFilter filter)  throws ApplicationException;
	
	@POST
	@Path("/project/getProjectDetails")
	public SlepProject getProjectDetails(@QueryParam("projectId") String projectId, APIFetchListFilter projectLotNumfilter) throws ApplicationException;
	
	@POST
	@Path("/project/getAddableLotNumbers")
	public List<SlepLotNumber> getAddableLotNumbers4Project() throws ApplicationException;
	
	@POST
	@Path("/project/addProject")
	public void addProject(SlepProject project) throws ApplicationException;
	
	@POST
	@Path("/project/editProject")
	public void editProject(SlepProject project) throws ApplicationException;
	
	@POST
	@Path("/project/verifyProject")
	public void verifyProject(SlepProject project) throws ApplicationException;
	
	@GET
	@Path("/project/getProjectStatusList")
	public List<SlepProjectStatus> getProjectStatusList() throws ApplicationException;

	@GET
	@Path("/project/getMaxUploadSize")
	Integer getMaxUploadSize();

	@POST
	@Path("/project/saveProjectAttachment")
	Attachment saveProjectAttachment(@QueryParam("projectId") String projectId, Attachment attachmentToSave);

	@GET
	@Path("/project/saveProjectAttachment")
	boolean removeProjectAttachment(@QueryParam("projectId") String projectId, @QueryParam("fileId") String fileId);

	@GET
	@Path("/project/getProjectDocumentTypes")
	List<String> getProjectDocumentTypes();
	
/***/
	
	/** inventory APIs **/

	@POST
	@Path("/inventory/getInventoryList")
	List<SlepInventory> getInventoryList(APIFetchListFilter filter) throws ApplicationException;
	
	@POST
	@Path("/inventory/getAddableLotNumbers")
	List<InventoryLotNumber> getAddableLotNumbers4Inventory(@QueryParam("dodaacId") String dodaacId, @QueryParam("nsn") String nsn, @QueryParam("lotNumber") String lotNumber) throws ApplicationException;

	@POST
	@Path("/inventory/getAddableLotNumbersCount")
	Long getAddableLotNumbers4InventoryCount(@QueryParam("dodaacId") String dodaacId, @QueryParam("nsn") String nsn, @QueryParam("lotNumber") String lotNumber) throws ApplicationException;

	@POST
	@Path("/inventory/editInventory")
	void editInventory(SlepInventory siteInventory) throws ApplicationException;
	
	@POST
	@Path("/inventory/certifyInventory")
	void certifyInventory(@QueryParam("dodaacId") String dodaacId) throws ApplicationException;
	
/***/

	/** catalog APIs **/
	
	@POST
	@Path("/catalog/getCatalogList")
	List<SlepCatalog> getCatalogList(APIFetchListFilter filter) throws ApplicationException;
	
	@POST
	@Path("/catalog/addCatalog")
	void addCatalog(SlepCatalog catalog) throws ApplicationException;
	
	@POST
	@Path("/catalog/editCatalog")
	void editCatalog(SlepCatalog catalog) throws ApplicationException;
	
/***/
	
/***/

    /** DoDAAC APIs **/
    
    @POST
    @Path("/dodaac/getDodaacList")
    List<SlepDodaac> getDodaacList(APIFetchListFilter filter) throws ApplicationException;
    
    @POST
    @Path("/dodaac/addDodaac")
    void addDodaac(SlepDodaac dodaac) throws ApplicationException;
    
    @POST
    @Path("/dodaac/editDodaac")
    void editDodaac(SlepDodaac doddac) throws ApplicationException;
    
    @GET
    @Path("/dodaac/getServiceAgencyList")
    List<String> getServiceAgencyList(@QueryParam("isLogicoleInventory") Boolean isLogicoleInventory) throws ApplicationException;
    
/***/	
	
	
	/** User APIs **/

	@POST
	@Path("/user/getUserList")
	List<UserProfileInfo> getUserList(List<AppUserProfile> allUsers) throws ApplicationException;
	
	@POST
	@Path("/user/getRoleList")
	List<SlepRole> getRoleList(List<Role> slepRoles) throws ApplicationException;

	@POST
	@Path("/user/getUser")
	UserProfileInfo getUser(AppUserProfile appUserProfile) throws ApplicationException;
	
	@POST
	@Path("/user/updateUser")
	Integer updateUser(UserProfileInfo userInfo) throws ApplicationException;

	
/***/
	
	/** ETL APIs **/
	@POST
	@Path("/etl/getLotNumbers")
	List<SlepLotNumberETL> getLotNumbers(APIFetchListFilter filter) throws ApplicationException;
	
	@POST
	@Path("/etl/getInventories")
	List<SlepInventoryETL> getInventories(APIFetchListFilter filter) throws ApplicationException;
	
	@POST
	@Path("/etl/getProjects")
	List<SlepProjectETL> getProjects(APIFetchListFilter filter) throws ApplicationException;
	
/***/
}
