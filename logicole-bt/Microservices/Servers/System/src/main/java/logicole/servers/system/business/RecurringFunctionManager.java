package logicole.servers.system.business;

import logicole.common.datamodels.reccurringfunctions.RecurringFunction;
import logicole.common.general.exception.ApplicationException;
import logicole.common.servers.business.BaseManager;
import logicole.servers.system.dao.RecurringFunctionDao;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.List;

@ApplicationScoped
public class RecurringFunctionManager extends BaseManager {

    @Inject
    private RecurringFunctionDao recurringFunctionDao;

    @PostConstruct
    public void postConstruct() {
        baseMongoDao = recurringFunctionDao;
    }

    public RecurringFunction getRecurringFunction(String recurringFunctionId) {
        return recurringFunctionDao.findById(recurringFunctionId);
    }

    public List<RecurringFunction> getAllRecurringFunctions() {
        return recurringFunctionDao.findAll();
    }


    // ****************************************************** //
    // Configuration Settings
    // ****************************************************** //

    public RecurringFunction.Configuration setFrequency(String recurringFunctionId, int frequency){
        return recurringFunctionDao.setFrequency(recurringFunctionId, frequency);
    }

    public RecurringFunction.Configuration setTimeout(String recurringFunctionId, int timeout){
        return recurringFunctionDao.setTimeout(recurringFunctionId, timeout);
    }

    public RecurringFunction.Configuration setIsEnabled(String recurringFunctionId, boolean isEnabled){
        return recurringFunctionDao.setIsEnabled(recurringFunctionId, isEnabled);
    }

    public RecurringFunction.Configuration setUseMock(String recurringFunctionId, boolean useMock){
        return recurringFunctionDao.setUseMock(recurringFunctionId, useMock);
    }

    public RecurringFunction.Configuration setMockDuration(String recurringFunctionId, int mockDuration){
        return recurringFunctionDao.setMockDuration(recurringFunctionId, mockDuration);
    }




    public RecurringFunction.Status recordRecurringFunctionStart(String id, String localMachineName, boolean requiresStoppedStatusToStart) {
        RecurringFunction recurringFunction = getRecurringFunction(id);
        logger.info("Start - recordRecurringFunctionStart " + recurringFunction.name);

        RecurringFunction result = recurringFunctionDao.transitionToStartedState(id, localMachineName, requiresStoppedStatusToStart);
        if (result == null){
            throw new ApplicationException(String.format("Recurring Function %s could not be transitioned to the Started state", recurringFunction.name));
        }

        logger.info("Compl - recordRecurringFunctionStart " + recurringFunction.name + " with status: " + result.status.toString());
        return result.status;
    }

    public RecurringFunction.Status recordRecurringFunctionStop(String recurringFunctionId, RecurringFunction.ECompletionStatus completionStatus, String errorMessage) {
        RecurringFunction recurringFunction = getRecurringFunction(recurringFunctionId);
        logger.info("Start - recordRecurringFunctionStop " + recurringFunction.name);

        RecurringFunction result = recurringFunctionDao.transitionToStoppedState(recurringFunctionId, completionStatus, errorMessage);
        if (result == null){
            throw new ApplicationException(String.format("Recurring Function %s could not be transitioned to the Stopped state", recurringFunction.name));
        }
        logger.info("Compl - recordRecurringFunctionStop " + recurringFunction.name + " with status: " + result.status.toString());

        return result.status;
    }

    public void ensureRecurringFunctionExists(String functionId, String name) {
        RecurringFunction recurringFunction = getRecurringFunction(functionId);
        if (recurringFunction == null){
            RecurringFunction newRecurringFunction = new RecurringFunction();
            newRecurringFunction.setId(functionId);
            newRecurringFunction.name = name;
            newRecurringFunction.configuration = RecurringFunction.Configuration.createDefaultConfiguration();
            newRecurringFunction.status = RecurringFunction.Status.createDefaultStatus();
            recurringFunctionDao.insert(newRecurringFunction, false);
        }
    }
}
