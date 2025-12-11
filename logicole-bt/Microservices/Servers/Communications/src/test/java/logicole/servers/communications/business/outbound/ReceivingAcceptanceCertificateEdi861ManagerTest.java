package logicole.servers.communications.business.outbound;

import logicole.common.general.util.DateUtil;
import logicole.common.general.util.JSONUtil;
import logicole.servers.communications.business.X12.X12DateProcessor;
import logicole.common.datamodels.communications.x12.X12Document;
import logicole.servers.communications.business.X12DocumentManager;
import logicole.servers.communications.business.translation.datamodel.LowLevelOutboundTranslationResponse;
import logicole.servers.communications.business.translation.datamodel.ReceivingAcceptanceCertificateEdi861TranslationInfo;
import logicole.servers.communications.business.translation.datamodel.Record100;
import logicole.servers.communications.business.translation.datamodel.Record110;
import logicole.servers.communications.business.translation.datamodel.Record112;
import logicole.servers.communications.business.translation.datamodel.Record200;
import logicole.servers.communications.business.translation.managers.outbound.ReceivingAcceptanceCertificateEdi861Manager;
import logicole.servers.communications.business.translation.utility.EdiEnvelopeManager;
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

import static logicole.servers.communications.business.outbound.MaterialDueInAndReceiptBsm527ManagerTest.convertToEdiCurrency;
import static logicole.servers.communications.business.outbound.MaterialDueInAndReceiptBsm527ManagerTest.convertToEdiQuantity;
import static logicole.servers.communications.business.outbound.MaterialDueInAndReceiptBsm527ManagerTest.parseRecord112;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class ReceivingAcceptanceCertificateEdi861ManagerTest {

    @Mock
    private X12Document x12Document;
    @Mock
    private JSONUtil jsonUtil1;
    @Mock
    private X12DateProcessor x12DateProcessor;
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
    private ReceivingAcceptanceCertificateEdi861Manager spy;

    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void translateEdi846MultipleDetailLineTest() {
        LowLevelOutboundTranslationResponse response;
        Record100 record100 = MaterialDueInAndReceiptBsm527ManagerTest.parseRecord100("100DFSFTPE861F    FILE TRANSFER PROTOCOL (FTP)ANSI X.12 861 TXN SET                        3653 DFAS    10.0.0.7                                                                                                                                                 DMLSS-qlno-S                        no_edi_pw                                                                                        \n");
        Record110 record110 = this.parseRecord110("1106BECF      02320191203\n");
        Record112 record112 = parseRecord112("112FM4620              10        AF861               965881386           01        965881386           000065237P\n");
        Record200 record200 = this.parseRecord200("200RRD00001DPVC22006530016518594                   EA0000011BAND RESISTIVE EXERCISE THERABAND 50YD ROLL RESISTANCE LEVEL 2 MEDIUM SCENT/PO  F0000007431600 FM462093260054 SPE2DV17D9203                    1AAC6B        2019120320200101           FM4620NOPR SMSRBMMND9203DPVECF6530 SPE2DV20F4U71      \n");
        Record200 record200_1 = this.parseRecord200("200RRD00001DPVC22006510009135874                   BX0000011CLOSURE 3X.25IN STERION REINFORCE BREATHABLE HYPOALLERGENIC ADHESIVE SKIN STER  F0000002928600 FM462093290009 SPE2DV17D9203                    1AAC6B        2019120320200101           FM4620NOPR SMSRBMMND9203DPVECF     SPE2DV20F4U73      \n");
        Record200 record200_2 = this.parseRecord200("200RRD00001PCDC2200EQ1401                          EA0000011SPRAYER,HANDHELD,ACID RESISTANT,2 GALLON,FOR ACID RATED SOLVENTS,POLYETHYLENE   F0000007165600 FM462093300009 ION03                            1AAC6B        2019120320200101           FM4620NOPR LPCRBMMNION03PCDECF     152                \n");

        String transInfo = "";
        JSONUtil jsonUtil = new JSONUtil();

        ReceivingAcceptanceCertificateEdi861TranslationInfo translationInfo = new ReceivingAcceptanceCertificateEdi861TranslationInfo();

        translationInfo.record100 = record100;
        translationInfo.record110 = record110;
        translationInfo.record112 = record112;
        translationInfo.lineItems.add(record200);
        translationInfo.lineItems.add(record200_1);
        translationInfo.lineItems.add(record200_2);

        when(x12DocumentManager.fixControlCharacters("\u001D")).thenReturn("\u001D");
        when(x12DocumentManager.fixControlCharacters("\u001F")).thenReturn("\u001F");
        when(x12DocumentManager.fixControlCharacters("\u001C")).thenReturn("\u001C");
        when(x12DocumentManager.createX12Document(anyString(), anyString(), anyString(), anyString())).thenCallRealMethod();
        when(x12DocumentManager.createEmptyDocument(anyString(), anyString(), anyString(), anyString())).thenCallRealMethod();
        when(x12DocumentManager.createSegment(anyString())).thenCallRealMethod();
        when(x12DateProcessor.getEightDigitX12DateValue()).thenReturn("20191209");
        when(x12DateProcessor.getFourDigitX12TimeFormat()).thenReturn("0844");

        response = spy.translateEdi861("\u001D", "\u001F", "\u001C", translationInfo);

        try {
            transInfo = jsonUtil.serialize(translationInfo);

        } catch (IOException e) {
            System.out.println(e.getCause());
        }

        System.out.println(transInfo);
        System.out.println(response.x12Document.getCurrentDocumentBuffer());

        assertTrue(response.x12Document.getCurrentDocumentBuffer().contains("BRA\u001DZ\u001D20191209\u001D00\u001D8\u001D0844\u001CREF\u001DFU\u001D6B\u001CREF\u001DSJ\u001D023\u001CREF\u001DVE\u001DECF\u001CDTM\u001D050\u001D20191203\u001CRCD\u001D1\u001D1\u001DEA\u001CDTM\u001D050\u001D20191203\u001CDTM\u001D201\u001D20200101\u001CSLN\u001D1\u001D\u001DA\u001D1\u001DEA\u001D74.31\u001CN1\u001D1Q\u001D\u001D10\u001DFM4620\u001CREF\u001DIX\u001D6530016518594\u001DBAND RESISTIVE EXERCISE THERABAND 50YD ROLL RESISTANCE LEVEL 2 MEDIUM SCENT/PO\u001CREF\u001DDD\u001DRRD\u001CREF\u001DVE\u001DDPV\u001CREF\u001D9X\u001DC21\u001CREF\u001DZA\u001DF\u001CREF\u001D91\u001D600\u001CREF\u001DRQ\u001DFM462093260054\u001CREF\u001DCT\u001DSPE2DV17D9203\u001CREF\u001DDO\u001DSPE2DV20F4U71\u001CREF\u001DAT\u001D1\u001CREF\u001DAX\u001DAA\u001CREF\u001D1Z\u001D6B\u001CREF\u001DAM\u001DD\u001CREF\u001DEH\u001DOPR\u001CREF\u001DVR\u001DSMS\u001CREF\u001D8V\u001DR\u001CREF\u001DACC\u001DBM\u001CREF\u001DACD\u001DM\u001CREF\u001DET\u001DN\u001CREF\u001DPO\u001DD9203\u001CREF\u001D0L\u001DDPVECF6530\u001CRCD\u001D2\u001D1\u001DBX\u001CDTM\u001D050\u001D20191203\u001CDTM\u001D201\u001D20200101\u001CSLN\u001D2\u001D\u001DA\u001D1\u001DBX\u001D29.28\u001CN1\u001D1Q\u001D\u001D10\u001DFM4620\u001CREF\u001DIX\u001D6510009135874\u001DCLOSURE 3X.25IN STERION REINFORCE BREATHABLE HYPOALLERGENIC ADHESIVE SKIN STER\u001CREF\u001DDD\u001DRRD\u001CREF\u001DVE\u001DDPV\u001CREF\u001D9X\u001DC21\u001CREF\u001DZA\u001DF\u001CREF\u001D91\u001D600\u001CREF\u001DRQ\u001DFM462093290009\u001CREF\u001DCT\u001DSPE2DV17D9203\u001CREF\u001DDO\u001DSPE2DV20F4U73\u001CREF\u001DAT\u001D1\u001CREF\u001DAX\u001DAA\u001CREF\u001D1Z\u001D6B\u001CREF\u001DAM\u001DD\u001CREF\u001DEH\u001DOPR\u001CREF\u001DVR\u001DSMS\u001CREF\u001D8V\u001DR\u001CREF\u001DACC\u001DBM\u001CREF\u001DACD\u001DM\u001CREF\u001DET\u001DN\u001CREF\u001DPO\u001DD9203\u001CREF\u001D0L\u001DDPVECF\u001CRCD\u001D3\u001D1\u001DEA\u001CDTM\u001D050\u001D20191203\u001CDTM\u001D201\u001D20200101\u001CSLN\u001D3\u001D\u001DA\u001D1\u001DEA\u001D71.65\u001CN1\u001D1Q\u001D\u001D10\u001DFM4620\u001CREF\u001DIX\u001DEQ1401\u001DSPRAYER,HANDHELD,ACID RESISTANT,2 GALLON,FOR ACID RATED SOLVENTS,POLYETHYLENE\u001CREF\u001DDD\u001DRRD\u001CREF\u001DVE\u001DPCD\u001CREF\u001D9X\u001DC21\u001CREF\u001DZA\u001DF\u001CREF\u001D91\u001D600\u001CREF\u001DRQ\u001DFM462093300009\u001CREF\u001DCT\u001DION03\u001CREF\u001DDO\u001D152\u001CREF\u001DAT\u001D1\u001CREF\u001DAX\u001DAA\u001CREF\u001D1Z\u001D6B\u001CREF\u001DAM\u001DD\u001CREF\u001DEH\u001DOPR\u001CREF\u001DVR\u001DLPC\u001CREF\u001D8V\u001DR\u001CREF\u001DACC\u001DBM\u001CREF\u001DACD\u001DM\u001CREF\u001DET\u001DN\u001CREF\u001DPO\u001DION03\u001CREF\u001D0L\u001DPCDECF\u001C"));
    }

        @Test
        public void translateEdi846SingleDetailLineTest() {
            LowLevelOutboundTranslationResponse response;
            Record100 record100 = MaterialDueInAndReceiptBsm527ManagerTest.parseRecord100("100DFSFTPE861F    FILE TRANSFER PROTOCOL (FTP)ANSI X.12 861 TXN SET                        3653 DFAS    10.0.0.7                                                                                                                                                 DMLSS-qlno-S                        no_edi_pw                                                                                        \n");
            Record110 record110 = this.parseRecord110("1106BECF      02320191203\n");
            Record112 record112 = parseRecord112("112FM4620              10        AF861               965881386           01        965881386           000065237P\n");
            Record200 record200 = this.parseRecord200("200RRD00001DPVC22006530016518594                   EA0000011BAND RESISTIVE EXERCISE THERABAND 50YD ROLL RESISTANCE LEVEL 2 MEDIUM SCENT/PO  F0000007431600 FM462093260054 SPE2DV17D9203                    1AAC6B        2019120320200101           FM4620NOPR SMSRBMMND9203DPVECF6530 SPE2DV20F4U71      \n");

            String transInfo = "";
            JSONUtil jsonUtil = new JSONUtil();

            ReceivingAcceptanceCertificateEdi861TranslationInfo translationInfo = new ReceivingAcceptanceCertificateEdi861TranslationInfo();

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
            when(x12DateProcessor.getEightDigitX12DateValue()).thenReturn("20191209");
            when(x12DateProcessor.getFourDigitX12TimeFormat()).thenReturn("0844");

            response = spy.translateEdi861("\u001D", "\u001F", "\u001C", translationInfo);

            try {
                transInfo = jsonUtil.serialize(translationInfo);

            } catch (IOException e) {
                System.out.println(e.getCause());
            }

        System.out.println(transInfo);
        System.out.println(response.x12Document.getCurrentDocumentBuffer());

        assertTrue(response.x12Document.getCurrentDocumentBuffer().contains("BRA\u001DZ\u001D20191209\u001D00\u001D8\u001D0844\u001CREF\u001DFU\u001D6B\u001CREF\u001DSJ\u001D023\u001CREF\u001DVE\u001DECF\u001CDTM\u001D050\u001D20191203\u001CRCD\u001D1\u001D1\u001DEA\u001CDTM\u001D050\u001D20191203\u001CDTM\u001D201\u001D20200101\u001CSLN\u001D1\u001D\u001DA\u001D1\u001DEA\u001D74.31\u001CN1\u001D1Q\u001D\u001D10\u001DFM4620\u001CREF\u001DIX\u001D6530016518594\u001DBAND RESISTIVE EXERCISE THERABAND 50YD ROLL RESISTANCE LEVEL 2 MEDIUM SCENT/PO\u001CREF\u001DDD\u001DRRD\u001CREF\u001DVE\u001DDPV\u001CREF\u001D9X\u001DC21\u001CREF\u001DZA\u001DF\u001CREF\u001D91\u001D600\u001CREF\u001DRQ\u001DFM462093260054\u001CREF\u001DCT\u001DSPE2DV17D9203\u001CREF\u001DDO\u001DSPE2DV20F4U71\u001CREF\u001DAT\u001D1\u001CREF\u001DAX\u001DAA\u001CREF\u001D1Z\u001D6B\u001CREF\u001DAM\u001DD\u001CREF\u001DEH\u001DOPR\u001CREF\u001DVR\u001DSMS\u001CREF\u001D8V\u001DR\u001CREF\u001DACC\u001DBM\u001CREF\u001DACD\u001DM\u001CREF\u001DET\u001DN\u001CREF\u001DPO\u001DD9203\u001CREF\u001D0L\u001DDPVECF6530\u001C"));
    }

    public Record110 parseRecord110(String rec110) {
        Record110 record110 = new Record110();

        record110.fundCode = rec110.substring(3, 3 + 2).trim();
        record110.routingIdentifierCode = rec110.substring(5, 5 + 3).trim();
        record110.supplementalAddress = rec110.substring(8, 8 + 6).trim();
        record110.blockNumber = rec110.substring(14, 14 + 3).trim();
        record110.transactionDate = rec110.substring(17, 17 + 8).trim();

        return record110;
    }

    public Record200 parseRecord200(String rec200) {
        Record200 record200 = new Record200();

        record200.transactionCode = rec200.substring(3, 3 + 3).trim();
        record200.dueInQuantity = convertToEdiQuantity(rec200.substring(6, 6 + 5).trim());
        record200.sourceOfSupplyTypeCode = rec200.substring(11, 11 + 3).trim();
        record200.materialCatalogCode = rec200.substring(14, 14 + 5).trim();
        record200.typeItemId = rec200.substring(19, 19 + 32).trim();
        record200.unitOfPurchaseCode = rec200.substring(51, 51 + 2).trim();
        record200.receivedQuantity = convertToEdiQuantity(rec200.substring(53, 53 + 6).trim());
        record200.materialManagementServiceFundCode = rec200.substring(59, 59 + 1).trim();
        record200.longItemDescription = rec200.substring(60, 60 + 78).trim();
        record200.opCode = rec200.substring(138, 138 + 1).trim();
        record200.suffixCode = rec200.substring(139, 139 + 1).trim();
        record200.documentType = rec200.substring(140, 140 + 1).trim();
        record200.totalPrice = convertToEdiCurrency(rec200.substring(141, 141 + 10).trim());
        record200.elementOfResourceCode = rec200.substring(151, 151 + 4).trim();
        record200.documentNumber = rec200.substring(155, 155 + 15).trim();
        record200.contractNumber = rec200.substring(170, 170 + 25).trim();
        record200.callNumber = rec200.substring(195, 195 + 8).trim();
        record200.accountingRequirementsCode = rec200.substring(203, 203 + 1).trim();
        record200.piinAcrn = rec200.substring(204, 204 + 2).trim();
        record200.debitCreditIndicator = rec200.substring(206, 206 + 1).trim();
        record200.financialCode = rec200.substring(207, 207 + 10).trim();
        record200.transactionDate = rec200.substring(217, 217 + 8).trim();
        record200.fiscalYearObligation = rec200.substring(225, 225 + 8).trim();
        record200.expenseCenter = rec200.substring(233, 233 + 11).trim();
        record200.organizationId = rec200.substring(244, 244 + 6).trim();
        record200.customerReversalIndicator = rec200.substring(250, 250 + 1).trim();
        record200.stratTypeCode = rec200.substring(251, 251 + 3).trim();
        record200.wrmCode = rec200.substring(254, 254 + 1).trim();
        record200.sourceOfSupplyCode = rec200.substring(255, 255 + 3).trim();
        record200.refundCode = rec200.substring(258, 258 + 1).trim();
        record200.adviceCode = rec200.substring(259, 259 + 2).trim();
        record200.commodityClassName = rec200.substring(261, 261 + 1).trim();
        record200.premiumTransportationCode = rec200.substring(262, 262 + 1).trim();
        record200.purchaseOrderNumber = rec200.substring(263, 263 + 5).trim();
        record200.fastdataSosRic = rec200.substring(268, 268 + 10).trim();
        record200.amFundField = rec200.substring(278, 278 + 1).trim();
        record200.longCallNumber = rec200.substring(279, 279 + 19).trim();

        return record200;
    }
}
