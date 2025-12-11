package logicole.servers.communications.business.outbound;

import logicole.common.general.util.DateUtil;
import logicole.common.general.util.JSONUtil;
import logicole.servers.communications.business.X12.X12DateProcessor;
import logicole.common.datamodels.communications.x12.X12Document;
import logicole.servers.communications.business.X12DocumentManager;
import logicole.servers.communications.business.translation.datamodel.CreditDebitAdjustmentEdi812LineItem;
import logicole.servers.communications.business.translation.datamodel.CreditDebitAdjustmentEdi812TranslationInfo;
import logicole.servers.communications.business.translation.datamodel.LowLevelOutboundTranslationResponse;
import logicole.servers.communications.business.translation.datamodel.Record100;
import logicole.servers.communications.business.translation.datamodel.Record110;
import logicole.servers.communications.business.translation.datamodel.Record112;
import logicole.servers.communications.business.translation.datamodel.Record200;
import logicole.servers.communications.business.translation.datamodel.Record210;
import logicole.servers.communications.business.translation.managers.outbound.CreditDebitAdjustmentEdi812Manager;
import logicole.servers.communications.business.translation.utility.EdiEnvelopeManager;
import logicole.servers.communications.business.translation.utility.EdiValidationManager;
import logicole.servers.communications.business.translation.utility.QuantityTypeManager;
import logicole.servers.communications.business.translation.utility.TypeItemIdManager;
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

