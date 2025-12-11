package logicole.servers.communications.business;

import logicole.common.datamodels.communications.EdiConstants;
import logicole.common.datamodels.communications.EntityGlobalLocationNumber;
import logicole.common.datamodels.communications.httpincomingwrapper.EInterfaceSystemType;
import logicole.common.datamodels.communications.httpincomingwrapper.EInterfaceType;
import logicole.common.datamodels.communications.httpincomingwrapper.HttpIncomingWrapper;
import logicole.common.datamodels.communications.pricelookup.InboundTranslationResponse;
import logicole.common.datamodels.communications.x12.SeparatorStatusResponse;
import logicole.common.datamodels.communications.x12.X12Document;
import logicole.common.datamodels.communications.x12.X12Segment;
import logicole.common.datamodels.communications.x12.X12TranslationWrapper;
import logicole.common.datamodels.user.CurrentUserBtRef;
import logicole.common.general.util.JSONUtil;
import logicole.common.servers.business.RequestData;
import logicole.servers.communications.dao.EntityGlobalLocationNumberDao;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.Spy;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.HashMap;

import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class DaasAcceptanceManagerTest {
    @Mock
    private X12DocumentManager x12DocumentManager;

    @Mock
    private X12Document x12Document;

    @Mock
    private X12Segment x12Segment;

    @Mock
    private RequestData requestData;

    @Mock
    private EntityGlobalLocationNumberManager entityGlobalLocationNumberManager;
    @Mock
    private EntityGlobalLocationNumberDao entityGlobalLocationNumberDao;
    @Mock
    private DaasAcceptanceManager daasAcceptanceManager;
    @Mock
    private JSONUtil jsonUtil;
    @Mock
    private CommunicationsQueueManager communicationsQueueManager;

    @Spy
    @InjectMocks
    private DaasAcceptanceManager spy;

    @Before
    public void setup() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    public void acceptExternalEdiAcceptedTest() {
        String ediDocument = "ISA^00^          ^00^          ^01^007941230      ^01^040700445      ^200427^0909^U^00401^500024094^0^P^|~GS^PR^007941230^040700445^20200427^0909^20395^X^004010~ST^855^20395~BAK^00^AC^SPE2DV17D3000^20200427^SPE2DV20FC7EV^^^^20200427~N9^CR^W33BRA~N9^WF^USE~N9^FU^J0~N1^BY^^1^040700445~N1^SE^^1^007941230~N1^ST^^10^W33BRA~N1^BT^^10^W33BRA~PO1^1^2^EA^10.12^^VC^603413661056~ACK^IA^0^EA^068^20200504~N9^PL^SP020095H5020~N9^CH^13661056~N9^RQ^W33XTL01154351~PO1^2^2^EA^10.12^^VC^603413662067~ACK^IA^0^EA^068^20200504~N9^PL^SP020095H5020~N9^CH^13662067~N9^RQ^W33XTL01154352~CTT^2~SE^21^20395~GE^1^20395~IEA^1^500024094~";
        HttpIncomingWrapper wrapper = new HttpIncomingWrapper();
        wrapper.payload = ediDocument;
        wrapper.trackingId = "DAASID.001";
        SeparatorStatusResponse statusResponse = new SeparatorStatusResponse();
        statusResponse.separatorCount = 1;
        CurrentUserBtRef currentUserBtRef = new CurrentUserBtRef();
        currentUserBtRef.pkiDn = "xxxxxxxxx";
        EntityGlobalLocationNumber eGLN = new EntityGlobalLocationNumber();
        eGLN.entityIdentifier = "W36N0P";
        X12TranslationWrapper x12TranslationWrapper = new X12TranslationWrapper();
        String serializedWrapper = "";

        when(entityGlobalLocationNumberManager.getEntityGlobalLocationNumberByGln("040700445")).thenReturn(eGLN);
        when(x12DocumentManager.fixControlCharacters(wrapper.payload)).thenReturn(wrapper.payload);
        when(x12DocumentManager.parseX12Document(wrapper.payload)).thenCallRealMethod();
        when(x12DocumentManager.splitX12Document(wrapper.payload, wrapper.trackingId)).thenReturn(statusResponse);
        when(requestData.hasCurrentUserRef()).thenReturn(true);
        when(requestData.getCurrentUserRef()).thenReturn(currentUserBtRef);

        String response = spy.acceptExternalEdiDocument(wrapper);

        assertTrue(response.contains("accepted"));
    }

    @Test
    public void acceptExternalEdiRejectedTest() {
        String ediDocument = "ISA^00^          ^00^          ^01^007941230      ^01^040700445      ^200427^0909^U^00401^500024094^0^P^|~GS^PR^007941230^040700445^20200427^0909^20395^X^004010~ST^855^20395~BAK^00^AC^SPE2DV17D3000^20200427^SPE2DV20FC7EV^^^^20200427~N9^CR^W33BRA~N9^WF^USE~N9^FU^J0~N1^BY^^1^040700445~N1^SE^^1^007941230~N1^ST^^10^W33BRA~N1^BT^^10^W33BRA~PO1^1^2^EA^10.12^^VC^603413661056~ACK^IA^0^EA^068^20200504~N9^PL^SP020095H5020~N9^CH^13661056~N9^RQ^W33XTL01154351~PO1^2^2^EA^10.12^^VC^603413662067~ACK^IA^0^EA^068^20200504~N9^PL^SP020095H5020~N9^CH^13662067~N9^RQ^W33XTL01154352~CTT^2~SE^21^20395~GE^1^20395~IEA^1^500024094~";
        HttpIncomingWrapper wrapper = new HttpIncomingWrapper();
        wrapper.payload = ediDocument;
        wrapper.trackingId = "DAASID.001";
        SeparatorStatusResponse statusResponse = new SeparatorStatusResponse();
        statusResponse.separatorCount = -100;

        when(x12DocumentManager.fixControlCharacters(wrapper.payload)).thenReturn(wrapper.payload);
        when(x12DocumentManager.parseX12Document(wrapper.payload)).thenCallRealMethod();
        when(x12DocumentManager.splitX12Document(wrapper.payload, wrapper.trackingId)).thenReturn(statusResponse);

        String response = spy.acceptExternalEdiDocument(wrapper);

        assertTrue(response.contains("rejected"));
    }

    @Test
    public void acceptExternalEdiDataTest() {
        HttpIncomingWrapper wrapper = new HttpIncomingWrapper();
        wrapper.siteId = "FM5655";
        wrapper.trackingId = "DAASCEDIINA.080521";
        wrapper.interfaceType = EInterfaceType.EDI;
        wrapper.interfaceSystem = EInterfaceSystemType.EDI;
        wrapper.payload = "ISA\u001D00\u001D          \u001D00\u001D          \u001D01\u001D883533879      \u001DZZ\u001DGOVDP          \u001D210804\u001D1524\u001DU\u001D00401\u001D000233453\u001D0\u001DP\u001D\u001F\u001CGS\u001DPR\u001D883533879\u001D170217061\u001D20210804\u001D1524\u001D233453\u001DX\u001D004010\u001CST\u001D855\u001D334530001\u001CBAK\u001D00\u001DAC\u001DSPE2DX15D9239\u001D20210730\u001DSPE2DX21FNVKJ\u001D\u001D\u001D\u001D20210804\u001CN9\u001DCR\u001DYMEONC\u001CN9\u001DWF\u001DDRS\u001CN9\u001DFU\u001DJ1\u001CN1\u001DSE\u001D\u001D1\u001D883533879\u001CN1\u001DBY\u001D\u001D1\u001D170217061\u001CN1\u001DBT\u001D\u001D10\u001DW81NWY\u001CN1\u001DST\u001D\u001D10\u001DW81NWY\u001CPO1\u001D1\u001D12\u001DEA\u001D786.38\u001D\u001DN4\u001D50242021501\u001CACK\u001DIA\u001D0\u001DEA\u001D068\u001D20210804\u001CN9\u001DPL\u001DV797D60724DR\u001CN9\u001DRQ\u001DW81NWY12115505\u001CN9\u001DCH\u001D50242021501\u001CCTT\u001D1\u001CSE\u001D16\u001D334530001\u001CST\u001D855\u001D334530002\u001CBAK\u001D00\u001DAC\u001DSPE2DX15D9239\u001D20210730\u001DSPE2DX21FNVKH\u001D\u001D\u001D\u001D20210804\u001CN9\u001DCR\u001DYMEONC\u001CN9\u001DWF\u001DDRS\u001CN9\u001DFU\u001DJ1\u001CN1\u001DSE\u001D\u001D1\u001D883533879\u001CN1\u001DBY\u001D\u001D1\u001D170217061\u001CN1\u001DBT\u001D\u001D10\u001DW81NWY\u001CN1\u001DST\u001D\u001D10\u001DW81NWY\u001CPO1\u001D1\u001D2\u001DEA\u001D5271.43\u001D\u001DN4\u001D50242071701\u001CACK\u001DIA\u001D0\u001DEA\u001D068\u001D20210804\u001CN9\u001DPL\u001DV797D60724B\u001CN9\u001DRQ\u001DW81NWY12115504\u001CN9\u001DCH\u001D50242071701\u001CCTT\u001D1\u001CSE\u001D16\u001D334530002\u001CGE\u001D2\u001D233453\u001CIEA\u001D1\u001D000233453\u001C";
        wrapper.forSap = false;
        SeparatorStatusResponse statusResponse = new SeparatorStatusResponse();
        statusResponse.x12Documents = new HashMap<>();
        statusResponse.x12DocumentBuffers = new HashMap<>();
        statusResponse.x12DocumentType = EdiConstants.DOCUMENT_TYPE_855;
        statusResponse.separatorCount = 1;
        CurrentUserBtRef currentUserBtRef = new CurrentUserBtRef();
        currentUserBtRef.pkiDn = "xxxxxxxxx";

        when(x12DocumentManager.parseX12Document(wrapper.payload)).thenCallRealMethod();
        when(x12DocumentManager.splitX12Document(wrapper.payload, wrapper.trackingId)).thenReturn(statusResponse);
        when(requestData.hasCurrentUserRef()).thenReturn(true);
        when(requestData.getCurrentUserRef()).thenReturn(currentUserBtRef);
        when(x12DocumentManager.fixControlCharacters(anyString())).thenReturn(wrapper.payload);

        InboundTranslationResponse response = spy.acceptExternalEdiData(wrapper);

        assertTrue(response.acceptanceStatement.contains("accepted"));
    }
}
