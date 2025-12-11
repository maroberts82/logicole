package logicole.servers.communications;

import logicole.apis.communications.IEhrBackgroundTaskManagerMicroserviceApi;
import logicole.common.datamodels.communications.ehr.*;
import logicole.common.datamodels.communications.ehr.wrappers.EhrRequestWrapper;
import logicole.common.datamodels.communications.transmitproperty.CommunicationsDmlssHost;
import logicole.common.datamodels.communications.transmitproperty.DmlssAuthToken;
import logicole.common.datamodels.communications.transmitproperty.TransmitHeaderField;
import logicole.common.datamodels.ehr.product.DmlssPurchaseOrderResponse;
import logicole.common.datamodels.ehr.product.EhrPurchaseOrder;
import logicole.common.datamodels.organization.DmlssHost;
import logicole.common.datamodels.user.CurrentUserBtRef;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.util.JSONUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.servers.communications.business.CommunicationsDmlssHostManager;
import logicole.servers.communications.business.electronichealthrecords.*;
import logicole.servers.communications.dao.EhrPurchaseOrderHistoryDao;
import logicole.servers.communications.httpclient.HttpClientFactory;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.io.IOException;
import java.util.*;

@ApplicationScoped
public class ConvertAndSendOrderManagerMicroservice extends BaseEhrBackgroundTaskManagerMicroservice implements IEhrBackgroundTaskManagerMicroserviceApi {

    private static final long SLEEP_DURATION_IN_MILLISECONDS = 30000;

    @Inject
    private EhrRequestTypeManager ehrRequestTypeManager;
    @Inject
    private EhrTaskHistoryMicroservice ehrTaskHistoryMicroservice;
    @Inject
    private JSONUtil jsonUtil;
    @Inject
    private EhrPurchaseOrderHistoryDao ehrPurchaseOrderHistoryDao;
    @Inject
    private HttpClientFactory httpClientFactory;
    @Inject
    private EhrRequestQueueManager ehrRequestQueueManager;
    @Inject
    private DmlssServerWebClient dmlssServerWebClient;
    @Inject
    private ConvertOrderManager convertOrderManager;
    @Inject
    private CommunicationsDmlssHostManager communicationsDmlssHostManager;
    @Inject
    private EhrEndpointManager ehrEndpointManager;

    public ConvertAndSendOrderManagerMicroservice() {
        super("Communications Convert And Send Order Manager");
    }

    @PostConstruct
    @Override
    protected void postConstruct(){
        manager = convertOrderManager;
    }

