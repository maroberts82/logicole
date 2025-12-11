package logicole.apis.inventory;

import logicole.common.api.IMicroserviceApi;
import logicole.common.datamodels.Attachment;
import logicole.common.datamodels.Note;
import logicole.common.datamodels.delivery.DeliveryListItem;
import logicole.common.datamodels.inventory.*;
import logicole.common.datamodels.inventory.Audit.*;
import logicole.common.datamodels.product.Offer;
import logicole.common.datamodels.receipt.Receipt;
import logicole.common.datamodels.general.search.SearchResult;
import logicole.common.datamodels.general.search.SearchInput;
import logicole.common.datamodels.general.search.ESearchEngine;

import java.util.Date;
import java.util.List;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;

@Path("/inventory")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface IInventoryMicroserviceApi extends IMicroserviceApi {

    @GET
    @Path("/getInventoryRecordById")
    InventoryRecord getInventoryRecordById(@QueryParam("inventoryRecordId") String inventoryRecordId);

    @GET
    @Path("/getInventoryRecordsByOrgId")
    List<InventoryRecord> getInventoryRecordsByOrgId(@QueryParam("orgId") String orgId);

    @GET
    @Path("/getInventoryRecordsByLocation")
    List<InventoryRecord> getInventoryRecordsByLocation(@QueryParam("locationId") String locationId);

    @GET
    @Path("/getInventoryRecordByLocationAndItemAndInventorySystem")
    InventoryRecord getInventoryRecordByLocationAndItemAndInventorySystem(@QueryParam("locationId") String locationId,
                                                                          @QueryParam("itemId") String itemId,
                                                                          @QueryParam("inventorySystemId") String inventorySystemId);

    @GET
    @Path("/getProductAvailableQuantityForResale")
    ProductAvailableQuantity getProductAvailableQuantityForResale(@QueryParam("currentOrgId") String currentNodeId,
                                                                  @QueryParam("enterpriseProductIdentifier") String enterpriseProductIdentifier);

    @GET
    @Path("/getProductsAvailableQuantityForResale")
    List<ProductAvailableQuantity> getProductsAvailableQuantityForResale(@QueryParam("currentOrgId") String currentNodeId,
                                                                         @QueryParam("enterpriseProductIdentifiers") List<String> enterpriseProductIdentifiers);

    @POST
    @Path("/uploadInventoryRecordQueuedForPickQuantity")
    InventoryRecord uploadInventoryRecordQueuedForPickQuantity(String currentNodeId, String enterpriseProductIdentifier, Integer queuedForPickQuantity);

    @GET
    @Path("/getPickRequestsByInventorySystemId")
    List<PickRequest> getPickRequestsByInventorySystemId(@QueryParam("inventorySystemId") String inventorySystemId);

    @GET
    @Path("/getPickListById")
    PickList getPickListById(@QueryParam("pickListId") String pickListId);

    @GET
    @Path("/getPickListsByInventorySystemId")
    List<PickList> getPickListsByInventorySystemId(@QueryParam("inventorySystemId") String inventorySystemId);

    @GET
    @Path("/getConfirmedPickListsByInventorySystemId")
    List<PickList> getConfirmedPickListsByInventorySystemId(@QueryParam("inventorySystemId") String inventorySystemId);

    @POST
    @Path("/updatePickRequest")
    PickRequest updatePickRequest(PickRequest pickRequest);

    @POST
    @Path("/updatePickRequest")
    PickList updatePickList(PickList pickList);

    @POST
    @Path("/createPickRequest")
    PickRequest createPickRequest(PickRequest pickRequest);

    @POST
    @Path("/createPutAway")
    PutAway createPutAway(PutAway putAway);

    @GET
    @Path("getPutAwayRequestbyInventoryOwner")
    List<PutAway> getPutAwayRequestbyInventoryOwner(@QueryParam("inventoryOwnerId") String inventoryOwnerId);

    @POST
    @Path("/saveInventoryRecordInfo")
    InventoryRecord saveInventoryRecordInfo(InventoryRecord record);

    @POST
    @Path("/saveItemLocationInfo")
    InventoryRecord saveItemLocationInfo(@QueryParam("inventoryRecordId") String inventoryRecordId, ItemLocation itemLocation);


    @POST
    @Path("/setItemLocationToPrimary")
    InventoryRecord setItemLocationToPrimary(@QueryParam("inventoryRecordId") String inventoryRecordId,
                                             @QueryParam("itemLocationId") String itemLocationId);


    @POST
    @Path("/addNewItemLocation")
    InventoryRecord addNewItemLocation(@QueryParam("inventoryRecordId") String inventoryRecordId,
                                       ItemLocation itemLoc);


    @POST
    @Path("/removeItemLocation")
    InventoryRecord removeItemLocation(@QueryParam("inventoryRecordId") String inventoryRecordId,
                                       @QueryParam("itemLocationId") String itemLocationId);


    @POST
    @Path("/createItemStorage")
    InventoryRecord createItemStorage(@QueryParam("inventoryRecordId") String inventoryRecordId,
                                      @QueryParam("itemLocationId") String itemLocationId,
                                      ItemStorage itemStorage);


    @POST
    @Path("/deleteItemStorage")
    InventoryRecord deleteItemStorage(@QueryParam("inventoryRecordId") String inventoryRecordId,
                                      @QueryParam("itemLocationId") String itemLocationId,
                                      @QueryParam("itemStorageId") String itemStorageId);


    @POST
    @Path("/updateItemStorage")
    InventoryRecord updateItemStorage(@QueryParam("inventoryRecordId") String inventoryRecordId,
                                      @QueryParam("itemLocationId") String itemLocationId,
                                      ItemStorage itemStorage);


    @POST
    @Path("/createInventoryFromAudit")
    InventoryRecord createInventoryFromAudit(@QueryParam("currentNodeId") String currentNodeId,
                                             InventoryAuditCount auditCount);

    @POST
    @Path("/createInventoryFromCatalog")
    InventoryRecord createInventoryFromCatalog(@QueryParam("currentNodeId") String currentNodeId,
                                               Offer offerRecord);

    @POST
    @Path("/createInventoryFromReceipt")
    InventoryRecord createInventoryFromReceipt(Receipt receipt);

    @POST
    @Path("/updateInventoryRecordFromReceipt")
    InventoryRecord updateInventoryRecordFromReceipt(ReceiptRecordQuantity receiptRecordQuantity);

    @POST
    @Path("/createInventoryFromReceipts")
    List<InventoryRecord> createInventoryFromReceipts(List<Receipt> receipts);

    @GET
    @Path("/getStratificationCounts")
    Integer getStratificationCounts(@QueryParam("inventoryRecordId") String inventoryRecordId,
                                    @QueryParam("itemLocationId") String itemLocationId,
                                    @QueryParam("condition") String condition);

    @GET
    @Path("/getRecordsForMultipleOrgs")
    List<InventoryRecord> getRecordsForMultipleOrgs(@QueryParam("orgIds") List<String> orgIds);


    @GET
    @Path("/getInventoryLocationsByProductAndOwner")
    List<StorageLocationRef> getInventoryLocationsByProductAndOwner(@QueryParam("productId") String enterpriseProductId,
                                                                    @QueryParam("organizationId") String organizationId);

    @GET
    @Path("/getStratifications")
    List<Stratification> getStratifications();

    @GET
    @Path("/getStratificationsByModule")
    List<Stratification> getStratificationsByModule(@QueryParam("module")String module);

    @GET
    @Path("/getAllInventoryRecords")
    List<InventoryRecord> getAllInventoryRecords();

    @POST
    @Path("/generatePicklist")
    List<PickList> generatePicklist(List<PickRequest> pickRequests);

    @POST
    @Path("/cancelPickRequest")
    List<PickRequest> cancelPickRequest(List<PickRequest> pickRequests);

    @GET
    @Path("/getInventoryRecordsByProduct")
    List<InventoryRecord> getInventoryRecordsByProduct(@QueryParam("enterpriseProductIdentifier") String enterpriseProductIdentifier);


    @POST
    @Path("/confirmPicklist")
    PickList confirmPicklist(PickList pickList);

    @POST
    @Path("/savePicklistNote")
    PickList savePicklistNote(@QueryParam("picklistId") String picklistId,
                                 Note note);

    @POST
    @Path("/savePicklistNotes")
    PickList savePicklistNotes(@QueryParam("picklistId") String picklistId,
                                  List<Note> notes);

    @POST
    @Path("/removePicklistNote")
    PickList removePicklistNote(@QueryParam("picklistId") String picklistId,
                                   @QueryParam("noteId") String noteId);


    @POST
    @Path("/removePicklistNotes")
    PickList removePicklistNotes(@QueryParam("picklistId") String picklistId,
                                    List<String> noteIds);

    @POST
    @Path("/setInventoryRecordStatus")
    InventoryRecord setInventoryRecordStatus(@QueryParam("activeStatus") boolean activeStatus, InventoryRecord record);

    @POST
    @Path("/deleteInventoryRecord")
    Integer deleteInventoryRecord(@QueryParam("inventoryRecordId") String inventoryRecordId);

    @GET
    @Path("/getRecordByOwnerAndProduct")
    InventoryRecord getRecordByOwnerAndProduct(@QueryParam("currentNodeId") String currentNodeId,
                                               @QueryParam("enterpriseProductIdentifier") String enterpriseProductIdentifier);


    @POST
    @Path("/saveInventoryRecordNote")
    InventoryRecord saveInventoryRecordNote(@QueryParam("inventoryRecordId") String inventoryRecordId,
                                            Note note);


    @POST
    @Path("/saveInventoryRecordNotes")
    InventoryRecord saveInventoryRecordNotes(@QueryParam("inventoryRecordId") String inventoryRecordId,
                                             List<Note> notes);


    @POST
    @Path("/saveInventoryRecordAttachmentInfo")
    Attachment saveInventoryRecordAttachmentInfo(@QueryParam("inventoryRecordId") String inventoryRecordId,
                                                      Attachment attachment);


    @POST
    @Path("/removeInventoryRecordNote")
    InventoryRecord removeInventoryRecordNote(@QueryParam("inventoryRecordId") String inventoryRecordId,
                                              @QueryParam("noteId") String noteId);


    @POST
    @Path("/removeInventoryRecordNotes")
    InventoryRecord removeInventoryRecordNotes(@QueryParam("inventoryRecordId") String inventoryRecordId,
                                               List<String> noteIds);


    @POST
    @Path("/removeInventoryRecordAttachment")
    InventoryRecord removeInventoryRecordAttachment(@QueryParam("inventoryRecordId") String inventoryRecordId,
                                                    @QueryParam("fileId") String fileId);


    @GET
    @Path("/getMaxInventoryRecordAttachmentSize")
    Integer getMaxInventoryRecordAttachmentSize();

    @GET
    @Path("/findInventoryRecords")
    List<InventoryRecord> findInventoryRecords(@QueryParam("searchString") String searchString,
                                               @QueryParam("inventoryOwnerId") String inventoryOwnerId,
                                               @QueryParam("itemStatus") String itemStatus);
   @POST
   @Path("/getInventoryRecordsSearchResults")
   SearchResult<InventoryRecord> getInventoryRecordsSearchResults(SearchInput searchInput);

    @POST
    @Path("/createInventoryRecord")
    InventoryRecord createInventoryRecord(ItemSourcingSystemLocation itemSourcingSystemLocation);

    @GET
    @Path("/getInventorySearchEngine")
    ESearchEngine getInventoryRecordSearchEngine();

    @POST
    @Path("/saveInventoryRecordForAssemblage")
    InventoryRecord saveInventoryRecordForAssemblage(InventoryRecord inventoryRecord);

    @POST
    @Path("/updateInventoryRecords")
    Integer updateInventoryRecords(List<InventoryRecord> inventoryRecords);

    @POST
    @Path("/deleteInventoryRecordForAssemblage")
    Integer deleteInventoryRecordForAssemblage(@QueryParam("inventoryRecordId") String inventoryRecordId);

    @GET
    @Path("/getInventoryRecordByAssemblageAndItem")
    InventoryRecord getInventoryRecordByAssemblageAndItem(@QueryParam("assemblageId") String assemblageId, @QueryParam("itemId") String itemId);

    @POST
    @Path("/getInventoryRecordsForAssemblages")
    List<InventoryRecord> getInventoryRecordsForAssemblages(List<String> assemblageIds);

    @POST
    @Path("/getInventoryRecordsForTransferableAssemblageItems")
    List<InventoryRecord> getInventoryRecordsForTransferableAssemblageItems(String itemId);

    @POST
    @Path("/getInventoryRecordsForAssemblageByExpirationDate")
    List<InventoryRecord> getInventoryRecordsForAssemblageByExpirationDate(@QueryParam("assemblageId") String assemblageId, @QueryParam("expirationDateStart") Date expirationDateStart, @QueryParam("expirationDateEnd") Date expirationDateEnd);

    @GET
    @Path("/getItemStockType")
    String getItemStockType(@QueryParam("currentOrgId") String currentNodeId,
                            @QueryParam("enterpriseProductIdentifier") String enterpriseProductIdentifier);

    @GET
    @Path("/getCustomerReplenishmentSearchEngine")
    ESearchEngine getCustomerReplenishmentSearchEngine();

    @POST
    @Path("/getCustomerReplenishmentSearchResults")
    SearchResult<InventoryRecord> getCustomerReplenishmentSearchResults(@QueryParam("nodeId") String nodeId,
                                                                        @QueryParam("itemType") String itemType,
                                                                        SearchInput searchInput);

    @GET
    @Path("/getPrimaryLocationByInventoryRecordId")
    StorageLocationRef getPrimaryLocationByInventoryRecordId(@QueryParam("inventoryRecordId") String inventoryRecordId);

    @POST
    @Path("/createHistoryEvent")
    InventoryRecord createHistoryEvent(@QueryParam("action") String action, @QueryParam("documentNumber") String documentNumber, InventoryRecord record);

    @GET
    @Path("/getInventoryRecordByProductAndInventorySystem")
    InventoryRecord getInventoryRecordByProductAndInventorySystem(           @QueryParam("enterpriseProductIdentifier") String enterpriseProductIdentifier,
                                                                          @QueryParam("inventorySystemId") String inventorySystemId);

    @POST
    @Path("/deleteInventoryRecordsForAssemblages")
    Integer deleteInventoryRecordsForAssemblages(@QueryParam("assemblageIds") List<String> assemblageIds);
}


