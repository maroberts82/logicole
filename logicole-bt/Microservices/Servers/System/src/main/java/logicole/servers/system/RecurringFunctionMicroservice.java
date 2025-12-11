package logicole.servers.system;

import logicole.apis.system.IRecurringFunctionMicroserviceApi;
import logicole.common.datamodels.HealthCheckResult;
import logicole.common.datamodels.dmlss.DmlssFunction;
import logicole.common.datamodels.dmlss.ERecurrenceState;
import logicole.common.datamodels.reccurringfunctions.RecurringFunction;
import logicole.common.servers.servers.Microservice;
import logicole.servers.system.business.RecurringFunctionManager;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.QueryParam;
import java.util.List;

@ApplicationScoped
public class RecurringFunctionMicroservice extends Microservice<RecurringFunctionManager> implements IRecurringFunctionMicroserviceApi {
    @Inject
    RecurringFunctionManager recurringFunctionManager;

    public RecurringFunctionMicroservice() {
        super("System Recurring Function Microservice");
    }

    @PostConstruct
    public void postConstruct() {
        manager = recurringFunctionManager;
    }


    // Retrieve Methods

    @Override
    public RecurringFunction getRecurringFunction(String recurringFunctionId) {
        return manager.getRecurringFunction(recurringFunctionId);
    }

    @Override
    public List<RecurringFunction> getAllRecurringFunctions() {
        return manager.getAllRecurringFunctions();
    }

    // ****************************************************** //
    // Configuration Settings
    // ****************************************************** //

    @Override
    public RecurringFunction.Configuration setFrequency(String recurringFunctionId, int frequency) {
        return manager.setFrequency(recurringFunctionId, frequency);
    }

    @Override
    public RecurringFunction.Configuration setTimeout(String recurringFunctionId, int timeout) {
        return manager.setTimeout(recurringFunctionId, timeout);
    }

    @Override
    public RecurringFunction.Configuration setIsEnabled(String recurringFunctionId, boolean isEnabled) {
        return manager.setIsEnabled(recurringFunctionId, isEnabled);
    }

    @Override
    public RecurringFunction.Configuration setUseMock(String recurringFunctionId, boolean useMock) {
        return manager.setUseMock(recurringFunctionId, useMock);
    }

    @Override
    public RecurringFunction.Configuration setMockDuration(String recurringFunctionId, int mockDuration) {
        return manager.setMockDuration(recurringFunctionId, mockDuration);
    }

    @Override
    public void ensureRecurringFunctionExists(String functionId, String name) {
        manager.ensureRecurringFunctionExists(functionId, name);
    }


    // Action Methods

    @Override
    public RecurringFunction.Status recordRecurringFunctionStart(String recurringFunctionId, String runningMachineName, boolean requiresStoppedStatusToStart) {
        return manager.recordRecurringFunctionStart(recurringFunctionId, runningMachineName, requiresStoppedStatusToStart);
    }

    @Override
    public RecurringFunction.Status recordRecurringFunctionStop(String recurringFunctionId, RecurringFunction.ECompletionStatus completionStatus, String errorMessage) {
        return manager.recordRecurringFunctionStop(recurringFunctionId, completionStatus, errorMessage);
    }

}
