package logicole.servers.communications;

import logicole.apis.communications.IEhrBackgroundTaskManagerMicroserviceApi;
import logicole.common.datamodels.communications.ehr.EEhrRequestStatusType;
import logicole.common.datamodels.communications.ehr.EEhrRequestType;
import logicole.common.datamodels.communications.ehr.wrappers.EhrRequestWrapper;
import logicole.common.datamodels.communications.transmitproperty.CommunicationsDmlssHost;
import logicole.common.datamodels.organization.DmlssHost;
import logicole.common.general.util.string.StringUtil;
import logicole.servers.communications.business.CommunicationsDmlssHostManager;
import logicole.servers.communications.business.DmlssCommunicationsManager;
import logicole.servers.communications.business.electronichealthrecords.EhrRequestTypeManager;
import logicole.servers.communications.dao.EhrRequestQueueDao;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.Date;

@ApplicationScoped
public class DmlssConnectivityManagerMicroservice extends BaseEhrBackgroundTaskManagerMicroservice implements IEhrBackgroundTaskManagerMicroserviceApi {
    @Inject
    private EhrRequestTypeManager ehrRequestTypeManager;
    @Inject
    private DmlssCommunicationsManager dmlssManager;
    @Inject
    private EhrRequestQueueDao ehrRequestQueueDao;
    @Inject
    private EhrTaskHistoryMicroservice ehrTaskHistoryMicroservice;
    @Inject
    private CommunicationsDmlssHostManager communicationsDmlssHostManager;

    public DmlssConnectivityManagerMicroservice() {
        super("Communications Dmlss Connectivity Manager");
    }

    @PostConstruct
    @Override
    protected void postConstruct(){
        manager = communicationsDmlssHostManager;
    }

    public void run(EhrRequestWrapper wrapper) {
        CommunicationsDmlssHost communicationsDmlssHost;
        EEhrRequestType requestType = Enum.valueOf(EEhrRequestType.class, wrapper.requestRecord.requestType);
        String requestId = wrapper.requestRecord.requestId;
        String category = ehrRequestTypeManager.getCategoryForRequestType(requestType);
        wrapper.requestRecord.status = EEhrRequestStatusType.PROCESSING.toString();
        wrapper.requestRecord.notes = "Checking connectivity for DMLSS Hosts.";
        ehrRequestQueueDao.update(wrapper.requestRecord);
        ehrTaskHistoryMicroservice.logInfoMessage(
            category,
            requestId,
            "Loading List of available Dmlss Hosts.",
            wrapper.request.currentUserBtRef.pkiDn);
        ehrTaskHistoryMicroservice.logInfoMessage(
            category, requestId,
            "Checking connectivity for " +
            wrapper.dmlssHosts.size() + " hosts.",
            wrapper.request.currentUserBtRef.pkiDn);

        for (DmlssHost host : wrapper.dmlssHosts) {
            if (StringUtil.isBlankOrNull(host.ip) || StringUtil.isBlankOrNull(host.hostname)) {
                communicationsDmlssHost = null;
                ehrTaskHistoryMicroservice.logInfoMessage(
                    category,
                    requestId,
                    String.format(
                        "Ignoring connectivity check for %s because IP or hostname is missing.",
                        host.dodaac),
                    wrapper.request.currentUserBtRef.pkiDn);

                continue;
            }

            communicationsDmlssHost = communicationsDmlssHostManager.getCommsHostFromDmlssHost(host);
            communicationsDmlssHost.lastSqlConnectionAttempt = new Date();
            ehrTaskHistoryMicroservice.logInfoMessage(category, requestId,
                "Checking connectivity to Site " +
                    host.dodaac + " ( Hostname: " + host.hostname +
                    ", IP Address: " + host.ip + " ).",
                wrapper.request.currentUserBtRef.pkiDn);
            try {
                String result = dmlssManager.testConnectivity(host);
                ehrTaskHistoryMicroservice.logInfoMessage(category, requestId,
                    "Site " +
                        host.dodaac + " ( Hostname: " + host.hostname +
                        ", IP Address: " + host.ip + " ) is responding.",
                    wrapper.request.currentUserBtRef.pkiDn);
                communicationsDmlssHost.lastSuccessfulSqlConnection = new Date();
            } catch (Exception ex) {
                // Fortify Note: Using broad catch of Exception on purpose because of the for loop processing.
                String msg = "ERROR contacting Host.  Exception Type: " +
                    ex.getClass().getName() + ", Message: " + ex.getMessage();

                this.logger.error(msg);
                ehrTaskHistoryMicroservice.logExceptionMessage(
                    category,
                    requestId,
                    "An error occurred while accessing host " +
                        host.dodaac + "(" + host.hostname + ").",
                    ex,
                    wrapper.request.currentUserBtRef.pkiDn);
                communicationsDmlssHost.lastSqlConnectionFailure = new Date();
                communicationsDmlssHost.lastSqlFailureErrorMessage = msg;
            } finally {
                if (communicationsDmlssHost != null) {
                    communicationsDmlssHostManager.saveHost(communicationsDmlssHost);
                }
            }
        }

        wrapper.requestRecord.status = EEhrRequestStatusType.COMPLETE.toString();
        String message = "Checking DMLSS connectivity is complete.";
        ehrTaskHistoryMicroservice.logInfoMessage(category, requestId, message, wrapper.request.currentUserBtRef.pkiDn);
        wrapper.requestRecord.notes = message;
        ehrRequestQueueDao.update(wrapper.requestRecord);
    }
}
