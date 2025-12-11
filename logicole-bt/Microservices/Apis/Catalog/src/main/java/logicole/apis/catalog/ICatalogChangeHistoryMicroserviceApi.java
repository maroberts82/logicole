package logicole.apis.catalog;

import logicole.common.api.IMicroserviceApi;
import logicole.common.datamodels.catalog.update.ChangeHistory;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import java.util.List;

@Path("/catalogChangeHistory")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface ICatalogChangeHistoryMicroserviceApi extends IMicroserviceApi {

    @GET
    @Path("/getRecordCount")
    Long getRecordCount(@QueryParam("changedRecordId") String changedRecordId);

    @GET
    @Path("/getHistoryRecords")
    List<ChangeHistory> getHistoryRecords(@QueryParam("changedRecordId") String changedRecordId,
                                          @QueryParam("start") Long start,
                                          @QueryParam("maxRecords") Long maxRecords);

    @GET
    @Path("/getAllHistoryRecords")
    List<ChangeHistory> getAllHistoryRecords(@QueryParam("changedRecordId") String changedRecordId);

    @POST
    @Path("/addHistory")
    ChangeHistory addHistory(ChangeHistory newHistoryRecord);

}
