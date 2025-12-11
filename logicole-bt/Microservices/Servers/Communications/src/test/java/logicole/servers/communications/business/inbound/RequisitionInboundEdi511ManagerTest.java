package logicole.servers.communications.business.inbound;

import logicole.common.general.util.JSONUtil;
import logicole.servers.communications.business.X12DocumentManager;
import logicole.servers.communications.business.translation.datamodel.LowLevelInboundTranslationResponse;
import logicole.servers.communications.business.translation.managers.inbound.RequisitionInboundEdi511Manager;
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
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class RequisitionInboundEdi511ManagerTest {
    @Mock
    private X12DocumentManager x12DocumentManager;
    @Mock
    private EdiValidationManager ediValidationManager;
    @Mock
    private UnitOfMeasureManager unitOfMeasureManager;

    @Spy
    @InjectMocks
    private RequisitionInboundEdi511Manager spy;

    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void translateInboundRequisitionTest() {
        LowLevelInboundTranslationResponse response = new LowLevelInboundTranslationResponse();
        String ediDocument = "ISA*00*0000000000*00*0000000000*10*S36121         *01*691711550      *160909*1457*U*00401*100610196*0*P*>~GS*RN*S36121*691711550*20160909*1457*100610196*X*004010~ST*511*0002~BR*00*A0*20160909******145700~N1*OB**10*R55687**FR~LX*1~N9*TN*R556876253HM67~PO1**10*PK***FS*6510007822700*JP*1~DD*R*74~LM*DF~LQ*0*A01~LQ*A9*YNHM01~LQ*AL*777~LQ*DE*A~LQ*DF*S~LQ*COG*9B~LQ*78*EK5~LQ*79*05~N1*Z1**10*R55687~N1*BS**10*R55687~N1*Z4**M4*EDX**TO~FA1*DN*D340~FA2*B5*N7~FA2*A1*017~FA2*A2*000~FA2*A4*1804~FA2*A6*000~FA2*B2*70BD~SE*27*0002~GE*1*100610196~IEA*1*100610196~";
        String responseInfo = null;
        JSONUtil jsonUtil = new JSONUtil();

        when(x12DocumentManager.fixControlCharacters(ediDocument)).thenReturn(ediDocument);
        when(x12DocumentManager.parseX12Document(ediDocument)).thenCallRealMethod();

        response = spy.translateInboundRequisition(ediDocument);

        assertTrue(response.translationErrors.isEmpty());
    }

    @Test
    public void translateInboundRequisitionFalseTest() {
        LowLevelInboundTranslationResponse response = new LowLevelInboundTranslationResponse();
        String ediDocument = "ISA*00*0000000000*00*0000000000*10*S36121         *01*691711550      *160909*1457*U*00401*100610196*0*P*>~GS*RN*S36121*691711550*20160909*1457*100610196*X*004010~ST*511*0002~BR*00*A0*20160909******145700~N1*OB**10*R55687**FR~LX*1~N9*TN*R556876253HM67~PO1**10*PK***FS*6510007822700*JP*1~DD*R*74~LM*DF~LQ*0*A01~LQ*A9*YNHM01~LQ*AL*777~LQ*DE*A~LQ*DF*S~LQ*COG*9B~LQ*78*EK5~LQ*79*05~N1*Z1**10*R55687~N1*BS**10*R55687~N1*Z4**M4*EDX**TO~FA1*DN*D340~FA2*B5*N7~FA2*A1*017~FA2*A2*000~FA2*A4*1804~FA2*A6*000~FA2*B2*70BD~SE*27*0002~GE*1*100610196~IEA*1*100610196~";
        String responseInfo = null;
        JSONUtil jsonUtil = new JSONUtil();

        when(x12DocumentManager.fixControlCharacters(ediDocument)).thenReturn(ediDocument);
        when(x12DocumentManager.parseX12Document(ediDocument)).thenCallRealMethod();

        response = spy.translateInboundRequisition(ediDocument, false);

        assertTrue(response.translationErrors.isEmpty());
    }

    @Test
    public void translateInboundRequisitionTrueTest() {
        LowLevelInboundTranslationResponse response = new LowLevelInboundTranslationResponse();
        String ediDocument = "ISA*00*0000000000*00*0000000000*10*S36121         *01*691711550      *160909*1457*U*00401*100610196*0*P*>~GS*RN*S36121*691711550*20160909*1457*100610196*X*004010~ST*511*0002~BR*00*A0*20160909******145700~N1*OB**10*R55687**FR~LX*1~N9*TN*R556876253HM67~PO1**10*PK***FS*6510007822700*JP*1~DD*R*74~LM*DF~LQ*0*A01~LQ*A9*YNHM01~LQ*AL*777~LQ*DE*A~LQ*DF*S~LQ*COG*9B~LQ*78*EK5~LQ*79*05~N1*Z1**10*R55687~N1*BS**10*R55687~N1*Z4**M4*EDX**TO~FA1*DN*D340~FA2*B5*N7~FA2*A1*017~FA2*A2*000~FA2*A4*1804~FA2*A6*000~FA2*B2*70BD~SE*27*0002~GE*1*100610196~IEA*1*100610196~";
        String responseInfo = null;
        JSONUtil jsonUtil = new JSONUtil();

        when(x12DocumentManager.fixControlCharacters(ediDocument)).thenReturn(ediDocument);
        when(x12DocumentManager.parseX12Document(ediDocument)).thenCallRealMethod();

        response = spy.translateInboundRequisition(ediDocument, true);

        try {
            responseInfo = jsonUtil.serialize(response);

        } catch (IOException e) {
            System.out.println(e.getCause());
        }

//        System.out.println(responseInfo);

        assertTrue(responseInfo.contains("\"dmlssStyleResults\":[\"A01EDX6510007822700                   R556876253HM67S  10    YNHM01AN7777EK505R                                                                         \"]"));
    }
}
