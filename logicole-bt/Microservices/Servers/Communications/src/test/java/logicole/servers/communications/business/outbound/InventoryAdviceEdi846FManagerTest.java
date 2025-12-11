package logicole.servers.communications.business.outbound;

import logicole.common.general.util.DateUtil;
import logicole.common.general.util.JSONUtil;
import logicole.servers.communications.business.X12.X12DateProcessor;
import logicole.common.datamodels.communications.x12.X12Document;
import logicole.servers.communications.business.X12DocumentManager;
import logicole.servers.communications.business.translation.datamodel.InventoryInquiryAdviceEdi846FTranslationInfo;
import logicole.servers.communications.business.translation.datamodel.LowLevelOutboundTranslationResponse;
import logicole.servers.communications.business.translation.datamodel.Record100;
import logicole.servers.communications.business.translation.datamodel.Record110;
import logicole.servers.communications.business.translation.datamodel.Record112;
import logicole.servers.communications.business.translation.datamodel.Record200;
import logicole.servers.communications.business.translation.managers.outbound.InventoryInquiryAdviceEdi846FManager;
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
import static logicole.servers.communications.business.outbound.MaterialDueInAndReceiptBsm527ManagerTest.parseRecord112;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class InventoryAdviceEdi846FManagerTest {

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
    private InventoryInquiryAdviceEdi846FManager spy;

    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void translateEdi846FSingleDetailLineTest() {
        LowLevelOutboundTranslationResponse response;
        Record100 record100 = MaterialDueInAndReceiptBsm527ManagerTest.parseRecord100("100DFSFTPE846F    FILE TRANSFER PROTOCOL (FTP)ANSI X.12 846 TXN SET                        3478 DFAS    10.0.0.7                                                                                                                                                 DMLSS-qhmm-S                        no_edi_pw                                                                                        \n");
        Record110 record110 = this.parseRecord110("110FM202045520200320\n");
        Record112 record112 = parseRecord112("112FM2020              10        AF846               941734857           01        941734857           000096571P\n");
        Record200 record200 = this.parseRecord200("200PCZ000001SMS     LABA610B                        PG   0000000001M   FM202000808997 120200320           NOPR  0000000003000001      C6B        6BCS         \n");

        String transInfo = "";
        JSONUtil jsonUtil = new JSONUtil();

        InventoryInquiryAdviceEdi846FTranslationInfo translationInfo = new InventoryInquiryAdviceEdi846FTranslationInfo();

        translationInfo.record100 = record100;
        translationInfo.record110 = record110;
        translationInfo.record112 = record112;
        translationInfo.lineItems.add(record200);

        when(x12DocumentManager.fixControlCharacters("\u001D")).thenReturn("\u001D");
        when(x12DocumentManager.fixControlCharacters("\u001F")).thenReturn("\u001F");
        when(x12DocumentManager.fixControlCharacters("\u001C")).thenReturn("\u001C");
        when(x12DocumentManager.createX12Document(anyString(), anyString(), anyString(), anyString())).thenCallRealMethod();
        when(x12DocumentManager.createEmptyDocument(anyString(), anyString(), anyString(), anyString())).thenCallRealMethod();
        when(x12DocumentManager.createSegment(anyString())).thenCallRealMethod();

        response = spy.translateEdi846("\u001D", "\u001F", "\u001C", translationInfo);

        try {
            transInfo = jsonUtil.serialize(translationInfo);

        } catch (IOException e) {
            System.out.println(e.getCause());
        }

        System.out.println(transInfo);
        System.out.println(response.x12Document.getCurrentDocumentBuffer());

        assertTrue(response.x12Document.getCurrentDocumentBuffer().contains("BIA\u001D00\u001DTJ\u001DZ\u001D20200320\u001CN1\u001D1Q\u001D\u001D10\u001DFM2020\u001CREF\u001DSJ\u001D455\u001CLIN\u001D1\u001DFS\u001DLABA610B\u001CDTM\u001D600\u001D20200320\u001CCTP\u001DGV\u001DACT\u001D0.01\u001D1\u001DPG\u001CCTP\u001DGV\u001DUCP\u001D0.03\u001D1\u001DCS\u001CREF\u001DDD\u001DPCZ\u001CREF\u001DVE\u001DSMS\u001CREF\u001D91\u001DM\u001CREF\u001DRQ\u001DFM202000808997\u001CREF\u001DAT\u001D1\u001CREF\u001DAM\u001DNC\u001CREF\u001DEH\u001DOPR\u001CREF\u001D1Z\u001D6B\u001C"));
    }

    @Test
    public void translateEdi846FMultipleDetailLineTest() {
        LowLevelOutboundTranslationResponse response;
        Record100 record100 = MaterialDueInAndReceiptBsm527ManagerTest.parseRecord100("100DFSFTPE846F    FILE TRANSFER PROTOCOL (FTP)ANSI X.12 846 TXN SET                        3477 DFAS    10.0.0.7                                                                                                                                                 DMLSS-qhmm-S                        no_edi_pw                                                                                        \n");
        Record110 record110 = this.parseRecord110("110FM202045020200319\n");
        Record112 record112 = parseRecord112("112FM2020              10        AF846               941734857           01        941734857           000096506P\n");
        Record200 record200 = this.parseRecord200("200PCZ000001SMS     6515015959719                   BX   0000000078M   FM202000798997 120200319           NWRMW 0000000001000001      C6B        6B           \n");
        Record200 record200_1 = this.parseRecord200("200PCZ000001SMS     6515015959719                   BX   0000000001M   FM202000798997 120200319           NWRMW 0000000074000001      C6B        6BBX         \n");

        String transInfo = "";
        JSONUtil jsonUtil = new JSONUtil();

        InventoryInquiryAdviceEdi846FTranslationInfo translationInfo = new InventoryInquiryAdviceEdi846FTranslationInfo();

        translationInfo.record100 = record100;
        translationInfo.record110 = record110;
        translationInfo.record112 = record112;
        translationInfo.lineItems.add(record200);
        translationInfo.lineItems.add(record200_1);

        when(x12DocumentManager.fixControlCharacters("\u001D")).thenReturn("\u001D");
        when(x12DocumentManager.fixControlCharacters("\u001F")).thenReturn("\u001F");
        when(x12DocumentManager.fixControlCharacters("\u001C")).thenReturn("\u001C");
        when(x12DocumentManager.createX12Document(anyString(), anyString(), anyString(), anyString())).thenCallRealMethod();
        when(x12DocumentManager.createEmptyDocument(anyString(), anyString(), anyString(), anyString())).thenCallRealMethod();
        when(x12DocumentManager.createSegment(anyString())).thenCallRealMethod();

        response = spy.translateEdi846("\u001D", "\u001F", "\u001C", translationInfo);

        try {
            transInfo = jsonUtil.serialize(translationInfo);

        } catch (IOException e) {
            System.out.println(e.getCause());
        }

        System.out.println(transInfo);
        System.out.println(response.x12Document.getCurrentDocumentBuffer());

        assertTrue(response.x12Document.getCurrentDocumentBuffer().contains("BIA\u001D00\u001DTJ\u001DZ\u001D20200319\u001CN1\u001D1Q\u001D\u001D10\u001DFM2020\u001CREF\u001DSJ\u001D450\u001CLIN\u001D1\u001DFS\u001D6515015959719\u001CDTM\u001D600\u001D20200319\u001CCTP\u001DGV\u001DACT\u001D0.78\u001D1\u001DBX\u001CCTP\u001DGV\u001DUCP\u001D0.01\u001D1\u001DZZ\u001CREF\u001DDD\u001DPCZ\u001CREF\u001DVE\u001DSMS\u001CREF\u001D91\u001DM\u001CREF\u001DRQ\u001DFM202000798997\u001CREF\u001DAT\u001D1\u001CREF\u001DAM\u001DNC\u001CREF\u001DEH\u001DWRM\u001CREF\u001DM1\u001DW\u001CREF\u001D1Z\u001D6B\u001CLIN\u001D2\u001DFS\u001D6515015959719\u001CDTM\u001D600\u001D20200319\u001CCTP\u001DGV\u001DACT\u001D0.01\u001D1\u001DBX\u001CCTP\u001DGV\u001DUCP\u001D0.74\u001D1\u001DBX\u001CREF\u001DDD\u001DPCZ\u001CREF\u001DVE\u001DSMS\u001CREF\u001D91\u001DM\u001CREF\u001DRQ\u001DFM202000798997\u001CREF\u001DAT\u001D1\u001CREF\u001DAM\u001DNC\u001CREF\u001DEH\u001DWRM\u001CREF\u001DM1\u001DW\u001CREF\u001D1Z\u001D6B\u001C"));
    }

    public Record110 parseRecord110(String rec110) {
        Record110 record110 = new Record110();

        record110.organizationId = rec110.substring(3, 3 + 6).trim();
        record110.blockNumber = rec110.substring(9, 9 + 3).trim();
        record110.transactionDate = rec110.substring(12, 12 + 8).trim();

        return record110;
    }

    public Record200 parseRecord200(String rec200) {
        Record200 record200 = new Record200();

        record200.transactionCode = rec200.substring(3, 3 + 3).trim();
        record200.dueInQuantity = convertToEdiQuantity(rec200.substring(6, 6 + 6).trim());
        record200.sourceOfSupplyTypeCode = rec200.substring(12, 12 + 3).trim();
        record200.materialCatalogCode = rec200.substring(15, 15 + 5).trim();
        record200.typeItemId = rec200.substring(20, 20 + 32).trim();
        record200.unitOfPurchaseCode = rec200.substring(52, 52 + 2).trim();
        record200.suffixCode = rec200.substring(54, 54 + 1).trim();
        record200.adviceCode = rec200.substring(55, 55 + 2).trim();
        record200.totalPrice = convertToEdiCurrency(rec200.substring(57, 57 + 10).trim());
        record200.elementOfResourceCode = rec200.substring(67, 67 + 4).trim();
        record200.documentNumber = rec200.substring(71, 71 + 15).trim();
        record200.accountingRequirementsCode = rec200.substring(86, 86 + 1).trim();
        record200.transactionDate = rec200.substring(87, 87 + 8).trim();
        record200.expenseCenter = rec200.substring(95, 95 + 11).trim();
        record200.customerReversalIndicator = rec200.substring(106, 106 + 1).trim();
        record200.stratTypeCode = rec200.substring(107, 107 + 3).trim();
        record200.wrmCode = rec200.substring(110, 110 + 1).trim();
        record200.oldAccountingRequirementsCode = rec200.substring(111, 111 + 1).trim();
        record200.oldUnitPrice = convertToEdiCurrency(rec200.substring(112, 112 + 10).trim());
        record200.oldQuantity = convertToEdiQuantity(rec200.substring(122, 122 + 6).trim());
        record200.oldElementOfResource = rec200.substring(128, 128 + 4).trim();
        record200.equipmentId = rec200.substring(132, 132 + 1).trim();
        record200.refundCode = rec200.substring(133, 133 + 1).trim();
        record200.debitCreditIndicator = rec200.substring(134, 134 + 1).trim();
        record200.financialCode = rec200.substring(135, 135 + 10).trim();
        record200.materialManagementServiceFundCode = rec200.substring(145, 145 + 2).trim();
        record200.oldUnitOfSaleCode = rec200.substring(147, 147 + 2).trim();
        record200.signalCode = rec200.substring(149, 149 + 1).trim();
        record200.supplementaryAddress = rec200.substring(150, 150 + 6).trim();
        record200.customerFundCode = rec200.substring(156, 156 + 2);

        return record200;
    }
}
