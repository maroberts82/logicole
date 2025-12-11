package logicole.apis.system;

import logicole.common.api.IMicroserviceApi;
import logicole.common.datamodels.reccurringfunctions.RecurringFunction;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import java.util.List;

@Path("/recurringFunction")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface IRecurringFunctionMicroserviceApi extends IMicroserviceApi {

    @GET
    @Path("/getAllRecurrentFunctions")
    List<RecurringFunction> getAllRecurringFunctions();

    @GET
    @Path("/getRecurrentFunction")
    RecurringFunction getRecurringFunction(@QueryParam("recurringFunctionId") String recurringFunctionId );

    @GET
    @Path("/recordRecurringFunctionStart")
    RecurringFunction.Status recordRecurringFunctionStart(@QueryParam("recurringFunctionId") String recurringFunctionId,
                                                          @QueryParam("runningMachineName") String runningMachineName,
                                                          @QueryParam("requiresStoppedStatusToStart") boolean requiresStoppedStatusToStart);

    @POST
    @Path("/recordRecurringFunctionStop")
    RecurringFunction.Status recordRecurringFunctionStop(@QueryParam("recurringFunctionId") String recurringFunctionId,
                                                         @QueryParam("completionStatus") RecurringFunction.ECompletionStatus completionStatus,
                                                         @QueryParam("errorMessage") String errorMessage);

    // ****************************************************** //
    // Configuration Settings
    // ****************************************************** //

    @GET
    @Path("/setFrequency")
    public RecurringFunction.Configuration setFrequency(@QueryParam("recurringFunctionId") String recurringFunctionId, @QueryParam("frequency") int frequency);

    @GET
    @Path("/setTimeout")
    public RecurringFunction.Configuration setTimeout(@QueryParam("recurringFunctionId") String recurringFunctionId, @QueryParam("timeout") int timeout);

    @GET
    @Path("/setIsEnabled")
    public RecurringFunction.Configuration setIsEnabled(@QueryParam("recurringFunctionId") String recurringFunctionId, @QueryParam("isEnabled") boolean isEnabled);

    @GET
    @Path("/setUseMock")
    public RecurringFunction.Configuration setUseMock(@QueryParam("recurringFunctionId") String recurringFunctionId, @QueryParam("useMock") boolean useMock);

    @GET
    @Path("/setMockDuration")
    public RecurringFunction.Configuration setMockDuration(@QueryParam("recurringFunctionId") String recurringFunctionId, @QueryParam("mockDuration") int mockDuration);

    @GET
    @Path("/ensureRecurringFunctionExists")
    public void ensureRecurringFunctionExists(@QueryParam("functionId") String functionId, @QueryParam("name") String name);
}
