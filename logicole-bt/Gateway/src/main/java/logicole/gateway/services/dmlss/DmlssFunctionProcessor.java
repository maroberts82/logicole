package logicole.gateway.services.dmlss;

import logicole.common.datamodels.dmlss.DmlssTransaction;
import logicole.common.datamodels.reccurringfunctions.RecurringFunction;
import logicole.common.general.logging.ILogger;
import logicole.common.general.util.string.StringUtil;

import javax.annotation.Resource;
import javax.enterprise.concurrent.ManagedExecutorService;
import javax.inject.Inject;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;

public abstract class DmlssFunctionProcessor {
    @Inject
    protected DmlssService dmlssService;
    @Inject
    private ILogger logger;
    @Resource
    private ManagedExecutorService managedExecutorService;

    public abstract DmlssFunctionRequest createRequest(RecurringFunction recurringFunction);

    public abstract DmlssFunctionRequest executeSpecificFunctionality(DmlssFunctionRequest dmlssFunctionRequest);

    public void execute(RecurringFunction recurringFunction) {
        CompletableFuture<DmlssFunctionRequest> dmlssFunctionRequestCompletableFuture = CompletableFuture
                .supplyAsync(() -> createRequest(recurringFunction))
                .thenApplyAsync(this::recordDmlssFunctionStart, managedExecutorService)
                .thenApplyAsync(this::applyDmlssFunctionMethod, managedExecutorService)
                .handleAsync(this::recordDmlssFunctionEnd, managedExecutorService);

        try {
            dmlssFunctionRequestCompletableFuture.get();
        } catch (InterruptedException | ExecutionException e) {
            throw new RuntimeException(e);
        }
    }

    private DmlssFunctionRequest recordDmlssFunctionStart(DmlssFunctionRequest dmlssFunctionRequest) {
        dmlssFunctionRequest.transaction = dmlssService.initiateDmlssFunction(dmlssFunctionRequest.recurringFunction.getId());
        return dmlssFunctionRequest;
    }

    private DmlssFunctionRequest applyDmlssFunctionMethod(DmlssFunctionRequest dmlssFunctionRequest) {
        if (dmlssFunctionRequest.transaction.status == DmlssTransaction.EStatus.NotAllowed) {
            logger.debug("Dmlss Transaction not allowed - " + dmlssFunctionRequest.dmlssFunctionDefinition.name());
            return dmlssFunctionRequest;
        }

        try {
            executeSpecificFunctionality(dmlssFunctionRequest);
            CompletableFuture<Void> allFutures = CompletableFuture.allOf(dmlssFunctionRequest.futures.toArray(new CompletableFuture[dmlssFunctionRequest.futures.size()]));
            allFutures.get(dmlssFunctionRequest.recurringFunction.configuration.timeout, TimeUnit.SECONDS);
        } catch (Exception e) {
            dmlssFunctionRequest.transaction.status = DmlssTransaction.EStatus.Failed;
            dmlssFunctionRequest.transaction.errorMessage = StringUtil.getExceptionText(e, false);
            dmlssFunctionRequest.transaction.errorMessageWithStack = StringUtil.getExceptionText(e, true);
            throw new DmlssFunctionException(dmlssFunctionRequest, e);
        }

        return dmlssFunctionRequest;
    }

    private DmlssFunctionRequest recordDmlssFunctionEnd(DmlssFunctionRequest dmlssFunctionRequest, Throwable throwable) {
        Throwable exception = null;
        if (throwable == null) {
            for (CompletableFuture<DmlssServerFunctionRequest> future : dmlssFunctionRequest.futures) {
                DmlssServerFunctionRequest dmlssServerFunctionRequest = future.join();
                dmlssFunctionRequest.transaction.dmlssServerTransactions.add(dmlssServerFunctionRequest.serverTransaction.getRef());
            }

            if (dmlssFunctionRequest.transaction.status == DmlssTransaction.EStatus.Initiated) {
                dmlssFunctionRequest.transaction.status = DmlssTransaction.EStatus.Succeeded;
            }
        } else {
            exception = throwable.getCause();
            if (exception instanceof DmlssFunctionException) {
                DmlssFunctionException dmlssFunctionException = (DmlssFunctionException) exception;
                dmlssFunctionRequest = dmlssFunctionException.dmlssFunctionRequest;
                dmlssFunctionRequest.transaction.status = DmlssTransaction.EStatus.Failed;
                dmlssFunctionRequest.transaction.errorMessage = StringUtil.getExceptionText(dmlssFunctionException, false);
                dmlssFunctionRequest.transaction.errorMessageWithStack = StringUtil.getExceptionText(dmlssFunctionException, true);
            }
        }

        dmlssFunctionRequest.transaction = dmlssService.recordDmlssFunctionCompletion(dmlssFunctionRequest.transaction);

        if (exception != null) {
            throw new RuntimeException(exception);
        }
        return null;
    }
}
