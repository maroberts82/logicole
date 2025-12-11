package logicole.servers.communications.business.inbound;

import logicole.common.general.util.JSONUtil;
import logicole.servers.communications.business.X12DocumentManager;
import logicole.servers.communications.business.translation.datamodel.LowLevelInboundTranslationResponse;
import logicole.servers.communications.business.translation.managers.inbound.MaterialDueInAndReceiptInbound527RManager;
import logicole.servers.communications.business.translation.utility.EdiValidationManager;
import logicole.servers.communications.business.translation.utility.ModeOfShipmentManager;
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
public class MaterialDueInAndReceiptInbound527RManagerTest {
    @Mock
    private UnitOfMeasureManager unitOfMeasureManager;
    @Mock
    private X12DocumentManager x12DocumentManager;
    @Mock
    private EdiValidationManager ediValidationManager;
    @Mock
    private ModeOfShipmentManager modeOfShipmentManager;

    @Spy
    @InjectMocks
    private MaterialDueInAndReceiptInbound527RManager spy;

    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void translateInboundMaterialDueinTest() {
        LowLevelInboundTranslationResponse response = new LowLevelInboundTranslationResponse();
        String ediDocument = "ISA*00*0000000000*00*0000000000*10*S36121         *01*170217061      *200501*0241*U*00401*738910985*0*P*\u001F\u001CGS*MD*S36121*170217061*20200501*0241*738910985*X*004010\u001CST*527*0002\u001CBR*00*TG*20200501******024100\u001CN1*Z4**M4*SMS**FR\u001CLIN**FS*8455016512055\u001CN9*TN*W45MXE0072AABE\u001CRCD*1*50*ST\u001CG62*11*20200316\u001CG62*BB*20200430\u001CN9*TG*13143023191357   \u001CG66**MP\u001CLM*DF\u001CLQ*0*DRF\u001CLQ*AK*4\u001CLQ*DE*B\u001CLQ*DF*0\u001CN1*RC**10*W45MXE**TO\u001CSE*17*0002\u001CGE*1*738910985\u001CIEA*1*738910985\u001C";
        String responseInfo = null;
        JSONUtil jsonUtil = new JSONUtil();

        when(x12DocumentManager.fixControlCharacters(ediDocument)).thenReturn(ediDocument);
        when(x12DocumentManager.parseX12Document(ediDocument)).thenCallRealMethod();
        when(unitOfMeasureManager.getDodUnitOfMeasureByAnsiUnitOfMeasure(anyString())).thenReturn("SE");

        response = spy.translateInboundMaterialDuein(ediDocument);

        assertTrue(response.translationErrors.isEmpty());
    }

    @Test
    public void translateInboundMaterialDueinFalseTest() {
        LowLevelInboundTranslationResponse response = new LowLevelInboundTranslationResponse();
        String ediDocument = "ISA*00*0000000000*00*0000000000*10*S36121         *01*170217061      *200501*0241*U*00401*738910985*0*P*\u001F\u001CGS*MD*S36121*170217061*20200501*0241*738910985*X*004010\u001CST*527*0002\u001CBR*00*TG*20200501******024100\u001CN1*Z4**M4*SMS**FR\u001CLIN**FS*8455016512055\u001CN9*TN*W45MXE0072AABE\u001CRCD*1*50*ST\u001CG62*11*20200316\u001CG62*BB*20200430\u001CN9*TG*13143023191357   \u001CG66**MP\u001CLM*DF\u001CLQ*0*DRF\u001CLQ*AK*4\u001CLQ*DE*B\u001CLQ*DF*0\u001CN1*RC**10*W45MXE**TO\u001CSE*17*0002\u001CGE*1*738910985\u001CIEA*1*738910985\u001C";
        String responseInfo = null;
        JSONUtil jsonUtil = new JSONUtil();

        when(x12DocumentManager.fixControlCharacters(ediDocument)).thenReturn(ediDocument);
        when(x12DocumentManager.parseX12Document(ediDocument)).thenCallRealMethod();
        when(unitOfMeasureManager.getDodUnitOfMeasureByAnsiUnitOfMeasure(anyString())).thenReturn("SE");

        response = spy.translateInboundMaterialDuein(ediDocument, false);

        assertTrue(response.translationErrors.isEmpty());
    }

    @Test
    public void translateInboundMaterialDueinTrueTest() {
        LowLevelInboundTranslationResponse response = new LowLevelInboundTranslationResponse();
        String ediDocument = "ISA*00*0000000000*00*0000000000*10*S36121         *01*170217061      *200501*0241*U*00401*738910985*0*P*\u001F\u001CGS*MD*S36121*170217061*20200501*0241*738910985*X*004010\u001CST*527*0002\u001CBR*00*TG*20200501******024100\u001CN1*Z4**M4*SMS**FR\u001CLIN**FS*8455016512055\u001CN9*TN*W45MXE0072AABE\u001CRCD*1*50*ST\u001CG62*11*20200316\u001CG62*BB*20200430\u001CN9*TG*13143023191357   \u001CG66**MP\u001CLM*DF\u001CLQ*0*DRF\u001CLQ*AK*4\u001CLQ*DE*B\u001CLQ*DF*0\u001CN1*RC**10*W45MXE**TO\u001CSE*17*0002\u001CGE*1*738910985\u001CIEA*1*738910985\u001C";
        String responseInfo = null;
        JSONUtil jsonUtil = new JSONUtil();

        when(x12DocumentManager.fixControlCharacters(ediDocument)).thenReturn(ediDocument);
        when(x12DocumentManager.parseX12Document(ediDocument)).thenCallRealMethod();
        when(unitOfMeasureManager.getDodUnitOfMeasureByAnsiUnitOfMeasure(anyString())).thenReturn("SE");

        response = spy.translateInboundMaterialDuein(ediDocument, true);

        try {
            responseInfo = jsonUtil.serialize(response);

        } catch (IOException e) {
            System.out.println(e.getCause());
        }

        System.out.println(responseInfo);

        assertTrue(responseInfo.contains("\"dmlssStyleResults\":[\"DRFSMS08455016512055                   SE00050W45MXE0072AABE       B  4       20200430                 W45MXE        20200316                  \"]"));
    }
}
