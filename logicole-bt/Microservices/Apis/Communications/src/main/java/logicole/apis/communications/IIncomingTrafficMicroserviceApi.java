package logicole.apis.communications;

import logicole.common.api.IMicroserviceApi;

import logicole.common.api.IMicroserviceApi;
import logicole.common.datamodels.communications.ehr.HttpEndpointLogRecord;
import logicole.common.datamodels.general.DateRange;

import javax.ws.rs.Consumes;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.MediaType;
import java.util.List;

@Path("/incomingTraffic")
@Produces({MediaType.APPLICATION_JSON, MediaType.TEXT_PLAIN})
@Consumes(MediaType.APPLICATION_JSON)
public interface IIncomingTrafficMicroserviceApi extends IMicroserviceApi {

    @POST
    @Path("/getIncomingTrafficRecords")
    List<HttpEndpointLogRecord> getIncomingTrafficRecords(DateRange dateRange,
                                                          @QueryParam("responseCode") Integer responseCode,
                                                          @QueryParam("externalSystem") String externalSystem);

    // NOTE: this must be a POST to avoid the error: 'A GET request cannot have a body'. This is because
    //       the message body is modified which gives the body a semantic meaning. That is not allowed for a GET.
    @POST
    @Path("/insertIncomingTrafficRecord")
    HttpEndpointLogRecord insertIncomingTrafficRecord(HttpEndpointLogRecord logRecord);
}
