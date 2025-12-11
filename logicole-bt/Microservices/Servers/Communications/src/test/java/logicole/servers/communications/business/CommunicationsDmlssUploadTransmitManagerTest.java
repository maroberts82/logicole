package logicole.servers.communications.business;

import logicole.common.datamodels.communications.EntityGlobalLocationNumber;
import logicole.common.datamodels.communications.ImageData.ImageData;
import logicole.common.datamodels.communications.ordering.OrderObject;
import logicole.common.datamodels.communications.response.CommunicationResponse;
import logicole.common.datamodels.communications.translationrequests.ERequestSubtype;
import logicole.common.datamodels.communications.translationrequests.ERequestType;
import logicole.common.datamodels.communications.translationrequests.PurchaseOrderSubmitRequest;
import logicole.common.datamodels.communications.transmitproperty.DaasProperties;
import logicole.common.datamodels.communications.transmitproperty.TransmitHeaderField;
import logicole.common.datamodels.communications.transmitproperty.TransmitPropertyRecord;
import logicole.common.datamodels.order.buyer.Buyer;
import logicole.common.datamodels.order.order.ExternalVendor;
import logicole.common.datamodels.order.order.OrderDTO;
import logicole.common.datamodels.organization.DmlssHost;
import logicole.common.datamodels.organization.Organization;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.sale.seller.CustomerContract;
import logicole.common.general.util.JSONUtil;
import logicole.servers.communications.dao.TransmitPropertyCommunicationsDao;
import logicole.servers.communications.utils.TargetFilenameGenerator;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.Spy;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class CommunicationsDmlssUploadTransmitManagerTest {
    @Mock
    private TransmitPropertyRecord transmitPropertyRecord;
    @Mock
    private TransmitPropertyCommunicationsDao transmitPropertyCommunicationsDao;
    @Mock
    private ResponseAuditManager responseAuditManager;
    @Mock
    private CommunicationsResponseManager communicationsResponseManager;
    @Mock
    private JSONUtil jsonUtil;

    /*
    @Mock
    private BaseHttpTransmitManager baseHttpTransmitManager;
    @Mock
    private CommunicationsQueueManager communicationsQueueManager;
    @Mock
    private CommunicationsResponseManager communicationsResponseManager;
    @Mock
    private ResponseAuditManager responseAuditManager;
    @Mock
    private EntityGlobalLocationNumberManager entityGlobalLocationNumberManager;
    @Mock
    private TargetFilenameGenerator targetFilenameGenerator;
    @Mock
    private JSONUtil jsonUtil;

     */

    @Spy
    @InjectMocks
    private CommunicationsDmlssUploadTransmitManager spy;

    @Before
    public void setup() {

        MockitoAnnotations.openMocks(this);

        TransmitHeaderField dmlssAuthTokenHeaders = new TransmitHeaderField();
        dmlssAuthTokenHeaders.name = "Accept";
        dmlssAuthTokenHeaders.value = "application/json";

        transmitPropertyRecord.callMaximumTimeoutSeconds = 900;
        transmitPropertyRecord.connectionTimeoutSeconds = 300;
        transmitPropertyRecord.daasProperties = new DaasProperties();
        transmitPropertyRecord.daasProperties.urlPattern = "https://<ip>/msg_data/certsubmit?channel=<account>";
        transmitPropertyRecord.daasProperties.primaryIp = "000.000.000.000";
        transmitPropertyRecord.daasProperties.secondaryIp = "000.000.000.000";
        transmitPropertyRecord.daasProperties.interfaceEnabled = true;
        transmitPropertyRecord.daasProperties.x12TestIndicator = true;
        transmitPropertyRecord.dmlssAuthTokenHeaders = new ArrayList<>();
        transmitPropertyRecord.dmlssAuthTokenHeaders.add(dmlssAuthTokenHeaders);
        transmitPropertyRecord.dmlssAuthTokenRequestBody = "username=use-dn&password=use-dn&grant_type=password&client_id=DMLES";
        transmitPropertyRecord.dmlssAuthTokenUrlPattern = "https://<ip>/Auth/GetAuthToken";
        transmitPropertyRecord.dmlssRestApiHeaders = new ArrayList<>();
        transmitPropertyRecord.dmlssRestApiHeaders.add(dmlssAuthTokenHeaders);
        transmitPropertyRecord.httpRetries = 3;
        transmitPropertyRecord.maximoUrl = "https://maximo.navfac.navy.mil/meaweb/esqueue/inCustomer/IntCustomerInboundIface";
        transmitPropertyRecord.transportLayerSecurityProtocol = "TLSv1.2";
    }

    @Test
    public void transmitPurchaseOrderTest() {
        PurchaseOrderSubmitRequest purchaseOrderSubmitRequest = new PurchaseOrderSubmitRequest();
        purchaseOrderSubmitRequest.orderObject = new OrderObject();
        purchaseOrderSubmitRequest.orderObject.senderId = "116915693";
        purchaseOrderSubmitRequest.orderObject.sellerEntity = new EntityGlobalLocationNumber();
        purchaseOrderSubmitRequest.orderObject.sellerEntity.primaryIp = "https://<ip>/dmlss/ecxml/Upload";
        purchaseOrderSubmitRequest.dmlssHost = new DmlssHost();
        purchaseOrderSubmitRequest.dmlssHost.ip = "test";
        purchaseOrderSubmitRequest.imageData = new ImageData();
        purchaseOrderSubmitRequest.imageData.beforeImage = "{}";
        purchaseOrderSubmitRequest.imageData.afterImage = "<?xml version=\"1.0\" encoding=\"UTF-8\"?><DaascEnvelope RemoveEnvelope=\"false\"><DaascRoute><Sender>868939141</Sender><SenderType>01</SenderType><Receiver>116915693</Receiver><ReceiverType>01</ReceiverType><ApplicationSender>7038453800</ApplicationSender><Document>AFRB</Document></DaascRoute><Payload><XmlInterfaceDocument xmlns=\"JMLFDC\"><DocumentHeader interfaceVersionNumber=\"1.0\"><ContentVersion interfaceName=\"MILSTRIP\" interfaceVersionNumber=\"1.0\"/></DocumentHeader><DocumentContent><MilstripRecords><MilstripRecord><DIC>A0A</DIC><RIC>GVB</RIC><MediaStatusCd>S</MediaStatusCd><PackCd>CS</PackCd><Quantity>1</Quantity><DocumentNum>36523620970001</DocumentNum><SignalCd>A</SignalCd><FundCd>XP</FundCd><PriorityCd>13</PriorityCd><AdviceCd>2D</AdviceCd><PackPriceAmt>236.79</PackPriceAmt><ProductItemNum>VA1870SURGN95</ProductItemNum><ShortDescription>MASK RESP N95 FLT FOLD AURA DISP LF WHT</ShortDescription><Requestor>365236</Requestor></MilstripRecord></MilstripRecords></DocumentContent></XmlInterfaceDocument></Payload></DaascEnvelope>";
        purchaseOrderSubmitRequest.communicationResponse = new CommunicationResponse();
        purchaseOrderSubmitRequest.communicationResponse.responseType = ERequestType.ORDER;
        purchaseOrderSubmitRequest.communicationResponse.responseSubtype = ERequestSubtype.ORDER_REACHBACK;
        purchaseOrderSubmitRequest.communicationResponse.owningOrgRef = new Organization().getRef();
        purchaseOrderSubmitRequest.communicationResponse.requestUuid = "111-222-333";
        CommunicationResponse commResponse = new CommunicationResponse();

        when(transmitPropertyCommunicationsDao.getTransmitPropertyRecord()).thenReturn(transmitPropertyRecord);

        doReturn(commResponse)
                .when(spy)
                .attemptTransmit(
                        any(PurchaseOrderSubmitRequest.class),
                        any(TransmitPropertyRecord.class));

        spy.transmitPurchaseOrder(purchaseOrderSubmitRequest);

        verify(spy).attemptTransmit(
                any(PurchaseOrderSubmitRequest.class),
                any(TransmitPropertyRecord.class));
    }
}
