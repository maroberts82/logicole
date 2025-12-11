package logicole.servers.system.dao;

import logicole.common.datamodels.reccurringfunctions.ERecurringFunctionState;
import logicole.common.datamodels.reccurringfunctions.RecurringFunction;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.UpdateOperations;
import org.bson.types.ObjectId;

import javax.enterprise.context.Dependent;
import java.util.Date;

@Dependent
public class RecurringFunctionDao extends BaseSystemDao<RecurringFunction> {
    private class Fields{
        public final static String Id = "_id";
        public final static String Configuration_Frequency = "configuration.frequency";
        public final static String Configuration_Timeout = "configuration.timeout";
        public final static String Configuration_IsEnabled = "configuration.isEnabled";
        public final static String Configuration_UseMock = "configuration.useMock";
        public final static String Configuration_MockDuration = "configuration.mockDuration";

        public final static String Status_State = "status.state";
        public final static String Status_RunningMachineName = "status.runningMachineName";
        public final static String Status_LastStartTime = "status.lastStartTime";
        public final static String Status_LastStopTime = "status.lastStopTime";
        public final static String Status_LastCompletionStatus = "status.lastCompletionStatus";
        public final static String Status_ErrorMessage = "status.errorMessage";
    }

    private static final String COLLECTION_NAME = "RecurringFunction";

    public RecurringFunctionDao() {
        super(RecurringFunction.class, COLLECTION_NAME);
    }

    // ****************************************************** //
    // Configuration Settings
    // ****************************************************** //

    public RecurringFunction.Configuration setFrequency(String recurringFunctionId, int frequency) {
        return setConfigurationItem(recurringFunctionId, Fields.Configuration_Frequency, frequency);
    }

    public RecurringFunction.Configuration setTimeout(String recurringFunctionId, int timeout) {
        return setConfigurationItem(recurringFunctionId, Fields.Configuration_Timeout, timeout);
    }

    public RecurringFunction.Configuration setIsEnabled(String recurringFunctionId, boolean isEnabled){
        return setConfigurationItem(recurringFunctionId, Fields.Configuration_IsEnabled, isEnabled);
    }

    public RecurringFunction.Configuration setUseMock(String recurringFunctionId, boolean useMock){
        return setConfigurationItem(recurringFunctionId, Fields.Configuration_UseMock, useMock);
    }

    public RecurringFunction.Configuration setMockDuration(String recurringFunctionId, int mockDuration){
        return setConfigurationItem(recurringFunctionId, Fields.Configuration_MockDuration, mockDuration);
    }

    private RecurringFunction.Configuration setConfigurationItem(String recurringFunctionId, String fieldName, Object value) {
        Query<RecurringFunction> query = getQueryForId(recurringFunctionId);

        UpdateOperations updateOperations = getDatabaseOperation();
        updateOperations.set(fieldName, value);

        RecurringFunction recurringFunction = findOneAndUpdate(query, updateOperations);
        return recurringFunction.configuration;
    }

    public RecurringFunction transitionToStartedState(String recurringFunctionId, String runningMachineName, boolean requiresStoppedStatusToStart) {
        logger.info("Start RecurringFUnctionDao.transitionToStartedState - " + recurringFunctionId);
        Query<RecurringFunction> query = getQuery();
        query.field(Fields.Id).equal(new ObjectId(recurringFunctionId));

        if (requiresStoppedStatusToStart) {
            query.field(Fields.Status_State).equal(ERecurringFunctionState.Stopped.toString());
        }

        UpdateOperations updateOperations = getDatabaseOperation();
        updateOperations.set(Fields.Status_State, ERecurringFunctionState.Started.toString());
        updateOperations.set(Fields.Status_RunningMachineName, runningMachineName);
        updateOperations.set(Fields.Status_LastStartTime, new Date());

        RecurringFunction recurringFunction = findOneAndUpdate(query, updateOperations);

        logger.info("End   RecurringFUnctionDao.transitionToStartedState - " + recurringFunctionId);
        return recurringFunction;
    }

    public RecurringFunction transitionToStoppedState(String recurringFunctionId, RecurringFunction.ECompletionStatus completionStatus, String errorMessage) {
        logger.info("Start RecurringFUnctionDao.transitionToStoppedState - " + recurringFunctionId);
        Query<RecurringFunction> query = getQuery();
        query.field(Fields.Id).equal(new ObjectId(recurringFunctionId));

        if (completionStatus != RecurringFunction.ECompletionStatus.ManuallyStopped){
            query.field(Fields.Status_State).equal(ERecurringFunctionState.Started.toString());
        }

        UpdateOperations updateOperations = getDatabaseOperation();
        updateOperations.set(Fields.Status_State, ERecurringFunctionState.Stopped.toString());
        updateOperations.set(Fields.Status_ErrorMessage, errorMessage);
        updateOperations.set(Fields.Status_LastCompletionStatus, completionStatus.toString());
        updateOperations.set(Fields.Status_LastStopTime, new Date());

        RecurringFunction recurringFunction = findOneAndUpdate(query, updateOperations);

        logger.info("End   RecurringFUnctionDao.transitionToStoppedState - " + recurringFunctionId);
        return recurringFunction;
    }


}
