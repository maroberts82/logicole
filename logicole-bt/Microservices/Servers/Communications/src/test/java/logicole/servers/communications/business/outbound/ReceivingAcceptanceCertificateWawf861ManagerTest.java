package logicole.servers.communications.business.outbound;

import logicole.common.general.util.DateUtil;
import logicole.common.general.util.JSONUtil;
import logicole.servers.communications.business.X12.X12DateProcessor;
import logicole.common.datamodels.communications.x12.X12Document;
import logicole.servers.communications.business.X12DocumentManager;
import logicole.servers.communications.business.translation.datamodel.LowLevelOutboundTranslationResponse;
import logicole.servers.communications.business.translation.datamodel.ReceivingAcceptanceCertificateWawfTranslationInfo;
import logicole.servers.communications.business.translation.datamodel.ReceivingAcceptanceCertificateWawfLineItem;
import logicole.servers.communications.business.translation.datamodel.Record100;
import logicole.servers.communications.business.translation.datamodel.Record112;
import logicole.servers.communications.business.translation.datamodel.Record125;
import logicole.servers.communications.business.translation.datamodel.Record225;
import logicole.servers.communications.business.translation.datamodel.Record235;
import logicole.servers.communications.business.translation.managers.outbound.ReceivingAcceptanceCertificateWawf861Manager;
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

