package logicole.servers.communications.business;

import logicole.common.datamodels.communications.EntityGlobalLocationNumber;
import logicole.common.datamodels.communications.ImageData.ImageData;
import logicole.common.datamodels.communications.ordering.OrderObject;
import logicole.common.datamodels.communications.response.CommunicationResponse;
import logicole.common.datamodels.communications.translationrequests.ERequestSubtype;
import logicole.common.datamodels.communications.translationrequests.PurchaseOrderSubmitRequest;
import logicole.common.datamodels.communications.transmitproperty.DaasProperties;
import logicole.common.datamodels.communications.transmitproperty.TransmitHeaderField;
import logicole.common.datamodels.communications.transmitproperty.TransmitPropertyRecord;
import logicole.common.datamodels.order.buyer.Buyer;
import logicole.common.datamodels.order.order.ExternalVendor;
import logicole.common.datamodels.order.order.OrderDTO;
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
public class CommunicationsDaasTransmitManagerTest {
    @Mock
    private TransmitPropertyRecord transmitPropertyRecord;
    @Mock
    private JSONUtil jsonUtil;
    @Mock
    private TransmitPropertyCommunicationsDao transmitPropertyCommunicationsDao;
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

    @Spy
    @InjectMocks
    private CommunicationsDaasTransmitManager spy;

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
        purchaseOrderSubmitRequest.order = new OrderDTO();
        purchaseOrderSubmitRequest.order.buyer = new Buyer();
        purchaseOrderSubmitRequest.order.buyer.managedByNodeRef = new OrganizationRef();
        purchaseOrderSubmitRequest.order.buyer.managedByNodeRef.nodeIdentifier = "FM4418";
        purchaseOrderSubmitRequest.orderObject = new OrderObject();
        purchaseOrderSubmitRequest.orderObject.systemId = "DLA";
        purchaseOrderSubmitRequest.communicationResponse = new CommunicationResponse();
        purchaseOrderSubmitRequest.componentElementSeparator = "*";
        purchaseOrderSubmitRequest.segmentTerminator = "~";
        purchaseOrderSubmitRequest.dataElementSeparator = "|";
        purchaseOrderSubmitRequest.externalVendor = new ExternalVendor();
        purchaseOrderSubmitRequest.customerContract = new CustomerContract();
        purchaseOrderSubmitRequest.orderDocumentType = ERequestSubtype.ORDER_850;
        purchaseOrderSubmitRequest.imageData = new ImageData();
        purchaseOrderSubmitRequest.imageData.afterImage = "stuff";
        CommunicationResponse commResponse = new CommunicationResponse();

        EntityGlobalLocationNumber externalEntity = new EntityGlobalLocationNumber();
        externalEntity.entityIdentifier = "DLA";

        EntityGlobalLocationNumber lcEntity = new EntityGlobalLocationNumber();
        lcEntity.x12Channel = "DMLSS-qlof-S";

        purchaseOrderSubmitRequest.communicationResponse.requestUuid = "111-222-333";

        when(transmitPropertyCommunicationsDao.getTransmitPropertyRecord()).thenReturn(transmitPropertyRecord);

        doReturn(commResponse)
                .when(spy)
                .attemptDaasTransmit(anyString(),
                        any(ImageData.class),
                        any(CommunicationResponse.class),
                        anyBoolean(),
                        any(TransmitPropertyRecord.class));

        spy.transmitPurchaseOrder(purchaseOrderSubmitRequest);

        verify(spy).attemptDaasTransmit(anyString(),
                any(ImageData.class),
                any(CommunicationResponse.class),
                anyBoolean(),
                any(TransmitPropertyRecord.class));
    }
}
