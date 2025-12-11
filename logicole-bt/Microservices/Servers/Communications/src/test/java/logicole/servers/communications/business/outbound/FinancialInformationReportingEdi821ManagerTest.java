package logicole.servers.communications.business.outbound;

import logicole.common.general.util.DateUtil;
import logicole.common.general.util.JSONUtil;
import logicole.servers.communications.business.X12.X12DateProcessor;
import logicole.common.datamodels.communications.x12.X12Document;
import logicole.servers.communications.business.X12DocumentManager;
import logicole.servers.communications.business.translation.datamodel.FinancialInformationReporting821LineItem;
import logicole.servers.communications.business.translation.datamodel.FinancialInformationReporting821TranslationInfo;
import logicole.servers.communications.business.translation.datamodel.LowLevelOutboundTranslationResponse;
import logicole.servers.communications.business.translation.datamodel.Record100;
import logicole.servers.communications.business.translation.datamodel.Record110;
import logicole.servers.communications.business.translation.datamodel.Record112;
import logicole.servers.communications.business.translation.datamodel.Record200;
import logicole.servers.communications.business.translation.managers.outbound.FinancialInformationReportingEdi821Manager;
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
public class FinancialInformationReportingEdi821ManagerTest {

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
    private FinancialInformationReportingEdi821Manager spy;

    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void translateEdi821SingleDetailLineTest() {
        LowLevelOutboundTranslationResponse response;
        Record100 record100 = MaterialDueInAndReceiptBsm527ManagerTest.parseRecord100("100DFSFTPE821S    FILE TRANSFER PROTOCOL (FTP)ANSI X.12 821 TXN SET                        9390 DFAS    10.0.0.7                                                                                                                                                 DMLSS-qlor-S                        no_edi_pw                                                                                        \n");
        Record110 record110 = this.parseRecord110("110N002030000000179}A1P0000012020032220201001\n");
        Record112 record112 = parseRecord112("112N00203              10        540                 111920690           01        111920690           000389102P\n");
        Record200 record200 = this.parseRecord200("2000000018888514604                      BXN0000001790A2020032220200101N0020300234461       C2200AASPE2DV17D4009                    DPV540260     002030DFBA1TDT                             0000000000    DRAIN INCISION 18X.25IN PENROSE NATURAL RUBBER GRAVITY STERILE LATEX DISPOSABL     DPVR166515 SPE2DV20F4GVC      \n");

        String transInfo = "";
        JSONUtil jsonUtil = new JSONUtil();

        FinancialInformationReporting821TranslationInfo translationInfo = new FinancialInformationReporting821TranslationInfo();

        translationInfo.record100 = record100;
        translationInfo.record110 = record110;
        translationInfo.record112 = record112;
        FinancialInformationReporting821LineItem lineItem = new FinancialInformationReporting821LineItem();
        lineItem.record200 = record200;
        translationInfo.lineItems.add(lineItem);

        when(x12DocumentManager.fixControlCharacters("\u001D")).thenReturn("\u001D");
        when(x12DocumentManager.fixControlCharacters("\u001F")).thenReturn("\u001F");
        when(x12DocumentManager.fixControlCharacters("\u001C")).thenReturn("\u001C");
        when(x12DocumentManager.createX12Document(anyString(), anyString(), anyString(), anyString())).thenCallRealMethod();
        when(x12DocumentManager.createEmptyDocument(anyString(), anyString(), anyString(), anyString())).thenCallRealMethod();
        when(x12DocumentManager.createSegment(anyString())).thenCallRealMethod();

        response = spy.translateEdi821FinancialInfoReporting("\u001D", "\u001F", "\u001C", translationInfo);

        try {
            transInfo = jsonUtil.serialize(translationInfo);

        } catch (IOException e) {
            System.out.println(e.getCause());
        }

        System.out.println(transInfo);
        System.out.println(response.x12Document.getCurrentDocumentBuffer());

        assertTrue(response.x12Document.getCurrentDocumentBuffer().contains("B2A\u001D00\u001DDO\u001CDTM\u001D097\u001D20200322\u001CDTM\u001DYXX\u001D20201001\u001CTRN\u001D1\u001DZ\u001CN1\u001DZ4\u001D\u001D10\u001DN00203\u001CREF\u001DSJ\u001DA1P\u001CREF\u001DW8\u001D0000000179}\u001CREF\u001DWF\u001D000001\u001CENT\u001D00\u001CACT\u001D1\u001CFIR\u001D21\u001D350\u001D17.9\u001D\u001D\u001D\u001D\u001D\u001DD\u001CDTM\u001D097\u001D20200322\u001CDTM\u001D378\u001D20200101\u001CREF\u001DIX\u001D8888514604\u001DDRAIN INCISION 18X.25IN PENROSE NATURAL RUBBER GRAVITY STERILE LATEX DISPOSABL\u001CREF\u001DZA\u001DA\u001CREF\u001DRQ\u001DN0020300234461\u001CREF\u001D9X\u001DC2\u001CREF\u001DAX\u001DAA\u001CREF\u001DCT\u001DSPE2DV17D4009\u001CREF\u001DDO\u001DSPE2DV20F4GVC\u001CREF\u001DVE\u001DDPV\u001CREF\u001DDD\u001D540\u001CREF\u001D91\u001D260\u001CREF\u001D88\u001D002030DFBA1\u001CREF\u001DAT\u001DT\u001CREF\u001DAM\u001DD\u001CREF\u001D1Z\u001DT\u001CREF\u001D0L\u001DDPVR166515\u001CCTP\u001D\u001D\u001D0\u001D1\u001DBX\u001C"));
    }