    public void run(EhrRequestWrapper wrapper) throws IOException {
        boolean sendCancellation = false;
        String errorMessage = "Error Processing Order.";
        EEhrRequestType requestType = Enum.valueOf(EEhrRequestType.class, wrapper.requestRecord.requestType);
        String requestId = wrapper.requestRecord.requestId;
        String category = ehrRequestTypeManager.getCategoryForRequestType(requestType);

        this.updateStatus(wrapper.requestRecord,
                EEhrRequestStatusType.PROCESSING.toString(),
                "Converting Purchase Order and Sending to DMLSS.");

        ehrTaskHistoryMicroservice.logInfoMessage(
            category,
            requestId,
            "Converting Order:",
            wrapper.request.currentUserBtRef.pkiDn);
        List<String> argumentList = wrapper.requestRecord.argumentList;
        String poJson = argumentList.get(0);
        EhrPurchaseOrder ehrPo = null;
        DmlssEhrPurchaseOrder dmlssOrder = null;

        try {
            ehrPo = jsonUtil.deserialize(poJson, EhrPurchaseOrder.class);
            ehrTaskHistoryMicroservice.logInfoMessage(category, requestId, "Purchase Order Details:\r\n" +
                "   Purchase Order Number: " + ehrPo.purchaseOrderNumber + "\r\n" +
                "   Site: " + ehrPo.dodaac + "\r\n" +
                "   Customer: " + ehrPo.customerAccountId + "\r\n" +
                "   Order Date: " + ehrPo.orderDate.toString(),
                wrapper.request.currentUserBtRef.pkiDn);


            dmlssOrder = convertOrderManager.convertToDmlssPurchaseOrder(ehrPo, wrapper.itemIds);

            EhrPurchaseOrderHistory poRec = ehrPurchaseOrderHistoryDao.findByRequestId(requestId);

            poRec.sendingPkiDn = wrapper.request.currentUserBtRef.pkiDn;

            poRec.dmlssOrder = dmlssOrder;
            poRec = ehrPurchaseOrderHistoryDao.update(poRec);

            DmlssHost host = null;

            for (DmlssHost dmlssHost : wrapper.dmlssHosts) {
                if (dmlssHost.dodaac.equalsIgnoreCase(dmlssOrder.Dodaac)) {
                    host = dmlssHost;
                    break;
                }
            }

            if (host == null) {
                sendCancellation = true;
                logger.error("Unable to send Ehr order to DMLSS because the DMLSS Host was not found for site: " +
                    dmlssOrder.Dodaac);
                errorMessage = handleError(wrapper.requestRecord, category, requestId,
                    "Unable to send Ehr order to DMLSS because the DMLSS Host was not found for site: " +
                        dmlssOrder.Dodaac, wrapper.request.currentUserBtRef.pkiDn);
            } else {
                ehrTaskHistoryMicroservice.logInfoMessage(category, requestId, "Getting DMLSS Auth Token for host " +
                        host.hostname + "(" + host.ip + ")", wrapper.request.currentUserBtRef.pkiDn);

                poRec.lastSendAttemptDate = new Date();
                poRec = ehrPurchaseOrderHistoryDao.update(poRec);
                DmlssAuthToken authToken = dmlssServerWebClient.getDmlssAuthToken(host);
                if (authToken != null && !StringUtil.isBlankOrNull(authToken.accessToken)) {
                    ehrTaskHistoryMicroservice.logInfoMessage(
                        category,
                        requestId,
                        "Sending Order to DMLSS:\r\n" +
                            "   LogiCole Server DN: " + httpClientFactory.getServerCertSubjectDn() + "\r\n" +
                            "   DMLSS EHR Endpoint DN: " + httpClientFactory.getDmlssFormatDistinguishedName(),
                        wrapper.request.currentUserBtRef.pkiDn);

                    DmlssPurchaseOrderResponse poResponse = placeDmlssOrder(category, requestId, host,
                            authToken, dmlssOrder, poRec, wrapper.request.currentUserBtRef.pkiDn);
                    poRec.sentToDmlssDate = new Date();
                    poRec = ehrPurchaseOrderHistoryDao.update(poRec);
                    String message = "Converting Purchase Order and Sending to DMLSS is complete.";
                    ehrTaskHistoryMicroservice.logInfoMessage(
                        category,
                        requestId,
                        message,
                        wrapper.request.currentUserBtRef.pkiDn);

                    this.updateStatus(wrapper.requestRecord, EEhrRequestStatusType.COMPLETE.toString(), message);

                } else {
                    errorMessage = handleError(wrapper.requestRecord, category, requestId,
                            "Could not obtain Authorization Token for Site " + dmlssOrder.Dodaac +
                                    " at host " + host.hostname, wrapper.request.currentUserBtRef.pkiDn);
                    sendCancellation = true;
                }
            }
        }
        // Fortify Note: Keeping the overly broad catch here in order to ensure the order process does not fail without
        //               sending a cancellation notice.
        catch (Exception e) {
            errorMessage = handleError(wrapper.requestRecord,
                category, requestId,
                "An error occurred while processing the order.",
                e,
                wrapper.request.currentUserBtRef.pkiDn);
            sendCancellation = true;
        }
        if (sendCancellation && ehrPo != null) {
            submitOrderCancellation(dmlssOrder, wrapper.request.currentUserBtRef, errorMessage);
        }
    }

