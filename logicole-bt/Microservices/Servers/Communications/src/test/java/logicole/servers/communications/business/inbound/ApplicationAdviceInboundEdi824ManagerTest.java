package logicole.servers.communications.business.inbound;

import logicole.common.general.util.JSONUtil;
import logicole.servers.communications.business.X12DocumentManager;
import logicole.servers.communications.business.translation.datamodel.LowLevelInboundTranslationResponse;
import logicole.servers.communications.business.translation.managers.inbound.ApplicationAdviceInboundEdi824Manager;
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
public class ApplicationAdviceInboundEdi824ManagerTest {
    @Mock
    private X12DocumentManager x12DocumentManager;
    @Mock
    private EdiValidationManager ediValidationManager;

    @Spy
    @InjectMocks
    private ApplicationAdviceInboundEdi824Manager spy;

    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void translateInboundApplicationAdviceTest() {
        LowLevelInboundTranslationResponse response = new LowLevelInboundTranslationResponse();
        String ediDocument = "ISA*00*0000000000*00*0000000000*10*S36121         *01*170217061      *200428*1600*U*00401*940314733*0*P*\u001F\u001CGS*AG*S36121*170217061*20200428*1600*940314733*X*004010\u001CST*824*0001\u001CBGN*00*Z*20200428*160000*UT**ZT\u001COTI*TR*TN*W45MXE01194264*****1886342*0001\u001CREF*ZZ*DOD9652-12\u001CDTM*097*20200428\u001CTED*OTH*ERRORDATA\u001CNTE*OTH*REF RUQANIO0342 1191516 NSN IS NOT NUMERIC RP 8-20\u001CNTE*OTH*A0ASMSSDOD9652-12     CS00030W45MXE01194264RW45MXEA7H   A3Z03   2D       0002757\u001CLM*DF\u001CLQ*0*824\u001CSE*11*0001\u001CGE*1*940314733\u001CIEA*1*940314733\u001C\n";
        String responseInfo = null;
        JSONUtil jsonUtil = new JSONUtil();

        when(x12DocumentManager.fixControlCharacters(ediDocument)).thenReturn(ediDocument);
        when(x12DocumentManager.parseX12Document(ediDocument)).thenCallRealMethod();

        response = spy.translateInboundApplicationAdvice(ediDocument);

        assertTrue(response.translationErrors.isEmpty());
    }

    @Test
    public void translateInboundApplicationAdviceFalseTest() {
        LowLevelInboundTranslationResponse response = new LowLevelInboundTranslationResponse();
        String ediDocument = "ISA*00*0000000000*00*0000000000*10*S36121         *01*170217061      *200428*1600*U*00401*940314733*0*P*\u001F\u001CGS*AG*S36121*170217061*20200428*1600*940314733*X*004010\u001CST*824*0001\u001CBGN*00*Z*20200428*160000*UT**ZT\u001COTI*TR*TN*W45MXE01194264*****1886342*0001\u001CREF*ZZ*DOD9652-12\u001CDTM*097*20200428\u001CTED*OTH*ERRORDATA\u001CNTE*OTH*REF RUQANIO0342 1191516 NSN IS NOT NUMERIC RP 8-20\u001CNTE*OTH*A0ASMSSDOD9652-12     CS00030W45MXE01194264RW45MXEA7H   A3Z03   2D       0002757\u001CLM*DF\u001CLQ*0*824\u001CSE*11*0001\u001CGE*1*940314733\u001CIEA*1*940314733\u001C\n";
        String responseInfo = null;
        JSONUtil jsonUtil = new JSONUtil();

        when(x12DocumentManager.fixControlCharacters(ediDocument)).thenReturn(ediDocument);
        when(x12DocumentManager.parseX12Document(ediDocument)).thenCallRealMethod();

        response = spy.translateInboundApplicationAdvice(ediDocument, false);

        assertTrue(response.translationErrors.isEmpty());
    }

