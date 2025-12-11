package logicole.common.servers.history;

import com.fasterxml.jackson.core.JsonProcessingException;
import logicole.common.datamodels.history.ApplicationHistory;
import logicole.common.general.logging.BusinessTierLog;
import logicole.common.general.logging.ILogger;
import logicole.common.general.util.JSONUtil;

import java.io.IOException;
import java.util.Date;
import javax.enterprise.context.Dependent;
import javax.inject.Inject;


@Dependent
public class ApplicationHistoryLogger {

    @Inject
    @BusinessTierLog
    private ILogger logger;

    @Inject
    private JSONUtil jsonUtil;

    public void saveHistory(ApplicationHistory appHist) {

        appHist.threadId = Thread.currentThread().getId();
        appHist.logTime = new Date();
        String outputString = null;
        try {
            outputString = jsonUtil.serialize(appHist);
        } catch (IOException e) {
            logger.error(String.format("Error converting Application History object to String - %s, ",
                    appHist.application, appHist.actionName, appHist.actionType));
        }
        logger.info(outputString);

    }

}
