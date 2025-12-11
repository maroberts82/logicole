package logicole.gateway.services.system.recurringfunctions;

import logicole.apis.system.IRecurringFunctionMicroserviceApi;
import logicole.common.datamodels.reccurringfunctions.ERecurringFunctionState;
import logicole.common.datamodels.reccurringfunctions.RecurringFunction;
import logicole.common.datamodels.reccurringfunctions.RecurringFunction.ERecurringFunctionAttemptResult;
import logicole.common.general.util.DateUtil;
import logicole.common.general.util.SystemUtil;
import logicole.gateway.common.BaseGatewayService;
import logicole.gateway.services.assemblage.AuthoritativeAssemblageSyncService;
import logicole.gateway.services.dmlss.DmlssService;
import logicole.gateway.services.dmlss.EDmlssFunctionDefinition;

import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;
import javax.annotation.Resource;
import javax.enterprise.concurrent.ManagedExecutorService;
import javax.enterprise.concurrent.ManagedScheduledExecutorService;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.Date;
import java.util.List;
import java.util.concurrent.CancellationException;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

import static logicole.common.datamodels.reccurringfunctions.RecurringFunction.ECompletionStatus.ManuallyStopped;
import static logicole.common.datamodels.reccurringfunctions.RecurringFunction.ECompletionStatus.Successfull;
import static logicole.common.datamodels.reccurringfunctions.RecurringFunction.ECompletionStatus.Timeout;

@ApplicationScoped
public class RecurringFunctionService extends BaseGatewayService<IRecurringFunctionMicroserviceApi> {

    @Resource
    private ManagedScheduledExecutorService scheduledExecutorService;

    @Resource
    private ManagedExecutorService managedExecutorService;

    @Inject
    private SystemUtil systemUtil;

    @Inject
    private DateUtil dateUtil;

    @Inject
    private DmlssService dmlssService;

    @Inject
    private AuthoritativeAssemblageSyncService authoritativeAssemblageSyncService;

    public RecurringFunctionService() {
        super("Recurring Function Service");
    }

    @PostConstruct
    public void postConstruct() {
        logger.debug("************************************************");
        logger.debug("**** RecurringFunctionService.postConstruct ****");
        logger.debug("************************************************");

        ERecurringFunctionDefinition.SYSTEM_SCHEDULER_MASTER.recurrence.runnable = this::executeSystemScheduleMaster;
        ERecurringFunctionDefinition.CRITICAL_ITEM_INVENTORY_PULL.recurrence.runnable = this::executeCriticalItemInventoryPull;
        ERecurringFunctionDefinition.EQUIPMENT_RECORD_PULL.recurrence.runnable = this::executeEquipmentRecordPull;
        ERecurringFunctionDefinition.EHR_CUSTOMER_PULL.recurrence.runnable = this::executeEhrCustomerPull;
        ERecurringFunctionDefinition.NER_CUSTODIAN_PULL.recurrence.runnable = this::executeNerCustodianPull;
        ERecurringFunctionDefinition.AUTHORITATIVE_ASSEMBLAGE_SYNC.recurrence.runnable = this::executeAuthoritativeAssemblageSync;

        for (ERecurringFunctionDefinition functionDefinition : ERecurringFunctionDefinition.values()) {
            microservice.ensureRecurringFunctionExists(functionDefinition.id, functionDefinition.name);
        }

        for (EDmlssFunctionDefinition dmlssFunctionDefinition : EDmlssFunctionDefinition.values()) {
            dmlssService.ensureDmlssFunctionExists(dmlssFunctionDefinition.id, dmlssFunctionDefinition.displayText);
        }
    }

    private void noOp() {
    }

    @PreDestroy
    public void preDestroy() {
        logger.debug("************************************************");
        logger.debug("*****  Shutting down all scheduled futures *****");
        try {
            ERecurringFunctionDefinition.stopAllFutures();
        } catch (Exception e) {
            logger.error("Error caught when trying to stop all futures", e);
        }

        logger.debug("************************************************");
    }

    @Override
    protected void onInitialized() {
        ensureRecurrenceHealth();
    }

    // ******************************************************************************** //
    // GET operations
    // ******************************************************************************** //

