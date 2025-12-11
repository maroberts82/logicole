package logicole.apis.communications;


import logicole.common.api.IMicroserviceApi;
import logicole.common.datamodels.communications.ehr.EhrTaskHistoryRecord;
import logicole.common.datamodels.general.DateRange;
import logicole.common.general.exception.ApplicationException;

import java.io.IOException;
import java.util.Date;
import java.util.List;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;

@Path("/ehrTaskHistory")
@Produces({MediaType.APPLICATION_JSON})
@Consumes(MediaType.APPLICATION_JSON)
public interface IEhrTaskHistoryMicroserviceApi extends IMicroserviceApi {

    @POST
    @Path("/searchTaskHistory")
    List<EhrTaskHistoryRecord> searchTaskHistory(DateRange dateRange,
                                                 @QueryParam("category") String category,
                                                 @QueryParam("startIndex") Integer startIndex,
                                                 @QueryParam("maxRowsToReturn") Integer maxRowsToReturn);

    @GET
    @Path("/getTaskHistoryByRequestId")
    List<EhrTaskHistoryRecord> getTaskHistoryByRequestId(@QueryParam("requestId") String requestId,
                                                         @QueryParam("startIndex") Integer startIndex,
                                                         @QueryParam("maxRowsToReturn") Integer maxRowsToReturn);

    @GET
    @Path("/getTaskHistoryCategories")
    List<String> getTaskHistoryCategories();

    @POST
    @Path("/getSearchTaskHistoryRecordCount")
    @Produces(MediaType.TEXT_PLAIN)
    Long getSearchTaskHistoryRecordCount(DateRange dateRange,
                                         @QueryParam("category") String category);

    @GET
    @Path("/getTaskHistoryByRequestIdRecordCount")
    @Produces(MediaType.TEXT_PLAIN)
    Long getTaskHistoryByRequestIdRecordCount(@QueryParam("requestId") String requestId);


    @GET
    @Path("/getTaskHistoryFileBytes")
    @Consumes(MediaType.TEXT_PLAIN)
    byte[] getTaskHistoryFileBytes(@QueryParam("requestId") String requestId) throws IOException, ApplicationException;

    @GET
    @Path("/logInfoMessage")
    void logInfoMessage(@QueryParam("category") String category,
                        @QueryParam("requestId") String requestId,
                        @QueryParam("message") String message,
                        @QueryParam("sendingPkiDn") String sendingPkiDn);

    @GET
    @Path("/logWarningMessage")
    void logWarningMessage(@QueryParam("category") String category,
                           @QueryParam("requestId") String requestId,
                           @QueryParam("message") String message,
                           @QueryParam("sendingPkiDn") String sendingPkiDn);

    @GET
    @Path("/logErrorMessage")
    void logErrorMessage(@QueryParam("category") String category,
                         @QueryParam("requestId") String requestId,
                         @QueryParam("message") String message,
                         @QueryParam("sendingPkiDn") String sendingPkiDn);

    @POST
    @Path("/logExceptionMessage")
    void logExceptionMessage(@QueryParam("category") String category,
                             @QueryParam("requestId") String requestId,
                             @QueryParam("message") String message,
                             Exception ex,
                             @QueryParam("sendingPkiDn") String sendingPkiDn);
}
