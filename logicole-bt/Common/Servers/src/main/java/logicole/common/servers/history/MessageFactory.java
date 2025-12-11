package logicole.common.servers.history;

import logicole.common.cache.EndpointCache;
import logicole.common.general.logging.ILogger;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.interceptor.InvocationContext;

@ApplicationScoped
public class MessageFactory {

    @Inject
    private EndpointCache endpointCache;
    @Inject
    private ILogger logger;
    @Inject
    private MessageParser messageParser;

    /*
    Retrieves the user message off the endpoint / method and builds the user message.
     */
    public String getUserMessage(String classMethodName, boolean findInCache, InvocationContext ctx) {
        String message = "";
        try {
            String userMessage;
            if (findInCache) {
                userMessage = endpointCache.getCachedValue(classMethodName);
            } else {
                userMessage = classMethodName;
            }

            Object[] parameters = ctx.getParameters();
            message = messageParser.build(userMessage, parameters);

        } catch (Exception ignoreException) {
            // log the string format message but ignore
            String msg = String.format("Endpoint %s was not found in the cache", classMethodName);
            logger.warn(msg);
        }
        return message;
    }

}
