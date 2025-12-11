package logicole.apis.communications;

import logicole.common.api.IMicroserviceApi;
import logicole.common.datamodels.communications.ehr.EhrRequestResponse;
import logicole.common.datamodels.communications.ehr.EhrTestStatusRecord;
import logicole.common.datamodels.ehr.product.PurchaseOrderStatus;

import java.util.Date;
import java.util.List;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.MediaType;

@Path("/ehrTest")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface IEhrTestMicroserviceApi extends IMicroserviceApi {

    @GET
    @Path("/getTestStatusRecordsByDateRange")
    List<EhrTestStatusRecord> getTestStatusRecordsByDateRange(@QueryParam("startDate")Date startDate,
                                                              @QueryParam("endDate")Date endDate);
    @GET
    @Path("/getTestStatusRecordsByCustomer")
    List<EhrTestStatusRecord> getTestStatusRecordsByCustomer(@QueryParam("startDate")Date startDate,
                                                             @QueryParam("endDate")Date endDate,
                                                             @QueryParam("dodaac")String dodaac,
                                                             @QueryParam("customer")String customerId);

    @GET
    @Path("/getTestStatusRecordsByDodaac")
    List<EhrTestStatusRecord> getTestStatusRecordsByDodaac(@QueryParam("startDate")Date startDate,
                                                             @QueryParam("endDate")Date endDate,
                                                             @QueryParam("dodaac")String dodaac);

    @POST
    @Path("/processPurchaseOrderAcknowledgementTest")
    EhrRequestResponse processPurchaseOrderAcknowledgementTest(PurchaseOrderStatus status);

    @POST
    @Path("/processPurchaseOrderChangeTest")
    EhrRequestResponse processPurchaseOrderChangeTest(PurchaseOrderStatus status);

    @POST
    @Path("/processShippingNoticeTest")
    EhrRequestResponse processShippingNoticeTest(PurchaseOrderStatus status);
}
