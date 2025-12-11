package logicole.apis.receipt;


import logicole.common.api.IMicroserviceApi;
import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.general.search.ESearchEngine;
import logicole.common.datamodels.general.search.SearchInput;
import logicole.common.datamodels.general.search.SearchResult;
import logicole.common.datamodels.receipt.DueIn;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import java.util.List;

@Path("/dueIn")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface IDueInMicroserviceApi extends IMicroserviceApi {

    @POST
    @Path("/addDueIn")
    DueIn addDueIn(DueIn dueIn);

    @POST
    @Path("/addDueIns")
    List<DueIn> addDueIns(List<DueIn> dueIns);

    @GET
    @Path("/getDueInsByBuyerId")
    List<DueIn> getDueInsByBuyerId( @QueryParam("id") String id);

    @GET
    @Path("/getDueInsBySellerId")
    List<DueIn> getDueInsBySellerId(@QueryParam("id") String id);

    @GET
    @Path("/getDueInsByPartialEnterpriseProductIdentifier")
    List<DueIn> getDueInsByPartialEnterpriseProductIdentifier(@QueryParam("partialProductIdentifier") String partialProductIdentifier);

    @GET
    @Path("/getAllDueIns")
    List<DueIn> getAllDueIns();

    @GET
    @Path("/changeDueInQuantity")
    DueIn changeDueInQuantity(@QueryParam("id") String id, @QueryParam("quantity") Integer quantity);

    @GET
    @Path("/deleteDueInByOrderId")
    void deleteDueInByOrderId(@QueryParam("orderId") String orderId);

    @GET
    @Path("/changeDueInQuantityByOrderLineId")
    DueIn changeDueInQuantityByOrderLineId(@QueryParam("id") String id, @QueryParam("quantity") Integer quantity);

    @GET
    @Path("/updateDueInQuantityByOrderLineId")
    DueIn updateDueInQuantityByOrderLineId(@QueryParam("id") String id, @QueryParam("quantity") Integer quantity);

    @POST
    @Path("/updateDueInPriceByOrderLineId")
    DueIn updateDueInPriceByOrderLineId(@QueryParam("id") String id, MonetaryValue price);

    @GET
    @Path("/getSumDueInQuantityByProduct")
    @Produces(MediaType.TEXT_PLAIN)
    Integer getSumDueInQuantityByProduct(@QueryParam("enterpriseProductIdentifier") String productIdentifier, @QueryParam("buyerId") String buyerId);


    @GET
    @Path("getDueInSearchEngine")
    ESearchEngine getDueInSearchEngine();
    
    @POST
    @Path("/getDueInSearchResults")
    SearchResult<DueIn> getDueInSearchResults(SearchInput searchInput);

    @GET
    @Path("/getBuyerDueInsForItem")
    List<DueIn> getBuyerDueInsForItem(@QueryParam("buyerId") String buyerId,
                                      @QueryParam("itemId") String itemId);

    @GET
    @Path("/getDueInByDocumentNumber")
    DueIn getDueInByDocumentNumber(@QueryParam("documentNumber") String documentNumber,
                                   @QueryParam("buyerId") String buyerId,
                                   @QueryParam("fulfillmentRefOrderLineItemId") String fulfillmentRefOrderLineItemId);


    @POST
    @Path("/updateDueInDeliveryListProcessStatus")
    DueIn updateDueInDeliveryListProcessStatus(DueIn dueIn);
}
