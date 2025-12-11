package logicole.servers.communications.business;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

import logicole.common.datamodels.communications.ImageData.ImageData;
import logicole.common.datamodels.communications.TransmitConstants;
import logicole.common.datamodels.communications.audit.ResponseAudit;
import logicole.common.datamodels.communications.response.CommunicationsMaximoResponse;
import logicole.common.datamodels.communications.transmitproperty.DaasProperties;
import logicole.common.datamodels.communications.transmitproperty.TransmitHeaderField;
import logicole.common.datamodels.communications.transmitproperty.TransmitPropertyRecord;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.logging.ILogger;
import logicole.common.general.util.JSONUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.servers.communications.dao.TransmitPropertyCommunicationsDao;
import logicole.servers.communications.httpclient.HttpClientFactory;
import logicole.servers.communications.utils.TargetFilenameGenerator;
import org.bson.types.ObjectId;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.Spy;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;

@RunWith(MockitoJUnitRunner.class)
public class CommunicationsMaximoTransmitManagerTest {
    @Mock
    private JSONUtil jsonUtil;
    @Mock
    private StringUtil stringUtil;
    @Mock
    private CommunicationsQueueManager communicationsQueueManager;
    @Mock
    private ImageData imageData;
    @Mock
    private CommunicationsAdminManager communicationsAdminManager;
    @Mock
    private CommunicationsMaximoResponse communicationsMaximoResponse;
    @Mock
    private ILogger logger;
    @Mock
    private BaseHttpTransmitManager baseHttpTransmitManager;
    @Mock
    private TransmitPropertyCommunicationsDao transmitPropertyCommunicationsDao;
    @Mock
    private TransmitPropertyRecord transmitPropertyRecord;
    @Mock
    private TargetFilenameGenerator targetFilenameGenerator;
    @Mock
    private HttpClientFactory httpClientFactory;
    @Mock
    private CommunicationsResponseManager communicationsResponseManager;
    @Mock
    private ResponseAuditManager responseAuditManager;

