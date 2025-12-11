package logicole.servers.communications.business.inbound;

import logicole.common.general.util.JSONUtil;
import logicole.servers.communications.business.X12DocumentManager;
import logicole.servers.communications.business.translation.datamodel.LowLevelInboundTranslationResponse;
import logicole.servers.communications.business.translation.managers.inbound.PurchaseOrderChangeAcknowledgementEdi865Manager;
import logicole.servers.communications.business.translation.utility.EdiValidationManager;
import logicole.servers.communications.business.translation.utility.UnitOfMeasureManager;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.Spy;
import org.mockito.junit.MockitoJUnitRunner;

import java.io.IOException;

import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class PurchaseOrderChangeAcknowledgementEdi865ManagerTest {
    @Mock
    private UnitOfMeasureManager unitOfMeasureManager;
    @Mock
    private X12DocumentManager x12DocumentManager;
    @Mock
    private EdiValidationManager ediValidationManager;

    @Spy
    @InjectMocks
    private PurchaseOrderChangeAcknowledgementEdi865Manager spy;

    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void translatePurchaseOrderChangeAcknowledgementTest() {
        LowLevelInboundTranslationResponse response = new LowLevelInboundTranslationResponse();
        String ediDocument = "ISA^00^          ^00^          ^01^943561654      ^ZZ^DTDN           ^200410^1635^U^00401^115291183^0^P^>\n" +
            "GS^CA^943561654^097696017^20200410^1635^8239589^X^004010\n" +
            "ST^865^395890002\n" +
            "BCA^00^AC^SPE2DV17D0610^SPE2DV20FFMYH^^20200330\n" +
            "N1^SE^^1^943561654\n" +
            "N1^BY^^1^097696017\n" +
            "POC^1^QD^30^0^CA^80.52^^VC^999013385\n" +
            "POC^2^QD^36^0^CA^73.92^^VC^999018228\n" +
            "CTT^2\n" +
            "SE^8^395890002\n" +
            "GE^1^8239589\n" +
            "IEA^1^115291183";
        String responseInfo = null;
        JSONUtil jsonUtil = new JSONUtil();

        when(x12DocumentManager.fixControlCharacters(ediDocument)).thenReturn(ediDocument);
        when(x12DocumentManager.parseX12Document(ediDocument)).thenCallRealMethod();
        when(unitOfMeasureManager.getDodUnitOfMeasureByAnsiUnitOfMeasure(anyString())).thenReturn("CS");

        response = spy.translatePurchaseOrderChangeAcknowledgement(ediDocument);

        assertTrue(response.translationErrors.isEmpty());
    }

    @Test
    public void translatePurchaseOrderChangeAcknowledgementFalseTest() {
        LowLevelInboundTranslationResponse response = new LowLevelInboundTranslationResponse();
        String ediDocument = "ISA^00^          ^00^          ^01^943561654      ^ZZ^DTDN           ^200410^1635^U^00401^115291183^0^P^>\n" +
            "GS^CA^943561654^097696017^20200410^1635^8239589^X^004010\n" +
            "ST^865^395890002\n" +
            "BCA^00^AC^SPE2DV17D0610^SPE2DV20FFMYH^^20200330\n" +
            "N1^SE^^1^943561654\n" +
            "N1^BY^^1^097696017\n" +
            "POC^1^QD^30^0^CA^80.52^^VC^999013385\n" +
            "POC^2^QD^36^0^CA^73.92^^VC^999018228\n" +
            "CTT^2\n" +
            "SE^8^395890002\n" +
            "GE^1^8239589\n" +
            "IEA^1^115291183";
        String responseInfo = null;
        JSONUtil jsonUtil = new JSONUtil();

        when(x12DocumentManager.fixControlCharacters(ediDocument)).thenReturn(ediDocument);
        when(x12DocumentManager.parseX12Document(ediDocument)).thenCallRealMethod();
        when(unitOfMeasureManager.getDodUnitOfMeasureByAnsiUnitOfMeasure(anyString())).thenReturn("CS");

        response = spy.translatePurchaseOrderChangeAcknowledgement(ediDocument, false);

        assertTrue(response.translationErrors.isEmpty());
    }

    @Test
    public void translatePurchaseOrderChangeAcknowledgementTrueTest() {
        LowLevelInboundTranslationResponse response = new LowLevelInboundTranslationResponse();
        String ediDocument = "ISA|00|          |00|          |01|006906614P     |ZZ|DMLSS          |200220|1400|U|00401|990496918|0|P|>~GS|CA|006906614P|499000990|20200220|1400|13|X|004010~ST|865|0001~BCA|00|AC|SPE2DX15D6905|SPE2DX19F3FWP||20200220~N1|BY||1|499000990~N1|SE||1|006906614~POC|3|QD|2|0|EA|||N4|63323001002~REF|PL|V797D70253~CTT|1~SE|8|0001~GE|1|13~IEA|1|990496918~";
        String responseInfo = null;
        JSONUtil jsonUtil = new JSONUtil();

        when(x12DocumentManager.fixControlCharacters(ediDocument)).thenReturn(ediDocument);
        when(x12DocumentManager.parseX12Document(ediDocument)).thenCallRealMethod();
        when(unitOfMeasureManager.getDodUnitOfMeasureByAnsiUnitOfMeasure(anyString())).thenReturn("CS");

        response = spy.translatePurchaseOrderChangeAcknowledgement(ediDocument, true);

        try {
            responseInfo = jsonUtil.serialize(response);

        } catch (IOException e) {
            System.out.println(e.getCause());
        }

//        System.out.println(responseInfo);

        assertTrue(responseInfo.contains("865    63323001002                     CS0                                            QD                                                       SPE2DX15D6905            SPE2DX19F3FWP      3                 NDC                                 "));
    }

}
