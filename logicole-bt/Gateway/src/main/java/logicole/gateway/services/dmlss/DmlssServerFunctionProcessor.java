package logicole.gateway.services.dmlss;

import logicole.common.datamodels.dmlss.DmlssTransaction;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.logging.ILogger;
import logicole.common.general.util.JSONUtil;
import logicole.common.general.util.string.StringUtil;

import javax.annotation.Resource;
import javax.enterprise.concurrent.ManagedExecutorService;
import javax.inject.Inject;
import java.io.IOException;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

public abstract class DmlssServerFunctionProcessor {
    @Inject
    protected DmlssService dmlssService;
    @Inject
    private ILogger logger;
    @Inject
    private JSONUtil jsonUtil;

    @Resource
    private ManagedExecutorService managedExecutorService;

    public abstract DmlssServerFunctionRequest executeSpecificFunctionality(DmlssServerFunctionRequest dmlssServerFunctionRequest);

    public void executeServerRequests(List<? extends DmlssServerFunctionRequest> dmlssServerFunctionRequests){
        dmlssServerFunctionRequests.forEach(this::executeServerRequest);
    }

    private void executeServerRequest(DmlssServerFunctionRequest dmlssServerFunctionRequest) {
        CompletableFuture<DmlssServerFunctionRequest> dmlssServerFunctionRequestCompletableFuture = CompletableFuture
                .completedFuture(dmlssServerFunctionRequest)
                .thenApplyAsync(this::recordDmlssServerFunctionStart, managedExecutorService)
                .thenApplyAsync(this::applyDmlssServerFunctionMethod, managedExecutorService)
                .handleAsync(this::recordDmlssServerFunctionEnd, managedExecutorService)
                .orTimeout(dmlssServerFunctionRequest.dmlssFunctionRequest.recurringFunction.configuration.timeout, TimeUnit.SECONDS)
                .whenComplete((result, throwable) -> {
                    if (throwable != null && throwable instanceof Exception) {
                        Exception exception = (Exception) throwable;
                        dmlssServerFunctionRequest.serverTransaction.status = DmlssTransaction.EStatus.Failed;
                        dmlssServerFunctionRequest.serverTransaction.errorMessage = StringUtil.getExceptionText(exception, false);
                        dmlssServerFunctionRequest.serverTransaction.errorMessageWithStack = StringUtil.getExceptionText(exception, true);
                        dmlssService.recordDmlssServerFunctionCompletion(dmlssServerFunctionRequest.serverTransaction);
                    }
                });

        dmlssServerFunctionRequest.dmlssFunctionRequest.futures.add(dmlssServerFunctionRequestCompletableFuture);
    }

    private DmlssServerFunctionRequest recordDmlssServerFunctionStart(DmlssServerFunctionRequest dmlssServerFunctionRequest) {
        dmlssServerFunctionRequest.serverTransaction = dmlssService.initiateDmlssServerFunction(dmlssServerFunctionRequest.dmlssFunctionRequest.transaction.getRef(), dmlssServerFunctionRequest.dmlssServerRef.id);
        try {
            logger.info("Dmlss server Transaction started - " + jsonUtil.serialize(dmlssServerFunctionRequest.serverTransaction));
        } catch (IOException ignore) {
        }
        return dmlssServerFunctionRequest;
    }

    private DmlssServerFunctionRequest applyDmlssServerFunctionMethod(DmlssServerFunctionRequest dmlssServerFunctionRequest) {
        if (dmlssServerFunctionRequest.serverTransaction.status == DmlssTransaction.EStatus.NotAllowed) {
            return dmlssServerFunctionRequest;
        }

        try {
            executeSpecificFunctionality(dmlssServerFunctionRequest);
        } catch (Exception e) {
            dmlssServerFunctionRequest.serverTransaction.status = DmlssTransaction.EStatus.Failed;
            dmlssServerFunctionRequest.serverTransaction.errorMessage = StringUtil.getExceptionText(e, false);
            dmlssServerFunctionRequest.serverTransaction.errorMessageWithStack = StringUtil.getExceptionText(e, true);
            throw new DmlssServerFunctionException(dmlssServerFunctionRequest, e);
        }
        return dmlssServerFunctionRequest;
    }

    private DmlssServerFunctionRequest recordDmlssServerFunctionEnd(DmlssServerFunctionRequest dmlssServerFunctionRequest, Throwable throwable) {
        if (throwable != null) {
            Throwable exception = throwable.getCause();
            if (exception instanceof DmlssServerFunctionException) {
                DmlssServerFunctionException dmlssServerFunctionException = (DmlssServerFunctionException) exception;
                dmlssServerFunctionRequest = dmlssServerFunctionException.dmlssServerFunctionRequest;
                dmlssServerFunctionRequest.serverTransaction.status = DmlssTransaction.EStatus.Failed;
                dmlssServerFunctionRequest.serverTransaction.errorMessage = StringUtil.getExceptionText(dmlssServerFunctionException, false);
                dmlssServerFunctionRequest.serverTransaction.errorMessageWithStack = StringUtil.getExceptionText(dmlssServerFunctionException, true);
            } else {
                throw new ApplicationException("Unexpected error in DmlssServerFunction", throwable);
            }
        } else {
            dmlssServerFunctionRequest.serverTransaction.status = DmlssTransaction.EStatus.Succeeded;
        }

        dmlssServerFunctionRequest.serverTransaction = dmlssService.recordDmlssServerFunctionCompletion(dmlssServerFunctionRequest.serverTransaction);
        try {
            logger.info("Dmlss server Transaction ended - " + jsonUtil.serialize(dmlssServerFunctionRequest.serverTransaction));
        } catch (IOException ignore) {
            logger.info("Dmlss server Transaction ended but the transaction didn't deserialize");
        }

        return dmlssServerFunctionRequest;
    }




}
