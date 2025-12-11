package logicole.servers.abi.business.delta;

import logicole.common.servers.business.BaseManager;
import logicole.servers.abi.business.staging.AbiTaskHistoryManager;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

@ApplicationScoped
public class DeltaRequestTaskHistoryManager extends BaseManager {
    @Inject
    private AbiTaskHistoryManager abiTaskHistoryManager;

    public void logAutoMoveToStagingEvent(String requestId, String message) {
        this.logger.info(message);
        abiTaskHistoryManager.info("MoveDeltaToStaging", requestId, message);
    }

    public void logAutoMoveToStagingError(String requestId, String message, Exception ex) {
        this.logger.error(message);
        abiTaskHistoryManager.error("MoveDeltaToStaging", requestId, message, ex);
    }

    public void logSendMessageEvent(String requestId, String message) {
        this.logger.info(message);
        abiTaskHistoryManager.info("SendMoveDeltaToStagingMessage", requestId, message);
    }
}
