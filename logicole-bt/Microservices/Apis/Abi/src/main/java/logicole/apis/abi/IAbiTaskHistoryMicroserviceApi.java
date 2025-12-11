package logicole.apis.abi;

import logicole.common.api.IMicroserviceApi;
import logicole.common.datamodels.abi.AbiTaskHistory;
import logicole.common.general.exception.ApplicationException;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import java.io.IOException;
import java.util.List;

@Path("/taskHistory")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface IAbiTaskHistoryMicroserviceApi extends IMicroserviceApi {

    @GET
    @Path("/getTaskHistoryByCategory")
    List<AbiTaskHistory> getTaskHistoryByCategory(@QueryParam("category") String category);

    @GET
    @Path("/getTaskHistoryByRequestIdRecordCount")
    @Produces(MediaType.TEXT_PLAIN)
    long getTaskHistoryByRequestIdRecordCount(@QueryParam("requestId") String requestId);

    @GET
    @Path("/getTaskHistoryByRequestId")
    List<AbiTaskHistory> getTaskHistoryByRequestId(@QueryParam("requestId") String requestId);

    @GET
    @Path("/getTaskHistoryFileBytes")
    @Consumes(MediaType.TEXT_PLAIN)
    byte[] getTaskHistoryFileBytes(@QueryParam("requestId") String requestId) throws IOException, ApplicationException;
}
