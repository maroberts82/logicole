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
import logicole.servers.communications.business.translation.managers.outbound.FinancialInformationReportingBsm821Manager;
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
public class FinancialInformationReportingBsm821ManagerTest {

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
    private FinancialInformationReportingBsm821Manager spy;

    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void translateBSM821SingleDetailLineTest() {
        LowLevelOutboundTranslationResponse response;
        Record100 record100 = MaterialDueInAndReceiptBsm527ManagerTest.parseRecord100("100BSMFTPE821N    FILE TRANSFER PROTOCOL (FTP)ANSI X.12 821 TXN SET - TVR                   4508BSMTVR  10.0.0.7                                                                                                                                                 DMLSS-qlnp-S                        no_edi_pw                                                                   BSM            DA    \n");
        Record110 record110 = this.parseRecord110("1100000000000051100000120200301\n");
        Record112 record112 = parseRecord112("112SL4701              10        SL4701              DMLSSBSM            ZZ        DMLSSBSM            001040621P\n");
        Record200 record200 = this.parseRecord200("2000000000000WX3JN800584762 SPE2DV17D0610            SPE2DV20FFJNP      527J0        \n");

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

        response = spy.translateBsm821FinancialInfoReporting("\u001D", "\u001F", "\u001C", translationInfo);

        try {
            transInfo = jsonUtil.serialize(translationInfo);

        } catch (IOException e) {
            System.out.println(e.getCause());
        }

        System.out.println(transInfo);
        System.out.println(response.x12Document.getCurrentDocumentBuffer());

        assertTrue(response.x12Document.getCurrentDocumentBuffer().contains("B2A00DTM09720200301TRN1ZZN1BY1DMLSSBSMENT1ACT1TSU52AA0REFCTSPE2DV17D0610REFDOSPE2DV20FFJNPREFFUJ0REFTD527REFTNWX3JN800584762"));
    }

