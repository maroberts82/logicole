package logicole.gateway.services.communications;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import logicole.common.datamodels.communications.ehr.EhrPurchaseOrderHistory;
import logicole.common.datamodels.communications.ehr.EhrPurchaseOrderStatusHistory;
import logicole.common.datamodels.communications.ehr.EhrRequestResponse;
import logicole.common.datamodels.general.DateRange;
import logicole.gateway.rest.ExternalRestApi;

import java.util.Date;
import java.util.List;
import javax.enterprise.context.ApplicationScoped;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.QueryParam;

@Api(tags = {"CommunicationsEhr"})
@ApplicationScoped
@Path("/communicationsEhr")
public class EhrMessagesRestApi extends ExternalRestApi<EhrMessagesService> {

    @POST
    @Path("/getPurchaseOrderStatusMessages")
    @ApiOperation(value = "Get purchase order status messages.")
    public List<EhrPurchaseOrderStatusHistory> getPurchaseOrderStatusMessages(DateRange dateRange,
                                                                              @QueryParam("siteOrgId") String siteOrgId,
                                                                              @QueryParam("customerOrgId") String customerOrgId,
                                                                              @QueryParam("responseCode") Integer responseCode) {
        return service.getPurchaseOrderStatusMessages(dateRange, siteOrgId, customerOrgId, responseCode);
    }

    @POST
    @Path("/getPurchaseOrderMessages")
    @ApiOperation(value = "Get purchase order messages.")
    public List<EhrPurchaseOrderHistory> getPurchaseOrderMessages(DateRange dateRange,
                                                           @QueryParam("siteOrgId")String siteOrgId,
                                                           @QueryParam("customerOrgId")String customerOrgId) {
        return service.getPurchaseOrderMessages(dateRange, siteOrgId, customerOrgId);
    }

    @GET
    @Path("/resendOrderStatus")
    @ApiOperation(value = "Resend order status. Input is a EhrPurchaseOrderStatusHistory.id")
    public EhrRequestResponse resendOrderStatus(@QueryParam("poStatusHistoryId") String poStatusHistoryId) {
        return service.resendOrderStatus(poStatusHistoryId);
    }
}