    public List<RecurringFunction> getAllRecurringFunctions() {
        List<RecurringFunction> recurringFunctions = microservice.getAllRecurringFunctions();
        for (RecurringFunction recurringFunction : recurringFunctions) {
            addLocalStatus(recurringFunction);
        }
        return recurringFunctions;
    }

    public RecurringFunction getRecurringFunction(String recurringFunctionId) {
        RecurringFunction recurringFunction = microservice.getRecurringFunction(recurringFunctionId);
        addLocalStatus(recurringFunction);
        return recurringFunction;
    }

    private void addLocalStatus(RecurringFunction recurringFunction) {
        RecurringFunction.Recurrence recurrence = new RecurringFunction.Recurrence();

        ERecurringFunctionDefinition definition = ERecurringFunctionDefinition.getById(recurringFunction.getId());
        recurrence.serverName = systemUtil.getLocalMachineName();
        recurrence.frequency = definition.recurrence.frequency;
        recurrence.isRunning = definition.recurrence.isScheduled();
        recurrence.lastRunAttempt = definition.recurrence.lastRunAttempt;
        recurrence.lastRunAttemptResult = definition.recurrence.lastAttemptResult;
        recurrence.remainingDelay = definition.recurrence.getRemainingDelay();

        recurringFunction.recurrence = recurrence;
    }

    // ****************************************************** //
    // Configuration Settings
    // ****************************************************** //

    public RecurringFunction.Configuration setFrequency(String recurringFunctionId, int frequency) {
        RecurringFunction.Configuration newConfiguration = microservice.setFrequency(recurringFunctionId, frequency);
        ERecurringFunctionDefinition recurringFunctionDefinition = ERecurringFunctionDefinition.getById(recurringFunctionId);

        if (recurringFunctionDefinition.recurrence.isScheduled()) {
            startRecurrence(recurringFunctionId, newConfiguration);
        }

        return newConfiguration;
    }

    public RecurringFunction.Configuration setTimeout(String recurringFunctionId, int timeout) {
        return microservice.setTimeout(recurringFunctionId, timeout);
    }

    public RecurringFunction.Configuration setIsEnabled(String recurringFunctionId, boolean isEnabled) {
        return microservice.setIsEnabled(recurringFunctionId, isEnabled);
    }

    public RecurringFunction.Configuration setUseMock(String recurringFunctionId, boolean useMock) {
        return microservice.setUseMock(recurringFunctionId, useMock);
    }

    public RecurringFunction.Configuration setMockDuration(String recurringFunctionId, int mockDuration) {
        return microservice.setMockDuration(recurringFunctionId, mockDuration);
    }


    // ******************************************************************************** //
    // RECURRENCE STOP / START
    // ******************************************************************************** //

    public void startRecurrence(String recurringFunctionId, RecurringFunction.Configuration recurringFunctionConfiguration) {
        ERecurringFunctionDefinition recurringFunctionDefinition = ERecurringFunctionDefinition.getById(recurringFunctionId);
        logger.debug("Start - RecurringFunctionService.startRecurrence - " + recurringFunctionDefinition.name);

        RecurringFunction.Configuration configuration = recurringFunctionConfiguration;
        if (configuration == null) {
            RecurringFunction recurringFunction = microservice.getRecurringFunction(recurringFunctionDefinition.id);
            configuration = recurringFunction.configuration;
        }

        long initialDelay = 0;
        Date lastRunAttempt = recurringFunctionDefinition.recurrence.lastRunAttempt;

        if (lastRunAttempt == null) {
            initialDelay = 0;
        } else {
            long secondsSinceLastRun = dateUtil.getSecondsSince(lastRunAttempt);
            initialDelay = configuration.frequency - secondsSinceLastRun;
        }

        ScheduledFuture<?> scheduledFuture = scheduledExecutorService.scheduleAtFixedRate(() -> executeRecurringFunction(recurringFunctionDefinition.id, true), initialDelay, configuration.frequency, TimeUnit.SECONDS);
        recurringFunctionDefinition.setScheduledFuture(scheduledFuture, configuration.frequency);

        logger.debug("End   - RecurringFunctionService.startRecurrence - " + recurringFunctionDefinition.name);
    }

    public void stopRecurrence(String recurringFunctionId) {
        ERecurringFunctionDefinition recurringFunctionDefinition = ERecurringFunctionDefinition.getById(recurringFunctionId);
        recurringFunctionDefinition.recurrence.stop();
    }