    @Test
    public void translateBSM821MultipleDetailLinesTest() {
        LowLevelOutboundTranslationResponse response;
        Record100 record100 = MaterialDueInAndReceiptBsm527ManagerTest.parseRecord100("100BSMFTPE821N    FILE TRANSFER PROTOCOL (FTP)ANSI X.12 821 TXN SET - TVR                   4522BSMTVR  10.0.0.7                                                                                                                                                 DMLSS-qlnp-S                        no_edi_pw                                                                   BSM            DA    \n");
        Record110 record110 = this.parseRecord110("1100000000000052500000420200315\n");
        Record112 record112 = parseRecord112("112SL4701              10        SL4701              DMLSSBSM            ZZ        DMLSSBSM            001047284P\n");
        Record200 record200_1 = this.parseRecord200("2000000000000WX3JN800724408 SPE2DV17D0610            SPE2DV20FFLGZ      527J0        \n");
        Record200 record200_2 = this.parseRecord200("2000000000000WX3JN800725676 SPE2DV17D0610            SPE2DV20FFLJG      527J0        \n");
        Record200 record200_3 = this.parseRecord200("2000000000000WX3JN800725678 SPE2DV17D0610            SPE2DV20FFLJJ      527J0        \n");
        Record200 record200_4 = this.parseRecord200("2000000000000WX3JN800724716 SPE2DV17D0660            SPE2DV20FMTZH      527J0        \n");

        String transInfo = "";
        JSONUtil jsonUtil = new JSONUtil();

        FinancialInformationReporting821TranslationInfo translationInfo = new FinancialInformationReporting821TranslationInfo();

        translationInfo.record100 = record100;
        translationInfo.record110 = record110;
        translationInfo.record112 = record112;
        FinancialInformationReporting821LineItem lineItem_1 = new FinancialInformationReporting821LineItem();
        lineItem_1.record200 = record200_1;
        FinancialInformationReporting821LineItem lineItem_2 = new FinancialInformationReporting821LineItem();
        lineItem_2.record200 = record200_2;
        FinancialInformationReporting821LineItem lineItem_3 = new FinancialInformationReporting821LineItem();
        lineItem_3.record200 = record200_3;
        FinancialInformationReporting821LineItem lineItem_4 = new FinancialInformationReporting821LineItem();
        lineItem_4.record200 = record200_4;

        translationInfo.lineItems.add(lineItem_1);
        translationInfo.lineItems.add(lineItem_2);
        translationInfo.lineItems.add(lineItem_3);
        translationInfo.lineItems.add(lineItem_4);

        when(x12DocumentManager.fixControlCharacters("\u001D")).thenReturn("\u001D");
        when(x12DocumentManager.fixControlCharacters("\u001F")).thenReturn("\u001F");
        when(x12DocumentManager.fixControlCharacters("\u001C")).thenReturn("\u001C");
        when(x12DocumentManager.createX12Document(anyString(), anyString(), anyString(), anyString())).thenCallRealMethod();
        when(x12DocumentManager.createEmptyDocument(anyString(), anyString(), anyString(), anyString())).thenCallRealMethod();
        when(x12DocumentManager.createSegment(anyString())).thenCallRealMethod();

        response = spy.translateBsm821FinancialInfoReporting("\u001D", "\u001F", "\u001C", translationInfo);

        try {
            transInfo = jsonUtil.serialize(translationInfo);

        } catch (IOException e) {
            System.out.println(e.getCause());
        }

        System.out.println(transInfo);
        System.out.println(response.x12Document.getCurrentDocumentBuffer());

        assertTrue(response.x12Document.getCurrentDocumentBuffer().contains("B2A\u001D00\u001CDTM\u001D097\u001D20200315\u001CTRN\u001D1\u001DZZ\u001CN1\u001DBY\u001D\u001D1\u001DDMLSSBSM\u001CENT\u001D1\u001CACT\u001D1\u001CTSU\u001D52\u001DAA\u001D0\u001CREF\u001DCT\u001DSPE2DV17D0610\u001CREF\u001DDO\u001DSPE2DV20FFLGZ\u001CREF\u001DFU\u001DJ0\u001CREF\u001DTD\u001D527\u001CREF\u001DTN\u001DWX3JN800724408\u001CENT\u001D2\u001CACT\u001D1\u001CTSU\u001D52\u001DAA\u001D0\u001CREF\u001DCT\u001DSPE2DV17D0610\u001CREF\u001DDO\u001DSPE2DV20FFLJG\u001CREF\u001DFU\u001DJ0\u001CREF\u001DTD\u001D527\u001CREF\u001DTN\u001DWX3JN800725676\u001CENT\u001D3\u001CACT\u001D1\u001CTSU\u001D52\u001DAA\u001D0\u001CREF\u001DCT\u001DSPE2DV17D0610\u001CREF\u001DDO\u001DSPE2DV20FFLJJ\u001CREF\u001DFU\u001DJ0\u001CREF\u001DTD\u001D527\u001CREF\u001DTN\u001DWX3JN800725678\u001CENT\u001D4\u001CACT\u001D1\u001CTSU\u001D52\u001DAA\u001D0\u001CREF\u001DCT\u001DSPE2DV17D0660\u001CREF\u001DDO\u001DSPE2DV20FMTZH\u001CREF\u001DFU\u001DJ0\u001CREF\u001DTD\u001D527\u001CREF\u001DTN\u001DWX3JN800724716\u001C"));
    }

    public Record200 parseRecord200(String rec200) {
        Record200 record200 = new Record200();

        record200.totalPrice = convertToEdiCurrency(rec200.substring(3, 3 + 10).trim());
        record200.documentNumber = rec200.substring(13, 13 + 15).trim();
        record200.contractNumber = rec200.substring(28, 28 + 25).trim();
        record200.callNumber = rec200.substring(53, 53 + 19).trim();
        record200.transactionCode = rec200.substring(72, 72 + 3).trim();
        record200.financialCode = rec200.substring(75, 75 + 10).trim();

        return record200;
    }

    public Record110 parseRecord110(String rec110) {
        Record110 record110 = new Record110();

        record110.transactionDate = rec110.substring(23, 23 + 8);

        return record110;
    }
}
