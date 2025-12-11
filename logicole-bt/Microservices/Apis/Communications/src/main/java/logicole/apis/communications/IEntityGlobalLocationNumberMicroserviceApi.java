package logicole.apis.communications;

import logicole.common.api.IMicroserviceApi;
import logicole.common.datamodels.communications.EntityGlobalLocationNumber;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.realproperty.facility.FacilityRef;
import logicole.common.datamodels.sale.seller.SellerRef;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import java.util.List;

@Path("/entityGlobalLocationNumber")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface IEntityGlobalLocationNumberMicroserviceApi extends IMicroserviceApi {

    @GET
    @Path("/getEntityGlobalLocationNumberById")
    EntityGlobalLocationNumber getEntityGlobalLocationNumberById(@QueryParam("id") String id);

    @GET
    @Path("/getEntityGlobalLocationNumberByEntityIdentifier")
    EntityGlobalLocationNumber getEntityGlobalLocationNumberByEntityIdentifier(@QueryParam("entityIdentifier") String entityIdentifier);

    @GET
    @Path("/getEntityGlobalLocationNumberByDuns")
    EntityGlobalLocationNumber getEntityGlobalLocationNumberByDuns(@QueryParam("duns") String duns);

    @GET
    @Path("/getEntityGlobalLocationNumberByGln")
    EntityGlobalLocationNumber getEntityGlobalLocationNumberByGln(@QueryParam("globalLocationNumber") String globalLocationNumber);

    @GET
    @Path("/getEntityGlobalLocationNumberList")
    List<EntityGlobalLocationNumber> getEntityGlobalLocationNumberList();

    @GET
    @Path("/getEntityGlobalLocationNumberByNodeId")
    EntityGlobalLocationNumber getEntityGlobalLocationNumberByNodeId(@QueryParam("nodeId") String nodeId);

    @GET
    @Path("/getEntityGlobalLocationNumberBySellerId")
    EntityGlobalLocationNumber getEntityGlobalLocationNumberBySellerId(@QueryParam("sellerId") String sellerId);

    @POST
    @Path("/saveEntityGlobalLocationNumber")
    EntityGlobalLocationNumber saveEntityGlobalLocationNumber(EntityGlobalLocationNumber entityGlobalLocationNumber);

    @POST
    @Path("/updateEntityGlobalLocationNumberNodeRef")
    void updateEntityGlobalLocationNumberNodeRef(OrganizationRef organizationRef);

    @POST
    @Path("/updateEntityGlobalLocationNumberSellerRef")
    void updateEntityGlobalLocationNumberSellerRef(SellerRef sellerRef);
}