import static logicole.servers.communications.business.outbound.MaterialDueInAndReceiptBsm527ManagerTest.convertToEdiQuantity;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class CreditDebitAdjustmentEdi812ManagerTest {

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
    @Mock
    private QuantityTypeManager quantityTypeManager;
    @Mock
    private TypeItemIdManager typeItemIdManager;

    @Spy
    @InjectMocks
    private CreditDebitAdjustmentEdi812Manager spy;

    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void Edi812SingleLineItemTest() {
        LowLevelOutboundTranslationResponse response;
        Record100 record100 = MaterialDueInAndReceiptBsm527ManagerTest.parseRecord100("100DFSFTPE812S    FILE TRANSFER PROTOCOL (FTP)ANSI X.12 812 TXN SET                       17368 DFAS    10.0.0.7                                                                                                                                                 DMLSS-qhlz-S                        no_edi_pw                                                                                        \n");
        Record110 record110 = this.parseRecord110("1102020100120200312N68906N68094760-763-5771    AZE000002\n");
        Record112 record112 = MaterialDueInAndReceiptBsm527ManagerTest.parseRecord112("112N68094              10        610                 004266797           01        004266797           000372580P\n");
        Record200 record200 = this.parseRecord200("2000000104682C20200101\n");
        Record210 record210 = this.parseRecord210("210610680940BBAA1N6809400714369       C2200260     TAZET         CAIZA04GS01     ACECIDE-C*     OPR 20200312MSER NNCS0000010000000000 \n");
        String transInfo = "";
        JSONUtil jsonUtil = new JSONUtil();

        CreditDebitAdjustmentEdi812LineItem lineItem = new CreditDebitAdjustmentEdi812LineItem();
        lineItem.record200 = record200;
        lineItem.record210 = record210;

        CreditDebitAdjustmentEdi812TranslationInfo translationInfo = new CreditDebitAdjustmentEdi812TranslationInfo();
        translationInfo.record100 = record100;
        translationInfo.record110 = record110;
        translationInfo.record112 = record112;
        translationInfo.lineItems.add(lineItem);

        when(x12DocumentManager.fixControlCharacters("\u001D")).thenReturn("\u001D");
        when(x12DocumentManager.fixControlCharacters("\u001F")).thenReturn("\u001F");
        when(x12DocumentManager.fixControlCharacters("\u001C")).thenReturn("\u001C");
        when(x12DocumentManager.createX12Document(anyString(), anyString(), anyString(), anyString())).thenCallRealMethod();
        when(x12DocumentManager.createEmptyDocument(anyString(), anyString(), anyString(), anyString())).thenCallRealMethod();
        when(x12DocumentManager.createSegment(anyString())).thenCallRealMethod();
        when(x12DateProcessor.getEightDigitX12DateValue()).thenReturn("20200312");

        response = spy.translateEdi812(
            "\u001D",
            "\u001F",
            "\u001C", translationInfo);

        try {
            transInfo = jsonUtil.serialize(translationInfo);
        } catch (IOException e) {
            System.out.println(e.getCause());
        }

        System.out.println(transInfo);
        System.out.println(response.x12Document.getCurrentDocumentBuffer());

        assertTrue(response.x12Document.getCurrentDocumentBuffer().contains("BCD\u001D20200312\u001DZ\u001DT\u001D00\u001DC\u001D\u001D\u001D\u001D\u001D00\u001CDTM\u001D097\u001D20200312\u001CN1\u001DZ4\u001D\u001D10\u001DN68906\u001CN1\u001D1Q\u001D\u001D10\u001DN68094\u001CN9\u001DSJ\u001DAZE\u001CN9\u001DWF\u001D000002\u001CPER\u001DIC\u001D\u001DTE\u001D760-763-5771\u001CCDD\u001DD1\u001DC\u001D\u001D104682\u001DN\u001D\u001D1\u001DCS\u001D\u001DCHG\u001D0\u001CN9\u001DDD\u001D610\u001CN9\u001D88\u001D680940BBAA1\u001CN9\u001DRQ\u001DN6809400714369\u001CN9\u001D9X\u001DC2\u001CN9\u001D91\u001D260\u001CN9\u001DAT\u001DT\u001CN9\u001DSJ\u001DAZE\u001CN9\u001D1Z\u001DT\u001CN9\u001DVE\u001DCAI\u001CN9\u001DFU\u001DZA\u001CN9\u001DJB\u001D04GS01\u001CN9\u001DIX\u001DACECIDE-C*\u001CN9\u001DEH\u001DOPR\u001CN9\u001DACD\u001DM\u001CN9\u001DCS\u001DSER\u001CN9\u001D8V\u001DN\u001CDTM\u001D378\u001D20200101\u001CDTM\u001D097\u001D20200312\u001C"));
    }

    @Test
    public void Edi812MultipleLineItemTest() {
        LowLevelOutboundTranslationResponse response;
        Record100 record100 = MaterialDueInAndReceiptBsm527ManagerTest.parseRecord100("100DFSFTPE812F    FILE TRANSFER PROTOCOL (FTP)ANSI X.12 812 TXN SET                        8523 DFAS    10.0.0.7                                                                                                                                                 DMLSS-qlox-S                        no_edi_pw                                                                                        \n");
        Record110 record110 = this.parseRecord110("1102020100120200227F67100FM4528723-5239        971000006\n");
        Record112 record112 = MaterialDueInAndReceiptBsm527ManagerTest.parseRecord112("112FM4528              10        AF812G4             146889019           01        146889019           000048003P\n");
        Record200 record200_1 = this.parseRecord200("2000000000979C20200101");
        Record210 record210_1 = this.parseRecord210("210BRI3H5511     3H551100443107       C2200604     1   6B        SMS6B430        6515013369306  OPR 20200227MSERNNRBX0000010000000000N\n");
        Record200 record200_2 = this.parseRecord200("2000000012753C20200101\n");
        Record210 record210_2 = this.parseRecord210("210BRI3H5511     3H551100443050       C2200604     1   6B        SMS6B430        213336         OPR 20200227MSERNNRKT0000010000000000N\n");
        Record200 record200_3 = this.parseRecord200("2000000003456C20200101\n");
        Record210 record210_3 = this.parseRecord210("210BRI3H5610     3H561000103024       C2200615     1   6B        SMS6B400        59762444002    OPR 20200227MSERNNREA0000080000000000N\n");
        Record200 record200_4 = this.parseRecord200("2000000016284C20200101\n");
        Record210 record210_4 = this.parseRecord210("210BRI3H5610     3H561000553091       C2200615     1   6B        SMS6B400        00115169549    OPR 20200227MSERNNREA0000010000000000N\n");
        Record200 record200_5 = this.parseRecord200("2000000465552C20200101\n");
        Record210 record210_5 = this.parseRecord210("210BRI3H5610     3H561000553070       C2200615     1   6B        SMS6B400        00052433001    OPR 20200227MSERNNREA0000080000000000N\n");
        Record200 record200_6 = this.parseRecord200("2000000022805C20200101\n");
        Record210 record210_6 = this.parseRecord210("210BRI3H5610     3H561000553081       C2200615     1   6B        SMS6B400        01-A1400-A     OPR 20200227MSERNNRBX0000050000000000N\n");

        String transInfo = "";
        JSONUtil jsonUtil = new JSONUtil();

        CreditDebitAdjustmentEdi812LineItem lineItem_1 = new CreditDebitAdjustmentEdi812LineItem();
        lineItem_1.record200 = record200_1;
        lineItem_1.record210 = record210_1;

        CreditDebitAdjustmentEdi812LineItem lineItem_2 = new CreditDebitAdjustmentEdi812LineItem();
        lineItem_2.record200 = record200_2;
        lineItem_2.record210 = record210_2;

        CreditDebitAdjustmentEdi812LineItem lineItem_3 = new CreditDebitAdjustmentEdi812LineItem();
        lineItem_3.record200 = record200_3;
        lineItem_3.record210 = record210_3;

        CreditDebitAdjustmentEdi812LineItem lineItem_4 = new CreditDebitAdjustmentEdi812LineItem();
        lineItem_4.record200 = record200_4;
        lineItem_4.record210 = record210_4;

        CreditDebitAdjustmentEdi812LineItem lineItem_5 = new CreditDebitAdjustmentEdi812LineItem();
        lineItem_5.record200 = record200_5;
        lineItem_5.record210 = record210_5;

        CreditDebitAdjustmentEdi812LineItem lineItem_6 = new CreditDebitAdjustmentEdi812LineItem();
        lineItem_6.record200 = record200_6;
        lineItem_6.record210 = record210_6;

        CreditDebitAdjustmentEdi812TranslationInfo translationInfo = new CreditDebitAdjustmentEdi812TranslationInfo();
        translationInfo.record100 = record100;
        translationInfo.record110 = record110;
        translationInfo.record112 = record112;
        translationInfo.lineItems.add(lineItem_1);
        translationInfo.lineItems.add(lineItem_2);
        translationInfo.lineItems.add(lineItem_3);
        translationInfo.lineItems.add(lineItem_4);
        translationInfo.lineItems.add(lineItem_5);
        translationInfo.lineItems.add(lineItem_6);

        when(x12DocumentManager.fixControlCharacters("\u001D")).thenReturn("\u001D");
        when(x12DocumentManager.fixControlCharacters("\u001F")).thenReturn("\u001F");
        when(x12DocumentManager.fixControlCharacters("\u001C")).thenReturn("\u001C");
        when(x12DocumentManager.createX12Document(anyString(), anyString(), anyString(), anyString())).thenCallRealMethod();
        when(x12DocumentManager.createEmptyDocument(anyString(), anyString(), anyString(), anyString())).thenCallRealMethod();
        when(x12DocumentManager.createSegment(anyString())).thenCallRealMethod();
        when(x12DateProcessor.getEightDigitX12DateValue()).thenReturn("20200312");

        response = spy.translateEdi812(
            "\u001D",
            "\u001F",
            "\u001C", translationInfo);

        try {
            transInfo = jsonUtil.serialize(translationInfo);
        } catch (IOException e) {
            System.out.println(e.getCause());
        }

        System.out.println(transInfo);
        System.out.println(response.x12Document.getCurrentDocumentBuffer());

        assertTrue(response.x12Document.getCurrentDocumentBuffer().contains("BCD\u001D20200312\u001DZ\u001DT\u001D00\u001DC\u001D\u001D\u001D\u001D\u001D00\u001CDTM\u001D097\u001D20200227\u001CN1\u001DZ4\u001D\u001D10\u001DF67100\u001CN1\u001D1Q\u001D\u001D10\u001DFM4528\u001CN9\u001DSJ\u001D971\u001CN9\u001DWF\u001D000006\u001CPER\u001DIC\u001D\u001DTE\u001D723-5239\u001CCDD\u001DD1\u001DC\u001D\u001D979\u001DN\u001D\u001D1\u001DBX\u001D\u001DCHG\u001D0\u001CN9\u001DDD\u001DBRI\u001CN9\u001D88\u001D3H5511\u001CN9\u001DRQ\u001D3H551100443107\u001CN9\u001D9X\u001DC2\u001CN9\u001D91\u001D604\u001CN9\u001DAT\u001D1\u001CN9\u001D1Z\u001D6B\u001CN9\u001DVE\u001DSMS\u001CN9\u001DFU\u001D6B\u001CN9\u001DJB\u001D430\u001CN9\u001DIX\u001D6515013369306\u001CN9\u001DEH\u001DOPR\u001CN9\u001DACD\u001DM\u001CN9\u001DCS\u001DSER\u001CN9\u001D6Y\u001DN\u001CN9\u001D8V\u001DR\u001CN9\u001DET\u001DN\u001CDTM\u001D378\u001D20200101\u001CDTM\u001D097\u001D20200227\u001CCDD\u001DD1\u001DC\u001D\u001D12753\u001DN\u001D\u001D1\u001DKT\u001D\u001DCHG\u001D0\u001CN9\u001DDD\u001DBRI\u001CN9\u001D88\u001D3H5511\u001CN9\u001DRQ\u001D3H551100443050\u001CN9\u001D9X\u001DC2\u001CN9\u001D91\u001D604\u001CN9\u001DAT\u001D1\u001CN9\u001D1Z\u001D6B\u001CN9\u001DVE\u001DSMS\u001CN9\u001DFU\u001D6B\u001CN9\u001DJB\u001D430\u001CN9\u001DIX\u001D213336\u001CN9\u001DEH\u001DOPR\u001CN9\u001DACD\u001DM\u001CN9\u001DCS\u001DSER\u001CN9\u001D6Y\u001DN\u001CN9\u001D8V\u001DR\u001CN9\u001DET\u001DN\u001CDTM\u001D378\u001D20200101\u001CDTM\u001D097\u001D20200227\u001CCDD\u001DD1\u001DC\u001D\u001D3456\u001DN\u001D\u001D8\u001DEA\u001D\u001DCHG\u001D0\u001CN9\u001DDD\u001DBRI\u001CN9\u001D88\u001D3H5610\u001CN9\u001DRQ\u001D3H561000103024\u001CN9\u001D9X\u001DC2\u001CN9\u001D91\u001D615\u001CN9\u001DAT\u001D1\u001CN9\u001D1Z\u001D6B\u001CN9\u001DVE\u001DSMS\u001CN9\u001DFU\u001D6B\u001CN9\u001DJB\u001D400\u001CN9\u001DIX\u001D59762444002\u001CN9\u001DEH\u001DOPR\u001CN9\u001DACD\u001DM\u001CN9\u001DCS\u001DSER\u001CN9\u001D6Y\u001DN\u001CN9\u001D8V\u001DR\u001CN9\u001DET\u001DN\u001CDTM\u001D378\u001D20200101\u001CDTM\u001D097\u001D20200227\u001CCDD\u001DD1\u001DC\u001D\u001D16284\u001DN\u001D\u001D1\u001DEA\u001D\u001DCHG\u001D0\u001CN9\u001DDD\u001DBRI\u001CN9\u001D88\u001D3H5610\u001CN9\u001DRQ\u001D3H561000553091\u001CN9\u001D9X\u001DC2\u001CN9\u001D91\u001D615\u001CN9\u001DAT\u001D1\u001CN9\u001D1Z\u001D6B\u001CN9\u001DVE\u001DSMS\u001CN9\u001DFU\u001D6B\u001CN9\u001DJB\u001D400\u001CN9\u001DIX\u001D00115169549\u001CN9\u001DEH\u001DOPR\u001CN9\u001DACD\u001DM\u001CN9\u001DCS\u001DSER\u001CN9\u001D6Y\u001DN\u001CN9\u001D8V\u001DR\u001CN9\u001DET\u001DN\u001CDTM\u001D378\u001D20200101\u001CDTM\u001D097\u001D20200227\u001CCDD\u001DD1\u001DC\u001D\u001D465552\u001DN\u001D\u001D8\u001DEA\u001D\u001DCHG\u001D0\u001CN9\u001DDD\u001DBRI\u001CN9\u001D88\u001D3H5610\u001CN9\u001DRQ\u001D3H561000553070\u001CN9\u001D9X\u001DC2\u001CN9\u001D91\u001D615\u001CN9\u001DAT\u001D1\u001CN9\u001D1Z\u001D6B\u001CN9\u001DVE\u001DSMS\u001CN9\u001DFU\u001D6B\u001CN9\u001DJB\u001D400\u001CN9\u001DIX\u001D00052433001\u001CN9\u001DEH\u001DOPR\u001CN9\u001DACD\u001DM\u001CN9\u001DCS\u001DSER\u001CN9\u001D6Y\u001DN\u001CN9\u001D8V\u001DR\u001CN9\u001DET\u001DN\u001CDTM\u001D378\u001D20200101\u001CDTM\u001D097\u001D20200227\u001CCDD\u001DD1\u001DC\u001D\u001D22805\u001DN\u001D\u001D5\u001DBX\u001D\u001DCHG\u001D0\u001CN9\u001DDD\u001DBRI\u001CN9\u001D88\u001D3H5610\u001CN9\u001DRQ\u001D3H561000553081\u001CN9\u001D9X\u001DC2\u001CN9\u001D91\u001D615\u001CN9\u001DAT\u001D1\u001CN9\u001D1Z\u001D6B\u001CN9\u001DVE\u001DSMS\u001CN9\u001DFU\u001D6B\u001CN9\u001DJB\u001D400\u001CN9\u001DIX\u001D01-A1400-A\u001CN9\u001DEH\u001DOPR\u001CN9\u001DACD\u001DM\u001CN9\u001DCS\u001DSER\u001CN9\u001D6Y\u001DN\u001CN9\u001D8V\u001DR\u001CN9\u001DET\u001DN\u001CDTM\u001D378\u001D20200101\u001CDTM\u001D097\u001D20200227\u001C"));
    }

    public static Record110 parseRecord110(String rec110) {
        Record110 record110 = new Record110();

        record110.transactionDate = rec110.substring(11, 11 + 8).trim();
        record110.supplementalAddress = rec110.substring(19, 19 + 6).trim();
        record110.organizationId = rec110.substring(25, 25 + 6).trim();
        record110.phoneNumber = rec110.substring(31, 31 + 16).trim();
        record110.blockNumber = rec110.substring(47, 47 + 3).trim();
        record110.recordCount = rec110.substring(50, 50 + 6).trim();

        return record110;
    }

    public static Record200 parseRecord200(String rec200) {
        Record200 record200 = new Record200();

        record200.totalPrice = convertToEdiQuantity(rec200.substring(3, 3 + 10).trim());  // This is treated as a quantity type number and should not be processed with convertToEdiCurrency.
        record200.debitCreditIndicator = rec200.substring(13, 13 + 1).trim();
        record200.fiscalYearObligation = rec200.substring(14, 14 + 8).trim();

        return record200;
    }

    public static Record210 parseRecord210(String rec210) {
        Record210 record210 = new Record210();

        record210.accountingTransactionCode = rec210.substring(3, 3 + 3).trim();
        record210.expenseCenter = rec210.substring(6, 6 + 11).trim();
        record210.documentNumber = rec210.substring(17, 17 + 15).trim();
        record210.projectCode = rec210.substring(32, 32 + 6).trim();
        record210.materialCatelogCode = rec210.substring(38, 38 + 5).trim();
        record210.elementOfResource = rec210.substring(43, 43 + 8).trim();
        record210.accountingRequirementsCode = rec210.substring(51, 51 + 1).trim();
        record210.blockNumber = rec210.substring(52, 52 + 3).trim();
        record210.financialCode = rec210.substring(55, 55 + 10).trim();
        record210.sourceOfSupplyTypeCode = rec210.substring(65, 65 + 3).trim();
        record210.fundCode = rec210.substring(68, 68 + 2).trim();
        record210.projectCenter = rec210.substring(70, 70 + 11).trim();
        record210.itemId = rec210.substring(81, 81 + 15).trim();
        record210.stratTypeCode = rec210.substring(96, 96 + 3).trim();
        record210.wrmCode = rec210.substring(99, 99 + 1).trim();
        record210.transactionDate = rec210.substring(100, 100 + 8).trim();
        record210.commodityClass = rec210.substring(108, 108 + 1).trim();
        record210.stratStateCode = rec210.substring(109, 109 + 3).trim();
        record210.equipmentId = rec210.substring(112, 112 + 1).trim();
        record210.reversalIndicator = rec210.substring(113, 113 + 1).trim();
        record210.refundCode = rec210.substring(114, 114 + 1).trim();
        record210.unitOfSale = rec210.substring(115, 115 + 2).trim();
        record210.quantity = convertToEdiQuantity(rec210.substring(117, 117 + 6).trim());
        record210.oldUnitPrice = convertToEdiQuantity(rec210.substring(123, 123 + 10).trim());  // intentionally using convertToEdiQuantity here!
        record210.premiumTransportCode = rec210.substring(133, 133 + 1).trim();

        return record210;
    }
}
