package logicole.servers.communications;

import logicole.apis.communications.IEhrTaskHistoryMicroserviceApi;
import logicole.common.datamodels.HealthCheckResult;
import logicole.common.datamodels.communications.ehr.EhrTaskHistoryRecord;
import logicole.common.datamodels.general.DateRange;
import logicole.common.general.exception.ApplicationException;
import logicole.common.servers.servers.Microservice;
import logicole.servers.communications.business.electronichealthrecords.EhrTaskHistoryManager;

import java.io.IOException;
import java.util.Date;
import java.util.List;
import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.ws.rs.QueryParam;
import java.io.IOException;
import java.util.List;

@ApplicationScoped
public class EhrTaskHistoryMicroservice extends Microservice implements IEhrTaskHistoryMicroserviceApi {
    @Inject
    private EhrTaskHistoryManager ehrTaskHistoryManager;

    public EhrTaskHistoryMicroservice() {
        super("Communications EHR Task History");
    }

    @PostConstruct
    @Override
    protected void postConstruct(){
        manager = ehrTaskHistoryManager;
    }

    public List<EhrTaskHistoryRecord> searchTaskHistory(DateRange dateRange,
                                                        @QueryParam("requestId") String category,
                                                        Integer startIndex,
                                                        Integer maxRowsToReturn) {
        if (startIndex == null) {
            startIndex = 0;
        }
        if (maxRowsToReturn == null) {
            maxRowsToReturn = 0;
        }
        return ehrTaskHistoryManager.searchTaskHistory(dateRange, category, startIndex, maxRowsToReturn);
    }

    public List<EhrTaskHistoryRecord> getTaskHistoryByRequestId(@QueryParam("requestId") String requestId,
                                                                Integer startIndex,
                                                                Integer maxRowsToReturn) {
        if (startIndex == null) {
            startIndex = 0;
        }
        if (maxRowsToReturn == null) {
            maxRowsToReturn = 0;
        }
        return ehrTaskHistoryManager.getTaskHistoryByRequestId(requestId, startIndex, maxRowsToReturn);
    }

    public List<String> getTaskHistoryCategories() {

        return ehrTaskHistoryManager.getTaskHistoryCategories();
    }

    public Long getSearchTaskHistoryRecordCount(DateRange dateRange,
                                                @QueryParam("category") String category) {
        return ehrTaskHistoryManager.getSearchTaskHistoryRecordCount(dateRange, category);
    }

    public Long getTaskHistoryByRequestIdRecordCount(@QueryParam("requestId") String requestId) {
        return ehrTaskHistoryManager.getTaskHistoryByRequestIdRecordCount(requestId);
    }

    public byte[] getTaskHistoryFileBytes(@QueryParam("requestId") String requestId) throws IOException, ApplicationException {
        return ehrTaskHistoryManager.getTaskHistoryFileBytes(requestId);
    }

    public void logInfoMessage(@QueryParam("category") String category,
                               @QueryParam("requestId") String requestId,
                               @QueryParam("message") String message,
                               @QueryParam("sendingPkiDn") String sendingPkiDn) {
        ehrTaskHistoryManager.info(category, requestId, message, sendingPkiDn);
    }

    public void logWarningMessage(@QueryParam("category") String category,
                                  @QueryParam("requestId") String requestId,
                                  @QueryParam("message") String message,
                                  @QueryParam("sendingPkiDn") String sendingPkiDn) {
        ehrTaskHistoryManager.warn(category, requestId, message, sendingPkiDn);
    }


    public void logErrorMessage(@QueryParam("category") String category,
                                @QueryParam("requestId") String requestId,
                                @QueryParam("message") String message,
                                @QueryParam("sendingPkiDn") String sendingPkiDn) {
        logExceptionMessage(category, requestId, message, null, sendingPkiDn);
    }
    

    public void logExceptionMessage(@QueryParam("category") String category,
                                    @QueryParam("requestId") String requestId,
                                    @QueryParam("message") String message,
                                    @QueryParam("sendingPkiDn") String sendingPkiDn) {
        logExceptionMessage(category, requestId, message, null, sendingPkiDn);
    }

    public void logExceptionMessage(@QueryParam("category") String category,
                                    @QueryParam("requestId") String requestId,
                                    @QueryParam("message") String message,
                                    Exception ex,
                                    @QueryParam("sendingPkiDn") String sendingPkiDn) {
        if (ex == null) {
            ehrTaskHistoryManager.error(category, requestId, message, sendingPkiDn);
        } else {
            ehrTaskHistoryManager.error(category, requestId, message, ex, sendingPkiDn);
        }
    }
}
