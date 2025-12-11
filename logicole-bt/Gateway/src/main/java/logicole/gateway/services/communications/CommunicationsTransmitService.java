package logicole.gateway.services.communications;

import logicole.apis.communications.ICommunicationsTransmitMicroserviceApi;
import logicole.common.datamodels.communications.TransmitConstants;
import logicole.common.datamodels.communications.realpropertywrapper.ERealPropertyAction;
import logicole.common.datamodels.communications.realpropertywrapper.RealPropertySyncWrapper;
import logicole.common.datamodels.communications.realpropertywrapper.RealPropertyWrapper;
import logicole.common.datamodels.communications.response.CommunicationResponse;
import logicole.common.datamodels.communications.response.CommunicationsMaximoResponse;
import logicole.common.datamodels.communications.response.InitialCommunicationsResponse;
import logicole.common.datamodels.communications.translationrequests.ObligationSubmitRequest;
import logicole.common.datamodels.communications.translationrequests.PurchaseOrderSubmitRequest;
import logicole.common.datamodels.communications.transmitproperty.DmlssAuthToken;
import logicole.common.datamodels.communications.transmitproperty.TransmitPropertyRecord;
import logicole.common.datamodels.organization.DmlssHost;
import logicole.common.datamodels.user.CurrentUser;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.jms.JmsClient;
import logicole.common.general.util.JSONUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.gateway.common.BaseGatewayService;
import logicole.gateway.services.organization.OrganizationService;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.io.IOException;

@ApplicationScoped
public class CommunicationsTransmitService extends BaseGatewayService<ICommunicationsTransmitMicroserviceApi> {
    protected static final String DMLSS_HOST_ERROR = "Error getting DmlssHost information for DODAAC = ";

    @Inject
    OrganizationService organizationService;

    @Inject
    private JmsClient jmsClient;

    @Inject
    private JSONUtil jsonUtil;

    @Inject
    private StringUtil stringUtil;

    public CommunicationsTransmitService() {
        super("CommunicationsTransmit");
    }

    public CurrentUser getCurrentUser() {
        return currentUserBT.getCurrentUser();
    }

    public TransmitPropertyRecord getTransmitPropertyRecord() {
        return microservice.getTransmitPropertyRecord();
    }

    public DmlssHost getDmlssHostByDodaac(String dodaac) {
        return organizationService.getDmlssHostByDodaac(dodaac);
    }

    public DmlssAuthToken getDmlssAuthToken(String dodaac) throws IOException {
        DmlssHost hostForDodaac = getDmlssHostByDodaac(dodaac);

        if (hostForDodaac == null || hostForDodaac.ip == null) {
            final String dmlssHostError = DMLSS_HOST_ERROR + dodaac;
            logger.error(dmlssHostError);
            throw new ApplicationException(dmlssHostError);
        }

        return microservice.getDmlssAuthToken(hostForDodaac);
    }

    public TransmitPropertyRecord saveTransmitPropertyRecord(TransmitPropertyRecord transmitPropertyRecord) {
        return microservice.saveTransmitPropertyRecord(transmitPropertyRecord);
    }

    public InitialCommunicationsResponse syncRealPropertyData(final RealPropertyWrapper realPropertyWrapper) {
        InitialCommunicationsResponse initialCommunicationsResponse = new InitialCommunicationsResponse();
        String errorMessag = "Error putting RealPropertySyncWrapper onto the RealProperty"
                + (realPropertyWrapper.action == ERealPropertyAction.UPDATE ? "Update" : "")
            + "DataSync_Request queue (id = "
            + realPropertyWrapper.requestId
            + ") to DMLSS ("
            + realPropertyWrapper.dodaac + ")";
        DmlssHost hostForDodaac = getDmlssHostByDodaac(realPropertyWrapper.dodaac);
        RealPropertySyncWrapper realPropertySyncWrapper = new RealPropertySyncWrapper();

        realPropertySyncWrapper.realPropertyWrapper = realPropertyWrapper;
        realPropertySyncWrapper.dmlssHost = hostForDodaac;

        try {
            if (realPropertyWrapper.action == ERealPropertyAction.UPDATE) {
                jmsClient.sendTextMessageToQueue(jsonUtil.serialize(realPropertySyncWrapper),
                    TransmitConstants.REAL_PROPERTY_UPDATE_DATA_SYNC_QUEUE,
                    JmsClient.BUSINESS_EVENT, null);
            } else {
                jmsClient.sendTextMessageToQueue(jsonUtil.serialize(realPropertySyncWrapper),
                    TransmitConstants.REAL_PROPERTY_DATA_SYNC_QUEUE,
                    JmsClient.BUSINESS_EVENT, null);
            }
        } catch (IOException ioe) {
            logger.error(errorMessag, ioe);

            throw new ApplicationException(errorMessag, ioe);
        }

        return initialCommunicationsResponse;
    }

