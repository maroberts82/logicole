package logicole.apis.communications;

import logicole.common.api.IMicroserviceApi;
import logicole.common.datamodels.communications.ehr.WebServiceClientLogRecord;
import logicole.common.datamodels.general.DateRange;

import java.util.Date;
import java.util.List;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;

@Path("/ehrOutgoingTraffic")
@Produces({MediaType.APPLICATION_JSON, MediaType.TEXT_PLAIN})
@Consumes(MediaType.APPLICATION_JSON)
public interface IEhrOutgoingTrafficMicroserviceApi extends IMicroserviceApi {

    @GET
    @Path("/getResponseCodeList")
    List<Integer> getResponseCodeList();

    @POST
    @Path("/getOutgoingTrafficRecords")
    List<WebServiceClientLogRecord> getOutgoingTrafficRecords(DateRange dateRange,
                                                              @QueryParam("responseCode") Integer responseCode);
}
