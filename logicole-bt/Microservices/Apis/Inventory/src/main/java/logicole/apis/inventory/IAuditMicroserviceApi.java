package logicole.apis.inventory;


import logicole.common.api.IMicroserviceApi;
import logicole.common.datamodels.inventory.Audit.AuditStatus;
import logicole.common.datamodels.inventory.Audit.AuditType;
import logicole.common.datamodels.inventory.Audit.InventoryAudit;
import logicole.common.datamodels.inventory.Audit.InventoryAuditCount;
import logicole.common.datamodels.notification.ENotificationType;
import logicole.common.datamodels.notification.EmailMessage;
import logicole.common.datamodels.product.Offer;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import java.util.List;

@Path("/audit")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface IAuditMicroserviceApi extends IMicroserviceApi {

    @GET
    @Path("/getInventoryAuditsByInventorySystemId")
    List<InventoryAudit> getInventoryAuditsByInventorySystemId(@QueryParam("inventorySystemId") String inventoryOwnerId);

    @GET
    @Path("/getCountListByAudit")
    List<InventoryAuditCount> getCountListByAudit(@QueryParam("auditId") String auditId);

    @GET
    @Path("/getResearchListByAudit")
    List<InventoryAuditCount> getResearchListByAudit(@QueryParam("auditId") String auditId);

    @GET
    @Path("/getInventoryAuditById")
    InventoryAudit getInventoryAuditById(@QueryParam("inventoryAuditId") String inventoryAuditId);

    @GET
    @Path("/getCountListByStorageLocation")
    List<InventoryAuditCount> getCountListByStorageLocation(@QueryParam("auditId") String auditId, @QueryParam("storageLocationId") String storageLocationId);

    @GET
    @Path("/getResearchListByStorageLocation")
    List<InventoryAuditCount> getResearchListByStorageLocation(@QueryParam("auditId") String auditId, @QueryParam("storageLocationId") String storageLocationId);

    @GET
    @Path("/getFinalizeListByAudit")
    List<InventoryAuditCount> getFinalizeListByAudit(@QueryParam("auditId") String auditId);

    @GET
    @Path("/getAuditTypes")
    List<AuditType> getAuditTypes();

    @GET
    @Path("/getAuditStatusList")
    List<AuditStatus> getAuditStatusList();

    @POST
    @Path("/createSchedule")
    InventoryAudit createSchedule(InventoryAudit inventoryAudit);

    @POST
    @Path("/cancelSchedule")
    InventoryAudit cancelSchedule(InventoryAudit inventoryAudit);

    @POST
    @Path("/beginInventory")
    InventoryAudit beginInventory(InventoryAudit inventoryAudit);

    @POST
    @Path("/beginInventoryFromLocationManagement")
    InventoryAudit beginInventoryFromLocationManagement(InventoryAudit inventoryAudit);

    @POST
    @Path("/completeAudit")
    InventoryAudit completeAudit(InventoryAudit inventoryAudit);

    @POST
    @Path("/saveAuditNotificationContacts")
    InventoryAudit saveAuditNotificationContacts(InventoryAudit inventoryAudit);

    @POST
    @Path("/saveAuditPOCInfo")
    InventoryAudit saveAuditPOCInfo(InventoryAudit inventoryAudit);

    @POST
    @Path("/saveAuditScheduleInfo")
    InventoryAudit saveAuditScheduleInfo(InventoryAudit inventoryAudit);

    @POST
    @Path("/saveAuditScopeInfo")
    InventoryAudit saveAuditScopeInfo(InventoryAudit inventoryAudit);

    @POST
    @Path("/saveCountListByAudit")
    List<InventoryAuditCount> saveCountListByAudit(@QueryParam("auditId") String auditId, List<InventoryAuditCount> inventoryAuditCount);

    @POST
    @Path("/saveResearchListByAudit")
    List<InventoryAuditCount> saveResearchListByAudit(@QueryParam("auditId") String auditId, List<InventoryAuditCount> inventryAuditCounts);

    @POST
    @Path("/submitResearchListByAudit")
    InventoryAudit submitResearchListByAudit(@QueryParam("auditId") String auditId, List<InventoryAuditCount> researchList);


    @POST
    @Path("/addItemToCountList")
    List<InventoryAuditCount> addItemToCountList(@QueryParam("auditId") String auditId, Offer offer);

    @POST
    @Path("/deleteAuditCount")
    void deleteAuditCount(InventoryAuditCount inventoryAuditCount);

    @POST
    @Path("/transferAuditCount")
    List<InventoryAuditCount> transferAuditCount(InventoryAuditCount inventoryAuditCount);

    @POST
    @Path("/removeInventoryRecordAttachment")
    EmailMessage getEmailNotification(@QueryParam("notificationType") ENotificationType notificationType,
                                      InventoryAudit inventoryAudit);


}
