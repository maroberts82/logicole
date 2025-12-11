package logicole.apis.communications;

import logicole.common.api.IMicroserviceApi;
import logicole.common.datamodels.communications.httpincomingwrapper.HttpIncomingWrapper;
import logicole.common.datamodels.communications.pricelookup.InboundTranslationResponse;

import javax.ws.rs.Consumes;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.MediaType;

@Path("/submitRequest")
@Produces({MediaType.APPLICATION_JSON, MediaType.TEXT_PLAIN})
@Consumes({MediaType.APPLICATION_JSON, MediaType.TEXT_PLAIN})
public interface ICommunicationsSubmitRequestMicroserviceApi extends IMicroserviceApi {

    /*
    @POST
    @Path("/submitEdiPurchaseOrderRequest")
    CommunicationResponse submitEdiPurchaseOrderRequest(Order order);
    */

    @POST
    @Path("/submitExternalEdiForAcceptance")
    @Produces(MediaType.TEXT_PLAIN)
    @Consumes(MediaType.TEXT_PLAIN)
    String submitExternalEdiForAcceptance(@QueryParam("ediData") String ediData);

    @POST
    @Path("/acceptDataFromDaas")
    @Produces(MediaType.TEXT_PLAIN)
    @Consumes(MediaType.APPLICATION_JSON)
    String submitExternalEdiForAcceptance(HttpIncomingWrapper daasData);

    @POST
    @Path("/submitExternalEcatForAcceptance")
    @Produces(MediaType.TEXT_PLAIN)
    @Consumes(MediaType.APPLICATION_JSON)
    String submitExternalEcatForAcceptance(HttpIncomingWrapper daasData);

    @POST
    @Path("/submitExternalGfebsForAcceptance")
    @Produces(MediaType.TEXT_PLAIN)
    @Consumes(MediaType.APPLICATION_JSON)
    String submitExternalGfebsForAcceptance(HttpIncomingWrapper externalData);

    @POST
    @Path("/acceptEdiDataFromDaas")
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes(MediaType.APPLICATION_JSON)
    InboundTranslationResponse submitExternalEdiDataForAcceptance(HttpIncomingWrapper daasData);

    @POST
    @Path("/submitDmlssStatusForAcceptance")
    @Produces(MediaType.TEXT_PLAIN)
    @Consumes(MediaType.APPLICATION_JSON)
    String submitDmlssStatusForAcceptance(HttpIncomingWrapper statusData);
}
