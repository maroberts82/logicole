package logicole.common.servers.history;

import logicole.common.cache.EndpointCache;
import logicole.common.datamodels.CurrentUserBT;
import logicole.common.datamodels.general.EThreadType;
import logicole.common.datamodels.history.ApplicationHistory;
import logicole.common.datamodels.history.EErrorType;
import logicole.common.datamodels.user.Endpoint;
import logicole.common.general.constants.ExceptionConstants;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.logging.ILogger;
import logicole.common.general.util.IntrospectionUtil;
import logicole.common.general.util.JSONUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.CorrelationManager;
import logicole.common.servers.business.RequestData;
import logicole.common.servers.rest.MicroserviceRequestUtil;

import javax.enterprise.context.ApplicationScoped;
import javax.enterprise.context.ContextNotActiveException;
import javax.inject.Inject;
import javax.interceptor.InvocationContext;
import javax.servlet.http.HttpServletResponse;
import javax.ws.rs.client.ResponseProcessingException;
import java.lang.reflect.Method;
import java.util.Date;

@ApplicationScoped
public class BusinessMethodExecutioner {

    @Inject
    protected ILogger logger;
    @Inject
    private CorrelationManager correlationManager;
    @Inject
    private EndpointCache endpointCache;
    @Inject
    private JSONUtil jsonUtil;
    @Inject
    protected CurrentUserBT currentUserBt;
    @Inject
    private ApplicationHistoryLogger applicationHistoryLogger;
    @Inject
    private MicroserviceRequestUtil microserviceRequestUtil;
    @Inject
    private RequestData requestData;

    public enum ETier {
        Gateway,
        Microservice
    }