    protected DmlssPurchaseOrderResponse placeDmlssOrder(String category, String requestId,
                                                    DmlssHost host, DmlssAuthToken authToken,
                                                    DmlssEhrPurchaseOrder dmlssOrder,
                                                    EhrPurchaseOrderHistory poRec,
                                                    String sendingPkiDn) throws IOException, ApplicationException {
        CommunicationsDmlssHost communicationsDmlssHost = communicationsDmlssHostManager.getCommsHostFromDmlssHost(host);
        String url = dmlssServerWebClient.getTransmitPropertyRecord().
            dmlssEhrPlaceOrderApiUrlPattern.replaceAll("<ip>", host.ip);

        List<TransmitHeaderField> dmlssEhrPlaceOrderApiHeaders =
            dmlssServerWebClient.getTransmitPropertyRecord().dmlssEhrPlaceOrderApiHeaders;

        String dmlssOrderJson = jsonUtil.serialize(dmlssOrder);

        int retryCount = 0;
        DmlssPurchaseOrderResponse poResponse = null;
        while (retryCount <= dmlssServerWebClient.getTransmitPropertyRecord().httpRetries) {
            communicationsDmlssHost.lastHttpConnectionAttempt = new Date();
            try {
                WebRequestResponse response = dmlssServerWebClient.post(
                    host,
                    authToken,
                    url,
                    dmlssEhrPlaceOrderApiHeaders,
                    dmlssOrderJson);
                poRec.lastResponseCode = response.responseCode;
                poRec.lastResponsePhrase = response.responsePhrase;

                if (response.responseCode == 200) {
                    ehrTaskHistoryMicroservice.logInfoMessage(
                        category,
                        requestId,
                        "Order was sent successfully.",
                        sendingPkiDn);
                    poResponse = jsonUtil.deserialize(response.responseBuffer, DmlssPurchaseOrderResponse.class);
                    communicationsDmlssHost.lastSuccessfulHttpConnection = new Date();
                } else {
                    String message = "Order could not be sent.\r\n";
                    message += "   ResponseCode: " + response.responseCode + "\r\n";
                    if (response.responseBuffer != null) {
                        message += "   ResponseBuffer: " + response.responseBuffer + "\r\n";
                    }
                    ehrTaskHistoryMicroservice.logExceptionMessage(category, requestId, message, sendingPkiDn);
                    message = "  Verify that DMLSS server " + host.hostname +
                        " has an EHR Endpoint configured for Server Distinguished Name:" + "\r\n";
                    message += "      LogiCole Server DN: " + httpClientFactory.getServerCertSubjectDn() + "\r\n";
                    message += "      formatted with the DMLSS Server DN: "
                        + httpClientFactory.getDmlssFormatDistinguishedName();

                    ehrTaskHistoryMicroservice.logExceptionMessage(category, requestId, message, sendingPkiDn);
                    throw new ApplicationException("Error sending Order to DMLSS.");
                }

                return poResponse;
            } catch (Exception ex) {
                ehrTaskHistoryMicroservice.logExceptionMessage(category, requestId, "Error communicating with DMLSS.  Error Type: " +
                    ex.getClass().getName(), ex, sendingPkiDn);
                String msg = "Retrying - attempt " + retryCount +
                    ".  Sleeping for " + SLEEP_DURATION_IN_MILLISECONDS + " milliseconds.";
                ehrTaskHistoryMicroservice.logInfoMessage(category, requestId, msg, sendingPkiDn);
                communicationsDmlssHost.lastHttpConnectionFailure = new Date();
                communicationsDmlssHost.lastHttpFailureErrorMessage = msg;
                retryCount++;
                try {
                    Thread.sleep(SLEEP_DURATION_IN_MILLISECONDS);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    logger.info("Delay interrupted");
                }
            } finally {
                communicationsDmlssHostManager.saveHost(communicationsDmlssHost);
            }
        }

        throw new ApplicationException("Could not establish communications with DMLSS.");
    }

