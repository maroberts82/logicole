package logicole.gateway.services.communications;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import logicole.common.datamodels.communications.ehr.EhrTaskHistoryRecord;
import logicole.common.datamodels.general.DateRange;
import logicole.common.general.exception.ApplicationException;
import logicole.gateway.rest.ExternalRestApi;

import java.io.IOException;
import java.util.Date;
import java.util.List;
import javax.enterprise.context.ApplicationScoped;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.Response;

@Api(tags = {"CommunicationsEhr"})
@ApplicationScoped
@Path("/communicationsEhr")
public class EhrTaskHistoryRestApi extends ExternalRestApi<EhrTaskHistoryService> {

    @POST
    @Path("/searchTaskHistory")
    @ApiOperation(value = "gets task history for specified category")
    public List<EhrTaskHistoryRecord> searchTaskHistory(DateRange dateRange,
                                                 @QueryParam("category") String category,
                                                 @QueryParam("startIndex") Integer startIndex,
                                                 @QueryParam("maxRowsToReturn") Integer maxRowsToReturn) {
        return service.searchTaskHistory(dateRange, category, startIndex, maxRowsToReturn);
    }

    @GET
    @Path("/getTaskHistoryByRequestId")
    @ApiOperation(value = "gets task history for specified request id")
    public List<EhrTaskHistoryRecord> getTaskHistoryByRequestId(@QueryParam("requestId") String requestId,
                                                                @QueryParam("startIndex") Integer startIndex,
                                                                @QueryParam("maxRowsToReturn") Integer maxRowsToReturn) {
        return service.getTaskHistoryByRequestId(requestId, startIndex, maxRowsToReturn);
    }

    @GET
    @Path("/getTaskHistoryCategories")
    @ApiOperation(value = "gets distinct task history categories")
    public List<String> getTaskHistoryCategories() {

        return service.getTaskHistoryCategories();
    }

    @POST
    @Path("/getSearchTaskHistoryRecordCount")
    @ApiOperation(value = "gets task history record count by category")
    public Long getSearchTaskHistoryRecordCount(DateRange dateRange,
                                                @QueryParam("category") String category) {
        return service.getSearchTaskHistoryRecordCount(dateRange, category);
    }

    @GET
    @Path("/getTaskHistoryByRequestIdRecordCount")
    @ApiOperation(value = "gets task history record count for request id")
    public Long getTaskHistoryByRequestIdRecordCount(@QueryParam("requestId") String requestId) {
        return service.getTaskHistoryByRequestIdRecordCount(requestId);
    }

    @GET
    @Path("/downloadTaskHistoryFile")
    @ApiOperation(value = "download task history for specified request id")
    public Response downloadTaskHistoryFile(@QueryParam("requestId") String requestId) throws IOException, ApplicationException {
        return service.downloadTaskHistoryFile(requestId);
    }
}