    public String syncRealPropertyData(final RealPropertySyncWrapper realPropertySyncWrapper) {
        return microservice.syncRealPropertyData(realPropertySyncWrapper);
    }

    public DmlssAuthToken getDmlssAuthTokenIgnoreCache(String dodaac) throws IOException {
        DmlssAuthToken dmlssAuthToken = null;
        DmlssHost hostForDodaac = getDmlssHostByDodaac(dodaac);

        if (hostForDodaac == null || hostForDodaac.ip == null) {
            final String dmlssHostError = DMLSS_HOST_ERROR + dodaac;
            logger.error(dmlssHostError);
            throw new ApplicationException(dmlssHostError);
        }

            dmlssAuthToken = microservice.getDmlssAuthTokenIgnoreCache(hostForDodaac);

        return dmlssAuthToken;
    }

    public InitialCommunicationsResponse queuePurchaseOrderRequestForTransmit(
        PurchaseOrderSubmitRequest purchaseOrderSubmitRequest) {
        InitialCommunicationsResponse initialCommunicationsResponse = new InitialCommunicationsResponse();
        initialCommunicationsResponse.uniqueResponseId =
            purchaseOrderSubmitRequest.communicationResponse.requestUuid;
        String errorMessag = String.format("Error putting PurchaseOrderSubmitRequest onto the %s %s",
            TransmitConstants.PURCHASE_ORDER_TRANSMIT_REQUEST_QUEUE, " queue.");

        try {
            jmsClient.sendTextMessageToQueue(jsonUtil.serialize(purchaseOrderSubmitRequest),
                TransmitConstants.PURCHASE_ORDER_TRANSMIT_REQUEST_QUEUE,
                JmsClient.BUSINESS_EVENT, null);
        } catch (IOException ioe) {
            logger.error(errorMessag, ioe);

            throw new ApplicationException(errorMessag, ioe);
        }

        return initialCommunicationsResponse;
    }

    public CommunicationResponse transmitPurchaseOrder(PurchaseOrderSubmitRequest purchaseOrderSubmitRequest) {
        return microservice.transmitPurchaseOrder(purchaseOrderSubmitRequest);
    }

    public InitialCommunicationsResponse queueMaximoWorkRequestForTransmit(CommunicationsMaximoResponse maximoResponse) {

        InitialCommunicationsResponse initialCommunicationsResponse = new InitialCommunicationsResponse();
        String errorMessage = String.format("Error putting CommunicationsMaximoResponse onto the "
            + "MaximoWorkRequest_Request queue (UUID = %s", maximoResponse.requestUuid);

        try {
            jmsClient.sendTextMessageToQueue(jsonUtil.serialize(maximoResponse),
                TransmitConstants.MAXIMO_WORK_REQUEST_QUEUE,
                JmsClient.BUSINESS_EVENT, null);

        } catch (IOException ioe) {
            logger.error(errorMessage, ioe);

            throw new ApplicationException(errorMessage, ioe);
        }

        return initialCommunicationsResponse;
    }

    public String transmitMaximoTransaction(CommunicationsMaximoResponse communicationsMaximoResponse) {
        return microservice.transmitMaximoTransaction(communicationsMaximoResponse);
    }

    public CommunicationResponse transmitObligation(ObligationSubmitRequest obligationSubmitRequest) {
        return microservice.transmitObligation(obligationSubmitRequest);
    }
}