    @Test
    public void translateInboundApplicationAdviceTrueTest() {
        LowLevelInboundTranslationResponse response = new LowLevelInboundTranslationResponse();
        String ediDocument = "ISA*00*NONE      *00*NONE      *10*S36121         *10*RUSAHRU        *140609*0301*U*00401*941111596*0*P*\u001F\u001CGS*AG*S36121*LMPPI01*20140609*0301*941111596*X*004010\u001CST*824*0001\u001CBGN*00*Z*20140608*201707*UT**ZT\u001COTI*TR*TN*W45G1841270052*****422069*030643448\u001CDTM*097*20140608\u001CTED*OTH*ERRORDATA\u001CNTE*OTH*REF RUSAHRU0069 1600147 QUANTITY IS ZERO RP 25-29\u001CNTE*OTH*ATASMSS5940002668424  HZ00000W45G1841270052RW45G18AVH      03   2L    A\u001CLM*DF\u001CLQ*0*824\u001CLQ*ET*BU\u001CSE*11*0001\u001CGE*1*941111596\u001CIEA*1*941111596\u001C\n";
        String responseInfo = null;
        JSONUtil jsonUtil = new JSONUtil();

        when(x12DocumentManager.fixControlCharacters(ediDocument)).thenReturn(ediDocument);
        when(x12DocumentManager.parseX12Document(ediDocument)).thenCallRealMethod();

        response = spy.translateInboundApplicationAdvice(ediDocument, true);

        try {
            responseInfo = jsonUtil.serialize(response);

        } catch (IOException e) {
            System.out.println(e.getCause());
        }

//        System.out.println(responseInfo);

        assertTrue(responseInfo.contains("\"dmlssStyleResults\":[\"824W45G1841270052BUREF RUSAHRU0069 1600147 QUANTITY IS ZERO RP 25-29@ATASMSS5940002668424  HZ00000W45G1841270052RW45G18AVH      03   2L    A                                        \"]"));
    }

    @Test
    public void translateInboundApplicationAdviceNotesErrorTest() {
        LowLevelInboundTranslationResponse response = new LowLevelInboundTranslationResponse();
        String ediDocument = "ISA*00*NONE      *00*NONE      *10*S36121         *10*RUSAHRU        *140609*0301*U*00401*941111596*0*P*\u001F\u001CGS*AG*S36121*LMPPI01*20140609*0301*941111596*X*004010\u001CST*824*0001\u001CBGN*00*Z*20140608*201707*UT**ZT\u001COTI*TR*TN*W45G1841270052*****422069*030643448\u001CDTM*097*20140608\u001CTED*OTH*ERRORDATA\u001CNTE*OTH*REF RUSAHRU0069 1600147 QUANTITY IS ZERO RP 25-29\u001CNTE*OTH*ATASMSS5940002668424  HZ00000W45G1841270052RW45G18AVH      03   2L    A\u001CNTE*OTH*ATASMSS5940002668424  HZ00000W45G1841270052RW45G18AVH      03   2L    A\u001CLM*DF\u001CLQ*0*824\u001CLQ*ET*BU\u001CSE*12*0001\u001CGE*1*941111596\u001CIEA*1*941111596\u001C\n";
        String responseInfo = null;
        JSONUtil jsonUtil = new JSONUtil();

        when(x12DocumentManager.fixControlCharacters(ediDocument)).thenReturn(ediDocument);
        when(x12DocumentManager.parseX12Document(ediDocument)).thenCallRealMethod();

        response = spy.translateInboundApplicationAdvice(ediDocument, true);

        try {
            responseInfo = jsonUtil.serialize(response);

        } catch (IOException e) {
            System.out.println(e.getCause());
        }

//        System.out.println(responseInfo);

        assertTrue(responseInfo.contains("\"translationErrors\":[{\"errorMessage\":\"Value is too long to fit in the notes field. The notes field is defined with a length of 161 characters.\",\"location\":\"NTE segment\",\"valueInError\":\"NTE02\",\"originalData\":\"REF RUSAHRU0069 1600147 QUANTITY IS ZERO RP 25-29@ATASMSS5940002668424  HZ00000W45G1841270052RW45G18AVH      03   2L    A@ATASMSS5940002668424  HZ00000W45G1841270052RW45G18AVH      03   2L    A\"}]"));
        assertTrue(responseInfo.contains("\"dmlssStyleResults\":[]"));
    }
}
