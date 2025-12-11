package logicole.apis.communications;

import logicole.common.api.IMicroserviceApi;
import logicole.common.datamodels.communications.ehr.HttpEndpointLogRecord;
import logicole.common.datamodels.general.DateRange;

import java.util.Date;
import java.util.List;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.MediaType;

@Path("/ehrIncomingTraffic")
@Produces({MediaType.APPLICATION_JSON, MediaType.TEXT_PLAIN})
@Consumes(MediaType.APPLICATION_JSON)
public interface IEhrIncomingTrafficMicroserviceApi extends IMicroserviceApi {

    @GET
    @Path("/getResponseCodeList")
    List<Integer> getResponseCodeList();

    @POST
    @Path("/getIncomingTrafficRecords")
    List<HttpEndpointLogRecord> getIncomingTrafficRecords(DateRange dateRange,
                                                          @QueryParam("responseCode") Integer responseCode);

    // NOTE: this must be a POST to avoid the error: 'A GET request cannot have a body'. This is because
    //       the message body is modified which gives the body is a semantic meaning. That is not allowed for a GET.
    @POST
    @Path("/insertIncommingTrafficRecord")
    HttpEndpointLogRecord insertIncommingTrafficRecord(HttpEndpointLogRecord logRecord);
}
