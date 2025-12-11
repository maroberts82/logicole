package logicole.servers.communications.business.electronichealthrecords;

import logicole.common.datamodels.communications.ehr.EhrEndpoint;
import logicole.common.datamodels.communications.ehr.WebRequestResponse;
import logicole.common.datamodels.communications.transmitproperty.LogiColeAuthToken;
import logicole.common.datamodels.communications.transmitproperty.TransmitHeaderField;
import logicole.common.datamodels.ehr.product.PurchaseOrderStatus;
import logicole.common.datamodels.user.CurrentUserBtRef;
import logicole.common.general.exception.ApplicationException;
import logicole.servers.communications.business.BaseHttpTransmitManager;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.List;

@ApplicationScoped
public class OutgoingStatusManager extends BaseHttpTransmitManager {
    private static final long SLEEP_DURATION_IN_MILLISECONDS = 30000;

    @Inject
    private EhrWebClient ehrWebClient;
    @Inject
    private EhrTaskHistoryManager ehrTaskHistoryManager;

    public String getPurchaseOrderStatusUrl(String purchaseOrderStatusType, EhrEndpoint ep) throws ApplicationException {
        String url = null;
        switch (purchaseOrderStatusType) {
            case "A":
                url = ep.poAckWebServiceClient.webServiceHostUrl;
                break;
            case "C":
                url = ep.changeNoticeWebServiceClient.webServiceHostUrl;
                break;
            case "S":
                url = ep.shipNoticeWebServiceClient.webServiceHostUrl;
                break;
            default:
                String msg = String.format("Invalid purchase order status type, %s", purchaseOrderStatusType);
                logger.error(msg);
                throw new ApplicationException(msg);
        }

        return url;
    }

    public WebRequestResponse sendStatusToGenesis(String category,
                                                  String requestId,
                                                  String url,
                                                  PurchaseOrderStatus ehrOrderStatus,
                                                  CurrentUserBtRef currentUserBtRef)
        throws ApplicationException {
        List<TransmitHeaderField> headers = getTransmitPropertyRecord().genesisEhrSendStatusApiHeaders;
        String sendingPkiDn = currentUserBtRef.pkiDn;

        int retryCount = 0;

        while (retryCount <= getTransmitPropertyRecord().httpRetries) {
            try {
                WebRequestResponse response = null;
                if (isTestUrl(url)) {
                    // need to get logicole auth token here
                    ehrTaskHistoryManager.info(category, requestId, "Processing Status for Test endpoint Client.\r\n" +
                        "Getting Auth Token.", sendingPkiDn);

                    LogiColeAuthToken token = ehrWebClient.getLogiColeAuthToken(currentUserBtRef);

                    ehrTaskHistoryManager.info(category, requestId, "Sending internal request to Test API:\r\n" +
                        "   url: " + url + "\r\n" +
                        "   orderStatus: " + jsonUtil.serialize(ehrOrderStatus), sendingPkiDn);

                    response = ehrWebClient.post(token, url, headers, jsonUtil.serialize(ehrOrderStatus));

                    ehrTaskHistoryManager.info(category, requestId, "returned from call:\r\n" +
                        "   response: " + response.responseCode + " (" + response.responsePhrase + ")\r\n" +
                        "   responseBuffer: " + response.responseBuffer, sendingPkiDn);
                } else {
                    response = ehrWebClient.post(url, headers, jsonUtil.serialize(ehrOrderStatus));
                }
                if (response.responseCode == 200) {
                    ehrTaskHistoryManager.info(
                        category,
                        requestId,
                        "Purchase Order Status was sent successfully.",
                        sendingPkiDn);
                } else {
                    ehrTaskHistoryManager.error(
                        category,
                        requestId,
                        "Purchase Order Status could not be sent:\r\n" +
                            "   Response Code: " + response.responseCode + " (" + response.responsePhrase + ")\r\n" +
                            "   Response Buffer: " + response.responseBuffer,
                        sendingPkiDn);
                    throw new ApplicationException("Error sending Order Status to GENESIS.");
                }
                return response;
            } catch (Exception ex) {
                ehrTaskHistoryManager.error(category, requestId, "Error communicating with Genesis.  Error Type: " +
                    ex.getClass().getName(), ex, sendingPkiDn);
                String msg = "Retrying - attempt " + retryCount +
                    ".  Sleeping for " + SLEEP_DURATION_IN_MILLISECONDS + " milliseconds.";
                ehrTaskHistoryManager.info(category, requestId, msg, sendingPkiDn);
                retryCount++;
                try {
                    Thread.sleep(SLEEP_DURATION_IN_MILLISECONDS);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    logger.info("Delay interrupted");
                }
            }
        }

        throw new ApplicationException("Could not establish communications with Genesis.");
    }

    protected boolean isTestUrl(String url) {
        boolean isTestUrl = false;
        if ((url.contains("/processPurchaseOrderAcknowledgementTest")) ||
            (url.contains("/processPurchaseOrderChangeTest")) ||
            (url.contains("/processShippingNoticeTest"))) {
            isTestUrl = true;
        }
        return isTestUrl;
    }
}
