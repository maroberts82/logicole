package logicole.gateway.services.communications;

import logicole.apis.communications.IEhrTaskHistoryMicroserviceApi;
import logicole.common.datamodels.communications.ehr.EhrTaskHistoryRecord;
import logicole.common.datamodels.general.DateRange;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.util.EDateTimeFormat;
import logicole.gateway.common.BaseGatewayService;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Calendar;
import java.util.List;
import javax.enterprise.context.ApplicationScoped;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.Response;

@ApplicationScoped
public class EhrTaskHistoryService extends BaseGatewayService<IEhrTaskHistoryMicroserviceApi> {

    public EhrTaskHistoryService() {
        super("EhrTaskHistory");
    }

    List<EhrTaskHistoryRecord> searchTaskHistory(DateRange dateRange,
                                                 String category,
                                                 Integer startIndex,
                                                 Integer maxRowsToReturn) {
        return microservice.searchTaskHistory(dateRange, category, startIndex, maxRowsToReturn);
    }

    List<EhrTaskHistoryRecord> getTaskHistoryByRequestId(String requestId,
                                                         Integer startIndex,
                                                         Integer maxRowsToReturn) {
        return microservice.getTaskHistoryByRequestId(requestId, startIndex, maxRowsToReturn);
    }

    List<String> getTaskHistoryCategories() {
        return microservice.getTaskHistoryCategories();
    }

    Long getSearchTaskHistoryRecordCount(DateRange dateRange, String category) {
        return microservice.getSearchTaskHistoryRecordCount(dateRange, category);
    }

    Long getTaskHistoryByRequestIdRecordCount(@QueryParam("requestId") String requestId) {
        return microservice.getTaskHistoryByRequestIdRecordCount(requestId);
    }

    public Response downloadTaskHistoryFile(@QueryParam("requestId") String requestId)
        throws IOException, ApplicationException {
        byte[] bytes = microservice.getTaskHistoryFileBytes(requestId);
        Response.ResponseBuilder responseBuilder = Response.ok()
            .header("Content-Disposition",
                "attachment; filename=TaskHistory." + getDateTimeString() + ".log.tsv")
            .header("Content-Length", bytes.length)
            .header("Content-Encoding", StandardCharsets.UTF_8)
            .header("Access-Control-Expose-Headers", "Content-Disposition,Content-Type")
            .header("Content-Type", "text/tab-separated-values");

        responseBuilder.entity(bytes);
        return responseBuilder.build();
    }

    private String getDateTimeString() {
        return EDateTimeFormat.DATE_TIME_PATTERN_DDMMMYYY_WITH_MILLISECONDS.format(Calendar.getInstance().getTime());
    }

    public void logInfoMessage(String category, String requestId, String message, String sendingPkiDn) {
        microservice.logInfoMessage(category, requestId, message, sendingPkiDn);
    }

    public void logWarningMessage(String category, String requestId, String message, String sendingPkiDn) {
        microservice.logWarningMessage(category, requestId, message, sendingPkiDn);
    }


    public void logErrorMessage(String category, String requestId, String message, String sendingPkiDn) {
        microservice.logErrorMessage(category, requestId, message, sendingPkiDn);
    }

    public void logExceptionMessage(String category, String requestId, String message, Exception ex, String sendingPkiDn) {
        microservice.logExceptionMessage(category, requestId, message, ex, sendingPkiDn);
    }
}
