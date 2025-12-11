package logicole.servers.communications.business.outbound;

import logicole.common.general.util.JSONUtil;
import logicole.servers.communications.business.X12.X12DateProcessor;
import logicole.servers.communications.business.X12DocumentManager;
import logicole.servers.communications.business.translation.datamodel.*;
import logicole.servers.communications.business.translation.managers.outbound.PurchaseOrderChangeRequestEdi860Manager;
import logicole.servers.communications.business.translation.utility.EdiEnvelopeManager;
import logicole.servers.communications.business.translation.utility.EdiValidationManager;
import logicole.servers.communications.business.translation.utility.TypeItemIdManager;
import logicole.servers.communications.business.translation.utility.UnitOfMeasureManager;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.Spy;

import java.io.IOException;

import static logicole.servers.communications.business.outbound.MaterialDueInAndReceiptBsm527ManagerTest.convertToEdiQuantity;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;


public class PurchaseOrderChangeRequestEdi860ManagerTest {

    @Mock
    private X12DocumentManager x12DocumentManager;
    @Mock
    private X12DateProcessor x12DateProcessor;
    @Mock
    private TypeItemIdManager typeItemIdManager;
    @Mock
    private UnitOfMeasureManager unitOfMeasureManager;
    @Mock
    private EdiEnvelopeManager ediEnvelopeManager;
    @Mock
    private JSONUtil jsonUtil;
    @Mock
    private EdiValidationManager ediValidationManager;


    @Spy
    @InjectMocks
    private PurchaseOrderChangeRequestEdi860Manager spy;

    @Before
    public void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    public void EdiOMI860Test() {
        LowLevelOutboundTranslationResponse response;
        Record100 record100 = MaterialDueInAndReceiptBsm527ManagerTest.parseRecord100("100OMIFTPE860N    FILE TRANSFER PROTOCOL (FTP)ANSI X.12 860 TXN SET                   2569438   RBAZEN  10.0.0.7                                                                                                                                                 DMLSS-qlnk-S                        no_edi_pw                                                                   PVMW45MXEW45MXEDA\n");
        Record110 record110 = PurchaseOrderEdi850ManagerTest.parseRecord110("110SPE2DV17D6030            SPE2DV20FACX5      2019/10/161         NUS            OMINW81NWY92895081          \n");
        Record112 record112 = MaterialDueInAndReceiptBsm527ManagerTest.parseRecord112("112007941230           01        007941230           170217061           01        170217061           1855506  P\n");
        Record200 record200 = parse860Record200("200         1W81NWY92895081         2BX     388.83   SP020094H50553583015075                      VCN   LINE GAS SAMPLING CAPNOLINE H O2 ADULT      1166.49015075                          YP105525              2DR   13                  AJ0YP1055                                                             YP10550001 D03             \n");
        Record205 record205 = PurchaseOrderEdi850ManagerTest.parseRecord205("205C2200COVIDIEN                                        MFG/PN015075                          LINE GAS SAMPLING CAPNOLINE H O2 ADULT                                                                                                                                                                                        \n");

        String transInfo = "";
        String resp = "";
        jsonUtil = new JSONUtil();

        PurchaseOrderTranslationInfo translationInfo = new PurchaseOrderTranslationInfo();
        translationInfo.record100 = record100;
        translationInfo.record110 = record110;
        translationInfo.record112 = record112;
        PurchaseOrderTranslationLineItem lineItem = new PurchaseOrderTranslationLineItem();
        lineItem.record200 = record200;
        lineItem.record205 = record205;
        translationInfo.lineItems.add(lineItem);

        when(x12DocumentManager.fixControlCharacters("^")).thenReturn("^");
        when(x12DocumentManager.fixControlCharacters(">")).thenReturn(">");
        when(x12DocumentManager.fixControlCharacters("~")).thenReturn("~");
        when(x12DocumentManager.createX12Document(anyString(), anyString(), anyString(), anyString())).thenCallRealMethod();
        when(x12DocumentManager.createEmptyDocument(anyString(), anyString(), anyString(), anyString())).thenCallRealMethod();
        when(x12DocumentManager.createSegment(anyString())).thenCallRealMethod();
        when(x12DateProcessor.getEightDigitX12DateValue()).thenReturn("20200228");
        when(x12DateProcessor.getEightDigitX12DateValue(any())).thenReturn("20191016");
        when(unitOfMeasureManager.getAnsiUnitOfMeasureByDodUnitOfMeasure(anyString())).thenReturn(record200.unitOfPurchaseCode);
        when(typeItemIdManager.getAnsiTypeItemIdByDodTypeItemId(anyString())).thenReturn(record200.typeItemId);

        response = spy.translatePurchaseOrderChangeRequest("^", ">", "~", translationInfo);


        try {
            String rec100 = jsonUtil.serialize(record100);
            String rec110 = jsonUtil.serialize(record110);
            String rec112 = jsonUtil.serialize(record112);
            String rec200 = jsonUtil.serialize(record200);
            String rec205 = jsonUtil.serialize(record205);
            transInfo = jsonUtil.serialize(translationInfo);
            resp = jsonUtil.serialize(response);

        } catch (IOException e) {
            System.out.println(e.getCause());
        }

        System.out.println(transInfo);
        System.out.println(response.x12Document.getCurrentDocumentBuffer());

        assertTrue(resp.contains("BCH^00^CC^SPE2DV17D6030^SPE2DV20FACX5^"));
        assertTrue(resp.contains("SE^^1^007941230~N1^BY^^"));
        assertTrue(resp.contains("QD^2^0^BX^^^VCN^3583015075~CTT^1"));



    }