    @Test
    public void translateEdi821MultipleDetailLineTest() {
        LowLevelOutboundTranslationResponse response;
        Record100 record100 = MaterialDueInAndReceiptBsm527ManagerTest.parseRecord100("100DFSFTPE821F    FILE TRANSFER PROTOCOL (FTP)ANSI X.12 821 TXN SET                        4337 DFAS    10.0.0.7                                                                                                                                                 DMLSS-qlot-S                        no_edi_pw                                                                                        \n");
        Record110 record110 = this.parseRecord110("110AF               6810000022020030120201001\n");
        Record112 record112 = parseRecord112("112FM5587              10        AF821G4             232112342           01        232112342           000238480P\n");
        Record200 record200 = this.parseRecord200("2000000016515012031332                   CSN0000000860N202003012020010135540200613000 FM5587C2200                                   DLABOI604     3A5402     1C6B         SMSO OPR550        0000000000  M COVER PROBE 1K LATEX FREE SURETEMP PLUS DISPOSABLE                                 DLAEED                        \n");
        Record200 record200_1 = this.parseRecord200("20000000163824005736                     PGN0000000281N20200301202001013A561000513003 FM5587C2200                                   DLABOI615     3A5610     1C6B         SMSR OPR551        0000000000  M PSEUDOEPHEDRINE-GUAIFENESIN ER 60 MG-600 MG TABLET,EXTEND RELEASE 12HR 36S         DLAEED                        \n");

        String transInfo = "";
        JSONUtil jsonUtil = new JSONUtil();

        FinancialInformationReporting821TranslationInfo translationInfo = new FinancialInformationReporting821TranslationInfo();

        translationInfo.record100 = record100;
        translationInfo.record110 = record110;
        translationInfo.record112 = record112;
        FinancialInformationReporting821LineItem lineItem = new FinancialInformationReporting821LineItem();
        lineItem.record200 = record200;
        translationInfo.lineItems.add(lineItem);
        FinancialInformationReporting821LineItem lineItem_1 = new FinancialInformationReporting821LineItem();
        lineItem_1.record200 = record200_1;
        translationInfo.lineItems.add(lineItem_1);

        when(x12DocumentManager.fixControlCharacters("\u001D")).thenReturn("\u001D");
        when(x12DocumentManager.fixControlCharacters("\u001F")).thenReturn("\u001F");
        when(x12DocumentManager.fixControlCharacters("\u001C")).thenReturn("\u001C");
        when(x12DocumentManager.createX12Document(anyString(), anyString(), anyString(), anyString())).thenCallRealMethod();
        when(x12DocumentManager.createEmptyDocument(anyString(), anyString(), anyString(), anyString())).thenCallRealMethod();
        when(x12DocumentManager.createSegment(anyString())).thenCallRealMethod();

        response = spy.translateEdi821FinancialInfoReporting("\u001D", "\u001F", "\u001C", translationInfo);

        try {
            transInfo = jsonUtil.serialize(translationInfo);

        } catch (IOException e) {
            System.out.println(e.getCause());
        }

        System.out.println(transInfo);
        System.out.println(response.x12Document.getCurrentDocumentBuffer());

        assertTrue(response.x12Document.getCurrentDocumentBuffer().contains("B2A\u001D00\u001DDO\u001CDTM\u001D097\u001D20200301\u001CDTM\u001DYXX\u001D20201001\u001CTRN\u001D1\u001DZ\u001CN1\u001DZ4\u001D\u001D10\u001DAF\u001CREF\u001DSJ\u001D681\u001CREF\u001DWF\u001D000002\u001CENT\u001D00\u001CACT\u001D1\u001CFIR\u001D21\u001D350\u001D8.6\u001D\u001D\u001D\u001D\u001D\u001DD\u001CDTM\u001D097\u001D20200301\u001CDTM\u001D378\u001D20200101\u001CREF\u001DIX\u001D6515012031332\u001DCOVER PROBE 1K LATEX FREE SURETEMP PLUS DISPOSABLE\u001CREF\u001DZA\u001DN\u001CREF\u001DRQ\u001D35540200613000\u001CREF\u001DPQ\u001DFM5587\u001CREF\u001D9X\u001DC2\u001CREF\u001DVE\u001DDLA\u001CREF\u001DDD\u001DBOI\u001CREF\u001D91\u001D604\u001CREF\u001D88\u001D3A5402\u001CREF\u001DAT\u001D1\u001CREF\u001DAM\u001DC\u001CREF\u001D1Z\u001D6B\u001CREF\u001DVR\u001DSMS\u001CREF\u001D8V\u001DO\u001CREF\u001DEH\u001DOPR\u001CREF\u001DJB\u001D550\u001CREF\u001DACD\u001DM\u001CREF\u001D0L\u001DDLAEED\u001CCTP\u001D\u001D\u001D0\u001D1\u001DCS\u001CENT\u001D00\u001CACT\u001D1\u001CFIR\u001D21\u001D350\u001D2.81\u001D\u001D\u001D\u001D\u001D\u001DD\u001CDTM\u001D097\u001D20200301\u001CDTM\u001D378\u001D20200101\u001CREF\u001DIX\u001D63824005736\u001DPSEUDOEPHEDRINE-GUAIFENESIN ER 60 MG-600 MG TABLET,EXTEND RELEASE 12HR 36S\u001CREF\u001DZA\u001DN\u001CREF\u001DRQ\u001D3A561000513003\u001CREF\u001DPQ\u001DFM5587\u001CREF\u001D9X\u001DC2\u001CREF\u001DVE\u001DDLA\u001CREF\u001DDD\u001DBOI\u001CREF\u001D91\u001D615\u001CREF\u001D88\u001D3A5610\u001CREF\u001DAT\u001D1\u001CREF\u001DAM\u001DC\u001CREF\u001D1Z\u001D6B\u001CREF\u001DVR\u001DSMS\u001CREF\u001D8V\u001DR\u001CREF\u001DEH\u001DOPR\u001CREF\u001DJB\u001D551\u001CREF\u001DACD\u001DM\u001CREF\u001D0L\u001DDLAEED\u001CCTP\u001D\u001D\u001D0\u001D1\u001DPG\u001C"));
    }