    // ******************************************************************************** //
    // EXECUTION
    // ******************************************************************************** //

    public void executeRecurringFunction(String recurringFunctionId, boolean isStartedByScheduler) {
        ERecurringFunctionDefinition recurringFunctionDefinition = ERecurringFunctionDefinition.getById(recurringFunctionId);
        logger.debug("Start - RecurringFunctionService.executeRecurringFunction - " + recurringFunctionDefinition.name);
        RecurringFunction recurringFunction = microservice.getRecurringFunction(recurringFunctionId);

        if (recurringFunction.status.state == ERecurringFunctionState.Started) {
            recurringFunctionDefinition.recurrence.lastAttemptResult = ERecurringFunctionAttemptResult.AlreadyRunning;
            return;
        }

        if (isStartedByScheduler) {
            if (recurringFunctionDefinition.recurrence.frequency != recurringFunction.configuration.frequency) {
                startRecurrence(recurringFunctionId, recurringFunction.configuration);
                return;
            }

            if (recurringFunction.configuration.isEnabled == false) {
                recurringFunctionDefinition.recurrence.lastAttemptResult = ERecurringFunctionAttemptResult.FunctionIsDisabled;
                return;
            }

            if (dateUtil.getSecondsSince(recurringFunction.status.lastStartTime) < recurringFunction.configuration.frequency) {
                recurringFunctionDefinition.recurrence.lastAttemptResult = ERecurringFunctionAttemptResult.NotTimeYet;
                return;
            }
        }

        recurringFunctionDefinition.recurrence.lastRunAttempt = new Date();
        recurringFunctionDefinition.recurrence.lastAttemptResult = ERecurringFunctionAttemptResult.Started;

        CompletableFuture<RecurringFunction> recurringFunctionCompletableFuture = CompletableFuture.supplyAsync(() -> recordRecurringFunctionStart(recurringFunction), managedExecutorService)
                .thenApplyAsync(this::runRecurringFunctionMethod, managedExecutorService)
                .orTimeout(recurringFunction.configuration.timeout, TimeUnit.SECONDS);
        try {
            recurringFunctionCompletableFuture.get();
            recordRecurringFunctionStop(recurringFunction, Successfull, null);
        } catch (CancellationException | ExecutionException | InterruptedException e) {
            logger.error(e);
            logger.debug("RecurringFunctionService - InterruptedException: " + e.getMessage());

            Throwable cause = e.getCause();

            if (cause == null) {
                recordRecurringFunctionStop(recurringFunction, RecurringFunction.ECompletionStatus.Error, e.getMessage());
            } else {
                if (cause instanceof TimeoutException) {
                    recordRecurringFunctionStop(recurringFunction, Timeout, cause.getMessage());
                } else {
                    recordRecurringFunctionStop(recurringFunction, RecurringFunction.ECompletionStatus.Error, cause.getMessage());
                }
            }
        }
        logger.debug("End   - RecurringFunctionService.executeRecurringFunction - " + recurringFunctionDefinition.name);
    }

    private RecurringFunction recordRecurringFunctionStart(RecurringFunction recurringFunction) {
        ERecurringFunctionDefinition recurringFunctionDefinition = ERecurringFunctionDefinition.getById(recurringFunction.getId());
        logger.debug("Start - RecurringFunctionService.recordRecurringFunctionStart - " + recurringFunction.name);

        recurringFunction.status = microservice.recordRecurringFunctionStart(recurringFunction.getId(), systemUtil.getLocalMachineName(), recurringFunctionDefinition.requiresStoppedStatusToStart);

        logger.debug("End - RecurringFunctionService.recordRecurringFunctionStart- " + recurringFunction.name);
        return recurringFunction;
    }

    private RecurringFunction recordRecurringFunctionStop(RecurringFunction recurringFunction, RecurringFunction.ECompletionStatus completionStatus, String errorMessage) {
        ERecurringFunctionDefinition recurringFunctionDefinition = ERecurringFunctionDefinition.getById(recurringFunction.getId());
        logger.debug("Start - RecurringFunctionService.recordRecurringFunctionStop - " + recurringFunction.name + " status: " + completionStatus.toString());
        microservice.recordRecurringFunctionStop(recurringFunction.getId(), completionStatus, errorMessage);
        logger.debug("End - RecurringFunctionService.recordRecurringFunctionStop - " + recurringFunction.name + " status: " + completionStatus.toString());
        return recurringFunction;
    }

