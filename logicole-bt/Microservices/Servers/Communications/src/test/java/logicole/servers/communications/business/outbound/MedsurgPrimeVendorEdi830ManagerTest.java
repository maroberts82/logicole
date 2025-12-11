package logicole.servers.communications.business.outbound;

import logicole.common.general.util.DateUtil;
import logicole.common.general.util.JSONUtil;
import logicole.servers.communications.business.X12.X12DateProcessor;
import logicole.common.datamodels.communications.x12.X12Document;
import logicole.servers.communications.business.X12DocumentManager;
import logicole.servers.communications.business.translation.datamodel.LowLevelOutboundTranslationResponse;
import logicole.servers.communications.business.translation.datamodel.MedsurgePrimeVendorEdi830LineItem;
import logicole.servers.communications.business.translation.datamodel.MedsurgePrimeVendorEdi830TranslationInfo;
import logicole.servers.communications.business.translation.datamodel.Record100;
import logicole.servers.communications.business.translation.datamodel.Record110;
import logicole.servers.communications.business.translation.datamodel.Record112;
import logicole.servers.communications.business.translation.datamodel.Record200;
import logicole.servers.communications.business.translation.datamodel.Record210;
import logicole.servers.communications.business.translation.managers.outbound.MedsurgePrimeVendorEdi830Manager;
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

