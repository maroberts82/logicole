package logicole.apis.communications;

import logicole.common.api.IMicroserviceApi;
import logicole.common.datamodels.communications.ehr.EhrPurchaseOrderHistory;
import logicole.common.datamodels.communications.ehr.EhrPurchaseOrderStatusHistory;
import logicole.common.datamodels.communications.ehr.EhrRequestResponse;
import logicole.common.datamodels.general.DateRange;

import java.util.Date;
import java.util.List;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;

@Path("/ehrMessages")
@Produces({MediaType.APPLICATION_JSON})
@Consumes(MediaType.APPLICATION_JSON)
public interface IEhrMessagesMicroserviceApi extends IMicroserviceApi {

    @POST
    @Path("/getPurchaseOrderStatusMessages")
    List<EhrPurchaseOrderStatusHistory> getPurchaseOrderStatusMessages(DateRange dateRange,
                                                                       @QueryParam("siteOrgId")String siteOrgId,
                                                                       @QueryParam("customerOrgId")String customerOrgId,
                                                                       @QueryParam("responseCode") Integer responseCode);

    @POST
    @Path("/getPurchaseOrderMessages")
    List<EhrPurchaseOrderHistory> getPurchaseOrderMessages(DateRange dateRange,
                                                           @QueryParam("siteOrgId")String siteOrgId,
                                                           @QueryParam("customerOrgId")String customerOrgId);

    @GET
    @Path("/resendOrderStatus")
    EhrRequestResponse resendOrderStatus(@QueryParam("poStatusHistoryId") String poStatusHistoryId);

    @POST
    @Path("/createEhrPurchaseOrderHistory")
    EhrPurchaseOrderHistory createEhrPurchaseOrderHistory(EhrPurchaseOrderHistory history);

    @GET
    @Path("/isPONumberUnique")
    Boolean isPONumberUnique(@QueryParam("purchaseOrderNumber") String purchaseOrderNumber,
                             @QueryParam("dodaac") String dodaac,
                             @QueryParam("customerAccountId") String customerAccountId);
}