    private RecurringFunction runRecurringFunctionMethod(RecurringFunction recurringFunction) {
        logger.debug("Start - RecurringFunctionService.runRecurringFunctionMethod - " + recurringFunction.name);

        if (recurringFunction.configuration.useMock) {
            systemUtil.sleep(recurringFunction.configuration.mockDuration * 1000);
        } else {
            ERecurringFunctionDefinition.getById(recurringFunction.getId()).executeNow();
        }

        logger.debug("End   - RecurringFunctionService.runRecurringFunctionMethod - " + recurringFunction.name);
        return recurringFunction;
    }

    // ******************************************************************************** //
    // RECURRENCE HEALTH
    // ******************************************************************************** //

    public void ensureRecurrenceHealth() {
        ERecurringFunctionDefinition.SYSTEM_SCHEDULER_MASTER.executeNow();
    }

    private void ensureRecurringFunctionIsHealthy(RecurringFunction recurringFunction) {
        logger.debug("Start - RecurringFunctionService.ensureRecurringFunctionIsHealthy - " + recurringFunction.name);
        String recurringFunctionId = recurringFunction.getId();
        RecurringFunction.Status status = recurringFunction.status;
        RecurringFunction.Configuration configuration = recurringFunction.configuration;

        ERecurringFunctionDefinition recurringFunctionDefinition = ERecurringFunctionDefinition.getById(recurringFunctionId);
        ERecurringFunctionDefinition.Recurrence scheduledRecurrence = recurringFunctionDefinition.recurrence;

        switch (status.state) {
            case Started:
                if (status.lastStartTime == null || dateUtil.getSecondsSince(status.lastStartTime) > configuration.timeout) {
                    recordRecurringFunctionStop(recurringFunction, ManuallyStopped, null);
                    if (configuration.isEnabled) {
                        executeRecurringFunction(recurringFunctionId, false);
                    }
                }
                break;
            case Stopped:
                if (configuration.isEnabled == true) {
                    if (status.lastStartTime == null || dateUtil.getSecondsSince(status.lastStartTime) > configuration.frequency) {
                        executeRecurringFunction(recurringFunctionId, false);
                    }
                }
                break;
        }


        if (scheduledRecurrence.lastRunAttempt == null
                || dateUtil.getSecondsSince(scheduledRecurrence.lastRunAttempt) > configuration.frequency
                || scheduledRecurrence.isScheduled() == false) {
            startRecurrence(recurringFunctionId, configuration);
        }

        logger.debug("End   - RecurringFunctionService.ensureRecurringFunctionIsHealthy - " + recurringFunction.name);
    }

    // ******************************************************************************** //
    // Below are the entry methods for specific recurring functions
    // ******************************************************************************** //

    private void executeSystemScheduleMaster() {
        List<RecurringFunction> recurringFunctions = microservice.getAllRecurringFunctions();

        for (RecurringFunction recurringFunction : recurringFunctions) {
            ensureRecurringFunctionIsHealthy(recurringFunction);
        }
    }

    private void executeCriticalItemInventoryPull() {
        RecurringFunction recurringFunction = microservice.getRecurringFunction(ERecurringFunctionDefinition.CRITICAL_ITEM_INVENTORY_PULL.id);
        dmlssService.executeDmlssFunction(recurringFunction);
    }

    private void executeEquipmentRecordPull() {
        RecurringFunction recurringFunction = microservice.getRecurringFunction(ERecurringFunctionDefinition.EQUIPMENT_RECORD_PULL.id);
        dmlssService.executeDmlssFunction(recurringFunction);
    }

    private void executeEhrCustomerPull() {
        RecurringFunction recurringFunction = microservice.getRecurringFunction(ERecurringFunctionDefinition.EHR_CUSTOMER_PULL.id);
        dmlssService.executeDmlssFunction(recurringFunction);
    }

    private void executeNerCustodianPull() {
        RecurringFunction recurringFunction = microservice.getRecurringFunction(ERecurringFunctionDefinition.NER_CUSTODIAN_PULL.id);
        dmlssService.executeDmlssFunction(recurringFunction);
    }

    private void executeAuthoritativeAssemblageSync() {
        authoritativeAssemblageSyncService.syncAuthoritativeAssemblages();
    }
}
