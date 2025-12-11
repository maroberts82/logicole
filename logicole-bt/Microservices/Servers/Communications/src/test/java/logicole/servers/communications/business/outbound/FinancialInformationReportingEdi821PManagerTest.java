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
import logicole.servers.communications.business.translation.datamodel.Record210;
import logicole.servers.communications.business.translation.managers.outbound.FinancialInformationReportingEdi821PManager;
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
import static logicole.servers.communications.business.outbound.MaterialDueInAndReceiptBsm527ManagerTest.parseRecord112;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class FinancialInformationReportingEdi821PManagerTest {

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
    private FinancialInformationReportingEdi821PManager spy;

    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void translateEdi821PSingleDetailLineTest() {
        LowLevelOutboundTranslationResponse response;
        Record100 record100 = MaterialDueInAndReceiptBsm527ManagerTest.parseRecord100("100DFSFTPE821P    FILE TRANSFER PROTOCOL (FTP)ANSI X.12 821P TXN SET                        183 DFAS    10.0.0.7                                                                                                                                                 DMLSS-qlos-S                        no_edi_pw                                                                            FM4659      \n");
        Record110 record110 = this.parseRecord110("110FM4659           183\n");
        Record112 record112 = parseRecord112("112DECC OGDEN          ZZ        F87580              623003316           01        623003316           000042593P\n");
        Record200 record200 = this.parseRecord200("200               2020022900045147419AF M          \n");
        Record210 record210 = this.parseRecord210("210DYB000             2FM01   \n");
        Record210 record210_1 = this.parseRecord210("210DYC790             2F      \n");

        String transInfo = "";
        JSONUtil jsonUtil = new JSONUtil();

        FinancialInformationReporting821TranslationInfo translationInfo = new FinancialInformationReporting821TranslationInfo();

        translationInfo.record100 = record100;
        translationInfo.record110 = record110;
        translationInfo.record112 = record112;
        FinancialInformationReporting821LineItem lineItem = new FinancialInformationReporting821LineItem();
        lineItem.record200 = record200;
        lineItem.record210s.add(record210);
        lineItem.record210s.add(record210_1);
        translationInfo.lineItems.add(lineItem);

        when(x12DocumentManager.fixControlCharacters("\u001D")).thenReturn("\u001D");
        when(x12DocumentManager.fixControlCharacters("\u001F")).thenReturn("\u001F");
        when(x12DocumentManager.fixControlCharacters("\u001C")).thenReturn("\u001C");
        when(x12DocumentManager.createX12Document(anyString(), anyString(), anyString(), anyString())).thenCallRealMethod();
        when(x12DocumentManager.createEmptyDocument(anyString(), anyString(), anyString(), anyString())).thenCallRealMethod();
        when(x12DocumentManager.createSegment(anyString())).thenCallRealMethod();
        when(x12DateProcessor.getEightDigitX12DateValue()).thenReturn("20200229");

        response = spy.translateEdi821PFinancialInfoReporting("\u001D", "\u001F", "\u001C", translationInfo);

        try {
            transInfo = jsonUtil.serialize(translationInfo);

        } catch (IOException e) {
            System.out.println(e.getCause());
        }

        System.out.println(transInfo);
        System.out.println(response.x12Document.getCurrentDocumentBuffer());

        assertTrue(response.x12Document.getCurrentDocumentBuffer().contains("B2A\u001DZZ\u001CDTM\u001D097\u001D20200229\u001CTRN\u001D1\u001DZZ\u001CN1\u001DFR\u001D\u001D10\u001DFM4659\u001CN1\u001DTO\u001D\u001D10\u001DF87580\u001CENT\u001D1\u001CACT\u001D1\u001CFIR\u001DZZ\u001D1\u001D451474.19\u001CDTM\u001D007\u001D20200229\u001D\u001D\u001DUN\u001DM\u001CNM1\u001D1Q\u001DG\u001DDMLSS\u001CN3\u001DAF\u001CN4\u001D\u001D\u001D\u001D\u001DAR\u001DFM4659\u001CFA1\u001DDY\u001DB000\u001CFA2\u001DA6\u001D2F\u001CFA2\u001DN1\u001DM01\u001CFA1\u001DDY\u001DC790\u001CFA2\u001DA6\u001D2F\u001C"));
    }

    @Test
    public void translateEdi821PMultipleDetailLineTest() {
        LowLevelOutboundTranslationResponse response;
        Record100 record100 = MaterialDueInAndReceiptBsm527ManagerTest.parseRecord100("100DFSFTPE821P    FILE TRANSFER PROTOCOL (FTP)ANSI X.12 821P TXN SET                        183 DFAS    10.0.0.7                                                                                                                                                 DMLSS-qlos-S                        no_edi_pw                                                                            FM4659      \n");
        Record110 record110 = this.parseRecord110("110FM4659           183\n");
        Record112 record112 = parseRecord112("112DECC OGDEN          ZZ        F87580              623003316           01        623003316           000042593P\n");
        Record200 record200 = this.parseRecord200("200               2020022900045147419AF M          \n");
        Record210 record210 = this.parseRecord210("210DYB000             2FM01   \n");
        Record210 record210_1 = this.parseRecord210("210DYC790             2F      \n");
        Record200 record200_2 = this.parseRecord200("200               20200229-0000495824AF M          \n");
        Record210 record210_2_1 = this.parseRecord210("210DYB000             2XM20   \n");
        Record210 record210_2_2 = this.parseRecord210("210DYC790             2X      \n");

        String transInfo = "";
        JSONUtil jsonUtil = new JSONUtil();

        FinancialInformationReporting821TranslationInfo translationInfo = new FinancialInformationReporting821TranslationInfo();

        translationInfo.record100 = record100;
        translationInfo.record110 = record110;
        translationInfo.record112 = record112;
        FinancialInformationReporting821LineItem lineItem = new FinancialInformationReporting821LineItem();
        lineItem.record200 = record200;
        lineItem.record210s.add(record210);
        lineItem.record210s.add(record210_1);
        translationInfo.lineItems.add(lineItem);
        FinancialInformationReporting821LineItem lineItem_2 = new FinancialInformationReporting821LineItem();
        lineItem_2.record200 = record200_2;
        lineItem_2.record210s.add(record210_2_1);
        lineItem_2.record210s.add(record210_2_2);
        translationInfo.lineItems.add(lineItem_2);

        when(x12DocumentManager.fixControlCharacters("\u001D")).thenReturn("\u001D");
        when(x12DocumentManager.fixControlCharacters("\u001F")).thenReturn("\u001F");
        when(x12DocumentManager.fixControlCharacters("\u001C")).thenReturn("\u001C");
        when(x12DocumentManager.createX12Document(anyString(), anyString(), anyString(), anyString())).thenCallRealMethod();
        when(x12DocumentManager.createEmptyDocument(anyString(), anyString(), anyString(), anyString())).thenCallRealMethod();
        when(x12DocumentManager.createSegment(anyString())).thenCallRealMethod();
        when(x12DateProcessor.getEightDigitX12DateValue()).thenReturn("20200229");

        response = spy.translateEdi821PFinancialInfoReporting("\u001D", "\u001F", "\u001C", translationInfo);

        try {
            transInfo = jsonUtil.serialize(translationInfo);

        } catch (IOException e) {
            System.out.println(e.getCause());
        }

        System.out.println(transInfo);
        System.out.println(response.x12Document.getCurrentDocumentBuffer());

        assertTrue(response.x12Document.getCurrentDocumentBuffer().contains("B2A\u001DZZ\u001CDTM\u001D097\u001D20200229\u001CTRN\u001D1\u001DZZ\u001CN1\u001DFR\u001D\u001D10\u001DFM4659\u001CN1\u001DTO\u001D\u001D10\u001DF87580\u001CENT\u001D1\u001CACT\u001D1\u001CFIR\u001DZZ\u001D1\u001D451474.19\u001CDTM\u001D007\u001D20200229\u001D\u001D\u001DUN\u001DM\u001CNM1\u001D1Q\u001DG\u001DDMLSS\u001CN3\u001DAF\u001CN4\u001D\u001D\u001D\u001D\u001DAR\u001DFM4659\u001CFA1\u001DDY\u001DB000\u001CFA2\u001DA6\u001D2F\u001CFA2\u001DN1\u001DM01\u001CFA1\u001DDY\u001DC790\u001CFA2\u001DA6\u001D2F\u001CENT\u001D2\u001CACT\u001D1\u001CFIR\u001DZZ\u001D1\u001D-4958.24\u001CDTM\u001D007\u001D20200229\u001D\u001D\u001DUN\u001DM\u001CNM1\u001D1Q\u001DG\u001DDMLSS\u001CN3\u001DAF\u001CN4\u001D\u001D\u001D\u001D\u001DAR\u001DFM4659\u001CFA1\u001DDY\u001DB000\u001CFA2\u001DA6\u001D2X\u001CFA2\u001DN1\u001DM20\u001CFA1\u001DDY\u001DC790\u001CFA2\u001DA6\u001D2X\u001C"));
    }

    public Record110 parseRecord110(String rec110) {
        Record110 record110 = new Record110();

        record110.supplementalAddress = rec110.substring(3, 3 + 6);

        return record110;
    }

    public Record200 parseRecord200(String rec200) {
        Record200 record200 = new Record200();

        record200.documentNumber = rec200.substring(3, 3 + 15).trim();
        record200.effectiveDate = rec200.substring(18, 18 + 8).trim();
        record200.amountCalculated = convertToEdiCurrency(rec200.substring(26, 26 + 11).trim());
        record200.serviceDesignator = rec200.substring(37, 37 + 3).trim();
        record200.dateTimePeriodCode = rec200.substring(40, 40 + 1).trim();
        record200.supplyBudgetCode = rec200.substring(41, 41 + 1).trim();
        record200.suffixCode = rec200.substring(42, 42 + 1).trim();
        record200.generalLedger = rec200.substring(43, 43 + 8).trim();

        return record200;
    }

    public Record210 parseRecord210(String rec210) {
        Record210 record210 = new Record210();

        record210.agencyQualifierCode = rec210.substring(3, 3 + 2).trim();
        record210.accountingType = rec210.substring(5, 5 + 4).trim();
        record210.issuingDepartment = rec210.substring(9, 9 + 2).trim();
        record210.transferDepartment = rec210.substring(11, 11 + 2).trim();
        record210.fiscalYear = rec210.substring(13, 13 + 1).trim();
        record210.basicSymbol = rec210.substring(14, 14 + 4).trim();
        record210.limit = rec210.substring(18, 18 + 4).trim();
        record210.fundCode = rec210.substring(22, 22 + 2).trim();
        record210.transactionType = rec210.substring(24, 24 + 3).trim();
        record210.eliminationCode = rec210.substring(27, 27 + 3).trim();

        return record210;
    }
}
