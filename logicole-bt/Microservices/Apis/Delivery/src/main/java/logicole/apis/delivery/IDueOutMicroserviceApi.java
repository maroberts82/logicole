package logicole.apis.delivery;

import logicole.common.api.IMicroserviceApi;
import logicole.common.datamodels.delivery.DueOut;
import logicole.common.datamodels.inventory.PickList;
import logicole.common.datamodels.inventory.ReplenishmentRecordDTO;
import logicole.common.datamodels.receipt.DueIn;
import logicole.common.datamodels.sale.fulfillment.Fulfillment;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import java.util.List;

@Path("/dueout")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface IDueOutMicroserviceApi extends IMicroserviceApi {

    @POST
    @Path("/createFulfillmentDueOut")
    List<DueOut> createFulfillmentDueOut(List<Fulfillment> fulfillmentList);


    @GET
    @Path("/getDueOutList")
    List<DueOut> getDueOutList(@QueryParam("inventoryOwnerId") String inventoryOwnerId, @QueryParam("organizationId") String organizationId);

    @GET
    @Path("/getDueOutListbyProductId")
    List<DueOut> getDueOutListByProductId(@QueryParam("enterpriseProductIdentifier") String productIdentifier, @QueryParam("currentOrgId") String currentOrgId);

    @GET
    @Path("/getDueOutBackOrderListByEnterpriseProductIdentifier")
    List<DueOut> getDueOutBackOrderListByEnterpriseProductIdentifier(@QueryParam("enterpriseProductIdentifier") String enterpriseProductIdentifier, @QueryParam("inventorySystemId") String inventorySystemId);

    @GET
    @Path("/updateQueuedForPickQuantity")
    DueOut updateQueuedForPickQuantity(@QueryParam("dueOutId") String dueOutId, @QueryParam("queuedForPickQuantity") Integer quantity, @QueryParam("backOrderqty") Integer backOrderqty);

    @GET
    @Path("/updatePartialConfirmedQueuedForPickQuantity")
    DueOut updatePartialConfirmedQueuedForPickQuantity(@QueryParam("dueOutId") String dueOutId, @QueryParam("queuedForPickQuantity") Integer queuedForPickQuantity, @QueryParam("discrepancy") Boolean discrepancy);

    @GET
    @Path("/getDueOutById")
    DueOut getDueOutById(@QueryParam("dueOutId") String dueOutId);

    @GET
    @Path("/deleteDueOutById")
    void deleteDueOutById(@QueryParam("dueOutId") String dueOutId);

    @GET
    @Path("/getDueOutListByOrgId")
    List<DueOut> getDueOutListByOrgId(@QueryParam("orgId") String orgId);

    @GET
    @Path("/getSumBackOrderQuantityByProduct")
    @Produces(MediaType.TEXT_PLAIN)
    Integer getSumBackOrderQuantityByProduct(@QueryParam("enterpriseProductIdentifier") String productIdentifier, @QueryParam("organizationId") String organizationId);

    @POST
    @Path("/updateQueuedForDeliveryQuantity")
    DueOut updateQueuedForDeliveryQuantity(@QueryParam("dueOutId") String dueOutId,
                                           @QueryParam("pickedQuantity") Integer pickedQuantity,
                                           @QueryParam("inPickQuantity") Integer inPickQuantity);

    @GET
    @Path("/getPassThroughDueOutList")
    List<DueOut> getPassThroughDueOutList(@QueryParam("organizationId") String organizationId);

  /*  @GET
    @Path("/getBackOrderedDueOutListByInventorySystem")
    List<DueOut> getBackOrderedDueOutListByInventorySystem(@QueryParam("enterpriseProductIdentifier") String enterpriseProductIdentifier,
                                                           @QueryParam("inventorySystemId") String inventorySystemId);*/


    @GET
    @Path("/getDueOutBackOrderListByOrgId")
    List<DueOut> getDueOutBackOrderListByOrgId(@QueryParam("organizationId") String organizationId);

    @GET
    @Path("/getDueOutByEnterpriseProductIdentifierAndSystem")
    List<DueOut> getDueOutByEnterpriseProductIdentifierAndSystem(@QueryParam("enterpriseProductIdentifier") String enterpriseProductIdentifier,
                                                                            @QueryParam("inventorySystemId") String inventorySystemId);

    @GET
    @Path("/getDueOutByEnterpriseProductIdentifierAndSystemAndLocation")
    List<DueOut> getDueOutByEnterpriseProductIdentifierAndSystemAndLocation(@QueryParam("enterpriseProductIdentifier") String enterpriseProductIdentifier,
                                                                            @QueryParam("inventorySystemId") String inventorySystemId,
                                                                            @QueryParam("itemLocationIdentifier") String itemLocationIdentifier,
                                                                            @QueryParam("storageLocationId") String storageLocationId);

    @POST
    @Path("/createDueOut")
    DueOut createDueOut(ReplenishmentRecordDTO replenishmentRecordDTO);

    @GET
    @Path("/getDueOutByDocumentNumber")
    DueOut getDueOutByDocumentNumber(@QueryParam("documentNumber") String documentNumber, @QueryParam("backOrderInd") String backOrderInd) ;

    @POST
    @Path("/updateDueoutQuantity")
    public DueOut updateDueoutQuantity(@QueryParam("dueOutId") String dueOutId, @QueryParam("Quantity") Integer quantity);

    @GET
    @Path("/getDueOutListByDueInId")
    public List<DueOut> getDueOutListByDueInId(@QueryParam("id") String id) ;

    @GET
    @Path("/getSumDueOutQtyByDueinId")
    public Integer getSumDueOutQtyByDueinId(@QueryParam("id") String id) ;

    @POST
    @Path("/updateDueInRefByDueOutId")
    public DueOut updateDueInRefByDueOutId(@QueryParam("dueOutId") String dueOutId, DueIn dueIn);

}