    public Object execute(ETier tier, InvocationContext ctx, IAccessChecker accessChecker, HttpServletResponse response) throws Exception {
        ApplicationHistory history = new ApplicationHistory();
        Object result = null;

        try {

            Method targetMethod = ctx.getMethod();
            String methodName = targetMethod.getName();
            history.application = IntrospectionUtil.getClassName(ctx.getTarget());
            history.actionName = String.format("%s.%s", history.application, methodName);
            history.threadType = EThreadType.determineThreadType();


            if (tier == ETier.Microservice) {
                try {
                    if (history.threadType.supportsContext) {
                        microserviceRequestUtil.processHeaderValues();
                        history.requestorName = requestData == null ? "" : requestData.getCurrentUserRef() == null ? "" : requestData.getCurrentUserRef().fullName;
                        history.requestorPkiDn = requestData == null ? "" : requestData.getCurrentUserRef() == null ? "" : requestData.getCurrentUserRef().pkiDn;
                        history.requestorId = requestData == null ? "" : requestData.getCurrentUserRef() == null ? "" : requestData.getCurrentUserRef().id;
                        history.correlationId = requestData == null ? "" : requestData.getCurrentUserRef() == null ? "" : requestData.getCurrentUserRef().correlationId;
                    }
                } catch (IllegalStateException e) {
                    // This may be called when we are not in a Servlet environment. Hence we are going to try... but not fail if unsuccessful
                    logger.debug("IllegalStateException", e);
                }
            } else {
                if (history.threadType.supportsContext) {
                    history.requestorName = currentUserBt == null ? "" : currentUserBt.getFullName();
                    history.requestorPkiDn = currentUserBt == null ? "" : currentUserBt.getCurrentUser() == null ? "" : currentUserBt.getCurrentUser().profile == null ? "" : currentUserBt.getCurrentUser().profile.pkiDn;
                    history.requestorId = currentUserBt == null ? "" : currentUserBt.getCurrentUser() == null ? "" : currentUserBt.getCurrentUser().profile == null ? "" : currentUserBt.getCurrentUser().profile.getId();
                } else {
                    history.requestorId = "None (async)";
                    history.requestorName = "None (async)";
                    history.requestorPkiDn = "None (async)";
                }
            }

            if (history.threadType.supportsContext && correlationManager != null) {
                try {
                    correlationManager.start(history.correlationId);
                    history.correlationId = correlationManager.getCurrentCorrelationId();
                    if (currentUserBt != null) currentUserBt.setCorrelationId(history.correlationId);
                    history.level = correlationManager.getLevel();
                } catch (ContextNotActiveException contextNotActiveException) {
                    correlationManager = null;
                }
            }

            Endpoint endpoint = endpointCache.getCachedEndpoint(history.actionName);

            if (endpoint != null && endpoint.saveParamtersInHistory) {
                Object[] params = ctx.getParameters();
                for (int i = 0; i < params.length; i++) {
                    Object param = params[i];
                    history.inputParameters.add(jsonUtil.serialize(param, "<Cannot log value>"));
                }
            }

            if ((history.level == 1) && (accessChecker != null)) {
                accessChecker.checkAccess(history);
            }

            history.startDate = new Date();
            history.actionType = ApplicationHistory.EActionType.Start;
            applicationHistoryLogger.saveHistory(history);

            result = ctx.proceed();

            history.endDate = new Date();
            history.duration = history.endDate.getTime() - history.startDate.getTime();
            if (endpoint != null && endpoint.saveResultInHistory) {
                history.result = result;
            }

        } catch (ResponseProcessingException responseProcessingException) {
            Throwable cause = responseProcessingException.getCause();

            if (cause instanceof ApplicationException){
                ApplicationException applicationException = (ApplicationException) cause;
                history.exceptionText = StringUtil.getExceptionText(applicationException, true);
                history.errorType = EErrorType.APPLICATION;
                history.actionType = ApplicationHistory.EActionType.Exception;
                applicationHistoryLogger.saveHistory(history);

                if ( response != null ) {
                    response.setHeader(ExceptionConstants.CUSTOM_ERROR_MSG_HEADER_KEY, applicationException.getMessage());
                    response.sendError(ExceptionConstants.APP_EXCEPTION, applicationException.getMessage());
                } else {
                    throw applicationException;
                }
            }else{
                throw responseProcessingException;
            }
        } catch (ApplicationException appEx) {
            history.exceptionText = StringUtil.getExceptionText(appEx, true);
            history.errorType = EErrorType.APPLICATION;
            history.actionType = ApplicationHistory.EActionType.Exception;
            applicationHistoryLogger.saveHistory(history);
            logger.debug(history.exceptionText);

            if (response != null) {
                response.setHeader(ExceptionConstants.CUSTOM_ERROR_MSG_HEADER_KEY, appEx.getMessage());
                response.sendError(ExceptionConstants.APP_EXCEPTION, appEx.getMessage());
            } else {
                throw appEx;
            }
        } catch (Exception ex) {
            history.exceptionText = StringUtil.getExceptionText(ex, true);
            history.errorType = EErrorType.SYSTEM;
            history.actionType = ApplicationHistory.EActionType.Exception;
            applicationHistoryLogger.saveHistory(history);
            if (response != null && tier == ETier.Microservice) {
                response.setHeader(ExceptionConstants.CUSTOM_ERROR_MSG_HEADER_KEY, ex.getMessage());
                response.sendError(ExceptionConstants.SYSTEM_EXCEPTION, ex.getMessage());
            } else {
                throw ex;
            }
        } finally {
            history.actionType = ApplicationHistory.EActionType.Stop;
            applicationHistoryLogger.saveHistory(history);

            if (history.threadType.supportsContext && correlationManager != null) {
                correlationManager.end();
            }
        }

        return result;
    }

    private String addDelimiter(String msg) {
        return ExceptionConstants.ERROR_MSG_DELIMITER + msg + ExceptionConstants.ERROR_MSG_DELIMITER;
    }

    private String removeResponseHeaderBrackets(String headerValue) {
        String filteredValue = headerValue.replace("[", "");
        filteredValue = filteredValue.replace("]", "");
        return filteredValue;
    }

}
