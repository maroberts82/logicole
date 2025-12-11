package logicole.servers.communications.business.outbound;

import logicole.common.general.util.DateUtil;
import logicole.common.general.util.JSONUtil;
import logicole.servers.communications.business.X12.X12DateProcessor;
import logicole.common.datamodels.communications.x12.X12Document;
import logicole.servers.communications.business.X12DocumentManager;
import logicole.servers.communications.business.translation.datamodel.LowLevelOutboundTranslationResponse;
import logicole.servers.communications.business.translation.datamodel.PurchaseOrderTranslationInfo;
import logicole.servers.communications.business.translation.datamodel.PurchaseOrderTranslationLineItem;
import logicole.servers.communications.business.translation.datamodel.Record100;
import logicole.servers.communications.business.translation.datamodel.Record110;
import logicole.servers.communications.business.translation.datamodel.Record112;
import logicole.servers.communications.business.translation.datamodel.Record165;
import logicole.servers.communications.business.translation.datamodel.Record170;
import logicole.servers.communications.business.translation.datamodel.Record175;
import logicole.servers.communications.business.translation.datamodel.Record200;
import logicole.servers.communications.business.translation.datamodel.Record205;
import logicole.servers.communications.business.translation.managers.outbound.PurchaseOrderEdi850Manager;
import logicole.servers.communications.business.translation.utility.EdiEnvelopeManager;
import logicole.servers.communications.business.translation.utility.EdiValidationManager;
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
public class PurchaseOrderEdi850ManagerTest {

    @Mock
    private X12Document x12Document;
    @Mock
    private JSONUtil jsonUtil1;
    @Mock
    private X12DateProcessor x12DateProcessor;
    @Mock
    private UnitOfMeasureManager unitOfMeasureManager;
    @Mock
    private TypeItemIdManager typeItemIdManager;
    @Mock
    private EdiEnvelopeManager ediEnvelopeManager;
    @Mock
    private EdiValidationManager ediValidationManager;
    @Mock
    private X12DocumentManager x12DocumentManager;
    @Mock
    private DateUtil dateUtil;

    @Spy
    @InjectMocks
    private PurchaseOrderEdi850Manager spy;

    @Before
    public void setup() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    public void EdiBSM850Test() {
        LowLevelOutboundTranslationResponse response;
        Record100 record100 = MaterialDueInAndReceiptBsm527ManagerTest.parseRecord100(
            "100BSMFTPE850N    N                           ANSI X.12 850 TXN SET                   2567528   ASALAZAR10.0.0.7                                                                                                                                                 DMLSS-qlnk-S                        no_edi_pw                                                                   BSMW45MXEW45MXEDA                                                                                                                                                                                                                      \n");
        Record110 record110 = parseRecord110("110SPE2DV17D6530            SPE2DV20FJXRL      2020/02/191         NUS            ALHYW45MXE00506972                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                    \n");
        Record112 record112 = MaterialDueInAndReceiptBsm527ManagerTest.parseRecord112(
            "112SL4701              10        SL4701              DMLSSBSM            ZZ        170217061           1852823  P                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                       \n");
        Record170 record170 = parseRecord170("170          97X4930.5CBX.001 26.30 S33189                                                                             DESTINATIONNNN                              DANIEL         DAVIS              2685.60NDPVSS                                                                                                                                                                                                                                                                                                                                                                                                      \n");
        Record175 record175 = parseRecord175("175A7HW45MXE                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                            \n");
        Record200 record200 = parseRecord200("200         1W45MXE00506972        36CS      74.60                 SP020006H0048MX13-1150                       VCN   WIPE DSINF NWVN CNSTR CAVIWIPESXL 12X9IN    2685.6013-1150                         7H    12              2DR   13                  A7HW45MXE                                                             7H         D03                                                                                                                                                                                                                                                                           \n");
        Record205 record205 = parseRecord205("205C2200METREX                                          MFG/PN131150CA                        WIPE DISINFECTANT NONWOVEN CANISTER CAVIWIPESXL 12X9IN                                                                                                                                                                                                                                                                                                                                                                                                                                                                    \n");
        String transInfo = "";
        String resp = "";
        JSONUtil jsonUtil = new JSONUtil();

        PurchaseOrderTranslationInfo translationInfo = new PurchaseOrderTranslationInfo();
        translationInfo.record100 = record100;
        translationInfo.record110 = record110;
        translationInfo.record112 = record112;
        translationInfo.record170 = record170;
        translationInfo.record175 = record175;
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
        when(x12DateProcessor.getEightDigitX12DateValue()).thenReturn("20200217");
        when(unitOfMeasureManager.getAnsiUnitOfMeasureByDodUnitOfMeasure(anyString())).thenReturn(record200.unitOfPurchaseCode);
        when(typeItemIdManager.getAnsiTypeItemIdByDodTypeItemId(anyString())).thenReturn(record200.typeItemId);

        response = spy.translatePurchaseOrder("^", ">", "~", translationInfo);

        try {
            transInfo = jsonUtil.serialize(translationInfo);
            resp = jsonUtil.serialize(response);

        } catch (IOException e) {
            System.out.println(e.getCause());
        }

        System.out.println(transInfo);
        System.out.println(response.x12Document.getCurrentDocumentBuffer());

        assertTrue(resp.contains("BEG^00^RL^SPE2DV17D6530^SPE2DV20FJXRL^20200217^^AC^^^^^RA~N9^CR^W45MXE~N9^WF^NUS~N9^FU^7H~N1^SE^^1^SL4701~N1^BY^^1^170217061~N1^BT^^10^W45MXE~N1^ST^^10^W45MXE~PO1^1^36^CS^74.6^^VCN^MX13-1150~PO3^QP^^D03^^^36^CS~N9^PL^SP020006H0048~N9^RQ^W45MXE00506972~N9^CH^131150CA~CTT^1~"));
    }