    @Test
    public void EdiALH860Test() {

        LowLevelOutboundTranslationResponse response;
        Record100 record100 = MaterialDueInAndReceiptBsm527ManagerTest.parseRecord100("100ALHFTPE860N    FILE TRANSFER PROTOCOL (FTP)ANSI X.12 860 TXN SET                   2507225   RBAZEN  10.0.0.7                                                                                                                                                 DMLSS-qlnk-S                        no_edi_pw                                                                   PVXW45MXEW45MXEDA\n");
        Record110 record110 = PurchaseOrderEdi850ManagerTest.parseRecord110("110SPE2DV17D6530            SPE2DV20FJVYC      2019/10/251         NUS            ALHNW81NWY92984305          \n");
        Record112 record112 = MaterialDueInAndReceiptBsm527ManagerTest.parseRecord112("112943561654           01        943561654           DTDN                ZZ        170217061           1850022  P\n");
        Record200 record200 = parse860Record200("200         1W81NWY92984305         1CS     178.03   SP020003H0049GLLF2507                        VCN   RTNR DRSG 25YDX28IN 7 SM TBLR SRGLST NYL     178.03GL-LF2507                       YP401210              2DR   13                  AJ0YP4012                                                             YP40120001 D03\n");
        Record205 record205 = PurchaseOrderEdi850ManagerTest.parseRecord205("205C2202DERMA SCIENCES                                  MFG/PNGLLF2507                        RETAINER DRESSING 25YDX28IN 7 SMALL TUBULAR SURGILAST NYLON ELASTIC NET LATEX FREE CHEST BACK PERINEUM AXILLA                                                                                                                 \n");

        String transInfo = "";
        String resp = "";
        jsonUtil = new JSONUtil();

        PurchaseOrderTranslationInfo translationInfo = new PurchaseOrderTranslationInfo();
        translationInfo.record100 = record100;
        translationInfo.record110 = record110;
        translationInfo.record112 = record112;
        PurchaseOrderTranslationLineItem lineItem = new PurchaseOrderTranslationLineItem();
        lineItem.record200 = record200;
        lineItem.record205 = record205;
        translationInfo.lineItems.add(lineItem);

        when(x12DocumentManager.fixControlCharacters("^")).thenReturn("^");
        when(x12DocumentManager.fixControlCharacters(">")).thenReturn(">");
        when(x12DocumentManager.fixControlCharacters("~")).thenReturn("~");
        when(x12DocumentManager.createX12Document(anyString(), anyString(), anyString(), anyString())).thenCallRealMethod();
        when(x12DocumentManager.createEmptyDocument(anyString(), anyString(), anyString(), anyString())).thenCallRealMethod();
        when(x12DocumentManager.createSegment(anyString())).thenCallRealMethod();
        when(x12DateProcessor.getEightDigitX12DateValue()).thenReturn("20200228");
        when(x12DateProcessor.getEightDigitX12DateValue(any())).thenReturn("20191016");
        when(unitOfMeasureManager.getAnsiUnitOfMeasureByDodUnitOfMeasure(anyString())).thenReturn(record200.unitOfPurchaseCode);
        when(typeItemIdManager.getAnsiTypeItemIdByDodTypeItemId(anyString())).thenReturn(record200.typeItemId);

        response = spy.translatePurchaseOrderChangeRequest("^", ">", "~", translationInfo);

        try {
            String rec100 = jsonUtil.serialize(record100);
            String rec110 = jsonUtil.serialize(record110);
            String rec112 = jsonUtil.serialize(record112);
            String rec200 = jsonUtil.serialize(record200);
            String rec205 = jsonUtil.serialize(record205);
            transInfo = jsonUtil.serialize(translationInfo);
            resp = jsonUtil.serialize(response);

        } catch (IOException e) {
            System.out.println(e.getCause());
        }

        System.out.println(transInfo);
        System.out.println(response.x12Document.getCurrentDocumentBuffer());

        assertTrue(resp.contains("BCH^00^CC^SPE2DV17D6530^SPE2DV20FJVYC^"));
        assertTrue(resp.contains("SE^^1^943561654~N1^BY^^"));
        assertTrue(resp.contains("QD^1^0^CS^^^VCN^GLLF2507~CTT^1"));



    }


