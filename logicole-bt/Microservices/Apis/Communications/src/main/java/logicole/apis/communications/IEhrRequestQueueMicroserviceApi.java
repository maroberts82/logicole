package logicole.apis.communications;

import logicole.common.api.IMicroserviceApi;
import logicole.common.datamodels.communications.ehr.EEhrRequestType;
import logicole.common.datamodels.communications.ehr.EhrErrorInformation;
import logicole.common.datamodels.communications.ehr.EhrRequest;
import logicole.common.datamodels.communications.ehr.EhrRequestQueueRecord;
import logicole.common.datamodels.communications.ehr.wrappers.EhrRequestWrapper;
import logicole.common.datamodels.general.DateRange;

import java.util.Date;
import java.util.List;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;

@Path("/ehrRequestQueue")
@Produces({MediaType.APPLICATION_JSON})
@Consumes(MediaType.APPLICATION_JSON)
public interface IEhrRequestQueueMicroserviceApi extends IMicroserviceApi {

    @POST
    @Path("/getRequests")
    List<EhrRequestQueueRecord> getRequests(DateRange dateRange);

    @GET
    @Produces(MediaType.TEXT_PLAIN)
    @Path("/autoPurgeOldRequests")
    String autoPurgeOldRequests();

    @GET
    @Path("/getPriorRequestCount")
    Long getPriorRequestCount(@QueryParam("olderThanDays") Integer olderThanDays);

    @GET
    @Path("/deleteRequest")
    Long deleteRequest(@QueryParam("requestId") String requestId);

    @GET
    @Path("/deletePriorRequests")
    Long deletePriorRequests(@QueryParam("olderThanDays") Integer olderThanDays);

    @POST
    @Path("/processEhrRequest")
    void processEhrRequest(EhrRequestWrapper wrapper);

    @POST
    @Path("/sendRequest")
    void sendRequest(EhrRequest request);

    @POST
    @Path("/doesRequestAlreadyExist")
    boolean doesRequestAlreadyExist(EhrRequest request);

    @POST
    @Path("/createQueueRecord")
    EhrRequestQueueRecord createQueueRecord(EhrRequest ehrRequest);

    @POST
    @Path("/logError")
    void logError(EhrErrorInformation errorInfo);

    @GET
    @Path("/getCategoryForRequestType")
    String getCategoryForRequestType(@QueryParam("requestType") EEhrRequestType requestType);
}