    @Test
    public void EdiNonBSM850Test() {
        LowLevelOutboundTranslationResponse response;
        Record100 record100 = MaterialDueInAndReceiptBsm527ManagerTest.parseRecord100(
            "100BBDFTPE850N    FILE TRANSFER PROTOCOL (FTP)ANSI X.12 850 TXN SET                   2569821   ESQUIVEL10.0.0.7                                                                                                                                                 DMLSS-qlnk-S                        no_edi_pw                                                                   PVPW45MXEYMEPEDDA                                                                                                                                                                                                                      \n");
        Record110 record110 = parseRecord110("110SPE2DX15D2206            SPE2DX20FV2HZ      2020/02/241         JIT            BBDNW81NWY00555888                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                    \n");
        Record112 record112 = MaterialDueInAndReceiptBsm527ManagerTest.parseRecord112(
            "112006906614P          01        006906614P          DMLSS               ZZ        170217061           1855720  P                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                       \n");
        Record170 record170 = parseRecord170("170          9700130 1881 0 74 7415 84770000000 26GI 42 W81NWY00555888 YMEPED0003  42041133                            DESTINATIONNNN                                                               11117.04NDPVSE                                                                                                                                                                                                                                                                                                                                                                                                      \n");
        Record175 record175 = parseRecord175("175AJ0YMEPED                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                            \n");
        Record200 record200 = parseRecord200("200         1W81NWY00555888        12EA     926.42                   V797P2298DB58160082311                     NDC   SHINGRIX VIAL KITS                         11117.04                                YMEPED10              2DR   13                  AJ0                                                                   YMEPED0003 D01                                                                                                                                                                                                                                                                           \n");
        Record205 record205 = parseRecord205("205C2200GLAXOSMITHKLINE                      58160082311NDC   58160082311                     VARICELLA-ZOSTER GLYCOE VACC-AS01B ADJ(PF) 50 MCG/0.5 ML IM SUSP, KITS                                                                                                                                                                                                                                                                                                                                                                                                                                                    \n");
        String transInfo = "";
        String resp = "";
        JSONUtil jsonUtil = new JSONUtil();

        PurchaseOrderTranslationInfo translationInfo = new PurchaseOrderTranslationInfo();
        translationInfo.record100 = record100;
        translationInfo.record110 = record110;
        translationInfo.record112 = record112;
        translationInfo.record170 = record170;
        translationInfo.record175 = record175;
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
        when(x12DateProcessor.getEightDigitX12DateValue()).thenReturn("20200217");
        when(unitOfMeasureManager.getAnsiUnitOfMeasureByDodUnitOfMeasure(anyString())).thenReturn(record200.unitOfPurchaseCode);
        when(typeItemIdManager.getAnsiTypeItemIdByDodTypeItemId(anyString())).thenReturn(record200.typeItemId);

        response = spy.translatePurchaseOrder("^", ">", "~", translationInfo);

        try {
            transInfo = jsonUtil.serialize(translationInfo);
            resp = jsonUtil.serialize(response);

        } catch (IOException e) {
            System.out.println(e.getCause());
        }

        System.out.println(transInfo);
        System.out.println(response.x12Document.getCurrentDocumentBuffer());

        assertTrue(resp.contains("BEG^00^RL^SPE2DX15D2206^SPE2DX20FV2HZ^20200217^^AC~N9^CR^YMEPED~N9^WF^JIT~N9^FU^J0~N1^SE^^1^006906614P~N1^BY^^1^170217061~N1^BT^^10^W81NWY~N1^ST^^10^W81NWY~PO1^1^12^EA^926.42^^NDC^58160082311~PO3^QP^^D01^^^12^EA~N9^PL^V797P2298DB~N9^RQ^W81NWY00555888~N9^CH^58160082311~CTT^1~"));
    }