import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class MedsurgPrimeVendorEdi830ManagerTest {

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
    private MedsurgePrimeVendorEdi830Manager spy;

    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void Medsurg830MultipleLineItemsTest() {
        LowLevelOutboundTranslationResponse response;
        Record100 record100 = MaterialDueInAndReceiptBsm527ManagerTest.parseRecord100("100OMIFTPE830N    FILE TRANSFER PROTOCOL (FTP)ANSI X.12 830 TXN SET                   562570851 PVSTKREQ                                                                                                                                                                                                                                                                         PVM                                                 ");
        Record110 record110 = parseMedsurg830Record110("110PR20200225        SPE2DV17D6030   XA\n");
        Record112 record112 = MaterialDueInAndReceiptBsm527ManagerTest.parseRecord112("112007941230           01        007941230           170217061           01        170217061           1856143  P            \n");
        Record200 record200 = parseMedsurg830Record200("200C3158003796                      VCN   POUCH 6.5IN 1.5- IN OSTOMY FLAT 1 PIECE DRAINABLW45MXESP020094H5018                 BX\n");
        Record210 record210 = parseMedsurge830Record210("210ZZ 000000\n");
        Record200 record200_1 = parseMedsurg830Record200("200C06140214512                     VCN   CATHETER BALLOON DILATATION 21MM 110CM 4.5CM OTWW45MXESP020000H0038                 EA\n");
        Record210 record210_1 = parseMedsurge830Record210("210ZZ 000000\n");
        String transInfo = "";
        String resp = "";
        JSONUtil jsonUtil = new JSONUtil();

        MedsurgePrimeVendorEdi830LineItem lineItem = new MedsurgePrimeVendorEdi830LineItem();
        lineItem.record200 = record200;
        lineItem.record210 = record210;
        MedsurgePrimeVendorEdi830LineItem lineItem_1 = new MedsurgePrimeVendorEdi830LineItem();
        lineItem_1.record200 = record200_1;
        lineItem_1.record210 = record210_1;

        MedsurgePrimeVendorEdi830TranslationInfo translationInfo = new MedsurgePrimeVendorEdi830TranslationInfo();
        translationInfo.record100 = record100;
        translationInfo.record110 = record110;
        translationInfo.record112 = record112;
        translationInfo.lineItems.add(lineItem);
        translationInfo.lineItems.add(lineItem_1);

        when(x12DocumentManager.fixControlCharacters("^")).thenReturn("^");
        when(x12DocumentManager.fixControlCharacters(">")).thenReturn(">");
        when(x12DocumentManager.fixControlCharacters("~")).thenReturn("~");
        when(x12DocumentManager.createX12Document(anyString(), anyString(), anyString(), anyString())).thenCallRealMethod();
        when(x12DocumentManager.createEmptyDocument(anyString(), anyString(), anyString(), anyString())).thenCallRealMethod();
        when(x12DocumentManager.createSegment(anyString())).thenCallRealMethod();
        when(x12DateProcessor.getEightDigitX12DateValue()).thenReturn("20200217");
        when(unitOfMeasureManager.getAnsiUnitOfMeasureByDodUnitOfMeasure(anyString())).thenReturn(record200.unitOfPurchaseCode);
        when(quantityTypeManager.getAnsiQuantityTypeByDodQyantityType(anyString())).thenReturn(record200.unitOfPurchaseCode);
        when(typeItemIdManager.getAnsiTypeItemIdByDodTypeItemId(anyString())).thenReturn(record200.typeItemId);

        response = spy.translateEdi830("^", ">", "~", translationInfo);

        try {
            transInfo = jsonUtil.serialize(translationInfo);
            resp = jsonUtil.serialize(response);

        } catch (IOException e) {
            System.out.println(e.getCause());
        }

        System.out.println(transInfo);
        System.out.println(response.x12Document.getCurrentDocumentBuffer());

        assertTrue(resp.contains("BFR^00^Z^^PR^A^20200326^^20200217^^SPE2DV17D6030^^XA"));
        assertTrue(resp.contains("LIN^C2^VCN^06140214512^PD^CATHETER BALLOON DILATATION 21MM 110CM 4.5CM OTW~REF^PL^SP020000H0038~"));
    }

    @Test
    public void Medsurg830SingleLineItemTest() {
        LowLevelOutboundTranslationResponse response;
        Record100 record100 = MaterialDueInAndReceiptBsm527ManagerTest.parseRecord100("100ALHFTPE830N    FILE TRANSFER PROTOCOL (FTP)ANSI X.12 830 TXN SET                   57613960  PVSTKREQ                                                                                                                                                                                                                                                                         PVM                                                 \n");
        Record110 record110 = parseMedsurg830Record110("110PR20200226        SPE2DV17D2004   XA\n");
        Record112 record112 = MaterialDueInAndReceiptBsm527ManagerTest.parseRecord112("112943561654           01        943561654           DTDN                ZZ        115260093           635314   P            \n");
        Record200 record200 = parseMedsurg830Record200("200AHL14602                         VCN   BARRIER SKIN 1.75IN 1.25- IN 2 PIECE CUT TO FIT N00183SP020094H5018                 BX\n");
        Record210 record210 = parseMedsurge830Record210("210ZZ 000010\n");
        String transInfo = "";
        String resp = "";
        JSONUtil jsonUtil = new JSONUtil();

        MedsurgePrimeVendorEdi830LineItem lineItem = new MedsurgePrimeVendorEdi830LineItem();
        lineItem.record200 = record200;
        lineItem.record210 = record210;

        MedsurgePrimeVendorEdi830TranslationInfo translationInfo = new MedsurgePrimeVendorEdi830TranslationInfo();
        translationInfo.record100 = record100;
        translationInfo.record110 = record110;
        translationInfo.record112 = record112;
        translationInfo.lineItems.add(lineItem);

        when(x12DocumentManager.fixControlCharacters("^")).thenReturn("^");
        when(x12DocumentManager.fixControlCharacters(">")).thenReturn(">");
        when(x12DocumentManager.fixControlCharacters("~")).thenReturn("~");
        when(x12DocumentManager.createX12Document(anyString(), anyString(), anyString(), anyString())).thenCallRealMethod();
        when(x12DocumentManager.createEmptyDocument(anyString(), anyString(), anyString(), anyString())).thenCallRealMethod();
        when(x12DocumentManager.createSegment(anyString())).thenCallRealMethod();
        when(x12DateProcessor.getEightDigitX12DateValue()).thenReturn("20200217");
        when(unitOfMeasureManager.getAnsiUnitOfMeasureByDodUnitOfMeasure(anyString())).thenReturn(record200.unitOfPurchaseCode);
        when(quantityTypeManager.getAnsiQuantityTypeByDodQyantityType(anyString())).thenReturn(record200.unitOfPurchaseCode);
        when(typeItemIdManager.getAnsiTypeItemIdByDodTypeItemId(anyString())).thenReturn(record200.typeItemId);

        response = spy.translateEdi830("^", ">", "~", translationInfo);

        try {
            transInfo = jsonUtil.serialize(translationInfo);
            resp = jsonUtil.serialize(response);

        } catch (IOException e) {
            System.out.println(e.getCause());
        }

        System.out.println(transInfo);
        System.out.println(response.x12Document.getCurrentDocumentBuffer());

        assertTrue(resp.contains("BFR^00^Z^^PR^A^20200327^^20200217^^SPE2DV17D2004^^XA"));
        assertTrue(resp.contains("LIN^A1^VCN^HL14602^PD^BARRIER SKIN 1.75IN 1.25- IN 2 PIECE CUT TO FIT~REF^PL^SP020094H5018"));
    }

    @Test
    public void Medsurg830LastDayOfYearStartDateTest() {
        LowLevelOutboundTranslationResponse response;
        Record100 record100 = MaterialDueInAndReceiptBsm527ManagerTest.parseRecord100("100ALHFTPE830N    FILE TRANSFER PROTOCOL (FTP)ANSI X.12 830 TXN SET                   57613960  PVSTKREQ                                                                                                                                                                                                                                                                         PVM                                                 \n");
        Record110 record110 = parseMedsurg830Record110("110PR20201231        SPE2DV17D2004   XA\n");
        Record112 record112 = MaterialDueInAndReceiptBsm527ManagerTest.parseRecord112("112943561654           01        943561654           DTDN                ZZ        115260093           635314   P            \n");
        Record200 record200 = parseMedsurg830Record200("200AHL14602                         VCN   BARRIER SKIN 1.75IN 1.25- IN 2 PIECE CUT TO FIT N00183SP020094H5018                 BX\n");
        Record210 record210 = parseMedsurge830Record210("210ZZ 000010\n");
        String transInfo = "";
        String resp = "";
        JSONUtil jsonUtil = new JSONUtil();

        MedsurgePrimeVendorEdi830LineItem lineItem = new MedsurgePrimeVendorEdi830LineItem();
        lineItem.record200 = record200;
        lineItem.record210 = record210;

        MedsurgePrimeVendorEdi830TranslationInfo translationInfo = new MedsurgePrimeVendorEdi830TranslationInfo();
        translationInfo.record100 = record100;
        translationInfo.record110 = record110;
        translationInfo.record112 = record112;
        translationInfo.lineItems.add(lineItem);

        when(x12DocumentManager.fixControlCharacters("^")).thenReturn("^");
        when(x12DocumentManager.fixControlCharacters(">")).thenReturn(">");
        when(x12DocumentManager.fixControlCharacters("~")).thenReturn("~");
        when(x12DocumentManager.createX12Document(anyString(), anyString(), anyString(), anyString())).thenCallRealMethod();
        when(x12DocumentManager.createEmptyDocument(anyString(), anyString(), anyString(), anyString())).thenCallRealMethod();
        when(x12DocumentManager.createSegment(anyString())).thenCallRealMethod();
        when(x12DateProcessor.getEightDigitX12DateValue()).thenReturn("20201231");
        when(unitOfMeasureManager.getAnsiUnitOfMeasureByDodUnitOfMeasure(anyString())).thenReturn(record200.unitOfPurchaseCode);
        when(quantityTypeManager.getAnsiQuantityTypeByDodQyantityType(anyString())).thenReturn(record200.unitOfPurchaseCode);
        when(typeItemIdManager.getAnsiTypeItemIdByDodTypeItemId(anyString())).thenReturn(record200.typeItemId);

        response = spy.translateEdi830("^", ">", "~", translationInfo);

        try {
            transInfo = jsonUtil.serialize(translationInfo);
            resp = jsonUtil.serialize(response);

        } catch (IOException e) {
            System.out.println(e.getCause());
        }

        System.out.println(transInfo);
        System.out.println(response.x12Document.getCurrentDocumentBuffer());

        assertTrue(resp.contains("BFR^00^Z^^PR^A^20210130^^20201231^^SPE2DV17D2004^^XA"));
        assertTrue(resp.contains("LIN^A1^VCN^HL14602^PD^BARRIER SKIN 1.75IN 1.25- IN 2 PIECE CUT TO FIT~REF^PL^SP020094H5018"));
    }

    public static Record110 parseMedsurg830Record110(String rec110) {
        Record110 record110 = new Record110();

        record110.forecastType = rec110.substring(3,3 + 2).trim();
        record110.startDate = rec110.substring(5, 5 + 8).trim();
        record110.historyEndDate = rec110.substring(13, 13 + 8).trim();
        record110.contractNumber = rec110.substring(21, 21 + 16).trim();
        record110.scheduleType = rec110.substring(37, 37 + 2).trim();

        return record110;
    }

    public static Record200 parseMedsurg830Record200(String rec200) {
        Record200 record200 = new Record200();

        record200.typeId = rec200.substring(3, 3 + 1).trim();
        record200.vendorItemNumber = rec200.substring(4, 4 + 32).trim();
        record200.typeItemId = rec200.substring(36, 36 + 6).trim();
        record200.longItemDescription = rec200.substring(42, 42 + 48).trim();
        record200.customerId = rec200.substring(90, 90 + 6).trim();
        record200.dapaNumber = rec200.substring(96, 96 + 30).trim();
        record200.unitOfPurchaseCode = rec200.substring(126, 126 + 2).trim();

        return record200;
    }

    public static Record210 parseMedsurge830Record210(String rec210) {
        Record210 record210 = new Record210();

        record210.quantityType = rec210.substring(3, 3 + 3).trim();
        record210.estimatedMonthlyUsage = rec210.substring(6, 6 + 6).trim();
        record210.estimatedMonthlyUsage = String.valueOf(Integer.parseInt(record210.estimatedMonthlyUsage));

        return record210;
    }

}