    @Spy
    @InjectMocks
    private CommunicationsMaximoTransmitManager spy;

    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);

        imageData.afterImage = "this is the after image data";
        imageData.beforeImage = "this is the before image data";
        imageData.setId("5b86875231a75b357093075b");
        imageData.responseUuid = "5293fb29-bc78-4694-aaf3-767084d7c9ba";
    }

    @Test
    public void transmitMaximoWorkRequestExternalCommunicationsDisabledTest() {
        ResponseAudit responseAudit = new ResponseAudit();
        String responseString;
        TransmitHeaderField dmlssAuthTokenHeaders = new TransmitHeaderField();
        dmlssAuthTokenHeaders.name = "Accept";
        dmlssAuthTokenHeaders.value = "application/json";

        TransmitPropertyRecord transmitPropertyRecord = new TransmitPropertyRecord();
        transmitPropertyRecord.setId("5c3c9655fb3cafbb637acfad");
        transmitPropertyRecord.callMaximumTimeoutSeconds = 900;
        transmitPropertyRecord.connectionTimeoutSeconds = 300;
        transmitPropertyRecord.externalCommsInd = false;
        transmitPropertyRecord.dmlssAuthTokenHeaders = new ArrayList<>();
        transmitPropertyRecord.dmlssAuthTokenHeaders.add(dmlssAuthTokenHeaders);
        transmitPropertyRecord.dmlssAuthTokenRequestBody = "username=use-dn&password=use-dn&grant_type=password&client_id=DMLES";
        transmitPropertyRecord.dmlssAuthTokenUrlPattern = "https://<ip>/Auth/GetAuthToken";
        transmitPropertyRecord.dmlssRestApiHeaders = new ArrayList<>();
        transmitPropertyRecord.dmlssRestApiHeaders.add(dmlssAuthTokenHeaders);
        transmitPropertyRecord.httpRetries = 3;
        transmitPropertyRecord.maximoUrl = "https://maximo.navfac.navy.mil/meaweb/esqueue/inCustomer/IntCustomerInboundIface";
        transmitPropertyRecord.transportLayerSecurityProtocol = "TLSv1.2";
        transmitPropertyRecord._id = ObjectId.get();

        when(spy.getTransmitPropertyRecord()).thenReturn(transmitPropertyRecord);
        when(responseAuditManager.auditMaximo(communicationsMaximoResponse)).thenReturn(responseAudit);
        when(communicationsResponseManager.saveMaximoResponse(any(CommunicationsMaximoResponse.class))).thenReturn(communicationsMaximoResponse);

        responseString = spy.transmitMaximoWorkRequest(communicationsMaximoResponse);

        Assert.assertEquals(TransmitConstants.TRANSMIT_FAILED, communicationsMaximoResponse.transmissionStatus);
        Assert.assertTrue(responseString.endsWith("External communications are disabled."));
    }

    @Test
    public void transmitMaximoWorkRequestExternalCommunicationsMissingDataTest() {
        ResponseAudit responseAudit = new ResponseAudit();
        String responseString;
        TransmitHeaderField dmlssAuthTokenHeaders = new TransmitHeaderField();
        dmlssAuthTokenHeaders.name = "Accept";
        dmlssAuthTokenHeaders.value = "application/json";

        TransmitPropertyRecord transmitPropertyRecord = new TransmitPropertyRecord();
        transmitPropertyRecord.setId("5c3c9655fb3cafbb637acfad");
        transmitPropertyRecord.callMaximumTimeoutSeconds = 900;
        transmitPropertyRecord.connectionTimeoutSeconds = 300;
        transmitPropertyRecord.externalCommsInd = true;
        transmitPropertyRecord.dmlssAuthTokenHeaders = new ArrayList<>();
        transmitPropertyRecord.dmlssAuthTokenHeaders.add(dmlssAuthTokenHeaders);
        transmitPropertyRecord.dmlssAuthTokenRequestBody = "username=use-dn&password=use-dn&grant_type=password&client_id=DMLES";
        transmitPropertyRecord.dmlssAuthTokenUrlPattern = "https://<ip>/Auth/GetAuthToken";
        transmitPropertyRecord.dmlssRestApiHeaders = new ArrayList<>();
        transmitPropertyRecord.dmlssRestApiHeaders.add(dmlssAuthTokenHeaders);
        transmitPropertyRecord.httpRetries = 3;
        transmitPropertyRecord.maximoUrl = "https://maximo.navfac.navy.mil/meaweb/esqueue/inCustomer/IntCustomerInboundIface";
        transmitPropertyRecord.transportLayerSecurityProtocol = "TLSv1.2";
        transmitPropertyRecord._id = ObjectId.get();

        when(spy.getTransmitPropertyRecord()).thenReturn(transmitPropertyRecord);
        when(responseAuditManager.auditMaximo(communicationsMaximoResponse)).thenReturn(responseAudit);
        when(communicationsResponseManager.saveMaximoResponse(any(CommunicationsMaximoResponse.class))).thenReturn(communicationsMaximoResponse);

        responseString = spy.transmitMaximoWorkRequest(communicationsMaximoResponse);

        Assert.assertEquals(TransmitConstants.TRANSMIT_FAILED, communicationsMaximoResponse.transmissionStatus);
        Assert.assertTrue(responseString.endsWith("Translated Maximo data is missing."));
    }

    @Test
    public void transmitMaximoWorkRequestTest() {
        ResponseAudit responseAudit = new ResponseAudit();
        CommunicationsMaximoResponse communicationsMaximoResponse = new CommunicationsMaximoResponse();
        communicationsMaximoResponse.payload = "phony xml";
        communicationsMaximoResponse.transmissionStatus = TransmitConstants.TRANSMIT_GOOD;
        communicationsMaximoResponse.transmissionStatusDetails = "Work request successfully transmitted to Maximo.";
        String responseString;
        TransmitHeaderField dmlssAuthTokenHeaders = new TransmitHeaderField();
        dmlssAuthTokenHeaders.name = "Accept";
        dmlssAuthTokenHeaders.value = "application/json";

        TransmitPropertyRecord transmitPropertyRecord = new TransmitPropertyRecord();
        transmitPropertyRecord.setId("5c3c9655fb3cafbb637acfad");
        transmitPropertyRecord.callMaximumTimeoutSeconds = 900;
        transmitPropertyRecord.connectionTimeoutSeconds = 300;
        transmitPropertyRecord.externalCommsInd = true;
        transmitPropertyRecord.dmlssAuthTokenHeaders = new ArrayList<>();
        transmitPropertyRecord.dmlssAuthTokenHeaders.add(dmlssAuthTokenHeaders);
        transmitPropertyRecord.dmlssAuthTokenRequestBody = "username=use-dn&password=use-dn&grant_type=password&client_id=DMLES";
        transmitPropertyRecord.dmlssAuthTokenUrlPattern = "https://<ip>/Auth/GetAuthToken";
        transmitPropertyRecord.dmlssRestApiHeaders = new ArrayList<>();
        transmitPropertyRecord.dmlssRestApiHeaders.add(dmlssAuthTokenHeaders);
        transmitPropertyRecord.httpRetries = 3;
        transmitPropertyRecord.maximoUrl = "https://maximo.navfac.navy.mil/meaweb/esqueue/inCustomer/IntCustomerInboundIface";
        transmitPropertyRecord.transportLayerSecurityProtocol = "TLSv1.2";
        transmitPropertyRecord._id = ObjectId.get();

        when(spy.getTransmitPropertyRecord()).thenReturn(transmitPropertyRecord);
        doReturn(communicationsMaximoResponse).when(spy).sendMaximoData(
            eq(communicationsMaximoResponse),
            eq(transmitPropertyRecord),
            anyString());
        when(responseAuditManager.auditMaximo(communicationsMaximoResponse)).thenReturn(responseAudit);
        when(communicationsResponseManager.saveMaximoResponse(any(CommunicationsMaximoResponse.class))).thenReturn(communicationsMaximoResponse);

        responseString = spy.transmitMaximoWorkRequest(communicationsMaximoResponse);

        verify(spy).sendMaximoData(
            eq(communicationsMaximoResponse),
            eq(transmitPropertyRecord),
            anyString());

        Assert.assertTrue(responseString.equalsIgnoreCase("TMTGOOD - Work request successfully transmitted to Maximo."));
    }
}