    public static Record110 parseRecord110(String rec110) {
        Record110 record110 = new Record110();

        record110.contractNumber = rec110.substring(3, 3 + 25).trim();
        record110.callNumber = rec110.substring(28, 28 + 19).trim();
        record110.transactionDate = rec110.substring(47, 47 + 10).trim();
        record110.totalNumberOfDueIns = rec110.substring(57, 57 + 10).trim();
        record110.deliveryMethodTypeCode = rec110.substring(67, 67 + 3).trim();
        record110.mtfDunsNumber = rec110.substring(70, 70 + 9).trim();
        record110.projectCode = rec110.substring(79, 79 + 3).trim();
        record110.primeVendorCode = rec110.substring(82, 82 + 3).trim();
        record110.primeVendorCreditIndicator = rec110.substring(85, 85 + 1).trim();
        record110.dfasDocumentNumber = rec110.substring(86, 86 + 14).trim();
        record110.deaNumber = rec110.substring(100, 100 + 9).trim();
        record110.holdingIndicator = rec110.substring(109, 109 + 2).trim();

        return record110;
    }

    public static Record165 parseRecord165(String rec165) {
        Record165 record165 = new Record165();

        record165.purchaseCardName = rec165.substring(3, 3 + 50).trim();
        record165.purchaseCardNumber = rec165.substring(53, 53 + 16).trim();
        record165.expirationDate = rec165.substring(69, 69 + 10).trim();
        record165.holderName = rec165.substring(79, 79 + 45).trim();

        return record165;
    }

    public static Record170 parseRecord170(String rec170) {
        Record170 record170 = new Record170();

        record170.requiredDeliveryDate = rec170.substring(3, 3 + 10).trim();
        record170.operationsAndMaintenanceAppropriation = rec170.substring(13, 13 + 106).trim();
        record170.freightOnBoard = rec170.substring(119, 119 + 11).trim();
        record170.smallBusinessIndicator = rec170.substring(130, 130 + 1).trim();
        record170.disadvantagedIndicator = rec170.substring(131, 131 + 1).trim();
        record170.womanOwnedIndicator = rec170.substring(132, 132 + 1).trim();
        record170.discountTerms = rec170.substring(133, 133 + 30).trim();
        record170.contractOfficerFirstName = rec170.substring(163, 163 + 15).trim();
        record170.contractOfficerLastName = rec170.substring(178, 178 + 15).trim();
        record170.total = rec170.substring(193, 193 + 11).trim();
        record170.standingOrderIndicator = rec170.substring(204, 204 + 1).trim();
        record170.typeCode = rec170.substring(205, 205 + 3).trim();
        record170.operationsAndMaintenanceOrStockFundedCode = rec170.substring(208, 208 + 1).trim();
        record170.fundingCategoryCode = rec170.substring(209, 209 + 1).trim();
        record170.contractingDodaac = rec170.substring(210, 210 + 6).trim();

        return record170;
    }