    protected void submitOrderCancellation(DmlssEhrPurchaseOrder purchaseOrder, CurrentUserBtRef sendingUserBtRef, String errorMessage) {
        DmlssEhrPurchaseOrderStatus cancellation = new DmlssEhrPurchaseOrderStatus();
        cancellation.PurchaseOrderStatusType = "A";
        cancellation.CustomerAccountId = purchaseOrder.CustomerAccountId;
        cancellation.Dodaac = purchaseOrder.Dodaac;
        cancellation.MessageIdentifier = UUID.randomUUID().toString();
        cancellation.OrderDate = purchaseOrder.OrderDate;
        cancellation.PurchaseOrderNumber = purchaseOrder.PurchaseOrderNumber;
        cancellation.OrderLineStatuses = new ArrayList<>();
        for (DmlssEhrPurchaseOrderLine orderLine : purchaseOrder.OrderLines) {
            DmlssEhrPurchaseOrderStatusLine line = new DmlssEhrPurchaseOrderStatusLine();
            line.OrderLineNumber = orderLine.OrderLineNumber;
            line.PackCd = orderLine.PackCd;
            line.Price = null;
            line.OrderQty = orderLine.OrderQty;
            line.AcknowledgedQty = 0;
            line.RemainingQty = 0;
            line.ShipQty = 0;
            line.OrderLineStatus = "IR";

            EhrEndpoint ehrEndpoint = ehrEndpointManager.getEhrEndpoint();
            boolean orderLineCommentIsEnabled = false;
            if (Objects.nonNull(ehrEndpoint.orderLineCommentIsEnabled)) {
                orderLineCommentIsEnabled = ehrEndpoint.orderLineCommentIsEnabled;
            }

            if (orderLineCommentIsEnabled) {
                line.OrderLineComment = "Item Rejected: " + errorMessage;
            }
            line.ItemId = orderLine.ItemId;
            cancellation.OrderLineStatuses.add(line);
        }

        queueCancellation(cancellation, sendingUserBtRef);
    }

    protected EhrRequestResponse queueCancellation(DmlssEhrPurchaseOrderStatus cancellation, 
                                                   CurrentUserBtRef sendingUserBtRef) {
        EhrRequestResponse response = new EhrRequestResponse();
        try {
            List<String> argumentList = new ArrayList<>();
            argumentList.add(jsonUtil.serialize(cancellation));

            response.stagingRequestId = UUID.randomUUID().toString();
            EhrRequest request = new EhrRequest();
            request.requestId = response.stagingRequestId;
            request.requestType = EEhrRequestType.SEND_ORDER_CANCELLATION_TO_GENESIS;
            request.argumentList = argumentList;
            request.currentUserBtRef = sendingUserBtRef;

            ehrRequestQueueManager.sendRequest(request);
            response.notes = "Cancellation queued for sending to Genesis.";
        } catch (IOException e) {
            String msg = "An error occurred while queuing cancellation for sending to Genesis.\r\n" +
                StringUtil.getExceptionText(e, true);
            response.notes = msg;
            this.logger.error(msg);
        }
        return response;
    }

    protected String handleError(EhrRequestQueueRecord requestRecord, String category, String requestId,
                               String message, String sendingPkiDn) {
        return handleError(requestRecord, category, requestId, message, null, sendingPkiDn);
    }

    protected String handleError(EhrRequestQueueRecord requestRecord, String category, String requestId,
                               String message, Exception ex, String sendingPkiDn) {
        ehrTaskHistoryMicroservice.logExceptionMessage(category, requestId,
            "An error occurred while processing the order.", ex, sendingPkiDn);
        String note = "Error Processing Order. " + message + " - " + ex;
        this.updateStatus(requestRecord, EEhrRequestStatusType.ERROR.toString(), note);
        return message;
    }
}