    private static Record200 parse860Record200(String rec200) {
        Record200 record200 = new Record200();

        record200.controlLineItemNumber = rec200.substring(3, 3 + 10).trim();
        record200.documentNumber = rec200.substring(13, 13 + 14).trim();
        record200.dueInQuantity = convertToEdiQuantity(rec200.substring(27, 27 + 10).trim());
        record200.unitOfPurchaseCode = rec200.substring(37, 37 + 2).trim();
        record200.unitOfPurchasePrice = rec200.substring(39, 39 + 11).trim();

        record200.dapaNumber = rec200.substring(50, 50 + 16).trim();
        record200.vendorItemNumber = rec200.substring(66, 66 + 32).trim();
        record200.typeItemId = rec200.substring(98, 98 + 6).trim();
        record200.shortItemDescription = rec200.substring(104, 104 + 40).trim();
        record200.amountCalculated = rec200.substring(144, 144 + 11).trim();

        record200.manufacturerCatalogNumber = rec200.substring(155, 155 + 32).trim();
        record200.fundCenter = rec200.substring(187, 187 + 6).trim();
        record200.unitOfPurchaseQuantity = convertToEdiQuantity(rec200.substring(193, 193 + 10).trim());

        record200.cognizanceCode = rec200.substring(203, 203 + 3).trim();
        record200.projectCode = rec200.substring(206, 206 + 3).trim();
        record200.adviceCode = rec200.substring(209, 209 + 2).trim();
        record200.demandCode = rec200.substring(211, 211 + 1).trim();
        record200.distributionCode = rec200.substring(212, 212 + 3).trim();
        record200.priorityCode = rec200.substring(215, 215 + 2).trim();
        record200.requiredDeliveryDate = rec200.substring(217, 217 + 10).trim();
        record200.elementOfResourceCode = rec200.substring(227, 227 + 8).trim();
        record200.signalCode = rec200.substring(235, 235 + 1).trim();
        record200.fundCode = rec200.substring(236, 236 + 2).trim();
        record200.supplementaryAddress = rec200.substring(238, 238 + 6).trim();
        record200.accountingRequirementsCode = rec200.substring(244, 244 + 1).trim();
        record200.federalSupplyClass = rec200.substring(245, 245 + 4).trim();
        record200.primarySource = rec200.substring(249, 249 + 40).trim();
        record200.modelNumber = rec200.substring(289, 289 + 16).trim();
        record200.expenseCenter = rec200.substring(305, 305 + 11).trim();
        record200.contractTypeCode = rec200.substring(316, 316 + 3).trim();

        return record200;
    }

}
