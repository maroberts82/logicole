package logicole.servers.communications.business.outbound;

import logicole.common.general.util.DateUtil;
import logicole.common.general.util.JSONUtil;
import logicole.servers.communications.business.X12.X12DateProcessor;
import logicole.common.datamodels.communications.x12.X12Document;
import logicole.servers.communications.business.X12DocumentManager;
import logicole.servers.communications.business.translation.datamodel.LowLevelOutboundTranslationResponse;
import logicole.servers.communications.business.translation.datamodel.MaterialObligationEdi517MLineItem;
import logicole.servers.communications.business.translation.datamodel.MaterialObligationEdi517MTranslationInfo;
import logicole.servers.communications.business.translation.datamodel.Record100;
import logicole.servers.communications.business.translation.datamodel.Record112;
import logicole.servers.communications.business.translation.datamodel.Record125;
import logicole.servers.communications.business.translation.datamodel.Record225;
import logicole.servers.communications.business.translation.datamodel.Record235;
import logicole.servers.communications.business.translation.managers.outbound.MaterialObligationEdi517MManager;
import logicole.servers.communications.business.translation.utility.EdiEnvelopeManager;
import logicole.servers.communications.business.translation.utility.EdiValidationManager;
import logicole.servers.communications.business.translation.utility.MilitaryServiceManager;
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

