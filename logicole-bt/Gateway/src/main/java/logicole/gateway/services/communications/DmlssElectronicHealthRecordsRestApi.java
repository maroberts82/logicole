package logicole.gateway.services.communications;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import logicole.common.datamodels.communications.ehr.DmlssEhrPurchaseOrderStatus;
import logicole.common.datamodels.communications.ehr.EhrRequestResponse;
import logicole.common.datamodels.user.CurrentUser;
import logicole.gateway.rest.ExternalRestApi;

import javax.enterprise.context.ApplicationScoped;
import javax.ws.rs.*;

@Api(tags = {"CommunicationsEhr"})
@ApplicationScoped
@Path("/communicationsEhr")
public class DmlssElectronicHealthRecordsRestApi extends ExternalRestApi<DmlssElectronicHealthRecordsService> {

    @GET
    @Path("/getCurrentUser")
    @ApiOperation(value = "Get the current user.")
    public CurrentUser getCurrentUser() {
        return service.getCurrentUser();
    }

    @POST
    @Path("/processPurchaseOrderAcknowledgement")
    @ApiOperation(value = "Process PO acknowledgement from DMLSS.")
    public EhrRequestResponse processPurchaseOrderAcknowledgement(DmlssEhrPurchaseOrderStatus status) {
        return service.processPurchaseOrderAcknowledgement(status);
    }

    @POST
    @Path("/processPurchaseOrderChange")
    @ApiOperation(value = "Process PO change from DMLSS.")
    public EhrRequestResponse processPurchaseOrderChange(DmlssEhrPurchaseOrderStatus status) {
        return service.processPurchaseOrderChange(status);
    }

    @POST
    @Path("/processShippingNotice")
    @ApiOperation(value = "Process shipping notice from DMLSS.")
    public EhrRequestResponse processShippingNotice(DmlssEhrPurchaseOrderStatus status) {
        return service.processShippingNotice(status);
    }
}
