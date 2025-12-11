package logicole.apis.order;


import logicole.common.api.IMicroserviceApi;
import logicole.common.datamodels.general.Address;
import logicole.common.datamodels.order.buyer.Buyer;

import java.util.List;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;

@Path("/buyer")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface IBuyerMicroserviceApi extends IMicroserviceApi {

    @GET
    @Path("/getMyBuyerList")
    List<Buyer> getMyBuyerList();

    @GET
    @Path("/getBuyerById")
    Buyer getBuyerById(@QueryParam("Id") String buyerId);

    @POST
    @Path("/saveBuyer")
    Buyer saveBuyer(Buyer buyer);

    @GET
    @Path("/deleteBuyer")
    Buyer deleteBuyer(@QueryParam("Id") String buyerId);

    @GET
    @Path("/getBuyersForOrganizationId")
    List<Buyer> getBuyersForOrganizationId(@QueryParam("organizationId") String organizationId);

    @GET
    @Path("/getBuyersForOrganizationIds")
    List<Buyer> getBuyersForOrganizationIds(@QueryParam("organizationIds") List<String> organizationIds);

    @GET
    @Path("/getBuyersForSiteNodeIdentifier")
    List<Buyer> getBuyersForManagedByNodeIdentifier(@QueryParam("nodeIdentifier") String nodeIdentifier);

    @GET
    @Path("/getBuyerForCurrentNodeId")
    Buyer getBuyerForNodeId(@QueryParam("nodeId") String nodeId);

    @POST
    @Path("/saveBuyersShippingAddress")
    Buyer saveBuyersShippingAddress(Address address);
}
