package logicole.servers.communications.business.outbound;

import logicole.common.general.util.DateUtil;
import logicole.common.general.util.JSONUtil;
import logicole.servers.communications.business.X12.X12DateProcessor;
import logicole.common.datamodels.communications.x12.X12Document;
import logicole.servers.communications.business.X12DocumentManager;
import logicole.servers.communications.business.translation.datamodel.LowLevelOutboundTranslationResponse;
import logicole.servers.communications.business.translation.datamodel.MaterialDueInAndReceiptTranslationInfo;
import logicole.servers.communications.business.translation.datamodel.MaterialDueinAndReceiptEdi527LineItem;
import logicole.servers.communications.business.translation.datamodel.Record100;
import logicole.servers.communications.business.translation.datamodel.Record112;
import logicole.servers.communications.business.translation.datamodel.Record125;
import logicole.servers.communications.business.translation.datamodel.Record225;
import logicole.servers.communications.business.translation.datamodel.Record235;
import logicole.servers.communications.business.translation.managers.outbound.MaterialDueInAndReceiptEdi527RManager;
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

import static logicole.servers.communications.business.outbound.MaterialDueInAndReceiptBsm527ManagerTest.convertToEdiCurrency;
import static logicole.servers.communications.business.outbound.MaterialDueInAndReceiptBsm527ManagerTest.convertToEdiQuantity;
import static logicole.servers.communications.business.outbound.MaterialDueInAndReceiptBsm527ManagerTest.parseRecord100;
import static logicole.servers.communications.business.outbound.MaterialDueInAndReceiptBsm527ManagerTest.parseRecord112;
import static logicole.servers.communications.business.outbound.MaterialDueInAndReceiptBsm527ManagerTest.parseRecord125;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class MaterialDueInAndReceiptEdi527RManagerTest {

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
    private MaterialDueInAndReceiptEdi527RManager spy;

    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void Edi527RSingleDetailRecordTest() {
        LowLevelOutboundTranslationResponse response;
        Record100 record100 = parseRecord100("100DLAFTPE527R    FILE TRANSFER PROTOCOL (FTP)EDI-MILS                                2583637   GONZALZB10.0.0.7                                                                                                                                                 DMLSS-qlnk-S                        no_edi_pw                                                                   SMSW45MXE      DA                                                                                                                                                                                                                      \n");
        Record112 record112 = parseRecord112("112S36121              10        S36121              170217061           01        170217061           1867830  P                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                       \n");
        Record125 record125 = parseRecord125("125W45MXEDRASMS77                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                       \n");
        Record225 record225 = this.parseRecord225("225DRASMSS4240016318044                   EA5000 W81NWY00646203 YPF020AJ0                             20200318                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                          \n");
        Record235 record235 = this.parseRecord235("235                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                     \n");
        String transInfo = "";
        String resp = "";
        JSONUtil jsonUtil = new JSONUtil();

        MaterialDueInAndReceiptTranslationInfo translationInfo = new MaterialDueInAndReceiptTranslationInfo();
        translationInfo.record100 = record100;
        translationInfo.record112 = record112;
        translationInfo.record125 = record125;

        MaterialDueinAndReceiptEdi527LineItem lineItem = new MaterialDueinAndReceiptEdi527LineItem();
        lineItem.record225 = record225;
        lineItem.record235 = record235;
        translationInfo.lineItems.add(lineItem);

        when(x12DocumentManager.fixControlCharacters("\u001D")).thenReturn("\u001D");
        when(x12DocumentManager.fixControlCharacters("\u001F")).thenReturn("\u001F");
        when(x12DocumentManager.fixControlCharacters("\u001C")).thenReturn("\u001C");
        when(x12DocumentManager.createX12Document(anyString(), anyString(), anyString(), anyString())).thenCallRealMethod();
        when(x12DocumentManager.createEmptyDocument(anyString(), anyString(), anyString(), anyString())).thenCallRealMethod();
        when(x12DocumentManager.createSegment(anyString())).thenCallRealMethod();
        when(x12DateProcessor.getEightDigitX12DateValue()).thenReturn("20200318");
        when(x12DateProcessor.getFourDigitX12TimeFormat()).thenReturn("0926");
        when(unitOfMeasureManager.getAnsiUnitOfMeasureByDodUnitOfMeasure(anyString())).thenReturn(record225.unitOfSaleCode);

        response = spy.translateDueInReceipt("\u001D", "\u001F", "\u001C", translationInfo);

        try {
            transInfo = jsonUtil.serialize(translationInfo);
            resp = jsonUtil.serialize(response);

        } catch (IOException e) {
            System.out.println(e.getCause());
        }

        System.out.println(transInfo);
        System.out.println(response.x12Document.getCurrentDocumentBuffer());

        assertTrue(response.x12Document.getCurrentDocumentBuffer().contains("BR\u001D00\u001DTH\u001D20200318\u001D\u001D\u001D\u001D\u001D\u001D0926\u001CN1\u001D41\u001D\u001D10\u001DW45MXE\u001D\u001DFR\u001CLIN\u001D\u001DFS\u001D4240016318044\u001CN9\u001DTN\u001DW81NWY00646203\u001CRCD\u001D1\u001D5000\u001DEA\u001CG62\u001DBV\u001D20200318\u001CLM\u001DDF\u001CLQ\u001D0\u001DDRA\u001CLQ\u001DDE\u001DA\u001CLQ\u001DA9\u001DYPF020\u001CN1\u001DZ4\u001D\u001DM4\u001DSMS\u001D\u001DTO\u001CFA1\u001DDZ\u001DD340\u001CFA2\u001DB5\u001DJ0\u001C"));
    }

    @Test
    public void Edi527RSingleDetailRecordWithSuffixCodeTest() {
        LowLevelOutboundTranslationResponse response;
        Record100 record100 = parseRecord100("100TWLHTPE527R    FILE TRANSFER PROTOCOL (FTP)EDI-MILS                                1121904   ROMANRI 10.0.0.7                                                                                                                                                 DMLSS-qhkg-S                        no_edi_pw                                                                   CB6WK4FW0YBHMEDDA                                                                                                                                                                                                                      \n");
        Record112 record112 = parseRecord112("112W80DLM              10        W80DLM              499001170           01        499001170           980184   P                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                       \n");
        Record125 record125 = parseRecord125("125WK4FW0DRACB677                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                       \n");
        Record225 record225 = this.parseRecord225("225DRACB6 ALE734000                       KT1    W81X2N00704713       JJ0                             20200323                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                          \n");
        Record235 record235 = this.parseRecord235("235Z                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                    \n");
        String transInfo = "";
        String resp = "";
        JSONUtil jsonUtil = new JSONUtil();

        MaterialDueInAndReceiptTranslationInfo translationInfo = new MaterialDueInAndReceiptTranslationInfo();
        translationInfo.record100 = record100;
        translationInfo.record112 = record112;
        translationInfo.record125 = record125;

        MaterialDueinAndReceiptEdi527LineItem lineItem = new MaterialDueinAndReceiptEdi527LineItem();
        lineItem.record225 = record225;
        lineItem.record235 = record235;
        translationInfo.lineItems.add(lineItem);

        when(x12DocumentManager.fixControlCharacters("\u001D")).thenReturn("\u001D");
        when(x12DocumentManager.fixControlCharacters("\u001F")).thenReturn("\u001F");
        when(x12DocumentManager.fixControlCharacters("\u001C")).thenReturn("\u001C");
        when(x12DocumentManager.createX12Document(anyString(), anyString(), anyString(), anyString())).thenCallRealMethod();
        when(x12DocumentManager.createEmptyDocument(anyString(), anyString(), anyString(), anyString())).thenCallRealMethod();
        when(x12DocumentManager.createSegment(anyString())).thenCallRealMethod();
        when(x12DateProcessor.getEightDigitX12DateValue()).thenReturn("20200323");
        when(x12DateProcessor.getFourDigitX12TimeFormat()).thenReturn("0853");
        when(unitOfMeasureManager.getAnsiUnitOfMeasureByDodUnitOfMeasure(anyString())).thenReturn(record225.unitOfSaleCode);

        response = spy.translateDueInReceipt("\u001D", "\u001F", "\u001C", translationInfo);

        try {
            transInfo = jsonUtil.serialize(translationInfo);
            resp = jsonUtil.serialize(response);

        } catch (IOException e) {
            System.out.println(e.getCause());
        }

        System.out.println(transInfo);
        System.out.println(response.x12Document.getCurrentDocumentBuffer());

        assertTrue(response.x12Document.getCurrentDocumentBuffer().contains("BR\u001D00\u001DTH\u001D20200323\u001D\u001D\u001D\u001D\u001D\u001D0853\u001CN1\u001D41\u001D\u001D10\u001DWK4FW0\u001D\u001DFR\u001CLIN\u001D\u001DFS\u001DALE734000\u001CN9\u001DTN\u001DW81X2N00704713\u001CRCD\u001D1\u001D1\u001DKT\u001CG62\u001DBV\u001D20200323\u001CN9\u001DW8\u001DZ\u001CLM\u001DDF\u001CLQ\u001D0\u001DDRA\u001CLQ\u001DDE\u001DJ\u001CN1\u001DZ4\u001D\u001DM4\u001DCB6\u001D\u001DTO\u001CFA1\u001DDZ\u001DD340\u001CFA2\u001DB5\u001DJ0\u001C"));
    }

    @Test
    public void Edi527RSingleDetailRecordWithFullRecord235Test() {
        LowLevelOutboundTranslationResponse response;
        Record100 record100 = parseRecord100("100TWLHTPE527R    FILE TRANSFER PROTOCOL (FTP)EDI-MILS                                1121804   RUSSELL 10.0.0.7                                                                                                                                                 DMLSS-qhkg-S                        no_edi_pw                                                                   CB6WK4FW0YPHAWIDA                                                                                                                                                                                                                      \n");
        Record112 record112 = parseRecord112("112W80DLM              10        W80DLM              499001170           01        499001170           980084   P                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                       \n");
        Record125 record125 = parseRecord125("125WK4FW0DRACB677                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                       \n");
        Record225 record225 = this.parseRecord225("225DRACB6 33342006410                     EA2    W81X2N00494681R      JJ0        122D        92       20200323                CS                                                                                                                                                                                                                                                                                                                                                                                                                                                                                        \n");
        Record235 record235 = this.parseRecord235("235A  YPHAWI   YPHAWI F                                                                                                        0      F45802060        45802065065                                                                                                                                                                                                                                                                                                                                                                                                                                                      \n");
        String transInfo = "";
        String resp = "";
        JSONUtil jsonUtil = new JSONUtil();

        MaterialDueInAndReceiptTranslationInfo translationInfo = new MaterialDueInAndReceiptTranslationInfo();
        translationInfo.record100 = record100;
        translationInfo.record112 = record112;
        translationInfo.record125 = record125;

        MaterialDueinAndReceiptEdi527LineItem lineItem = new MaterialDueinAndReceiptEdi527LineItem();
        lineItem.record225 = record225;
        lineItem.record235 = record235;
        translationInfo.lineItems.add(lineItem);

        when(x12DocumentManager.fixControlCharacters("\u001D")).thenReturn("\u001D");
        when(x12DocumentManager.fixControlCharacters("\u001F")).thenReturn("\u001F");
        when(x12DocumentManager.fixControlCharacters("\u001C")).thenReturn("\u001C");
        when(x12DocumentManager.createX12Document(anyString(), anyString(), anyString(), anyString())).thenCallRealMethod();
        when(x12DocumentManager.createEmptyDocument(anyString(), anyString(), anyString(), anyString())).thenCallRealMethod();
        when(x12DocumentManager.createSegment(anyString())).thenCallRealMethod();
        when(x12DateProcessor.getEightDigitX12DateValue()).thenReturn("20200323");
        when(x12DateProcessor.getFourDigitX12TimeFormat()).thenReturn("0752");
        when(unitOfMeasureManager.getAnsiUnitOfMeasureByDodUnitOfMeasure(anyString())).thenReturn(record225.unitOfSaleCode);

        response = spy.translateDueInReceipt("\u001D", "\u001F", "\u001C", translationInfo);

        try {
            transInfo = jsonUtil.serialize(translationInfo);
            resp = jsonUtil.serialize(response);

        } catch (IOException e) {
            System.out.println(e.getCause());
        }

        System.out.println(transInfo);
        System.out.println(response.x12Document.getCurrentDocumentBuffer());

        assertTrue(response.x12Document.getCurrentDocumentBuffer().contains("BR\u001D00\u001DTH\u001D20200323\u001D\u001D\u001D\u001D\u001D\u001D0752\u001CN1\u001D41\u001D\u001D10\u001DWK4FW0\u001D\u001DFR\u001CLIN\u001D\u001DFS\u001D33342006410\u001CN9\u001DTN\u001DW81X2N00494681\u001CRCD\u001D1\u001D2\u001DEA\u001CG62\u001DBV\u001D20200323\u001CN9\u001DW8\u001DA\u001CLM\u001DDF\u001CLQ\u001D0\u001DDRA\u001CLQ\u001DDE\u001DJ\u001CLQ\u001DEI\u001DF\u001CN1\u001DZ4\u001D\u001DM4\u001DCB6\u001D\u001DTO\u001CFA1\u001DDZ\u001DD340\u001CFA2\u001DB5\u001DJ0\u001C"));
    }

    public static Record225 parseRecord225(String rec225) {
        Record225 record225 = new Record225();

        record225.documentIdentifierCode = rec225.substring(3, 3 + 3).trim();
        record225.routingIdentifierCode = rec225.substring(6, 6 + 3).trim();
        record225.mediaStatusCode = rec225.substring(9, 9 + 1).trim();
        record225.itemIdentifierCode = rec225.substring(10, 10 + 32).trim();
        record225.unitOfSaleCode = rec225.substring(42, 42 + 2).trim();
        record225.quantity = convertToEdiQuantity(rec225.substring(44, 44 + 5).trim());

        record225.documentNumber = rec225.substring(49, 49 + 14).trim();
        record225.demandCode = rec225.substring(63, 63 + 1).trim();
        record225.supplementalAddress = rec225.substring(64, 64 + 6).trim();
        record225.signalCode = rec225.substring(70, 70 + 1).trim();
        record225.fundCode = rec225.substring(71, 71 + 2).trim();
        record225.distributionCode = rec225.substring(73, 73 + 3).trim();

        record225.cognizanceCode = rec225.substring(76, 76 + 2).trim();
        record225.projectCode = rec225.substring(78, 78 + 3).trim();
        record225.priorityCode = rec225.substring(81, 81 + 2).trim();
        record225.adviceCode = rec225.substring(83, 83 + 2).trim();
        record225.unitPrice = convertToEdiCurrency(rec225.substring(85, 85 + 12).trim());
        record225.cageCode = rec225.substring(97, 97 + 5).trim();

        record225.dateCreated = rec225.substring(102, 102 + 8).trim();
        record225.requiredDeliveryDate = rec225.substring(110, 110 + 8).trim();
        record225.shippingDate = rec225.substring(118, 118 + 8).trim();
        record225.fundSource = rec225.substring(126, 126 + 1).trim();
        record225.fundType = rec225.substring(127, 127 + 1).trim();

        return record225;
    }

    public static Record235 parseRecord235(String rec235) {
        Record235 record235 = new Record235();

        record235.suffixCode = rec235.substring(3, 3 + 1).trim();
        record235.discrepencyCode = rec235.substring(22, 22 + 1).trim();

        return record235;
    }
}