import static logicole.servers.communications.business.outbound.MaterialDueInAndReceiptBsm527ManagerTest.convertToEdiQuantity;
import static logicole.servers.communications.business.outbound.MaterialDueInAndReceiptBsm527ManagerTest.parseRecord100;
import static logicole.servers.communications.business.outbound.MaterialDueInAndReceiptBsm527ManagerTest.parseRecord112;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class ReceivingAcceptanceCertificateWawf861ManagerTest {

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
    private ReceivingAcceptanceCertificateWawf861Manager spy;

    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void wawf861Test() {
        LowLevelOutboundTranslationResponse response;
        Record100 record100 = parseRecord100("100WAFHTPE861N    FILE TRANSFER PROTOCOL (FTP)ANSI X.12 861N TXN SET - WAWF              377716 WAWF    10.0.0.7                                                                                                                                                 DMLSS-qlnk-S                        no_edi_pw                                                                   ECAW45MXEW45MXED  \n");
        Record112 record112 = parseRecord112("112WAWF12              ZZ        WAWF12              170217061           01        170217061           001856169P\n");
        Record125 record125 = parseWawfRecord125("12500    HSI5114               DELOSSAN                      2109164008      felix.delossantos3.ctr@mail.mil                                                 FELIX DELOSSANTOS   2020022520200225         SPE2DE19D0010            SPE2D620F62ZT      W81NWY\n");
        Record225 record225 = parseWawfRecord225("225   BG000005         1              W81NWY00555877\n");
        String rec100 = "";
        String rec112 = "";
        String rec125 = "";
        String rec225 = "";
        String transInfo = "";
        String resp = "";
        JSONUtil jsonUtil = new JSONUtil();

        ReceivingAcceptanceCertificateWawfTranslationInfo translationInfo = new ReceivingAcceptanceCertificateWawfTranslationInfo();
        translationInfo.record100 = record100;
        translationInfo.record112 = record112;
        translationInfo.record125 = record125;
        ReceivingAcceptanceCertificateWawfLineItem lineItem = new ReceivingAcceptanceCertificateWawfLineItem();
        lineItem.record225 = record225;
        translationInfo.lineItems.add(lineItem);

        when(x12DocumentManager.fixControlCharacters("^")).thenReturn("^");
        when(x12DocumentManager.fixControlCharacters(">")).thenReturn(">");
        when(x12DocumentManager.fixControlCharacters("~")).thenReturn("~");
        when(x12DocumentManager.createX12Document(anyString(), anyString(), anyString(), anyString())).thenCallRealMethod();
        when(x12DocumentManager.createEmptyDocument(anyString(), anyString(), anyString(), anyString())).thenCallRealMethod();
        when(x12DocumentManager.createSegment(anyString())).thenCallRealMethod();
        when(x12DateProcessor.getEightDigitX12DateValue()).thenReturn("20200217");
        when(x12DateProcessor.getFourDigitX12TimeFormat()).thenReturn("1620");
        when(unitOfMeasureManager.getAnsiUnitOfMeasureByDodUnitOfMeasure(anyString())).thenReturn(record225.unitOfSaleCode);

        response = spy.translateWawfReceivingAcceptanceCertificate(
            "^", ">", "~", translationInfo);

        try {
            rec100 = jsonUtil.serialize(record100);
            rec112 = jsonUtil.serialize(record112);
            rec125 = jsonUtil.serialize(record125);
            rec225 = jsonUtil.serialize(record225);
            transInfo = jsonUtil.serialize(translationInfo);
            resp = jsonUtil.serialize(response);

        } catch (IOException e) {
            System.out.println(e.getCause());
        }

//        System.out.println(rec100);
//        System.out.println(rec112);
//        System.out.println(rec125);
//        System.out.println(rec225);
        System.out.println(transInfo);
//        System.out.println(resp);
        System.out.println(response.x12Document.getCurrentDocumentBuffer());

        assertTrue(resp.contains("BRA^Z^20200217^00^8^1620"));
        assertTrue(resp.contains("RCD^0001^5^BG"));
    }

    @Test
    public void wawf861TestMultiple() {
        LowLevelOutboundTranslationResponse response;
        Record100 record100 = parseRecord100("100WAFHTPE861N    FILE TRANSFER PROTOCOL (FTP)ANSI X.12 861N TXN SET - WAWF              377718 WAWF    10.0.0.7                                                                                                                                                 DMLSS-qlnk-S                        no_edi_pw                                                                   ECAW45MXEW45MXED  \n");
        Record112 record112 = parseRecord112("112WAWF12              ZZ        WAWF12              170217061           01        170217061           001856171P\n");
        Record125 record125 = parseWawfRecord125("12500    BBPE052Z              GONZALZB                      2109163235      brandon.e.gonzalez.ctr@mail.mil                                                 BRANDON GONZALEZ    2020022520200225         SPE2DE19D0023            SPE2D620F59LQ      W81NWY\n");
        Record225 record225 = parseWawfRecord225("225   EA000025         4              W81NWY00516199\n");
        Record225 record225_1 = parseWawfRecord225("225   EA000025         5              W81NWY00516210\n");
        Record225 record225_2 = parseWawfRecord225("225   EA000125         7              W81NWY00516212\n");
        Record225 record225_3 = parseWawfRecord225("225   EA000025         6              W81NWY00516211\n");
        Record225 record225_4 = parseWawfRecord225("225   EA000174         3              W81NWY00516198\n");
        Record225 record225_5 = parseWawfRecord225("225   EA000025         1              W81NWY00516194\n");
        Record225 record225_6 = parseWawfRecord225("225   EA000025         2              W81NWY00516197\n");
        String rec100 = "";
        String rec112 = "";
        String rec125 = "";
        String rec225 = "";
        String transInfo = "";
        String resp = "";
        JSONUtil jsonUtil = new JSONUtil();

        ReceivingAcceptanceCertificateWawfTranslationInfo translationInfo = new ReceivingAcceptanceCertificateWawfTranslationInfo();
        translationInfo.record100 = record100;
        translationInfo.record112 = record112;
        translationInfo.record125 = record125;
        ReceivingAcceptanceCertificateWawfLineItem lineItem = new ReceivingAcceptanceCertificateWawfLineItem();
        lineItem.record225 = record225;
        translationInfo.lineItems.add(lineItem);

        ReceivingAcceptanceCertificateWawfLineItem lineItem_1 = new ReceivingAcceptanceCertificateWawfLineItem();
        lineItem_1.record225 = record225_1;
        translationInfo.lineItems.add(lineItem_1);
        ReceivingAcceptanceCertificateWawfLineItem lineItem_2 = new ReceivingAcceptanceCertificateWawfLineItem();
        lineItem_2.record225 = record225_2;
        translationInfo.lineItems.add(lineItem_2);
        ReceivingAcceptanceCertificateWawfLineItem lineItem_3 = new ReceivingAcceptanceCertificateWawfLineItem();
        lineItem_3.record225 = record225_3;
        translationInfo.lineItems.add(lineItem_3);
        ReceivingAcceptanceCertificateWawfLineItem lineItem_4 = new ReceivingAcceptanceCertificateWawfLineItem();
        lineItem_4.record225 = record225_4;
        translationInfo.lineItems.add(lineItem_4);
        ReceivingAcceptanceCertificateWawfLineItem lineItem_5 = new ReceivingAcceptanceCertificateWawfLineItem();
        lineItem_5.record225 = record225_5;
        translationInfo.lineItems.add(lineItem_5);
        ReceivingAcceptanceCertificateWawfLineItem lineItem_6 = new ReceivingAcceptanceCertificateWawfLineItem();
        lineItem_6.record225 = record225_6;
        translationInfo.lineItems.add(lineItem_6);

        when(x12DocumentManager.fixControlCharacters("^")).thenReturn("^");
        when(x12DocumentManager.fixControlCharacters(">")).thenReturn(">");
        when(x12DocumentManager.fixControlCharacters("~")).thenReturn("~");
        when(x12DocumentManager.createX12Document(anyString(), anyString(), anyString(), anyString())).thenCallRealMethod();
        when(x12DocumentManager.createEmptyDocument(anyString(), anyString(), anyString(), anyString())).thenCallRealMethod();
        when(x12DocumentManager.createSegment(anyString())).thenCallRealMethod();
        when(x12DateProcessor.getEightDigitX12DateValue()).thenReturn("20200217");
        when(x12DateProcessor.getFourDigitX12TimeFormat()).thenReturn("1620");
        when(unitOfMeasureManager.getAnsiUnitOfMeasureByDodUnitOfMeasure(anyString())).thenReturn(record225.unitOfSaleCode);

        response = spy.translateWawfReceivingAcceptanceCertificate(
            "^", ">", "~", translationInfo);

        try {
            rec100 = jsonUtil.serialize(record100);
            rec112 = jsonUtil.serialize(record112);
            rec125 = jsonUtil.serialize(record125);
            rec225 = jsonUtil.serialize(record225);
            transInfo = jsonUtil.serialize(translationInfo);
            resp = jsonUtil.serialize(response);

        } catch (IOException e) {
            System.out.println(e.getCause());
        }

//        System.out.println(rec100);
//        System.out.println(rec112);
//        System.out.println(rec125);
//        System.out.println(rec225);
        System.out.println(transInfo);
//        System.out.println(resp);
        System.out.println(response.x12Document.getCurrentDocumentBuffer());

        assertTrue(resp.contains("BRA^Z^20200217^00^8^1620"));
        assertTrue(resp.contains("RCD^0004^25^EA~RCD^0005^25^EA~RCD^0007^125^EA~RCD^0006^25^EA~RCD^0003^174^EA~RCD^0001^25^EA~RCD^0002^25^EA~"));
    }

    public static Record125 parseWawfRecord125(String rec125) {
        Record125 record125 = new Record125();

        record125.transactionPurposeCode = rec125.substring(3, 3 + 2).trim();
        record125.actionCode = rec125.substring(5, 5 + 2).trim();
        record125.finalShipIndicator = rec125.substring(7, 7 + 2).trim();
        record125.shipmentNumber = rec125.substring(9, 9 + 22).trim();
        record125.acceptorUserId = rec125.substring(31, 31 + 30).trim();
        record125.aoPhone = rec125.substring(61, 61 + 16).trim();
        record125.acceptorEmailAddress = rec125.substring(77, 77 + 80).trim();
        record125.aoName = rec125.substring(157, 157 + 20).trim();
        record125.receivedDate = rec125.substring(177, 177 + 8).trim();
        record125.acceptedDate = rec125.substring(185, 185 + 8).trim();
        record125.rejectedDate = rec125.substring(193, 193 + 8).trim();
        record125.rejectOrHoldIndicator = rec125.substring(201, 201 + 1).trim();
        record125.contractNumber = rec125.substring(202, 202 + 25).trim();
        record125.callNumber = rec125.substring(227, 227 + 19).trim();
        record125.shipToDodaac = rec125.substring(246, 246 + 6).trim();

        return record125;
    }

    public static Record225 parseWawfRecord225(String rec225) {
        Record225 record225 = new Record225();

        record225.documentIdentifierCode = rec225.substring(3, 3 + 3).trim();
        record225.unitOfSaleCode = rec225.substring(6, 6 + 2).trim();
        record225.quantity = convertToEdiQuantity(rec225.substring(8, 8 + 6).trim());
        record225.contractLineItemNumber = rec225.substring(14, 14 + 10).trim();
        record225.numberOfRejectedUii = rec225.substring(24, 24 + 9).trim();
        record225.rejectedUiiUnitOfMeasure = rec225.substring(33, 33 + 2).trim();
        record225.shipmentAcceptanceDiscrepancyExplanationCode = rec225.substring(35, 35 + 3).trim();
        record225.documentNumber = rec225.substring(38, 38 + 14).trim();
        record225.signalCode = rec225.substring(52, 52 + 1).trim();

        return record225;
    }

    public static Record235 parseWawfRecord235(String rec235) {
        Record235 record235 = new Record235();

        record235.itemUniqueIdentificationNumber = rec235.substring(3, 3 + 50).trim();

        return record235;
    }
}