import static logicole.servers.communications.business.outbound.MaterialDueInAndReceiptBsm527ManagerTest.parseRecord100;
import static logicole.servers.communications.business.outbound.MaterialDueInAndReceiptBsm527ManagerTest.parseRecord112;
import static logicole.servers.communications.business.outbound.MaterialDueInAndReceiptBsm527ManagerTest.parseRecord125;
import static logicole.servers.communications.business.outbound.MaterialDueInAndReceiptEdi527RManagerTest.parseRecord235;
import static logicole.servers.communications.business.outbound.RequisitionEdi511ManagerTest.parseEdi511Record225;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class MaterialObligationEdi517MManagerTest {

    @Mock
    private X12Document x12Document;
    @Mock
    private JSONUtil jsonUtil1;
    @Mock
    private X12DateProcessor x12DateProcessor;
    @Mock
    private UnitOfMeasureManager unitOfMeasureManager;
    @Mock
    private EdiEnvelopeManager ediEnvelopeManager;
    @Mock
    private X12DocumentManager x12DocumentManager;
    @Mock
    private EdiValidationManager ediValidationManager;
    @Mock
    private MilitaryServiceManager militaryServiceManager;
    @Mock
    private DateUtil dateUtil;

    @Spy
    @InjectMocks
    private MaterialObligationEdi517MManager spy;

    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void translateEdi517MSingleDetailRecordTest() {
        LowLevelOutboundTranslationResponse response;
        Record100 record100 = parseRecord100("100DLAFTPE517M    FILE TRANSFER PROTOCOL (FTP)EDI-MILS                                60906             10.0.0.7                                                                                                                                                 DMLSS-q2xv-S                        no_edi_pw                                                                   SMSM97115      DN                                                                                                                                                                                                                      \n");
        Record112 record112 = parseRecord112("112S36121              10        S36121              713569262           01        713569262           27532    P                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                       \n");
        Record125 record125 = parseRecord125("125M97115AP1SMS77                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                       \n");
        Record225 record225 = parseEdi511Record225("225AP1SMS 3540015142241                   EA5    M9711571794247       ABK9  9B   06                   20181024                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                          \n");
        Record235 record235 = parseRecord235("235 MC                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                  \n");
        String transInfo = "";
        String resp = "";
        JSONUtil jsonUtil = new JSONUtil();

        MaterialObligationEdi517MTranslationInfo translationInfo = new MaterialObligationEdi517MTranslationInfo();
        translationInfo.record100 = record100;
        translationInfo.record112 = record112;
        translationInfo.record125 = record125;

        MaterialObligationEdi517MLineItem lineItem = new MaterialObligationEdi517MLineItem();
        lineItem.record225 = record225;
        lineItem.record235 = record235;
        translationInfo.lineItems.add(lineItem);

        when(x12DocumentManager.fixControlCharacters("\u001D")).thenReturn("\u001D");
        when(x12DocumentManager.fixControlCharacters("\u001F")).thenReturn("\u001F");
        when(x12DocumentManager.fixControlCharacters("\u001C")).thenReturn("\u001C");
        when(x12DocumentManager.createX12Document(anyString(), anyString(), anyString(), anyString())).thenCallRealMethod();
        when(x12DocumentManager.createEmptyDocument(anyString(), anyString(), anyString(), anyString())).thenCallRealMethod();
        when(x12DocumentManager.createSegment(anyString())).thenCallRealMethod();
        when(x12DateProcessor.getEightDigitX12DateValue()).thenReturn("20181024");
        when(x12DateProcessor.getFourDigitX12TimeFormat()).thenReturn("0044");
        when(militaryServiceManager.convertMilitaryServiceCode(anyString())).thenCallRealMethod();

        response = spy.translateEdi517M("\u001D", "\u001F", "\u001C", translationInfo);

        try {
            transInfo = jsonUtil.serialize(translationInfo);
        } catch (IOException e) {
            System.out.println(e.getCause());
        }

        System.out.println(transInfo);
        System.out.println(response.x12Document.getCurrentDocumentBuffer());

        assertTrue(response.x12Document.getCurrentDocumentBuffer().contains("BR\u001D77\u001DAP\u001D20181024\u001D\u001D\u001D\u001D\u001D\u001D0044\u001CN1\u001DZR\u001D\u001D10\u001DM97115\u001D\u001DFR\u001CN1\u001DZ4\u001D\u001DM4\u001DSMS\u001D\u001DTO\u001CQTY\u001D40\u001D5\u001DEA\u001CN9\u001DTN\u001DM9711571794247\u001CN9\u001DNS\u001D3540015142241\u001CLM\u001DDF\u001CLQ\u001D0\u001DAP1\u001CLQ\u001DCOG\u001D9B\u001CLQ\u001DAK\u001D9\u001CLQ\u001D79\u001D06\u001CLQ\u001DDE\u001DA\u001CFA1\u001DDN\u001DD340\u001CFA2\u001DB5\u001DBK\u001C"));
    }

    @Test
    public void translateEdi517MMultipleDetailRecordsTest() {
        LowLevelOutboundTranslationResponse response;
        Record100 record100 = parseRecord100("100DLAFTPE517M    FILE TRANSFER PROTOCOL (FTP)EDI-MILS                                60906             10.0.0.7                                                                                                                                                 DMLSS-q2xv-S                        no_edi_pw                                                                   SMSM97115      DN                                                                                                                                                                                                                      \n");
        Record112 record112 = parseRecord112("112S36121              10        S36121              713569262           01        713569262           27532    P                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                       \n");
        Record125 record125 = parseRecord125("125M97115AP1SMS77                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                       \n");
        Record225 record225_1 = parseEdi511Record225("225AP1SMS 3540015142241                   EA5    M9711571794247       ABK9  9B   06                   20181024                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                          \n");
        Record235 record235_1 = parseRecord235("235 MC                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                  \n");
        Record225 record225_2 = parseEdi511Record225("225AP1SMS 3540015142241                   EA5    M9711571794247       ABK9  9B   06                   20181024                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                          \n");
        Record235 record235_2 = parseRecord235("235 MC                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                  \n");
        String transInfo = "";
        String resp = "";
        JSONUtil jsonUtil = new JSONUtil();

        MaterialObligationEdi517MTranslationInfo translationInfo = new MaterialObligationEdi517MTranslationInfo();
        translationInfo.record100 = record100;
        translationInfo.record112 = record112;
        translationInfo.record125 = record125;

        MaterialObligationEdi517MLineItem lineItem_1 = new MaterialObligationEdi517MLineItem();
        lineItem_1.record225 = record225_1;
        lineItem_1.record235 = record235_1;
        translationInfo.lineItems.add(lineItem_1);

        MaterialObligationEdi517MLineItem lineItem_2 = new MaterialObligationEdi517MLineItem();
        lineItem_2.record225 = record225_2;
        lineItem_2.record235 = record235_2;
        translationInfo.lineItems.add(lineItem_2);

        when(x12DocumentManager.fixControlCharacters("\u001D")).thenReturn("\u001D");
        when(x12DocumentManager.fixControlCharacters("\u001F")).thenReturn("\u001F");
        when(x12DocumentManager.fixControlCharacters("\u001C")).thenReturn("\u001C");
        when(x12DocumentManager.createX12Document(anyString(), anyString(), anyString(), anyString())).thenCallRealMethod();
        when(x12DocumentManager.createEmptyDocument(anyString(), anyString(), anyString(), anyString())).thenCallRealMethod();
        when(x12DocumentManager.createSegment(anyString())).thenCallRealMethod();
        when(x12DateProcessor.getEightDigitX12DateValue()).thenReturn("20181024");
        when(x12DateProcessor.getFourDigitX12TimeFormat()).thenReturn("0044");
        when(militaryServiceManager.convertMilitaryServiceCode(anyString())).thenCallRealMethod();

        response = spy.translateEdi517M("\u001D", "\u001F", "\u001C", translationInfo);

        try {
            transInfo = jsonUtil.serialize(translationInfo);
        } catch (IOException e) {
            System.out.println(e.getCause());
        }

        System.out.println(transInfo);
        System.out.println(response.x12Document.getCurrentDocumentBuffer());

        assertTrue(response.x12Document.getCurrentDocumentBuffer().contains("BR\u001D77\u001DAP\u001D20181024\u001D\u001D\u001D\u001D\u001D\u001D0044\u001CN1\u001DZR\u001D\u001D10\u001DM97115\u001D\u001DFR\u001CN1\u001DZ4\u001D\u001DM4\u001DSMS\u001D\u001DTO\u001CQTY\u001D40\u001D5\u001DEA\u001CN9\u001DTN\u001DM9711571794247\u001CN9\u001DNS\u001D3540015142241\u001CLM\u001DDF\u001CLQ\u001D0\u001DAP1\u001CLQ\u001DCOG\u001D9B\u001CLQ\u001DAK\u001D9\u001CLQ\u001D79\u001D06\u001CLQ\u001DDE\u001DA\u001CFA1\u001DDN\u001DD340\u001CFA2\u001DB5\u001DBK\u001CQTY\u001D40\u001D5\u001DEA\u001CN9\u001DTN\u001DM9711571794247\u001CN9\u001DNS\u001D3540015142241\u001CLM\u001DDF\u001CLQ\u001D0\u001DAP1\u001CLQ\u001DCOG\u001D9B\u001CLQ\u001DAK\u001D9\u001CLQ\u001D79\u001D06\u001CLQ\u001DDE\u001DA\u001CFA1\u001DDN\u001DD340\u001CFA2\u001DB5\u001DBK\u001C"));
    }
}