    public Record110 parseRecord110(String rec110) {
        Record110 record110 = new Record110();

        record110.supplementalAddress = rec110.substring(3, 3 + 6).trim();
        record110.batchTotal = rec110.substring(9, 9 + 11).trim();
        record110.blockNumber = rec110.substring(20, 20 + 3).trim();
        record110.recordCount = rec110.substring(23, 23 + 6).trim();
        record110.transactionDate = rec110.substring(29, 29 + 8);
        record110.currentFiscalYear = rec110.substring(37, 37 + 8).trim();

        return record110;
    }

    public Record200 parseRecord200(String rec200) {
        Record200 record200 = new Record200();

        record200.dueInQuantity = convertToEdiQuantity(rec200.substring(3, 3 + 6).trim());
        record200.vendorItemNumber = rec200.substring(9, 9 + 32).trim();
        record200.unitOfPurchaseCode = rec200.substring(41, 41 + 2).trim();
        record200.customerReversalIndicator = rec200.substring(43, 43 + 1);
        record200.totalPrice = convertToEdiCurrency(rec200.substring(44, 44 + 10).trim());
        record200.documentType = rec200.substring(54, 54 + 1).trim();
        record200.transactionDate = rec200.substring(55, 55 + 8).trim();
        record200.fiscalYearObligation = rec200.substring(63, 63 + 8).trim();
        record200.documentNumber = rec200.substring(71, 71 + 15).trim();
        record200.organizationId = rec200.substring(86, 86 + 6).trim();
        record200.materialCatalogCode = rec200.substring(92, 92 + 5).trim();
        record200.piinAcrn = rec200.substring(97, 97 + 2).trim();
        record200.contractNumber = rec200.substring(99, 99 + 25).trim();
        record200.callNumber = rec200.substring(124, 124 + 8).trim();
        record200.sourceOfSupplyTypeCode = rec200.substring(132, 132 + 3).trim();
        record200.transactionCode = rec200.substring(135, 135 + 3).trim();
        record200.elementOfResourceCode = rec200.substring(138, 138 + 8).trim();
        record200.expenseCenter = rec200.substring(146, 146 + 11).trim();
        record200.accountingRequirementsCode = rec200.substring(157, 157 + 1).trim();
        record200.debitCreditIndicator = rec200.substring(158, 158 + 1).trim();
        record200.financialCode = rec200.substring(159, 159 + 10).trim();
        record200.wrmCode = rec200.substring(169, 169 + 1).trim();
        record200.sourceOfSupplyCode = rec200.substring(170, 170 + 3).trim();
        record200.refundCode = rec200.substring(173, 173 + 1).trim();
        record200.suffixCode = rec200.substring(174, 174 + 1).trim();
        record200.stratTypeCode = rec200.substring(175, 175 + 3).trim();
        record200.projectCenter = rec200.substring(178, 178 + 11).trim();
        record200.oldUnitPrice = convertToEdiCurrency(rec200.substring(189, 189 + 10).trim());
        record200.adviceCode = rec200.substring(199, 199 + 2).trim();
        record200.commodityClassName = rec200.substring(201, 201 + 1).trim();
        record200.premiumTransportationCode = rec200.substring(202, 202 + 1).trim();
        record200.longItemDescription = rec200.substring(203, 203 + 78).trim();
        record200.purchaseOrderNumber = rec200.substring(281, 281 + 5).trim();
        record200.fastdataSosRic = rec200.substring(286, 286 + 10).trim();
        record200.amFundField = rec200.substring(296, 296 + 1).trim();
        record200.longCallNumber = rec200.substring(297, 297 + 19).trim();

        return record200;
    }
}


