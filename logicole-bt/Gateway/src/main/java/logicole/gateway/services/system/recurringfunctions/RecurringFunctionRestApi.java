package logicole.gateway.services.system.recurringfunctions;

import io.swagger.annotations.Api;
import logicole.common.datamodels.reccurringfunctions.RecurringFunction;
import logicole.gateway.rest.ExternalRestApi;

import javax.enterprise.context.ApplicationScoped;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.QueryParam;
import java.util.List;

@Api(tags = {"RecurringFunction"})
@ApplicationScoped
@Path("/recurringFunction")
public class RecurringFunctionRestApi extends ExternalRestApi<RecurringFunctionService> {

    @GET
    @Path("/ensureRecurrenceHealth")
    public void ensureRecurrenceHealth() {
        service.ensureRecurrenceHealth();
    }

    @GET
    @Path("/getRecurringFunction")
    public RecurringFunction getDmlssFunction(@QueryParam("recurringFunctionId") String recurringFunctionId){
        return service.getRecurringFunction(recurringFunctionId);
    }

    @GET
    @Path("/getAllRecurringFunctions")
    public List<RecurringFunction> getAllRecurringFunction(){
        return service.getAllRecurringFunctions();
    }

    // ****************************************************** //
    // Configuration Settings
    // ****************************************************** //

    @GET
    @Path("/setFrequency")
    public RecurringFunction.Configuration setFrequency(@QueryParam("recurringFunctionId") String recurringFunctionId, @QueryParam("frequency") int frequency){
        return service.setFrequency(recurringFunctionId, frequency);
    }

    @GET
    @Path("/setTimeout")
    public RecurringFunction.Configuration setTimeout(@QueryParam("recurringFunctionId") String recurringFunctionId, @QueryParam("timeout") int timeout){
        return service.setTimeout(recurringFunctionId, timeout);
    }

    @GET
    @Path("/setIsEnabled")
    public RecurringFunction.Configuration setIsEnable(@QueryParam("recurringFunctionId") String recurringFunctionId, @QueryParam("isEnabled") boolean isEnabled){
        return service.setIsEnabled(recurringFunctionId, isEnabled);
    }

    @GET
    @Path("/setUseMock")
    public RecurringFunction.Configuration setUseMock(@QueryParam("recurringFunctionId") String recurringFunctionId, @QueryParam("useMock") boolean useMock){
        return service.setUseMock(recurringFunctionId, useMock);
    }

    @GET
    @Path("/setMockDuration")
    public RecurringFunction.Configuration setMockDuration(@QueryParam("recurringFunctionId") String recurringFunctionId, @QueryParam("mockDuration") int mockDuration){
        return service.setMockDuration(recurringFunctionId, mockDuration);
    }

    // ****************************************************** //
    // Recurrence
    // ****************************************************** //

    @GET
    @Path("/startRecurrence")
    public void startRecurrence(@QueryParam("recurringFunctionId") String recurringFunctionId){
        service.startRecurrence(recurringFunctionId, null);
    }

    @GET
    @Path("/stopRecurrence")
    public void stopRecurrence(@QueryParam("recurringFunctionId") String recurringFunctionId){
        service.stopRecurrence(recurringFunctionId);
    }


    // ****************************************************** //
    // Executions
    // ****************************************************** //

    @GET
    @Path("/executeRecurringFunction")
    public void executeRecurringFunction(@QueryParam("recurringFunctionId") String recurringFunctionId){
        service.executeRecurringFunction(recurringFunctionId, false);
    }



}
