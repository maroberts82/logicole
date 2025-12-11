package logicole.servers.communications;

import logicole.apis.communications.ICommunicationsTransmitMicroserviceApi;
import logicole.common.datamodels.communications.realpropertywrapper.RealPropertySyncWrapper;
import logicole.common.datamodels.communications.response.CommunicationResponse;
import logicole.common.datamodels.communications.response.CommunicationsMaximoResponse;
import logicole.common.datamodels.communications.translationrequests.ERequestSubtype;
import logicole.common.datamodels.communications.translationrequests.ObligationSubmitRequest;
import logicole.common.datamodels.communications.translationrequests.PurchaseOrderSubmitRequest;
import logicole.common.datamodels.communications.transmitproperty.DmlssAuthToken;
import logicole.common.datamodels.communications.transmitproperty.TransmitPropertyRecord;
import logicole.common.datamodels.organization.DmlssHost;
import logicole.common.servers.servers.Microservice;
import logicole.servers.communications.business.CommunicationsDaasTransmitManager;
import logicole.servers.communications.business.CommunicationsDataSyncTransmitManager;
import logicole.servers.communications.business.CommunicationsDmlssUploadTransmitManager;
import logicole.servers.communications.business.CommunicationsMaximoTransmitManager;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.io.IOException;

@ApplicationScoped
public class CommunicationsTransmitMicroservice extends Microservice implements ICommunicationsTransmitMicroserviceApi {

    @Inject
    CommunicationsDataSyncTransmitManager communicationsDataSyncTransmitManager;
    @Inject
    CommunicationsDaasTransmitManager communicationsDaasTransmitManager;
    @Inject
    CommunicationsMaximoTransmitManager communicationsMaximoTransmitManager;
    @Inject
    CommunicationsDmlssUploadTransmitManager communicationsDmlssUploadTransmitManager;

    public CommunicationsTransmitMicroservice() {
        super("Communications Transmit");
    }

    @PostConstruct
    @Override
    protected void postConstruct() {
        manager = communicationsDataSyncTransmitManager;
    }

    @Override
    public TransmitPropertyRecord getTransmitPropertyRecord() {
        return communicationsDataSyncTransmitManager.getTransmitPropertyRecord();
    }

    @Override
    public DmlssAuthToken getDmlssAuthToken(DmlssHost dmlssHost) throws IOException {
        return communicationsDataSyncTransmitManager.getDmlssAuthToken(dmlssHost);
    }

    @Override
    public TransmitPropertyRecord saveTransmitPropertyRecord(TransmitPropertyRecord transmitPropertyRecord) {
        return communicationsDataSyncTransmitManager.saveTransmitPropertyRecord(transmitPropertyRecord);
    }

    @Override
    public String syncRealPropertyData(RealPropertySyncWrapper realPropertySyncWrapper) {
        return communicationsDataSyncTransmitManager.syncRealPropertyData(realPropertySyncWrapper.realPropertyWrapper, realPropertySyncWrapper.dmlssHost);
    }

    @Override
    public String transmitMaximoTransaction(CommunicationsMaximoResponse communicationsMaximoResponse) {
        return communicationsMaximoTransmitManager.transmitMaximoWorkRequest(communicationsMaximoResponse);
    }

    @Override
    public DmlssAuthToken getDmlssAuthTokenIgnoreCache(DmlssHost dmlssHost) throws IOException {
        return communicationsDataSyncTransmitManager.getDmlssAuthTokenIgnoreCache(dmlssHost);
    }

    @Override
    public CommunicationResponse transmitPurchaseOrder(PurchaseOrderSubmitRequest purchaseOrderSubmitRequest) {
        if (purchaseOrderSubmitRequest.communicationResponse.responseSubtype.equals(ERequestSubtype.ORDER_REACHBACK)) {
            return communicationsDmlssUploadTransmitManager.transmitPurchaseOrder(purchaseOrderSubmitRequest);
        } else {
            return communicationsDaasTransmitManager.transmitPurchaseOrder(purchaseOrderSubmitRequest);
        }
    }

    @Override
    public CommunicationResponse transmitObligation(ObligationSubmitRequest obligationSubmitRequest) {
        return communicationsDaasTransmitManager.transmitObligation(obligationSubmitRequest);
    }
}