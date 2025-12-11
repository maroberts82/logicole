package logicole.gateway.services.communications;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import logicole.common.datamodels.communications.ehr.EhrRequestResponse;
import logicole.common.datamodels.communications.ehr.EhrTestStatusRecord;
import logicole.common.datamodels.ehr.product.PurchaseOrderStatus;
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
public class ElectronicHealthRecordsTestRestApi extends ExternalRestApi<ElectronicHealthRecordsTestService> {

    @GET
    @Path("/getTestStatusRecordsByDateRange")
    @ApiOperation(value = "Get test status records by date range. Example date: Mon Aug 12 2019 06:00:00")
    public List<EhrTestStatusRecord> getTestStatusRecordsByDateRange(@QueryParam("startDate") Date startDate,
                                                                     @QueryParam("endDate") Date endDate) {
        return service.getTestStatusRecordsByDateRange(startDate, endDate);
    }

    @GET
    @Path("/getTestStatusRecordsByCustomer")
    @ApiOperation(value = "Get test status records by date range, dodaac and customer ID.")
    public List<EhrTestStatusRecord> getTestStatusRecordsByCustomer(@QueryParam("startDate") Date startDate,
                                                                    @QueryParam("endDate") Date endDate,
                                                                    @QueryParam("dodaac") String dodaac,
                                                                    @QueryParam("customer") String customerId) {
        return service.getTestStatusRecordsByCustomer(startDate, endDate, dodaac, customerId);
    }

    @GET
    @Path("/getTestStatusRecordsByDodaac")
    @ApiOperation(value = "Get test status records by date range and dodaac")
    public List<EhrTestStatusRecord> getTestStatusRecordsByDodaac(@QueryParam("startDate") Date startDate,
                                                                  @QueryParam("endDate") Date endDate,
                                                                  @QueryParam("dodaac") String dodaac) {
        return service.getTestStatusRecordsByDodaac(startDate, endDate, dodaac);
    }

    @POST
    @Path("/processPurchaseOrderAcknowledgementTest")
    @ApiOperation(value = "Process a test PO acknowledgement to GENESIS.")
    public EhrRequestResponse processPurchaseOrderAcknowledgementTest(PurchaseOrderStatus status) {
        return service.processPurchaseOrderAcknowledgementTest(status);
    }

    @POST
    @Path("/processPurchaseOrderChangeTest")
    @ApiOperation(value = "Process a test PO change to GENESIS.")
    public EhrRequestResponse processPurchaseOrderChangeTest(PurchaseOrderStatus status) {
        return service.processPurchaseOrderChangeTest(status);
    }

    @POST
    @Path("/processShippingNoticeTest")
    @ApiOperation(value = "Process a test shipping notice to GENESIS.")
    public EhrRequestResponse processShippingNoticeTest(PurchaseOrderStatus status) {
        return service.processShippingNoticeTest(status);
    }
}
