package logicole.apis.inventory;

import logicole.common.api.IMicroserviceApi;
import logicole.common.datamodels.Attachment;
import logicole.common.datamodels.Note;
import logicole.common.datamodels.general.Contact;
import logicole.common.datamodels.general.TreeNode;
import logicole.common.datamodels.general.search.ESearchEngine;
import logicole.common.datamodels.general.search.SearchInput;
import logicole.common.datamodels.general.search.SearchResult;
import logicole.common.datamodels.inventory.*;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.ref.DataReferenceUpdate;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import java.util.List;

@Path("/location")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface ILocationMicroserviceApi extends IMicroserviceApi {

    @GET
    @Path("/getInventorySystemsStorageLocationTrees")
    List<TreeNode<StorageLocation>> getInventorySystemsStorageLocationTrees(@QueryParam("nodeId") String nodeId);

    @GET
    @Path("/getInventoryStorageLocationTreeByNodeId")
    List<TreeNode<StorageLocation>> getInventoryStorageLocationTreeByNodeId(@QueryParam("nodeId") String nodeId);

    @GET
    @Path("/getInventoryStorageLocationTree")
    List<TreeNode<StorageLocation>> getInventoryStorageLocationTree(@QueryParam("inventorySystemId") String inventorySystemId);

    @GET
    @Path("/getInventoryTreeChildren")
    List<TreeNode<StorageLocation>> getInventoryTreeChildren(@QueryParam("parentId") String parentId);

    @GET
    @Path("/getStorageLocationById")
    StorageLocation getStorageLocationById(@QueryParam("storageLocationId") String storageLocationId);

    @GET
    @Path("/getStorageLocationsByNodeId")
    List<StorageLocation> getStorageLocationsByNodeId(@QueryParam("nodeId") String nodeId);

    @GET
    @Path("/getStorageLocationRefsByNodeId")
    List<StorageLocationRef> getStorageLocationRefsByNodeId(@QueryParam("nodeId") String nodeId);

    @GET
    @Path("/getRootStorageLocationByNodeId")
    StorageLocation getRootStorageLocationByNodeId(@QueryParam("currentOrgId") String currentOrgId);

    @GET
    @Path("/getInventoryLocationsByParentId")
    List<StorageLocation> getStorageLocationsByParentId(@QueryParam("parentId") String parentId);

    @GET
    @Path("/getStorageLocationRefsByParentId")
    List<StorageLocationRef> getStorageLocationRefsByParentId(@QueryParam("parentId") String parentId);

    @GET
    @Path("/getLocationTypes")
    List<LocationType> getLocationTypes();

    @GET
    @Path("/getInventorySystems")
    List<InventorySystem> getInventorySystems(@QueryParam("currentUserNodeId") String currentUserNodeId);

    @GET
    @Path("/getInventorySystemsByStatus")
    List<InventorySystem> getInventorySystemsByStatus(@QueryParam("currentUserNodeId") String currentUserNodeId, @QueryParam("status") String status);

    @POST
    @Path("/getInventorySystemsSearchResults")
    SearchResult<InventorySystem> getInventorySystemsSearchResults(SearchInput searchInput);

     @GET
    @Path("/getInventorySystemById")
    InventorySystem getInventorySystemById(@QueryParam("inventorySystemId") String inventorySystemId);

    @GET
    @Path("/getInventorySearchEngine")
    ESearchEngine getInventorySystemSearchEngine();

    @GET
    @Path("/getLocationTypeRefs")
    List<LocationTypeRef> getLocationTypeRefs();

    @POST
    @Path("/lockStorageLocation")
    StorageLocation lockStorageLocation(@QueryParam("storageLocationId") String storageLocationId);

    @POST
    @Path("/unlockStorageLocation")
    StorageLocation unlockStorageLocation(@QueryParam("storageLocationId") String storageLocationId);

    @POST
    @Path("/setStorageLocationActive")
    StorageLocation setStorageLocationActive(@QueryParam("storageLocationId") String storageLocationId);

    @POST
    @Path("/setStorageLocationInactive")
    StorageLocation setStorageLocationInactive(@QueryParam("storageLocationId") String storageLocationId);

    @POST
    @Path("/saveStorageLocation")
    StorageLocation saveStorageLocation(StorageLocation storageLocation);

    @POST
    @Path("/saveStorageLocationInfo")
    StorageLocation saveStorageLocationInfo(StorageLocation storageLocation);

    @POST
    @Path("/saveStorageRequirements")
    StorageLocation saveStorageRequirements(StorageLocation storageLocation);

    @POST
    @Path("/createInventorySystemRootStorageLocation")
    StorageLocation createInventorySystemRootStorageLocation(StorageLocation storageLocation);

    @POST
    @Path("/createStorageLocation")
    StorageLocation createStorageLocation(StorageLocation storageLocation);

    @POST
    @Path("/createInventorySystem")
    InventorySystem createInventorySystem(@QueryParam("createStorageLocations") boolean createStorageLocations, InventorySystem system);

    @POST
    @Path("/updateInventorySystem")
    InventorySystem updateInventorySystem(InventorySystem system);

    @GET
    @Path("/getDescendantInventorySystemRefs")
    List<InventorySystemRef> getDescendantInventorySystemRefs(@QueryParam("parentNodeId") String parentNodeId);

    @GET
    @Path("/getInventorySystemParent")
    InventorySystem getInventorySystemParent(@QueryParam("inventorySystemId") String inventorySystemId);

    @POST
    @Path("/hasInventorySystemParent")
    boolean hasInventorySystemParent(OrganizationRef nodeRef);

    @POST
    @Path("/getParentSystemOpenLocationsByNodeRef")
    List<StorageLocation> getParentSystemOpenLocationsByNodeRef(OrganizationRef nodeRef);

    @POST
    @Path("/updateInventorySystemLocationAndLeveling")
    InventorySystem updateInventorySystemLocationAndLeveling(@QueryParam("id") String id,
                                                             @QueryParam("defaultLevelingType") String defaultLevelingType,
                                                             @QueryParam("defaultLevelingMethod") String defaultLevelingMethod,
                                                             @QueryParam("defaultInventoryDays") Integer defaultInventoryDays,
                                                             StorageLocationRef defaultLocationRef);

    @GET
    @Path("/getInventorySystemByCurrentNodeId")
    InventorySystem getInventorySystemByCurrentNodeId(@QueryParam("currentOrgId") String currentOrgId);

    @GET
    @Path("/getStorageInventorySystemByCurrentNodeId")
    InventorySystem getStorageInventorySystemByCurrentNodeId(@QueryParam("nodeId") String nodeId);


    @POST
    @Path("/updateInventorySystemContact")
    InventorySystem updateInventorySystemContact(@QueryParam("id") String id, Contact contact);

    @POST
    @Path("/saveStorageLocationNote")
    StorageLocation saveStorageLocationNote(@QueryParam("storageLocationId") String storageLocationId, Note note);


    @POST
    @Path("/saveStorageLocationNotes")
    StorageLocation saveStorageLocationNotes(@QueryParam("storageLocationId") String storageLocationId, List<Note> note);


    @POST
    @Path("/saveStorageLocationAttachmentInfo")
    StorageLocation saveStorageLocationAttachmentInfo(@QueryParam("storageLocationId") String storageLocationId, Attachment attachment);


    @POST
    @Path("/removeStorageLocationNote")
    StorageLocation removeStorageLocationNote(@QueryParam("storageLocationId") String storageLocationId,
                                              @QueryParam("fileId") String noteId);


    @POST
    @Path("/removeStorageLocationNotes")
    StorageLocation removeStorageLocationNotes(@QueryParam("storageLocationId") String storageLocationId,
                                               List<String> noteIds);


    @POST
    @Path("/removeStorageLocationAttachmentInfo")
    StorageLocation removeStorageLocationAttachmentInfo(@QueryParam("storageLocationId") String storageLocationId,
                                                        @QueryParam("fileId") String fileId);

    @POST
    @Path("/doDataReferenceUpdate")
    void doDataReferenceUpdate(DataReferenceUpdate dataReferenceUpdate);




}
