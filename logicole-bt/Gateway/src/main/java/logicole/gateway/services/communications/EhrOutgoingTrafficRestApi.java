package logicole.gateway.services.communications;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import logicole.common.datamodels.communications.ehr.WebServiceClientLogRecord;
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
public class EhrOutgoingTrafficRestApi extends ExternalRestApi<EhrOutgoingTrafficService> {

    @GET
    @Path("/getOutgoingTrafficResponseCodeList")
    @ApiOperation(value = "Gets a list of distinct reponse codes in the outgoing traffic collection")
    public List<Integer> getOutgoingTrafficResponseCodeList() {

        return service.getResponseCodeList();
    }

    @POST
    @Path("/getOutgoingTrafficRecords")
    @ApiOperation(value = "Gets Outgoing Traffic Records by startDate, endDate, and/or response Code. Example date format: Sat Jun 14 2019 03:55:07")
    public List<WebServiceClientLogRecord> getOutgoingTrafficRecords(DateRange dateRange,
                                                                     @QueryParam("responseCode") Integer responseCode) {
        return service.getOutgoingTrafficRecords(dateRange, responseCode);
    }
}
