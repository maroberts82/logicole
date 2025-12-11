package logicole.servers.communications.business.inbound;

import logicole.common.general.util.JSONUtil;
import logicole.servers.communications.business.X12DocumentManager;
import logicole.servers.communications.business.translation.datamodel.LowLevelInboundTranslationResponse;
import logicole.servers.communications.business.translation.managers.inbound.OrderStatusReportEdi870Manager;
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
public class OrderStatusReportEdi870ManagerTest {
    @Mock
    private UnitOfMeasureManager unitOfMeasureManager;
    @Mock
    private X12DocumentManager x12DocumentManager;
    @Mock
    private EdiValidationManager ediValidationManager;

    @Spy
    @InjectMocks
    private OrderStatusReportEdi870Manager spy;

    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void translateOrderStatusReportTest() {
        LowLevelInboundTranslationResponse response = new LowLevelInboundTranslationResponse();
        String ediDocument = "ISA*00*0000000000*00*0000000000*10*S36121         *01*170217061      *200420*2113*U*00401*997810999*0*P*GS*RS*S36121*170217061*20200420*2113*997810999*X*004010ST*870*0001BSR*4*CO*Z*20200420***211300****00N1*Z4**M4*SMS**FRHL*1**WDTM*097*20200420REF*TN*W81NWY01015508REF*FG*FC**FUJ0N1*Z1**10*W81NWY**TON1*Z8**M4*SMSLM*DFLQ*0*AE1LQ*79*03LQ*78*3AZLQ*A9*YMECOPLQ*DE*ALQ*DF*SPO1**2*CA***FS*8415016875301ISR*URLM*DFLQ*81*BKSE*21*0001GE*1*997810999IEA*1*997810999";
        String responseInfo = null;
        JSONUtil jsonUtil = new JSONUtil();

        when(x12DocumentManager.fixControlCharacters(ediDocument)).thenReturn(ediDocument);
        when(x12DocumentManager.parseX12Document(ediDocument)).thenCallRealMethod();
        when(unitOfMeasureManager.getDodUnitOfMeasureByAnsiUnitOfMeasure(anyString())).thenReturn("CS");

        response = spy.translateOrderStatusReport(ediDocument);

        assertTrue(response.translationErrors.isEmpty());
    }

    @Test
    public void translateOrderStatusReportWithFalseTest() {
        LowLevelInboundTranslationResponse response = new LowLevelInboundTranslationResponse();
        String ediDocument = "ISA*00*0000000000*00*0000000000*10*S36121         *01*170217061      *200420*2113*U*00401*997810999*0*P*GS*RS*S36121*170217061*20200420*2113*997810999*X*004010ST*870*0001BSR*4*CO*Z*20200420***211300****00N1*Z4**M4*SMS**FRHL*1**WDTM*097*20200420REF*TN*W81NWY01015508REF*FG*FC**FUJ0N1*Z1**10*W81NWY**TON1*Z8**M4*SMSLM*DFLQ*0*AE1LQ*79*03LQ*78*3AZLQ*A9*YMECOPLQ*DE*ALQ*DF*SPO1**2*CA***FS*8415016875301ISR*URLM*DFLQ*81*BKSE*21*0001GE*1*997810999IEA*1*997810999";
        String responseInfo = null;
        JSONUtil jsonUtil = new JSONUtil();

        when(x12DocumentManager.fixControlCharacters(ediDocument)).thenReturn(ediDocument);
        when(x12DocumentManager.parseX12Document(ediDocument)).thenCallRealMethod();
        when(unitOfMeasureManager.getDodUnitOfMeasureByAnsiUnitOfMeasure(anyString())).thenReturn("CS");

        response = spy.translateOrderStatusReport(ediDocument, false);

        try {
            responseInfo = jsonUtil.serialize(response);

        } catch (IOException e) {
            System.out.println(e.getCause());
        }

//        System.out.println(responseInfo);

        assertTrue(responseInfo.contains("\"dmlssStyleResults\":[]"));
    }

    @Test
    public void translateOrderStatusReportWithTrueTest() {
        LowLevelInboundTranslationResponse response = new LowLevelInboundTranslationResponse();
        String ediDocument = "ISA*00*0000000000*00*0000000000*10*S36121         *01*170217061      *200420*2113*U*00401*997810999*0*P*GS*RS*S36121*170217061*20200420*2113*997810999*X*004010ST*870*0001BSR*4*CO*Z*20200420***211300****00N1*Z4**M4*SMS**FRHL*1**WDTM*097*20200420REF*TN*W81NWY01015508REF*FG*FC**FUJ0N1*Z1**10*W81NWY**TON1*Z8**M4*SMSLM*DFLQ*0*AE1LQ*79*03LQ*78*3AZLQ*A9*YMECOPLQ*DE*ALQ*DF*SPO1**2*CA***FS*8415016875301ISR*URLM*DFLQ*81*BKSE*21*0001GE*1*997810999IEA*1*997810999";
        String responseInfo = null;
        JSONUtil jsonUtil = new JSONUtil();

        when(x12DocumentManager.fixControlCharacters(ediDocument)).thenReturn(ediDocument);
        when(x12DocumentManager.parseX12Document(ediDocument)).thenCallRealMethod();
        when(unitOfMeasureManager.getDodUnitOfMeasureByAnsiUnitOfMeasure(anyString())).thenReturn("CS");

        response = spy.translateOrderStatusReport(ediDocument, true);

        try {
            responseInfo = jsonUtil.serialize(response);

        } catch (IOException e) {
            System.out.println(e.getCause());
        }

//        System.out.println(responseInfo);

        assertTrue(responseInfo.contains("\"dmlssStyleResults\":[\"AE1SMSS8415016875301                   CS2    W81NWY01015508 YMECOPAJ0   3AZ0320200420BKSMS            W81NWY"));
    }
}
