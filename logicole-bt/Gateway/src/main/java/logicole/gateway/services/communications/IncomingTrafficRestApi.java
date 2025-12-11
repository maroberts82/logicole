package logicole.gateway.services.communications;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import logicole.common.datamodels.communications.ehr.HttpEndpointLogRecord;
import logicole.common.datamodels.general.DateRange;
import logicole.gateway.rest.ExternalRestApi;

import javax.enterprise.context.ApplicationScoped;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.QueryParam;
import java.util.List;

@Api(tags = {"CommunicationsExternal"})
@ApplicationScoped
@Path("/communicationsExternal")
public class IncomingTrafficRestApi extends ExternalRestApi<IncomingTrafficService> {

    @POST
    @Path("/getIncomingTrafficRecords")
    @ApiOperation(value = "Gets Incoming Traffic Records by startDate, endDate, and/or response Code. Example date format: Sat Jun 14 2019 03:55:07")
    public List<HttpEndpointLogRecord> getIncomingTrafficRecords(DateRange dateRange,
                                                                 @QueryParam("responseCode") Integer responseCode,
                                                                 @QueryParam("externalSystem") String externalSystem) {
        return service.getIncomingTrafficRecords(dateRange, responseCode, externalSystem);
    }

    // NOTE: this must be a POST to avoid the error: 'A GET request cannot have a body'. This is because
    //       the message body is modified which gives the body is a semantic meaning. That is not allowed for a GET.
    @POST
    @Path("/insertIncomingTrafficRecord")
    @ApiOperation(value = "Insert a HttpEndpointLog document")
    public HttpEndpointLogRecord insertIncomingTrafficRecord(HttpEndpointLogRecord logRecord) {
        return service.insertIncomingTrafficRecord(logRecord);
    }
}
