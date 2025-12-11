package logicole.servers.communications.business.outbound;

import logicole.common.general.util.JSONUtil;
import logicole.servers.communications.business.X12.X12DateProcessor;
import logicole.common.datamodels.communications.x12.X12Document;
import logicole.servers.communications.business.X12DocumentManager;
import logicole.servers.communications.business.translation.datamodel.*;
import logicole.servers.communications.business.translation.managers.outbound.WarehouseShippingOrderEdi940Manager;
import logicole.servers.communications.business.translation.utility.EdiEnvelopeManager;
import logicole.servers.communications.business.translation.utility.EdiValidationManager;
import logicole.servers.communications.business.translation.utility.MilitaryServiceManager;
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
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class WarehouseShippingOrderEdi940ManagerTest {

    @Mock
    private X12Document x12Document;
    @Mock
    private X12DocumentManager x12DocumentManager;
    @Mock
    private UnitOfMeasureManager unitOfMeasureManager;
    @Mock
    private X12DateProcessor x12DateProcessor;

    @Mock
    private EdiEnvelopeManager ediEnvelopeManager;
    @Mock
    private EdiValidationManager ediValidationManager;
    @Mock
    private MilitaryServiceManager militaryServiceManager;

    @Spy
    @InjectMocks
    private WarehouseShippingOrderEdi940Manager spy;


    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void translateWarehouseShippingOrder() {

        LowLevelOutboundTranslationResponse response;
        Record100 record100 = MaterialDueInAndReceiptBsm527ManagerTest.parseRecord100("100DTMHTPE940R    FILE TRANSFER PROTOCOL(FTP) ANSI X.12 940R TXN SET - TRANSPORT      453       CMOS    10.0.0.7                                                                                                                                                 DMLSS-qloq-S                        no_edi_pw                                                                   DTMFM5606FM9133AF\n");
        Record110 record110 = this.parseRecord110("110                                                                             NAME A5AEEG902 B2 6 AA    \n");

        Record112 record112 = MaterialDueInAndReceiptBsm527ManagerTest.parseRecord112("112S36121              10        S36121              498999572           01        498999572           122866   P\n");
        Record150 record150 = this.parseRecord150("150                                                                                                                                                                                                            \n");
        Record200 record200 = this.parseRecord200("200          FM5606005680010000000001EA00007364297                902 B2 6 AA                     ZZ    NBC DEFENSE TM EQUIP (MNBC)                                                                           FDQ   1111320200310           6B                                                                                   S                                                                                          \n");

        String transInfo = "";
        String resp = "";
        JSONUtil jsonUtil = new JSONUtil();

        WarehouseShippingOrderInfo translationInfo = new WarehouseShippingOrderInfo();

        translationInfo.record100 = record100;
        translationInfo.record110 = record110;
        translationInfo.record112 = record112;
        translationInfo.record150 = record150;
        translationInfo.lineItems.add(record200);

        when(x12DocumentManager.fixControlCharacters("^")).thenReturn("^");
        when(x12DocumentManager.fixControlCharacters(">")).thenReturn(">");
        when(x12DocumentManager.fixControlCharacters("~")).thenReturn("~");
        when(x12DocumentManager.createX12Document(anyString(), anyString(), anyString(), anyString())).thenCallRealMethod();
        when(x12DocumentManager.createEmptyDocument(anyString(), anyString(), anyString(), anyString())).thenCallRealMethod();
        when(x12DocumentManager.createSegment(anyString())).thenCallRealMethod();
        when(unitOfMeasureManager.getAnsiUnitOfMeasureByDodUnitOfMeasure(anyString())).thenReturn(record200.unitOfPurchaseCode);
        when(militaryServiceManager.convertMilitaryServiceCode(anyString())).thenCallRealMethod();

        response = spy.translateWarehouseShippingOrder("^", ">", "~", translationInfo);

        try {
            transInfo = jsonUtil.serialize(translationInfo);
            resp = jsonUtil.serialize(response);

        } catch (IOException e) {
            System.out.println(e.getCause());
        }

        System.out.println(transInfo);
        System.out.println(response.x12Document.getCurrentDocumentBuffer());

        assertTrue(response.x12Document.getCurrentDocumentBuffer().contains("W05^N^Z^^^^NA^ME~N1^Z4^^M4^EEG^^FR"));
        assertTrue(response.x12Document.getCurrentDocumentBuffer().contains("FR~N9^WF^902 B2 6 AA"));

    }

    @Test
    public void translateMultilineWarehouseShippingOrder() {

        LowLevelOutboundTranslationResponse response;
        Record100 record100 = MaterialDueInAndReceiptBsm527ManagerTest.parseRecord100("100DTMHTPE940R    FILE TRANSFER PROTOCOL(FTP) ANSI X.12 940R TXN SET - TRANSPORT      14159     CMOS    10.0.0.7                                                                                                                                                 DMLSS-qhkk-S                        no_edi_pw                                                                   DTMFM4407FM7080AF\n");
        Record110 record110 = this.parseRecord110("110                                                                             NAME A5AEBC904 H1 4 0     \n");

        Record112 record112 = MaterialDueInAndReceiptBsm527ManagerTest.parseRecord112("112S36121              10        S36121              112427570           01        112427570           130502   P\n");
        Record150 record150 = this.parseRecord150("150                                                                                                                                                                                                            \n");
        Record200 record200 = this.parseRecord200("200          FM4407005780020000000001EA00006433267                904 H1 4 0                      ZZ    EXPEDITIONARY PATIENT STAGING SYSTEM (EP                                                              FSW   1111320200311           6B                                                                                   S                                                                                          \n");

        String transInfo = "";
        String resp = "";
        JSONUtil jsonUtil = new JSONUtil();

        WarehouseShippingOrderInfo translationInfo = new WarehouseShippingOrderInfo();

        translationInfo.record100 = record100;
        translationInfo.record110 = record110;
        translationInfo.record112 = record112;
        translationInfo.record150 = record150;
        translationInfo.lineItems.add(record200);

        when(x12DocumentManager.fixControlCharacters("^")).thenReturn("^");
        when(x12DocumentManager.fixControlCharacters(">")).thenReturn(">");
        when(x12DocumentManager.fixControlCharacters("~")).thenReturn("~");
        when(x12DocumentManager.createX12Document(anyString(), anyString(), anyString(), anyString())).thenCallRealMethod();
        when(x12DocumentManager.createEmptyDocument(anyString(), anyString(), anyString(), anyString())).thenCallRealMethod();
        when(x12DocumentManager.createSegment(anyString())).thenCallRealMethod();
        when(unitOfMeasureManager.getAnsiUnitOfMeasureByDodUnitOfMeasure(anyString())).thenReturn(record200.unitOfPurchaseCode);
        when(militaryServiceManager.convertMilitaryServiceCode(anyString())).thenCallRealMethod();

        response = spy.translateWarehouseShippingOrder("^", ">", "~", translationInfo);

        try {
            transInfo = jsonUtil.serialize(translationInfo);
            resp = jsonUtil.serialize(response);

        } catch (IOException e) {
            System.out.println(e.getCause());
        }

        System.out.println(transInfo);
        System.out.println(response.x12Document.getCurrentDocumentBuffer());

        assertTrue(response.x12Document.getCurrentDocumentBuffer().contains("W05^N^Z^^^^NA^ME~N1^Z4^^M4^EBC^^FR"));
        assertTrue(response.x12Document.getCurrentDocumentBuffer().contains("FR~N9^WF^904 H1 4 0"));


    }

    @Test
    public void translateWarehouseShippingOrderWithRecord150Data() {

        LowLevelOutboundTranslationResponse response;
        Record100 record100 = MaterialDueInAndReceiptBsm527ManagerTest.parseRecord100("100DTMHTPE940R    FILE TRANSFER PROTOCOL(FTP) ANSI X.12 940R TXN SET - TRANSPORT      43410     CMOS    10.0.0.7                                                                                                                                                 DMLSS-qhmq-S                        no_edi_pw                                                                   DTMFM9133N3654AAF                                                                                                                                                                                                                      \n");
        Record110 record110 = this.parseRecord110("110                                                                             NBME AF6EFN938 Q2 3 A1                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                  \n");

        Record112 record112 = MaterialDueInAndReceiptBsm527ManagerTest.parseRecord112("112S36121              10        S36121              059252390           01        059252390           184164   P                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                       \n");
        Record150 record150 = this.parseRecord150("150CAMP LEMOIER                                      DJIBOUTI                 AP                                                00000          USA                      DWYER                                                                                                                                                                                                                                                                                                                                                                                                                                           \n");
        Record200 record200 = this.parseRecord200("200          FM9133823680830000000001EA00031920361                938 Q2 3 A1                     ZZ    A1 - BULK BAG                                                                                         FDW   1111320180907           6B                                                                                   S                                                                                                                                                                                                                                                                                      \n");

        String transInfo = "";
        String resp = "";
        JSONUtil jsonUtil = new JSONUtil();

        WarehouseShippingOrderInfo translationInfo = new WarehouseShippingOrderInfo();

        translationInfo.record100 = record100;
        translationInfo.record110 = record110;
        translationInfo.record112 = record112;
        translationInfo.record150 = record150;
        translationInfo.lineItems.add(record200);

        when(x12DocumentManager.fixControlCharacters("^")).thenReturn("^");
        when(x12DocumentManager.fixControlCharacters(">")).thenReturn(">");
        when(x12DocumentManager.fixControlCharacters("~")).thenReturn("~");
        when(x12DocumentManager.createX12Document(anyString(), anyString(), anyString(), anyString())).thenCallRealMethod();
        when(x12DocumentManager.createEmptyDocument(anyString(), anyString(), anyString(), anyString())).thenCallRealMethod();
        when(x12DocumentManager.createSegment(anyString())).thenCallRealMethod();
        when(unitOfMeasureManager.getAnsiUnitOfMeasureByDodUnitOfMeasure(anyString())).thenReturn(record200.unitOfPurchaseCode);
        when(militaryServiceManager.convertMilitaryServiceCode(anyString())).thenCallRealMethod();

        response = spy.translateWarehouseShippingOrder("^", ">", "~", translationInfo);

        try {
            transInfo = jsonUtil.serialize(translationInfo);
            resp = jsonUtil.serialize(response);

        } catch (IOException e) {
            System.out.println(e.getCause());
        }

        System.out.println(transInfo);
        System.out.println(response.x12Document.getCurrentDocumentBuffer());

        assertTrue(response.x12Document.getCurrentDocumentBuffer().contains("W05^N^Z^^^^NB^ME~N1^Z4^^M4^EFN^^FR~N9^WF^938 Q2 3 A1~LX^1~W01^1^EA^^ZZ^938 Q2 3 A1~N9^TN^FM913382368083~AMT^LI^319203.61~G62^BD^20180907~N1^SB^^M4^FDW^^TO~N1^BS^^10^N3654A~N1^DA^DWYER~N2^CAMP LEMOIER~N4^DJIBOUTI^AP^00000^USA~LM^DF~LQ^0^AF6~LQ^DF^S~LQ^AK^111~LQ^79^13~FA1^DY^D340~FA2^B5^6B~"));
    }

        private Record110 parseRecord110(String rec110) {
        Record110 record110 = new Record110();

        record110.contractNumber = rec110.substring(3, 3 + 16).trim();
        record110.callNumber = rec110.substring(19, 19 + 8).trim();
        record110.transactionDate = rec110.substring(27, 27 + 10).trim();
        record110.totalNumberOfDueIns = rec110.substring(37, 37 + 10).trim();
        record110.deliveryMethodTypeCode = rec110.substring(47, 47 + 3).trim();
        record110.mtfDunsNumber = rec110.substring(50, 50 + 9).trim();
        record110.projectCode = rec110.substring(59, 59 + 3).trim();
        record110.primeVendorCode = rec110.substring(62, 62 + 3).trim();
        record110.primeVendorCreditIndicator = rec110.substring(65, 65 + 1).trim();
        record110.dfasDocumentNumber = rec110.substring(66, 66 + 14).trim();
        record110.transactionTypeCode = rec110.substring(80, 80 + 2).trim();
        record110.actionCode = rec110.substring(82, 82 + 2).trim();
        record110.suffixCode = rec110.substring(84, 84 + 1).trim();
        record110.supplyDic = rec110.substring(85, 85 + 3).trim();
        record110.fromRIC = rec110.substring(88, 88 + 3).trim();
        record110.ain = rec110.substring(91, 91 + 15).trim();

        return record110;
    }




    private Record150 parseRecord150(String rec150) {
        Record150 record150 = new Record150();

        record150.shipToAddressLine1 = rec150.substring(3, 3 + 25).trim();
        record150.shipToAddressLine2 = rec150.substring(28, 28 + 25).trim();
        record150.shipToCity = rec150.substring(53, 53 + 25).trim();
        record150.shipToState = rec150.substring(78, 78 + 50).trim();
        record150.shipToZipCode = rec150.substring(128, 128 + 15).trim();
        record150.shipToCountry = rec150.substring(143, 143 + 25).trim();
        record150.shipToName = rec150.substring(168, 168 + 40).trim();

        return record150;

    }

    private Record200 parseRecord200(String rec200) {
        Record200 record200 = new Record200();

        record200.controlLineItemNumber = rec200.substring(3, 3 + 10).trim();
        record200.documentNumber = rec200.substring(13, 13 + 14).trim();
        record200.dueInQuantity = convertToEdiQuantity(rec200.substring(27, 27 + 10).trim());
        record200.unitOfPurchaseCode = rec200.substring(37, 37 + 2).trim();
        record200.unitOfPurchasePrice = convertToEdiCurrency(rec200.substring(39, 39 + 11).trim());

        record200.dapaNumber = rec200.substring(50, 50 + 16).trim();
        record200.vendorItemNumber = rec200.substring(66, 66 + 32).trim();
        record200.typeItemId = rec200.substring(98, 98 + 6).trim();
        record200.shortItemDescription = rec200.substring(104, 104 + 40).trim();
        record200.amountCalculated = convertToEdiQuantity(rec200.substring(144, 144 + 11).trim());

        record200.manufacturerCatalogNumber = rec200.substring(155, 155 + 32).trim();
        record200.fundCenter = rec200.substring(187, 187 + 6).trim();
        record200.unitOfPurchaseQuantity = rec200.substring(193, 193 + 10).trim();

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
        record200.suffixCode = rec200.substring(319, 319 + 1).trim();
        record200.catalogControlledItemCode = rec200.substring(320, 320 + 1).trim();
        record200.mediaStatusCode = rec200.substring(321, 321 + 1).trim();
        record200.demilCode = rec200.substring(322, 322 + 1).trim();
        record200.conditionCode = rec200.substring(323, 323 + 1).trim();
        record200.dispAuthCode = rec200.substring(324, 324 + 1).trim();
        record200.preciousMetalsCode = rec200.substring(325, 325 + 1).trim();
        record200.nmfcCode = rec200.substring(326, 326 + 6).trim();
        record200.serialNumber = rec200.substring(332, 332 + 30).trim();
        record200.uii = rec200.substring(362, 362 + 50).trim();
        record200.adpe = rec200.substring(412, 412 + 1).trim();

        return record200;
    }

}