    public static Record200 parseRecord200(String rec200) {
        Record200 record200 = new Record200();

        record200.controlLineItemNumber = rec200.substring(3, 3 + 10).trim();
        record200.documentNumber = rec200.substring(13, 13 + 14).trim();
        record200.dueInQuantity = convertToEdiQuantity(rec200.substring(27, 27 + 10).trim());
        record200.unitOfPurchaseCode = rec200.substring(37, 37 + 2).trim();
        record200.unitOfPurchasePrice = rec200.substring(39, 39 + 11).trim();

        record200.dapaNumber = rec200.substring(50, 50 + 30).trim();
        record200.vendorItemNumber = rec200.substring(80, 80 + 32).trim();
        record200.typeItemId = rec200.substring(112, 112 + 6).trim();
        record200.shortItemDescription = rec200.substring(118, 118 + 40).trim();
        record200.amountCalculated = rec200.substring(158, 158 + 11).trim();

        record200.manufacturerCatalogNumber = rec200.substring(169, 169 + 32).trim();
        record200.fundCenter = rec200.substring(201, 201 + 6).trim();
        record200.unitOfPurchaseQuantity = convertToEdiQuantity(rec200.substring(207, 207 + 10).trim());

        record200.cognizanceCode = rec200.substring(217, 217 + 3).trim();
        record200.projectCode = rec200.substring(220, 220 + 3).trim();
        record200.adviceCode = rec200.substring(223, 223 + 2).trim();
        record200.demandCode = rec200.substring(225, 225 + 1).trim();
        record200.distributionCode = rec200.substring(226, 226 + 3).trim();
        record200.priorityCode = rec200.substring(229, 229 + 2).trim();
        record200.requiredDeliveryDate = rec200.substring(231, 231 + 10).trim();
        record200.elementOfResourceCode = rec200.substring(241, 241 + 8).trim();
        record200.signalCode = rec200.substring(249, 249 + 1).trim();
        record200.fundCode = rec200.substring(250, 250 + 2).trim();
        record200.supplementaryAddress = rec200.substring(252, 252 + 6).trim();
        record200.accountingRequirementsCode = rec200.substring(258, 258 + 1).trim();
        record200.federalSupplyClass = rec200.substring(259, 259 + 4).trim();
        record200.primarySource = rec200.substring(263, 263 + 40).trim();
        record200.modelNumber = rec200.substring(303, 303 + 16).trim();
        record200.expenseCenter = rec200.substring(319, 319 + 11).trim();
        record200.contractTypeCode = rec200.substring(330, 330 + 3).trim();

        return record200;
    }

    public static Record205 parseRecord205(String rec205) {
        Record205 record205 = new Record205();

        record205.materielCategoryStructureCode = rec205.substring(3, 3 + 5).trim();
        record205.manufacturerName = rec205.substring(8, 8 + 36).trim();
        record205.controlledItemInventoryCode = rec205.substring(44, 44 + 1).trim();
        record205.ndc = rec205.substring(45, 45 + 11).trim();
        record205.typeItemId = rec205.substring(56, 56 + 6).trim();
        record205.itemId = rec205.substring(62, 62 + 32).trim();
        record205.longItemDescription = rec205.substring(94, 94 + 200).trim();
        record205.packQuantity = rec205.substring(294, 294 + 8).trim();
        record205.baseUnitOfMeasureQuantity = rec205.substring(302, 302 + 13).trim();
        record205.baseUnitOfMeasureCode = rec205.substring(315, 315 + 2).trim();

        return record205;
    }

    public static Record175 parseRecord175(String rec175) {
        Record175 record175 = new Record175();

        record175.signalCode = rec175.substring(3, 3 + 1).trim();
        record175.fundCode = rec175.substring(4, 4 + 2).trim();
        record175.supplementaryAddress = rec175.substring(6, 6 + 6).trim();

        return record175;
    }
}
