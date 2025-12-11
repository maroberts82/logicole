package logicole.servers.communications.business.inbound;

import logicole.common.general.util.JSONUtil;
import logicole.servers.communications.business.X12DocumentManager;
import logicole.servers.communications.business.translation.datamodel.LowLevelInboundTranslationResponse;
import logicole.servers.communications.business.translation.managers.inbound.WarehouseShippingAdviceInboundEdi945Manager;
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
public class WarehouseShippingAdviceInboundEdi945ManagerTest {
    @Mock
    private X12DocumentManager x12DocumentManager;
    @Mock
    private EdiValidationManager ediValidationManager;

    @Spy
    @InjectMocks
    private WarehouseShippingAdviceInboundEdi945Manager spy;

    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void translateInboundWarehouseShippingAdviceTest() {
        LowLevelInboundTranslationResponse response = new LowLevelInboundTranslationResponse();
        String ediDocument = "ISA*00*0000000000*00*0000000000*10*S36121         *01*870181997      *200302*1104*U*00401*896610400*0*P*\u001F\u001CGS*SW*S36121*870181997*20200302*1104*896610400*X*004010\u001CST*945*0001\u001CW06*J**********NL*A6\u001CN1*GP**M4*SGA**FR\u001CG62*BB*20200302*W*110400\u001CLX*1\u001CW12*UR******ZZ*NNSN\u001CN9*TN*FM565500078001\u001CG62*09*20200302\u001CQTY*01*23*EA\u001CN1*Z4**M4*EEN**TO\u001CLM*DF\u001CLQ*0*AE6\u001CLQ*81*BF\u001CLQ*AK*111\u001CSE*15*0001\u001CGE*1*896610400\u001CIEA*1*896610400\u001C\n";
        String responseInfo = null;
        JSONUtil jsonUtil = new JSONUtil();

        when(x12DocumentManager.fixControlCharacters(ediDocument)).thenReturn(ediDocument);
        when(x12DocumentManager.parseX12Document(ediDocument)).thenCallRealMethod();

        response = spy.translateInboundWarehouseShippingAdvice(ediDocument);

        assertTrue(response.translationErrors.isEmpty());
    }

    @Test
    public void translateInboundWarehouseShippingAdviceFalseTest() {
        LowLevelInboundTranslationResponse response = new LowLevelInboundTranslationResponse();
        String ediDocument = "ISA*00*0000000000*00*0000000000*10*S36121         *01*870181997      *200302*1104*U*00401*896610400*0*P*\u001F\u001CGS*SW*S36121*870181997*20200302*1104*896610400*X*004010\u001CST*945*0001\u001CW06*J**********NL*A6\u001CN1*GP**M4*SGA**FR\u001CG62*BB*20200302*W*110400\u001CLX*1\u001CW12*UR******ZZ*NNSN\u001CN9*TN*FM565500078001\u001CG62*09*20200302\u001CQTY*01*23*EA\u001CN1*Z4**M4*EEN**TO\u001CLM*DF\u001CLQ*0*AE6\u001CLQ*81*BF\u001CLQ*AK*111\u001CSE*15*0001\u001CGE*1*896610400\u001CIEA*1*896610400\u001C\n";
        String responseInfo = null;
        JSONUtil jsonUtil = new JSONUtil();

        when(x12DocumentManager.fixControlCharacters(ediDocument)).thenReturn(ediDocument);
        when(x12DocumentManager.parseX12Document(ediDocument)).thenCallRealMethod();

        response = spy.translateInboundWarehouseShippingAdvice(ediDocument, false);

        assertTrue(response.translationErrors.isEmpty());
    }

    @Test
    public void translateInboundWarehouseShippingAdviceTrueTest() {
        LowLevelInboundTranslationResponse response = new LowLevelInboundTranslationResponse();
        String ediDocument = "ISA*00*0000000000*00*0000000000*10*S36121         *01*870181997      *200302*1104*U*00401*896610400*0*P*\u001F\u001CGS*SW*S36121*870181997*20200302*1104*896610400*X*004010\u001CST*945*0001\u001CW06*J**********NL*A6\u001CN1*GP**M4*SGA**FR\u001CG62*BB*20200302*W*110400\u001CLX*1\u001CW12*UR******ZZ*NNSN\u001CN9*TN*FM565500078001\u001CG62*09*20200302\u001CQTY*01*23*EA\u001CN1*Z4**M4*EEN**TO\u001CLM*DF\u001CLQ*0*AE6\u001CLQ*81*BF\u001CLQ*AK*111\u001CSE*15*0001\u001CGE*1*896610400\u001CIEA*1*896610400\u001C\n";
        String responseInfo = null;
        JSONUtil jsonUtil = new JSONUtil();

        when(x12DocumentManager.fixControlCharacters(ediDocument)).thenReturn(ediDocument);
        when(x12DocumentManager.parseX12Document(ediDocument)).thenCallRealMethod();

        response = spy.translateInboundWarehouseShippingAdvice(ediDocument, true);

        try {
            responseInfo = jsonUtil.serialize(response);

        } catch (IOException e) {
            System.out.println(e.getCause());
        }

//        System.out.println(responseInfo);

        assertTrue(responseInfo.contains("\"dmlssStyleResults\":[\"945NL81 BF                            FM565500078001                                               09 20200302\"]"));
    }
}
