package logicole.servers.communications.business.outbound;

import logicole.common.general.util.DateUtil;
import logicole.common.general.util.JSONUtil;
import logicole.servers.communications.business.X12.X12DateProcessor;
import logicole.common.datamodels.communications.x12.X12Document;
import logicole.servers.communications.business.X12DocumentManager;
import logicole.servers.communications.business.translation.datamodel.InventoryInquiryAdviceBsm846TranslationInfo;
import logicole.servers.communications.business.translation.datamodel.LowLevelOutboundTranslationResponse;
import logicole.servers.communications.business.translation.datamodel.Record100;
import logicole.servers.communications.business.translation.datamodel.Record112;
import logicole.servers.communications.business.translation.datamodel.Record125;
import logicole.servers.communications.business.translation.datamodel.Record225;
import logicole.servers.communications.business.translation.managers.outbound.InventoryInquiryAdviceBsm846Manager;
import logicole.servers.communications.business.translation.utility.EdiEnvelopeManager;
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

import static logicole.servers.communications.business.outbound.MaterialDueInAndReceiptBsm527ManagerTest.parseRecord100;
import static logicole.servers.communications.business.outbound.MaterialDueInAndReceiptBsm527ManagerTest.parseRecord112;
import static logicole.servers.communications.business.outbound.MaterialDueInAndReceiptBsm527ManagerTest.parseRecord125;
import static logicole.servers.communications.business.outbound.MaterialDueInAndReceiptBsm527ManagerTest.parseRecord225;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class InventoryInquiryAdviceBsm846ManagerTest {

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
    private DateUtil dateUtil;

    @Spy
    @InjectMocks
    private InventoryInquiryAdviceBsm846Manager spy;

    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void bsm846CTest() {
        LowLevelOutboundTranslationResponse response;
        Record100 record100 = parseRecord100("100BSMFTPE846C    FILE TRANSFER PROTOCOL (FTP)ANSI X.12 846C TXN SET - AMMA                 3906BSMAMMA 10.0.0.7                                                                                                                                                 DMLSS-qlnk-S                        no_edi_pw                                                                   BSM            DA    \n");
        Record112 record112 = parseRecord112("112SL4701              10        SL4701              DMLSSBSMFA          ZZ        170217061           001863496P\n");
        Record125 record125 = parseRecord125("125      DZNAZK001                                            406                                                                                                                \n");
        Record225 record225 = parseRecord225("225      A                                                                                    20200309                                                                                           518                                                                               \n");
        String transInfo = "";
        String resp = "";
        JSONUtil jsonUtil = new JSONUtil();

        InventoryInquiryAdviceBsm846TranslationInfo translationInfo = new InventoryInquiryAdviceBsm846TranslationInfo();
        translationInfo.record100 = record100;
        translationInfo.record112 = record112;
        translationInfo.record125 = record125;
        translationInfo.lineItems.add(record225);

        when(x12DocumentManager.fixControlCharacters("\u001D")).thenReturn("\u001D");
        when(x12DocumentManager.fixControlCharacters("\u001F")).thenReturn("\u001F");
        when(x12DocumentManager.fixControlCharacters("\u001C")).thenReturn("\u001C");
        when(x12DocumentManager.createX12Document(anyString(), anyString(), anyString(), anyString())).thenCallRealMethod();
        when(x12DocumentManager.createEmptyDocument(anyString(), anyString(), anyString(), anyString())).thenCallRealMethod();
        when(x12DocumentManager.createSegment(anyString())).thenCallRealMethod();
        when(x12DateProcessor.getEightDigitX12DateValue()).thenReturn("20200310");
        when(x12DateProcessor.getFourDigitX12TimeFormat()).thenReturn("0009");
//        when(unitOfMeasureManager.getAnsiUnitOfMeasureByDodUnitOfMeasure(anyString())).thenReturn(record225.unitOfSaleCode);

        response = spy.translateBsm846("\u001D", "\u001F", "\u001C", translationInfo);

        try {
            transInfo = jsonUtil.serialize(translationInfo);
            resp = jsonUtil.serialize(response);

        } catch (IOException e) {
            System.out.println(e.getCause());
        }

        System.out.println(transInfo);
        System.out.println(response.x12Document.getCurrentDocumentBuffer());

        assertTrue(response.x12Document.getCurrentDocumentBuffer().contains("BIA\u001D00\u001DX4\u001DZ\u001D20200310\u001D0009\u001DZ\u001CN1\u001DKA\u001D\u001DM4\u001DSMS\u001D\u001DTO\u001CN1\u001DSB\u001D\u001DM4\u001DAZK\u001D\u001DFR\u001CLM\u001DDF\u001CLQ\u001D0\u001DDZN\u001CLIN\u001D1\u001DZZ\u001DZZ\u001CDTM\u001D600\u001D20200309\u001CLM\u001DDF\u001CLQ\u001DFB\u001DA\u001CLQ\u001DFC\u001D1\u001CQTY\u001D46\u001D518\u001C"));
    }

    @Test
    public void bsm846AMultiLineItemTest() {
        LowLevelOutboundTranslationResponse response;
        Record100 record100 = parseRecord100("100BSMFTPE846A    FILE TRANSFER PROTOCOL (FTP)ANSI X.12 846 TXN SET - AMMA                  3401BSMAMMA 10.0.0.7                                                                                                                                                 DMLSS-qlnk-S                        no_edi_pw                                                                   BSM            DA    \n");
        Record112 record112 = parseRecord112("112SL4701              10        SL4701              DMLSSBSMFA          ZZ        170217061           001862160P\n");
        Record125 record125 = parseRecord125("125      DZHAZK001                                            404                                                                                                                \n");
        Record225 record225 = parseRecord225("225DZHSMS 20101AW                         PG0000008                                           20200306                             A                                                     U                                                          A                             \n");
        Record225 record225_1 = parseRecord225("225DZHSMS 887005                          EA0000040                                           20200306                             A                                                    0U                                                          A                             \n");
        Record225 record225_2 = parseRecord225("225DZHSMS 974                             CS0000010                                           20200306                             A                                                     U                                                          A                             \n");
        String transInfo = "";
        String resp = "";
        JSONUtil jsonUtil = new JSONUtil();

        InventoryInquiryAdviceBsm846TranslationInfo translationInfo = new InventoryInquiryAdviceBsm846TranslationInfo();
        translationInfo.record100 = record100;
        translationInfo.record112 = record112;
        translationInfo.record125 = record125;
        translationInfo.lineItems.add(record225);
        translationInfo.lineItems.add(record225_1);
        translationInfo.lineItems.add(record225_2);

        when(x12DocumentManager.fixControlCharacters("\u001D")).thenReturn("\u001D");
        when(x12DocumentManager.fixControlCharacters("\u001F")).thenReturn("\u001F");
        when(x12DocumentManager.fixControlCharacters("\u001C")).thenReturn("\u001C");
        when(x12DocumentManager.createX12Document(anyString(), anyString(), anyString(), anyString())).thenCallRealMethod();
        when(x12DocumentManager.createEmptyDocument(anyString(), anyString(), anyString(), anyString())).thenCallRealMethod();
        when(x12DocumentManager.createSegment(anyString())).thenCallRealMethod();
        when(x12DateProcessor.getEightDigitX12DateValue()).thenReturn("20200307");
        when(x12DateProcessor.getFourDigitX12TimeFormat()).thenReturn("0148");
        when(unitOfMeasureManager.getAnsiUnitOfMeasureByDodUnitOfMeasure(anyString())).thenReturn(record225.unitOfSaleCode);

        response = spy.translateBsm846("\u001D", "\u001F", "\u001C", translationInfo);

        try {
            transInfo = jsonUtil.serialize(translationInfo);
            resp = jsonUtil.serialize(response);

        } catch (IOException e) {
            System.out.println(e.getCause());
        }

        System.out.println(transInfo);
        System.out.println(response.x12Document.getCurrentDocumentBuffer());

        assertTrue(response.x12Document.getCurrentDocumentBuffer().contains("BIA\u001D00\u001DLC\u001DZ\u001D20200307\u001D0148\u001DZ\u001CN1\u001DKA\u001D\u001DM4\u001DSMS\u001D\u001DTO\u001CN1\u001DSB\u001D\u001DM4\u001DAZK\u001D\u001DFR\u001CLM\u001DDF\u001CLQ\u001D0\u001DDZH\u001CLIN\u001D1\u001DA3\u001D20101AW\u001CDTM\u001D600\u001D20200306\u001CREF\u001DTN\u001D1\u001CLM\u001DDF\u001CLQ\u001DEQ\u001DU\u001CLQ\u001DFC\u001D1\u001CQTY\u001D17\u001D8\u001DPG\u001CLM\u001DDF\u001CLQ\u001D83\u001DA\u001CLQ\u001DA1\u001D1\u001CLIN\u001D2\u001DA3\u001D887005\u001CDTM\u001D600\u001D20200306\u001CREF\u001DTN\u001D2\u001CLM\u001DDF\u001CLQ\u001DEQ\u001DU\u001CLQ\u001DFE\u001D0\u001CLQ\u001DFC\u001D1\u001CQTY\u001D17\u001D40\u001DPG\u001CLM\u001DDF\u001CLQ\u001D83\u001DA\u001CLQ\u001DA1\u001D1\u001CLIN\u001D3\u001DA3\u001D974\u001CDTM\u001D600\u001D20200306\u001CREF\u001DTN\u001D3\u001CLM\u001DDF\u001CLQ\u001DEQ\u001DU\u001CLQ\u001DFC\u001D1\u001CQTY\u001D17\u001D10\u001DPG\u001CLM\u001DDF\u001CLQ\u001D83\u001DA\u001CLQ\u001DA1\u001D1\u001C"));
    }
}
