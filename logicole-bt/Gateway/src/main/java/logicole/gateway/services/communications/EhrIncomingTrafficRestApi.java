package logicole.gateway.services.communications;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import logicole.common.datamodels.communications.ehr.HttpEndpointLogRecord;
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
public class EhrIncomingTrafficRestApi extends ExternalRestApi<EhrIncomingTrafficService> {

    @GET
    @Path("/getIncomingTrafficResponseCodeList")
    @ApiOperation(value = "Gets a list of distinct reponse codes in the incoming traffic collection")
    public List<Integer> getIncomingTrafficResponseCodeList() {

        return service.getResponseCodeList();
    }

    @POST
    @Path("/getIncomingTrafficRecords")
    @ApiOperation(value = "Gets Incoming Traffic Records by startDate, endDate, and/or response Code. Example date format: Sat Jun 14 2019 03:55:07")
    public List<HttpEndpointLogRecord> getIncomingTrafficRecords(DateRange dateRange,
                                                                 @QueryParam("responseCode") Integer responseCode) {
        return service.getIncomingTrafficRecords(dateRange, responseCode);
    }

    // NOTE: this must be a POST to avoid the error: 'A GET request cannot have a body'. This is because
    //       the message body is modified which gives the body is a semantic meaning. That is not allowed for a GET.
    @POST
    @Path("/insertIncommingTrafficRecord")
    @ApiOperation(value = "Insert a HttpEndpointLog document")
    public HttpEndpointLogRecord insertIncommingTrafficRecord(HttpEndpointLogRecord logRecord) {
        return service.insertIncommingTrafficRecord(logRecord);
    }
}
