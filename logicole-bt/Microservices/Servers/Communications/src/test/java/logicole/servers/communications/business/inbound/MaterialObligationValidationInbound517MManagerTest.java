package logicole.servers.communications.business.inbound;

import logicole.common.general.util.JSONUtil;
import logicole.servers.communications.business.X12DocumentManager;
import logicole.servers.communications.business.translation.datamodel.LowLevelInboundTranslationResponse;
import logicole.servers.communications.business.translation.managers.inbound.MaterialObligationValidationInbound517MManager;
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
public class MaterialObligationValidationInbound517MManagerTest {
    @Mock
    private X12DocumentManager x12DocumentManager;
    @Mock
    private EdiValidationManager ediValidationManager;

    @Spy
    @InjectMocks
    private MaterialObligationValidationInbound517MManager spy;

    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void translateInboundMaterialObligationTest() {
        LowLevelInboundTranslationResponse response = new LowLevelInboundTranslationResponse();
        String ediDocument = "ISA*00*0000000000*00*0000000000*10*S36121         *01*855023735      *200416*0926*U*00401*139214477*0*P*\u001F\u001CGS*MV*S36121*855023735*20200416*092600*139214477*X*004010\u001CST*517*0001\u001CBR*00*AN*20200416****X7*0101*092600*XM*001\u001CG62*CA*20200416\u001CG62*64*20200531\u001CLM*DF\u001CLQ*0*AN9\u001CN1*Z4**M4*GSA**FR\u001CN1*ZR**10*N68096**TO\u001CQTY*63*50*EA\u001CN9*TN*N6809640074416\u001CN9*NS*7510002449145\u001CG62*17*20210115\u001CLM*DF\u001CLQ*0*AN1\u001CLQ*81*BV\u001CLQ*COG*9Q\u001CLQ*DE*A\u001CLQ*DF*S\u001CLQ*79*13\u001CFA1*DN*D340\u001CFA2*B5*ZE\u001CSE*22*0001\u001CGE*1*139214477\u001CIEA*1*139214477\u001C\n";
        String responseInfo = null;
        JSONUtil jsonUtil = new JSONUtil();

        when(x12DocumentManager.fixControlCharacters(ediDocument)).thenReturn(ediDocument);
        when(x12DocumentManager.parseX12Document(ediDocument)).thenCallRealMethod();

        response = spy.translateInboundMaterialObligation(ediDocument);

        assertTrue(response.translationErrors.isEmpty());
    }

    @Test
    public void translateInboundMaterialObligationFalseTest() {
        LowLevelInboundTranslationResponse response = new LowLevelInboundTranslationResponse();
        String ediDocument = "ISA*00*0000000000*00*0000000000*10*S36121         *01*855023735      *200416*0926*U*00401*139214477*0*P*\u001F\u001CGS*MV*S36121*855023735*20200416*092600*139214477*X*004010\u001CST*517*0001\u001CBR*00*AN*20200416****X7*0101*092600*XM*001\u001CG62*CA*20200416\u001CG62*64*20200531\u001CLM*DF\u001CLQ*0*AN9\u001CN1*Z4**M4*GSA**FR\u001CN1*ZR**10*N68096**TO\u001CQTY*63*50*EA\u001CN9*TN*N6809640074416\u001CN9*NS*7510002449145\u001CG62*17*20210115\u001CLM*DF\u001CLQ*0*AN1\u001CLQ*81*BV\u001CLQ*COG*9Q\u001CLQ*DE*A\u001CLQ*DF*S\u001CLQ*79*13\u001CFA1*DN*D340\u001CFA2*B5*ZE\u001CSE*22*0001\u001CGE*1*139214477\u001CIEA*1*139214477\u001C\n";
        String responseInfo = null;
        JSONUtil jsonUtil = new JSONUtil();

        when(x12DocumentManager.fixControlCharacters(ediDocument)).thenReturn(ediDocument);
        when(x12DocumentManager.parseX12Document(ediDocument)).thenCallRealMethod();

        response = spy.translateInboundMaterialObligation(ediDocument, false);

        assertTrue(response.translationErrors.isEmpty());
    }

    @Test
    public void translateInboundMaterialObligationTrueTest() {
        LowLevelInboundTranslationResponse response = new LowLevelInboundTranslationResponse();
        String ediDocument = "ISA*00*0000000000*00*0000000000*10*S36121         *01*855023735      *200416*0926*U*00401*139214477*0*P*\u001F\u001CGS*MV*S36121*855023735*20200416*092600*139214477*X*004010\u001CST*517*0001\u001CBR*00*AN*20200416****X7*0101*092600*XM*001\u001CG62*CA*20200416\u001CG62*64*20200531\u001CLM*DF\u001CLQ*0*AN9\u001CN1*Z4**M4*GSA**FR\u001CN1*ZR**10*N68096**TO\u001CQTY*63*50*EA\u001CN9*TN*N6809640074416\u001CN9*NS*7510002449145\u001CG62*17*20210115\u001CLM*DF\u001CLQ*0*AN1\u001CLQ*81*BV\u001CLQ*COG*9Q\u001CLQ*DE*A\u001CLQ*DF*S\u001CLQ*79*13\u001CFA1*DN*D340\u001CFA2*B5*ZE\u001CSE*22*0001\u001CGE*1*139214477\u001CIEA*1*139214477\u001C\n";
        String responseInfo = null;
        JSONUtil jsonUtil = new JSONUtil();

        when(x12DocumentManager.fixControlCharacters(ediDocument)).thenReturn(ediDocument);
        when(x12DocumentManager.parseX12Document(ediDocument)).thenCallRealMethod();

        response = spy.translateInboundMaterialObligation(ediDocument, true);

        try {
            responseInfo = jsonUtil.serialize(response);

        } catch (IOException e) {
            System.out.println(e.getCause());
        }

//        System.out.println(responseInfo);

        assertTrue(responseInfo.contains("\"dmlssStyleResults\":[\"AN1GSAS7510002449145                   EA50   N6809640074416       AZE      1320200416BV                             20210115                                                    20200531\"]"));
    }
}
