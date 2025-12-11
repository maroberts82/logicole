package logicole.apis.receipt;


import logicole.common.api.IMicroserviceApi;
import logicole.common.datamodels.receipt.Receipt;
import logicole.common.datamodels.MonetaryValue;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import java.util.List;

@Path("/receipt")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface IReceiptMicroserviceApi extends IMicroserviceApi {

    @POST
    @Path("/addReceipt")
    Receipt addReceipt(Receipt Receipt);

    @POST
    @Path("/addReceipts")
    List<Receipt> addReceipts(List<Receipt> Receipts);

    @GET
    @Path("/getReceiptsByBuyerId")
    List<Receipt> getReceiptsByBuyerId( @QueryParam("id") String id);

    @GET
    @Path("/getReceiptsBySellerId")
    List<Receipt> getReceiptsBySellerId(@QueryParam("id") String id);

    @GET
    @Path("/getReceiptsByPartialEnterpriseProductIdentifier")
    List<Receipt> getReceiptsByPartialEnterpriseProductIdentifier(@QueryParam("partialProductIdentifier") String partialProductIdentifier);

//    @POST
//    @Path("/createPutAway")
//    public PutAway createPickRequest(PutAway putAway);

    @GET
    @Path("/addReceipt")
    Receipt addReceiptByDueInId(@QueryParam("dueInId") String dueInId, @QueryParam("quantity")Integer quantity, @QueryParam("price") MonetaryValue price);

    @POST
    @Path("/getReceiptByDueInId")
    Receipt getReceiptByDueInId(String id);


    @POST
    @Path("/addReceiptEvent")
    Receipt addReceiptEvent(Receipt receipt, @QueryParam("action") String action);
}


