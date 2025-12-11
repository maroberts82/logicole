package logicole.apis.communications;

import logicole.common.api.IMicroserviceApi;
import logicole.common.datamodels.communications.ehr.DmlssEhrPurchaseOrderStatus;
import logicole.common.datamodels.communications.ehr.EhrRequestResponse;

import javax.ws.rs.Consumes;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;

@Path("/dmlssEhr")
@Produces({MediaType.APPLICATION_JSON})
@Consumes(MediaType.APPLICATION_JSON)
public interface IDmlssEhrMicroserviceApi extends IMicroserviceApi {

    @POST
    @Path("/processPurchaseOrderAcknowledgement")
    EhrRequestResponse processPurchaseOrderAcknowledgement(DmlssEhrPurchaseOrderStatus status);

    @POST
    @Path("/processPurchaseOrderChange")
    EhrRequestResponse processPurchaseOrderChange(DmlssEhrPurchaseOrderStatus status);

    @POST
    @Path("/processShippingNotice")
    EhrRequestResponse processShippingNotice(DmlssEhrPurchaseOrderStatus status);
}
