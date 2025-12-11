package logicole.servers.communications.business.outbound;

import logicole.common.general.util.DateUtil;
import logicole.common.general.util.JSONUtil;
import logicole.servers.communications.business.X12.X12DateProcessor;
import logicole.common.datamodels.communications.x12.X12Document;
import logicole.servers.communications.business.X12DocumentManager;
import logicole.servers.communications.business.translation.datamodel.LowLevelOutboundTranslationResponse;
import logicole.servers.communications.business.translation.datamodel.Record100;
import logicole.servers.communications.business.translation.datamodel.Record112;
import logicole.servers.communications.business.translation.datamodel.Record130;
import logicole.servers.communications.business.translation.datamodel.Record230;
import logicole.servers.communications.business.translation.datamodel.Record232;
import logicole.servers.communications.business.translation.datamodel.SalesCatalogFileFormat832LineItem;
import logicole.servers.communications.business.translation.datamodel.SalesCatalogFileFormat832TranslationInfo;
import logicole.servers.communications.business.translation.managers.outbound.SalesCatalogFileFormat832Manager;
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

import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class SalesCatalogFileFormat832ManagerTest {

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
    private SalesCatalogFileFormat832Manager spy;

    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void translateEdi832No232RecordTest() {
        LowLevelOutboundTranslationResponse response;
        Record100 record100 = MaterialDueInAndReceiptBsm527ManagerTest.parseRecord100("100BSMFTPE832A    FILE TRANSFER PROTOCOL(FTP) ANSI X.12 832A TXN SET - BSM AMMA       2576956   BSMAMMA 10.0.0.7                                                                                                                                                 DMLSS-qlnk-S                        no_edi_pw                                                                   BSMW45MXE      DA                                                                                                                                                                                                                      \n");
        Record112 record112 = MaterialDueInAndReceiptBsm527ManagerTest.parseRecord112("112SL4701              10        SL4701              DMLSSBSM            ZZ        DMLSSBSM            1861287  P                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                       \n");
        Record130 record130 = parseRecord130("130W45MXEAZK00                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                          \n");
        Record230 record230 = parseRecord230("230D8290201                         MFG/PN82902-01                        82902-01                                                      26ER                                    GUIDEWIRE VASCULAR STAINLESS STEEL/PLATIABBOTT LABS                             20200305 LUANON                                                                                                                                                                                                                                                                                                                                         \n");
        String transInfo = "";
        String resp = "";
        JSONUtil jsonUtil = new JSONUtil();

        SalesCatalogFileFormat832TranslationInfo translationInfo = new SalesCatalogFileFormat832TranslationInfo();
        translationInfo.record100 = record100;
        translationInfo.record112 = record112;
        translationInfo.record130 = record130;

        SalesCatalogFileFormat832LineItem lineItem = new SalesCatalogFileFormat832LineItem();
        lineItem.record230 = record230;

        translationInfo.lineItems.add(lineItem);

        when(x12DocumentManager.fixControlCharacters("\u001D")).thenReturn("\u001D");
        when(x12DocumentManager.fixControlCharacters("\u001F")).thenReturn("\u001F");
        when(x12DocumentManager.fixControlCharacters("\u001C")).thenReturn("\u001C");
        when(x12DocumentManager.createX12Document(anyString(), anyString(), anyString(), anyString())).thenCallRealMethod();
        when(x12DocumentManager.createEmptyDocument(anyString(), anyString(), anyString(), anyString())).thenCallRealMethod();
        when(x12DocumentManager.createSegment(anyString())).thenCallRealMethod();

        response = spy.translateEdi832("\u001D", "\u001F", "\u001C", translationInfo);

        try {
            transInfo = jsonUtil.serialize(translationInfo);
            resp = jsonUtil.serialize(response);

        } catch (IOException e) {
            System.out.println(e.getCause());
        }

        System.out.println(transInfo);
        System.out.println(response.x12Document.getCurrentDocumentBuffer());

        assertTrue(response.x12Document.getCurrentDocumentBuffer().contains("BCT\u001DCP\u001D\u001D\u001D\u001D\u001D\u001D\u001D\u001D\u001D00\u001CN1\u001D40\u001D\u001D10\u001DSL4701\u001CN1\u001D41\u001D\u001D1\u001DDMLSSBSM\u001C"));
    }

    @Test
    public void translateEdi832With232RecordTest() {
        LowLevelOutboundTranslationResponse response;
        Record100 record100 = MaterialDueInAndReceiptBsm527ManagerTest.parseRecord100("100BSMFTPE832A    FILE TRANSFER PROTOCOL(FTP) ANSI X.12 832A TXN SET - BSM AMMA       2576958   BSMAMMA 10.0.0.7                                                                                                                                                 DMLSS-qlnk-S                        no_edi_pw                                                                   BSMW45MXE      DA                                                                                                                                                                                                                      \n");
        Record112 record112 = MaterialDueInAndReceiptBsm527ManagerTest.parseRecord112("112SL4701              10        SL4701              DMLSSBSM            ZZ        DMLSSBSM            1861289  P                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                       \n");
        Record130 record130 = parseRecord130("130W45MXEAZK00                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                          \n");
        Record230 record230 = parseRecord230("230CAGH143091                       MFG/PNAGH143091                       82902-01                                                      26ER                                    GUIDEWIRE VASCULAR STAINLESS STEEL/PLATIABBOTT LABS                             20200305 LUANON                                                                                                                                                                                                                                                                                                                                         \n");
        Record232 record232 = parseRecord232("232          67500    1BX1                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                              \n");
        String transInfo = "";
        String resp = "";
        JSONUtil jsonUtil = new JSONUtil();

        SalesCatalogFileFormat832TranslationInfo translationInfo = new SalesCatalogFileFormat832TranslationInfo();
        translationInfo.record100 = record100;
        translationInfo.record112 = record112;
        translationInfo.record130 = record130;

        SalesCatalogFileFormat832LineItem lineItem = new SalesCatalogFileFormat832LineItem();
        lineItem.record230 = record230;
        lineItem.record232s.add(record232);

        translationInfo.lineItems.add(lineItem);

        when(x12DocumentManager.fixControlCharacters("\u001D")).thenReturn("\u001D");
        when(x12DocumentManager.fixControlCharacters("\u001F")).thenReturn("\u001F");
        when(x12DocumentManager.fixControlCharacters("\u001C")).thenReturn("\u001C");
        when(x12DocumentManager.createX12Document(anyString(), anyString(), anyString(), anyString())).thenCallRealMethod();
        when(x12DocumentManager.createEmptyDocument(anyString(), anyString(), anyString(), anyString())).thenCallRealMethod();
        when(x12DocumentManager.createSegment(anyString())).thenCallRealMethod();
        when(unitOfMeasureManager.getAnsiUnitOfMeasureByDodUnitOfMeasure(anyString())).thenReturn(record232.unitOfSaleCode);

        response = spy.translateEdi832("\u001D", "\u001F", "\u001C", translationInfo);

        try {
            transInfo = jsonUtil.serialize(translationInfo);
            resp = jsonUtil.serialize(response);

        } catch (IOException e) {
            System.out.println(e.getCause());
        }

        System.out.println(transInfo);
        System.out.println(response.x12Document.getCurrentDocumentBuffer());

        assertTrue(response.x12Document.getCurrentDocumentBuffer().contains("BCT\u001DCP\u001D\u001D\u001D\u001D\u001D\u001D\u001D\u001D\u001D00\u001CN1\u001D40\u001D\u001D10\u001DSL4701\u001CN1\u001D41\u001D\u001D1\u001DDMLSSBSM\u001CN1\u001D1Q\u001D\u001D10\u001DW45MXE\u001C"));
    }

    @Test
    public void translateEdi832WithTwo232RecordTest() {
        LowLevelOutboundTranslationResponse response;
        Record100 record100 = MaterialDueInAndReceiptBsm527ManagerTest.parseRecord100("100BSMFTPE832A    FILE TRANSFER PROTOCOL(FTP) ANSI X.12 832A TXN SET - BSM AMMA       2576996   BSMAMMA 10.0.0.7                                                                                                                                                 DMLSS-qlnk-S                        no_edi_pw                                                                   BSMW45MXE      DA                                                                                                                                                                                                                      \n");
        Record112 record112 = MaterialDueInAndReceiptBsm527ManagerTest.parseRecord112("112SL4701              10        SL4701              DMLSSBSM            ZZ        DMLSSBSM            1861290  P                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                       \n");
        Record130 record130 = parseRecord130("130W45MXEAZK00                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                          \n");
        Record230 record230 = parseRecord230("230C363912                          VCN   5276363912                      3639-12                         VMW141101                     26ER                                    SANITIZER PURELL INSTANT HAND W/ALO     GOJO                                    20200305 HUADPV                                                                                                                                                                                                                                                                                                                                         \n");
        Record232 record232 = parseRecord232("232DPR        3853    1CS1                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                              \n");
        Record232 record232_1 = parseRecord232("232CAT         321   12EA1                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                              \n");
        String transInfo = "";
        String resp = "";
        JSONUtil jsonUtil = new JSONUtil();

        SalesCatalogFileFormat832TranslationInfo translationInfo = new SalesCatalogFileFormat832TranslationInfo();
        translationInfo.record100 = record100;
        translationInfo.record112 = record112;
        translationInfo.record130 = record130;

        SalesCatalogFileFormat832LineItem lineItem = new SalesCatalogFileFormat832LineItem();
        lineItem.record230 = record230;
        lineItem.record232s.add(record232);
        lineItem.record232s.add(record232_1);

        translationInfo.lineItems.add(lineItem);

        when(x12DocumentManager.fixControlCharacters("\u001D")).thenReturn("\u001D");
        when(x12DocumentManager.fixControlCharacters("\u001F")).thenReturn("\u001F");
        when(x12DocumentManager.fixControlCharacters("\u001C")).thenReturn("\u001C");
        when(x12DocumentManager.createX12Document(anyString(), anyString(), anyString(), anyString())).thenCallRealMethod();
        when(x12DocumentManager.createEmptyDocument(anyString(), anyString(), anyString(), anyString())).thenCallRealMethod();
        when(x12DocumentManager.createSegment(anyString())).thenCallRealMethod();
        when(unitOfMeasureManager.getAnsiUnitOfMeasureByDodUnitOfMeasure(anyString())).thenReturn(record232.unitOfSaleCode);

        response = spy.translateEdi832("\u001D", "\u001F", "\u001C", translationInfo);

        try {
            transInfo = jsonUtil.serialize(translationInfo);
            resp = jsonUtil.serialize(response);

        } catch (IOException e) {
            System.out.println(e.getCause());
        }

        System.out.println(transInfo);
        System.out.println(response.x12Document.getCurrentDocumentBuffer());

        assertTrue(response.x12Document.getCurrentDocumentBuffer().contains("BCT\u001DCP\u001D\u001D\u001D\u001D\u001D\u001D\u001D\u001D\u001D00\u001CN1\u001D40\u001D\u001D10\u001DSL4701\u001CN1\u001D41\u001D\u001D1\u001DDMLSSBSM\u001CN1\u001D1Q\u001D\u001D10\u001DW45MXE\u001C"));
    }

    @Test
    public void translateEdi832WithMultiple230_232RecordTest() {
        LowLevelOutboundTranslationResponse response;
        Record100 record100 = MaterialDueInAndReceiptBsm527ManagerTest.parseRecord100("100BSMFTPE832A    FILE TRANSFER PROTOCOL(FTP) ANSI X.12 832A TXN SET - BSM AMMA       2576760   BSMAMMA 10.0.0.7                                                                                                                                                 DMLSS-qlnk-S                        no_edi_pw                                                                   BSMW45MXE      DA                                                                                                                                                                                                                      \n");
        Record112 record112 = MaterialDueInAndReceiptBsm527ManagerTest.parseRecord112("112SL4701              10        SL4701              DMLSSBSM            ZZ        DMLSSBSM            1861276  P                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                       \n");
        Record130 record130 = parseRecord130("130W45MXEAZK00                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                          \n");
        Record230 record230 = parseRecord230("230C990332                          VCN   QIA990332EA                     990332                          SPE2DE19D0004                 26ER                                    TIP ANLY FLTR RK 200UL QIACUBE          QIAGEN                                  20200305 LUAECA                                                                                                                                                                                                                                                                                                                                         \n");
        Record232 record232 = parseRecord232("232STA       10215    1EA1                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                              \n");
        Record230 record230_1 = parseRecord230("230C745016                          VCN   C999Q17                         745016                          SPE2DE20D0006                 26ER                                    RGT 1N NAOH 500ML POLY NTR CNTNR        RICCA CHEMICAL                          20200305 LUAECA                                                                                                                                                                                                                                                                                                                                         \n");
        Record232 record232_1 = parseRecord232("232STA        1211    1EA1                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                              \n");
        Record230 record230_2 = parseRecord230("230CF171203                         VCN   1222Q27                         F171203                         SPE2DE20D0006                 26ER                                    TIP PIP .1-10UL PPTMN DMD PP FLTR FLXB  GILSON                                  20200305 LUAECA                                                                                                                                                                                                                                                                                                                                         \n");
        Record232 record232_2_1 = parseRecord232("232STA        7721    1PG1                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                              \n");
        Record230 record230_3 = parseRecord230("230CN42                             MFG/PN4911                            N42                                                           26EB                                    STAMPS                                  KATHYS STAMPS N SIGNS                   20200305 LUANON                                                                                                                                                                                                                                                                                                                                         \n");
        Record232 record232_3_1 = parseRecord232("232           3625    1EA1                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                              \n");
        String transInfo = "";
        String resp = "";
        JSONUtil jsonUtil = new JSONUtil();

        SalesCatalogFileFormat832TranslationInfo translationInfo = new SalesCatalogFileFormat832TranslationInfo();
        translationInfo.record100 = record100;
        translationInfo.record112 = record112;
        translationInfo.record130 = record130;

        SalesCatalogFileFormat832LineItem lineItem = new SalesCatalogFileFormat832LineItem();
        lineItem.record230 = record230;
        lineItem.record232s.add(record232);

        SalesCatalogFileFormat832LineItem lineItem_1 = new SalesCatalogFileFormat832LineItem();
        lineItem_1.record230 = record230_1;
        lineItem_1.record232s.add(record232_1);

        SalesCatalogFileFormat832LineItem lineItem_2 = new SalesCatalogFileFormat832LineItem();
        lineItem_2.record230 = record230_2;
        lineItem_2.record232s.add(record232_2_1);

        SalesCatalogFileFormat832LineItem lineItem_3 = new SalesCatalogFileFormat832LineItem();
        lineItem_3.record230 = record230_3;
        lineItem_3.record232s.add(record232_3_1);

        translationInfo.lineItems.add(lineItem);
        translationInfo.lineItems.add(lineItem_1);
        translationInfo.lineItems.add(lineItem_2);
        translationInfo.lineItems.add(lineItem_3);

        when(x12DocumentManager.fixControlCharacters("\u001D")).thenReturn("\u001D");
        when(x12DocumentManager.fixControlCharacters("\u001F")).thenReturn("\u001F");
        when(x12DocumentManager.fixControlCharacters("\u001C")).thenReturn("\u001C");
        when(x12DocumentManager.createX12Document(anyString(), anyString(), anyString(), anyString())).thenCallRealMethod();
        when(x12DocumentManager.createEmptyDocument(anyString(), anyString(), anyString(), anyString())).thenCallRealMethod();
        when(x12DocumentManager.createSegment(anyString())).thenCallRealMethod();
        when(unitOfMeasureManager.getAnsiUnitOfMeasureByDodUnitOfMeasure(anyString())).thenReturn(record232.unitOfSaleCode);

        response = spy.translateEdi832("\u001D", "\u001F", "\u001C", translationInfo);

        try {
            transInfo = jsonUtil.serialize(translationInfo);
            resp = jsonUtil.serialize(response);

        } catch (IOException e) {
            System.out.println(e.getCause());
        }

        System.out.println(transInfo);
        System.out.println(response.x12Document.getCurrentDocumentBuffer());

        assertTrue(response.x12Document.getCurrentDocumentBuffer().contains("BCT\u001DCP\u001D\u001D\u001D\u001D\u001D\u001D\u001D\u001D\u001D00\u001CN1\u001D40\u001D\u001D10\u001DSL4701\u001CN1\u001D41\u001D\u001D1\u001DDMLSSBSM\u001CN1\u001D1Q\u001D\u001D10\u001DW45MXE\u001C"));
    }

    public static Record130 parseRecord130(String rec130) {
        Record130 record130 = new Record130();

        record130.organizationId = rec130.substring(3, 3 + 6).trim();
        record130.routingIdentifierCode = rec130.substring(9, 9 + 3).trim();
        record130.transactionPurposeCode = rec130.substring(12, 12 + 2).trim();

        return record130;
    }

    public static Record230 parseRecord230(String rec230) {
        Record230 record230 = new Record230();

        record230.updateType = rec230.substring(3, 3 + 1).trim();
        record230.itemId = rec230.substring(4, 4 + 32).trim();
        record230.typeItemId = rec230.substring(36, 36 + 6).trim();
        record230.vendorItemNumber = rec230.substring(42, 42 + 32).trim();
        record230.manufacturerPartNumber = rec230.substring(74, 74 + 32).trim();
        record230.dapaNumber = rec230.substring(106, 106 + 30).trim();
        record230.elementOfResourceCode = rec230.substring(136, 136 + 8).trim();
        record230.oldItemId = rec230.substring(144, 144 + 32).trim();
        record230.shortItemDescription = rec230.substring(172, 176 + 40).trim();
        record230.manufacturerName = rec230.substring(216, 216 + 40).trim();
        record230.createdDate = rec230.substring(256, 256 + 8).trim();
        record230.preciousMetalsIndicator = rec230.substring(264, 264 + 1);
        record230.acquisitionAdviceCode = rec230.substring(265, 265 + 1).trim();
        record230.controlledItemInventoryCode = rec230.substring(266, 266 + 1).trim();
        record230.demilCode = rec230.substring(267, 267 + 1).trim();
        record230.sourceOfSupplyTypeCode = rec230.substring(268, 268 + 3).trim();

        return record230;
    }

    public static Record232 parseRecord232(String rec232) {
        Record232 record232 = new Record232();

        record232.contractTypeCode = rec232.substring(3, 3 + 3).trim();
        record232.unitPrice = MaterialDueInAndReceiptBsm527ManagerTest.convertToEdiCurrency(rec232.substring(6, 6 + 12).trim());
        record232.ratio = MaterialDueInAndReceiptBsm527ManagerTest.convertToEdiQuantity(rec232.substring(18, 18 + 5).trim());
        record232.unitOfSaleCode = rec232.substring(23, 23 + 2).trim();
        record232.unitOfSaleGroupNumber = rec232.substring(25, 25 + 2).trim();

        return record232;
    }
}
