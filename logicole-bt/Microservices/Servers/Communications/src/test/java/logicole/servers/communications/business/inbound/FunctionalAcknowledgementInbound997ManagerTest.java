package logicole.servers.communications.business.inbound;

import logicole.common.general.util.JSONUtil;
import logicole.servers.communications.business.X12DocumentManager;
import logicole.servers.communications.business.translation.datamodel.LowLevelInboundTranslationResponse;
import logicole.servers.communications.business.translation.managers.inbound.FunctionalAcknowledgementInbound997Manager;
import logicole.servers.communications.business.translation.utility.EdiValidationManager;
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
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class FunctionalAcknowledgementInbound997ManagerTest {
    @Mock
    private X12DocumentManager x12DocumentManager;
    @Mock
    private EdiValidationManager ediValidationManager;

    @Spy
    @InjectMocks
    private FunctionalAcknowledgementInbound997Manager spy;

    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void translateInboundFunctionalAcknowledgementTest() {
        LowLevelInboundTranslationResponse response = new LowLevelInboundTranslationResponse();
        String ediDocument = "ISA\u001D00\u001D          \u001D00\u001D          \u001D10\u001DSL4701         \u001DZZ\u001DDMLSSBSMFA     \u001D200506\u001D0954\u001DU\u001D00401\u001D008978636\u001D0\u001DP\u001D\u001F\u001CGS\u001DFA\u001DSL4701\u001D170217061\u001D20200506\u001D095405\u001D8978636\u001DX\u001D004010\u001CST\u001D997\u001D0001\u001CAK1\u001DMD\u001D18631764\u001CAK2\u001D527\u001D0001\u001CAK5\u001DA\u001CAK9\u001DA\u001D1\u001D1\u001D1\u001CSE\u001D6\u001D0001\u001CGE\u001D1\u001D8978636\u001CIEA\u001D1\u001D008978636\u001C\n";
        String responseInfo = null;
        JSONUtil jsonUtil = new JSONUtil();

        when(x12DocumentManager.fixControlCharacters(ediDocument)).thenReturn(ediDocument);
        when(x12DocumentManager.parseX12Document(ediDocument)).thenCallRealMethod();

        response = spy.translateInboundFunctionalAcknowledgement(ediDocument);

        assertTrue(response.translationErrors.isEmpty());
    }

    @Test
    public void translateInboundFunctionalAcknowledgementFalseTest() {
        LowLevelInboundTranslationResponse response = new LowLevelInboundTranslationResponse();
        String ediDocument = "ISA\u001D00\u001D          \u001D00\u001D          \u001D10\u001DSL4701         \u001DZZ\u001DDMLSSBSMFA     \u001D200506\u001D0954\u001DU\u001D00401\u001D008978636\u001D0\u001DP\u001D\u001F\u001CGS\u001DFA\u001DSL4701\u001D170217061\u001D20200506\u001D095405\u001D8978636\u001DX\u001D004010\u001CST\u001D997\u001D0001\u001CAK1\u001DMD\u001D18631764\u001CAK2\u001D527\u001D0001\u001CAK5\u001DA\u001CAK9\u001DA\u001D1\u001D1\u001D1\u001CSE\u001D6\u001D0001\u001CGE\u001D1\u001D8978636\u001CIEA\u001D1\u001D008978636\u001C\n";
        String responseInfo = null;
        JSONUtil jsonUtil = new JSONUtil();

        when(x12DocumentManager.fixControlCharacters(ediDocument)).thenReturn(ediDocument);
        when(x12DocumentManager.parseX12Document(ediDocument)).thenCallRealMethod();

        response = spy.translateInboundFunctionalAcknowledgement(ediDocument, false);

        assertTrue(response.translationErrors.isEmpty());
    }

    @Test
    public void translateInboundFunctionalAcknowledgementTrueTest() {
        LowLevelInboundTranslationResponse response = new LowLevelInboundTranslationResponse();
        String ediDocument = "ISA\u001D00\u001D          \u001D00\u001D          \u001D10\u001DSL4701         \u001DZZ\u001DDMLSSBSMFA     \u001D200506\u001D0954\u001DU\u001D00401\u001D008978636\u001D0\u001DP\u001D\u001F\u001CGS\u001DFA\u001DSL4701\u001D170217061\u001D20200506\u001D095405\u001D8978636\u001DX\u001D004010\u001CST\u001D997\u001D0001\u001CAK1\u001DMD\u001D18631764\u001CAK2\u001D527\u001D0001\u001CAK5\u001DA\u001CAK9\u001DA\u001D1\u001D1\u001D1\u001CSE\u001D6\u001D0001\u001CGE\u001D1\u001D8978636\u001CIEA\u001D1\u001D008978636\u001C\n";
        String responseInfo = null;
        JSONUtil jsonUtil = new JSONUtil();

        when(x12DocumentManager.fixControlCharacters(ediDocument)).thenReturn(ediDocument);
        when(x12DocumentManager.parseX12Document(ediDocument)).thenCallRealMethod();

        response = spy.translateInboundFunctionalAcknowledgement(ediDocument, true);

        try {
            responseInfo = jsonUtil.serialize(response);

        } catch (IOException e) {
            System.out.println(e.getCause());
        }

//        System.out.println(responseInfo);

        assertTrue(responseInfo.contains("\"dmlssStyleResults\":[\"SL4701         MD0186317645270001     AA000001000001000001\"]"));
    }
}
