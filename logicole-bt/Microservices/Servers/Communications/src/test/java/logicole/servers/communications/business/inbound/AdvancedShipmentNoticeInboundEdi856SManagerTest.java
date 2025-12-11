package logicole.servers.communications.business.inbound;

import logicole.common.general.util.JSONUtil;
import logicole.servers.communications.business.X12DocumentManager;
import logicole.servers.communications.business.translation.datamodel.LowLevelInboundTranslationResponse;
import logicole.servers.communications.business.translation.managers.inbound.AdvancedShipmentNoticeInboundEdi856SManager;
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
public class AdvancedShipmentNoticeInboundEdi856SManagerTest {
    @Mock
    private UnitOfMeasureManager unitOfMeasureManager;
    @Mock
    private X12DocumentManager x12DocumentManager;
    @Mock
    private EdiValidationManager ediValidationManager;

    @Spy
    @InjectMocks
    private AdvancedShipmentNoticeInboundEdi856SManager spy;

    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void translateInboundAdvancedShippingNoticeTest() {
        LowLevelInboundTranslationResponse response = new LowLevelInboundTranslationResponse();
        String ediDocument = "ISA~00~NONE      ~00~NONE      ~10~W80DLM         ~01~557736912      ~200219~1800~U~00401~315978496~0~P~^|GS~SH~W80DLM~557736912~20200219~180017~315978496~X~004010|ST~856~0004|BSN~00~ZZ~20200219~180017~~AS|HL~1~~V|N1~Z4~~M4~CB6~~FR|HL~2~~W|LIN~~FS~6630013884098|SN1~~2~BO|REF~TN~FM691200340028~~W8^Z|REF~TG~FM691200010005ZXX|REF~FG~FC~~FU^30|N1~Z4~~10~FM6912~~TO|LM~DF|LQ~0~AS1|LQ~79~13|SE~15~0004|GE~1~315978496|IEA~1~315978496|";
        String responseInfo = null;
        JSONUtil jsonUtil = new JSONUtil();

        when(x12DocumentManager.fixControlCharacters(ediDocument)).thenReturn(ediDocument);
        when(x12DocumentManager.parseX12Document(ediDocument)).thenCallRealMethod();
        when(unitOfMeasureManager.getDodUnitOfMeasureByAnsiUnitOfMeasure(anyString())).thenReturn("CS");

        response = spy.translateInboundAdvancedShippingNotice(ediDocument);

        assertTrue(response.translationErrors.isEmpty());
    }

    @Test
    public void translateInboundAdvancedShippingNoticeFalseTest() {
        LowLevelInboundTranslationResponse response = new LowLevelInboundTranslationResponse();
        String ediDocument = "ISA~00~NONE      ~00~NONE      ~10~W80DLM         ~01~557736912      ~200219~1800~U~00401~315978496~0~P~^|GS~SH~W80DLM~557736912~20200219~180017~315978496~X~004010|ST~856~0004|BSN~00~ZZ~20200219~180017~~AS|HL~1~~V|N1~Z4~~M4~CB6~~FR|HL~2~~W|LIN~~FS~6630013884098|SN1~~2~BO|REF~TN~FM691200340028~~W8^Z|REF~TG~FM691200010005ZXX|REF~FG~FC~~FU^30|N1~Z4~~10~FM6912~~TO|LM~DF|LQ~0~AS1|LQ~79~13|SE~15~0004|GE~1~315978496|IEA~1~315978496|";
        String responseInfo = null;
        JSONUtil jsonUtil = new JSONUtil();

        when(x12DocumentManager.fixControlCharacters(ediDocument)).thenReturn(ediDocument);
        when(x12DocumentManager.parseX12Document(ediDocument)).thenCallRealMethod();
        when(unitOfMeasureManager.getDodUnitOfMeasureByAnsiUnitOfMeasure(anyString())).thenReturn("CS");

        response = spy.translateInboundAdvancedShippingNotice(ediDocument, false);

        assertTrue(response.translationErrors.isEmpty());
    }

    @Test
    public void translateInboundAdvancedShippingNoticeTrueTest() {
        LowLevelInboundTranslationResponse response = new LowLevelInboundTranslationResponse();
        String ediDocument = "ISA~00~NONE      ~00~NONE      ~10~W80DLM         ~01~557736912      ~200219~1800~U~00401~315978496~0~P~^|GS~SH~W80DLM~557736912~20200219~180017~315978496~X~004010|ST~856~0004|BSN~00~ZZ~20200219~180017~~AS|HL~1~~V|N1~Z4~~M4~CB6~~FR|HL~2~~W|LIN~~FS~6630013884098|SN1~~2~BO|REF~TN~FM691200340028~~W8^Z|REF~TG~FM691200010005ZXX|REF~FG~FC~~FU^30|N1~Z4~~10~FM6912~~TO|LM~DF|LQ~0~AS1|LQ~79~13|SE~15~0004|GE~1~315978496|IEA~1~315978496|";
        String responseInfo = null;
        JSONUtil jsonUtil = new JSONUtil();

        when(x12DocumentManager.fixControlCharacters(ediDocument)).thenReturn(ediDocument);
        when(x12DocumentManager.parseX12Document(ediDocument)).thenCallRealMethod();
        when(unitOfMeasureManager.getDodUnitOfMeasureByAnsiUnitOfMeasure(anyString())).thenReturn("CS");

        response = spy.translateInboundAdvancedShippingNotice(ediDocument, true);

        try {
            responseInfo = jsonUtil.serialize(response);

        } catch (IOException e) {
            System.out.println(e.getCause());
        }

//        System.out.println(responseInfo);

        assertTrue(responseInfo.contains("\"dmlssStyleResults\":[\"AS1CB6 6630013884098                   CS00002FM691200340028Z       30      13        SS                                     FM691200010005ZXX \"]"));
    }
}
