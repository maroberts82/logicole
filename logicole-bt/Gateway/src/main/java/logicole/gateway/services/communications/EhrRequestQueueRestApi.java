package logicole.gateway.services.communications;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import logicole.common.datamodels.communications.ehr.EhrRequest;
import logicole.common.datamodels.communications.ehr.EhrRequestQueueRecord;
import logicole.common.datamodels.general.DateRange;
import logicole.common.general.exception.ApplicationException;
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
public class EhrRequestQueueRestApi extends ExternalRestApi<EhrRequestQueueService> {

    @POST
    @Path("/getRequests")
    @ApiOperation(value = "Gets request by date.")
    public List<EhrRequestQueueRecord> getRequests(DateRange dateRange) {
        return service.getRequests(dateRange);
    }

    @GET
    @Path("/autoPurgeOldRequests")
    @ApiOperation(value = "Purge old requests.")
    public String autoPurgeOldRequests() {
        return service.autoPurgeOldRequests();
    }

    @GET
    @Path("/getPriorRequestCount")
    @ApiOperation(value = "Get prior request count.")
    public Long getPriorRequestCount(@QueryParam("olderThanDays") Integer olderThanDays) {
        return service.getPriorRequestCount(olderThanDays);
    }

    @GET
    @Path("/deleteRequest")
    @ApiOperation(value = "Delete request by requestId.")
    public Long deleteRequest(@QueryParam("requestId") String requestId) {
        return service.deleteRequest(requestId);
    }

    @GET
    @Path("/deletePriorRequests")
    @ApiOperation(value = "Delete prior request older than a specified number of days.")
    public Long deletePriorRequests(@QueryParam("olderThanDays") Integer olderThanDays) {
        return service.deletePriorRequests(olderThanDays);
    }

    @GET
    @Path("/processEhrRequest")
    @ApiOperation(value = "Entry point to process Ehr requests such as to convert and send an order to Genesis or Dmlss")
    public void processEhrRequest(EhrRequest ehrRequest) throws ApplicationException {
        service.processEhrRequest(ehrRequest);
    }
}
