package logicole.servers.communications.business.outbound;

import logicole.common.general.util.DateUtil;
import logicole.common.general.util.JSONUtil;
import logicole.servers.communications.business.X12.X12DateProcessor;
import logicole.common.datamodels.communications.x12.X12Document;
import logicole.servers.communications.business.X12DocumentManager;
import logicole.servers.communications.business.translation.datamodel.*;
import logicole.servers.communications.business.translation.managers.outbound.RequisitionEdi511Manager;
import logicole.servers.communications.business.translation.utility.*;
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
public class RequisitionEdi511ManagerTest {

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
    @Mock
    private MilitaryServiceManager militaryServiceManager;

    @Spy
    @InjectMocks
    private RequisitionEdi511Manager spy;

    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void translateArmyRequisitionEdi511Test() {
        LowLevelOutboundTranslationResponse response;
        Record100 record100 = MaterialDueInAndReceiptBsm527ManagerTest.parseRecord100("100DLAFTPE511R    FILE TRANSFER PROTOCOL (FTP)EDI-MILS                                1083444   RUTHERR 10.0.0.7                                                                                                                                                 DMLSS-qhju-S                        no_edi_pw                                                                   SMSW68MX4W68MX4DA                                                                                                                                                                                                                      \n");
        Record112 record112 = MaterialDueInAndReceiptBsm527ManagerTest.parseRecord112("112S36121              10        S36121              114950892           01        114950892           948729   P                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                       \n");
        Record125 record125 = MaterialDueInAndReceiptBsm527ManagerTest.parseRecord125("125W68MX4A0ASMS77                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                       \n");
        Record225 record225 = parseEdi511Record225("225A0ASMSS6505016077018                   EA480  W68MX400566217RW68MX4A7H        032D     18200       20200225                 S                                                                                                                                                                                                                                                                                                                                                                                                                                                                                        \n");
        Record235 record235 = parseEdi511Record235("235   W68MX4   7H                                                                                                              0      650501600        42515000201                                                                                                                                                                                                                                                                                                                                                                                                                                                      \n");

        String transInfo = "";
        String resp = "";
        JSONUtil jsonUtil = new JSONUtil();

        RequisitionTranslationInfo translationInfo = new RequisitionTranslationInfo();
        translationInfo.record100 = record100;
        translationInfo.record112 = record112;
        translationInfo.record125 = record125;
        RequisitionTranslationLineItem lineItem = new RequisitionTranslationLineItem();
        lineItem.record225 = record225;
        lineItem.record235 = record235;
        translationInfo.lineItems.add(lineItem);

        when(x12DocumentManager.fixControlCharacters("\u001D")).thenReturn("\u001D");
        when(x12DocumentManager.fixControlCharacters("\u001F")).thenReturn("\u001F");
        when(x12DocumentManager.fixControlCharacters("\u001C")).thenReturn("\u001C");
        when(x12DocumentManager.createX12Document(anyString(), anyString(), anyString(), anyString())).thenCallRealMethod();
        when(x12DocumentManager.createEmptyDocument(anyString(), anyString(), anyString(), anyString())).thenCallRealMethod();
        when(x12DocumentManager.createSegment(anyString())).thenCallRealMethod();
        when(x12DateProcessor.getEightDigitX12DateValue()).thenReturn("20200225");
        when(x12DateProcessor.getFourDigitX12TimeFormat()).thenReturn("1428");
        when(militaryServiceManager.convertMilitaryServiceCode(anyString())).thenCallRealMethod();
        when(unitOfMeasureManager.getAnsiUnitOfMeasureByDodUnitOfMeasure(anyString())).thenReturn("EA");

        response = spy.translateRequisitionEdi511("\u001D", "\u001F", "\u001C", translationInfo);

        try {
            transInfo = jsonUtil.serialize(translationInfo);
            resp = jsonUtil.serialize(response);

        } catch (IOException e) {
            System.out.println(e.getCause());
        }

        System.out.println(transInfo);
        System.out.println(response.x12Document.getCurrentDocumentBuffer());

        assertTrue(resp.contains("BR\\u001D77\\u001DA0\\u001D20200225\\u001D\\u001D\\u001D\\u001D\\u001D\\u001D1428\\u001C"));
        assertTrue(resp.contains("PO1\\u001D\\u001D480\\u001DEA\\u001D182\\u001D\\u001DFS\\u001D6505016077018\\u001CDD\\u001DR\\u001D74\\u001CLM\\u001DDF\\u001C"));
    }

    @Test
    public void translateMultipleLineItemArmyRequisitionEdi511Test() {
        LowLevelOutboundTranslationResponse response;
        Record100 record100 = MaterialDueInAndReceiptBsm527ManagerTest.parseRecord100("100DLAFTPE511R    FILE TRANSFER PROTOCOL (FTP)EDI-MILS                                1081827   DUMONTCK10.0.0.7                                                                                                                                                 DMLSS-qhju-S                        no_edi_pw                                                                   SMSW68MX4W68MX4DA                                                                                                                                                                                                                      \n");
        Record112 record112 = MaterialDueInAndReceiptBsm527ManagerTest.parseRecord112("112S36121              10        S36121              114950892           01        114950892           946715   P                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                       \n");
        Record125 record125 = MaterialDueInAndReceiptBsm527ManagerTest.parseRecord125("125W68MX4A0ASMS77                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                       \n");
        Record225 record225 = parseEdi511Record225("225A0ASMSS6530002998353                   EA4    W586LV00284ZBMRW68MX4J01        132D     15075       20200219                 E                                                                                                                                                                                                                                                                                                                                                                                                                                                                                        \n");
        Record235 record235 = parseEdi511Record235("235   W68MX4   X586LV                                                                                                          0      653000290                                                                                                                                                                                                                                                                                                                                                                                                                                                                         \n");
        Record225 record225_1 = parseEdi511Record225("225A0ASMSS6685012927873                   EA1    W586LV0031Z001RW68MX4J01        132D     29069       20200219                 E                                                                                                                                                                                                                                                                                                                                                                                                                                                                                        \n");
        Record235 record235_1 = parseEdi511Record235("235   W68MX4   X586LV                                                                                                          0      668501290                                                                                                                                                                                                                                                                                                                                                                                                                                                                         \n");
        Record225 record225_2 = parseEdi511Record225("225A0ASMSSBT-101-025                      EA6    W586LV00284ZCRRW68MX4J01        132D     25387       20200219                 E                                                                                                                                                                                                                                                                                                                                                                                                                                                                                        \n");
        Record235 record235_2 = parseEdi511Record235("235   W68MX4   X586LV                                                                                                          0      BT-101-00                                                                                                                                                                                                                                                                                                                                                                                                                                                                         \n");

        String transInfo = "";
        String resp = "";
        JSONUtil jsonUtil = new JSONUtil();

        RequisitionTranslationInfo translationInfo = new RequisitionTranslationInfo();
        translationInfo.record100 = record100;
        translationInfo.record112 = record112;
        translationInfo.record125 = record125;
        RequisitionTranslationLineItem lineItem = new RequisitionTranslationLineItem();
        lineItem.record225 = record225;
        lineItem.record235 = record235;
        translationInfo.lineItems.add(lineItem);

        RequisitionTranslationLineItem lineItem_1 = new RequisitionTranslationLineItem();
        lineItem_1.record225 = record225_1;
        lineItem_1.record235 = record235_1;
        translationInfo.lineItems.add(lineItem_1);

        RequisitionTranslationLineItem lineItem_2 = new RequisitionTranslationLineItem();
        lineItem_2.record225 = record225_2;
        lineItem_2.record235 = record235_2;
        translationInfo.lineItems.add(lineItem_2);

        when(x12DocumentManager.fixControlCharacters("\u001D")).thenReturn("\u001D");
        when(x12DocumentManager.fixControlCharacters("\u001F")).thenReturn("\u001F");
        when(x12DocumentManager.fixControlCharacters("\u001C")).thenReturn("\u001C");
        when(x12DocumentManager.createX12Document(anyString(), anyString(), anyString(), anyString())).thenCallRealMethod();
        when(x12DocumentManager.createEmptyDocument(anyString(), anyString(), anyString(), anyString())).thenCallRealMethod();
        when(x12DocumentManager.createSegment(anyString())).thenCallRealMethod();
        when(x12DateProcessor.getEightDigitX12DateValue()).thenReturn("20200225");
        when(x12DateProcessor.getFourDigitX12TimeFormat()).thenReturn("1428");
        when(militaryServiceManager.convertMilitaryServiceCode(anyString())).thenCallRealMethod();
        when(unitOfMeasureManager.getAnsiUnitOfMeasureByDodUnitOfMeasure(anyString())).thenReturn("EA");

        response = spy.translateRequisitionEdi511("\u001D", "\u001F", "\u001C", translationInfo);

        try {
            transInfo = jsonUtil.serialize(translationInfo);
            resp = jsonUtil.serialize(response);

        } catch (IOException e) {
            System.out.println(e.getCause());
        }

        System.out.println(transInfo);
        System.out.println(response.x12Document.getCurrentDocumentBuffer());

        assertTrue(resp.contains("BR\\u001D77\\u001DA0\\u001D20200225\\u001D\\u001D\\u001D\\u001D\\u001D\\u001D1428\\u001C"));
        assertTrue(resp.contains("PO1\\u001D\\u001D4\\u001DEA\\u001D150.75\\u001D\\u001DFS\\u001D6530002998353\\u001CDD\\u001DR\\u001D74\\u001C"));
    }

    @Test
    public void translateAirForceRequisitionEdi511Test() {
        LowLevelOutboundTranslationResponse response;
        Record100 record100 = MaterialDueInAndReceiptBsm527ManagerTest.parseRecord100("100DLAFTPE511R    FILE TRANSFER PROTOCOL (FTP)EDI-MILS                                51316     CHOULOUT10.0.0.7                                                                                                                                                 DMLSS-qlom-S                        no_edi_pw                                                                   SMSFM2805FM2805AF                                                                                                                                                                                                                      \n");
        Record112 record112 = MaterialDueInAndReceiptBsm527ManagerTest.parseRecord112("112S36121              10        S36121              626860530           01        626860530           61237    P                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                       \n");
        Record125 record125 = MaterialDueInAndReceiptBsm527ManagerTest.parseRecord125("125FM2805A0ASMS77                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                       \n");
        Record225 record225 = parseEdi511Record225("225A0ASMSS6505016077018                   EA10   FM280500630080R      A6B        032D     18200       20200303                 S                                                                                                                                                                                                                                                                                                                                                                                                                                                                                        \n");
        Record235 record235 = parseEdi511Record235("235   FM2805   LOG                                                                                                             0      650501600        42515000201                                                                                                                                                                                                                                                                                                                                                                                                                                                      \n");

        String transInfo = "";
        String resp = "";
        JSONUtil jsonUtil = new JSONUtil();

        RequisitionTranslationInfo translationInfo = new RequisitionTranslationInfo();
        translationInfo.record100 = record100;
        translationInfo.record112 = record112;
        translationInfo.record125 = record125;
        RequisitionTranslationLineItem lineItem = new RequisitionTranslationLineItem();
        lineItem.record225 = record225;
        lineItem.record235 = record235;
        translationInfo.lineItems.add(lineItem);

        when(x12DocumentManager.fixControlCharacters("\u001D")).thenReturn("\u001D");
        when(x12DocumentManager.fixControlCharacters("\u001F")).thenReturn("\u001F");
        when(x12DocumentManager.fixControlCharacters("\u001C")).thenReturn("\u001C");
        when(x12DocumentManager.createX12Document(anyString(), anyString(), anyString(), anyString())).thenCallRealMethod();
        when(x12DocumentManager.createEmptyDocument(anyString(), anyString(), anyString(), anyString())).thenCallRealMethod();
        when(x12DocumentManager.createSegment(anyString())).thenCallRealMethod();
        when(x12DateProcessor.getEightDigitX12DateValue()).thenReturn("20200225");
        when(x12DateProcessor.getFourDigitX12TimeFormat()).thenReturn("1428");
        when(militaryServiceManager.convertMilitaryServiceCode(anyString())).thenCallRealMethod();
        when(unitOfMeasureManager.getAnsiUnitOfMeasureByDodUnitOfMeasure(anyString())).thenReturn("EA");

        response = spy.translateRequisitionEdi511("\u001D", "\u001F", "\u001C", translationInfo);

        try {
            transInfo = jsonUtil.serialize(translationInfo);
            resp = jsonUtil.serialize(response);

        } catch (IOException e) {
            System.out.println(e.getCause());
        }

        System.out.println(transInfo);
        System.out.println(response.x12Document.getCurrentDocumentBuffer());

        assertTrue(resp.contains("BR\\u001D77\\u001DA0\\u001D20200225\\u001D\\u001D\\u001D\\u001D\\u001D\\u001D1428\\u001C"));
        assertTrue(resp.contains("PO1\\u001D\\u001D10\\u001DEA\\u001D182\\u001D\\u001DFS\\u001D6505016077018\\u001CDD\\u001DR\\u001D74\\u001CLM\\u001DDF\\u001C"));
    }

    @Test
    public void translateNavyRequisitionEdi511Test() {
        LowLevelOutboundTranslationResponse response;
        Record100 record100 = MaterialDueInAndReceiptBsm527ManagerTest.parseRecord100("100DLAFTPE511R    FILE TRANSFER PROTOCOL (FTP)EDI-MILS                                264215    JUMANGA 10.0.0.7                                                                                                                                                 DMLSS-qlpd-S                        no_edi_pw                                                                   SAFN68095BGXL00DN                                                                                                                                                                                                                      \n");
        Record112 record112 = MaterialDueInAndReceiptBsm527ManagerTest.parseRecord112("112S36121              10        S36121              103504064           01        103504064           273424   P                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                       \n");
        Record125 record125 = MaterialDueInAndReceiptBsm527ManagerTest.parseRecord125("125N68095A0ASAF77                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                       \n");
        Record225 record225 = parseEdi511Record225("225A0ASAFS0105LF1169400                   BX1    N6809500654305R      AZA   9L   132D     11342       20200305                CS                                                                                                                                                                                                                                                                                                                                                                                                                                                                                        \n");
        Record235 record235 = parseEdi511Record235("235   BGXL00   452370                                                                                                          0      0105LF110                                                                                                                                                                                                                                                                                                                                                                                                                                                                         \n");

        String transInfo = "";
        String resp = "";
        JSONUtil jsonUtil = new JSONUtil();

        RequisitionTranslationInfo translationInfo = new RequisitionTranslationInfo();
        translationInfo.record100 = record100;
        translationInfo.record112 = record112;
        translationInfo.record125 = record125;
        RequisitionTranslationLineItem lineItem = new RequisitionTranslationLineItem();
        lineItem.record225 = record225;
        lineItem.record235 = record235;
        translationInfo.lineItems.add(lineItem);

        when(x12DocumentManager.fixControlCharacters("\u001D")).thenReturn("\u001D");
        when(x12DocumentManager.fixControlCharacters("\u001F")).thenReturn("\u001F");
        when(x12DocumentManager.fixControlCharacters("\u001C")).thenReturn("\u001C");
        when(x12DocumentManager.createX12Document(anyString(), anyString(), anyString(), anyString())).thenCallRealMethod();
        when(x12DocumentManager.createEmptyDocument(anyString(), anyString(), anyString(), anyString())).thenCallRealMethod();
        when(x12DocumentManager.createSegment(anyString())).thenCallRealMethod();
        when(x12DateProcessor.getEightDigitX12DateValue()).thenReturn("20200225");
        when(x12DateProcessor.getFourDigitX12TimeFormat()).thenReturn("1428");
        when(militaryServiceManager.convertMilitaryServiceCode(anyString())).thenCallRealMethod();
        when(unitOfMeasureManager.getAnsiUnitOfMeasureByDodUnitOfMeasure(anyString())).thenReturn("BX");

        response = spy.translateRequisitionEdi511("\u001D", "\u001F", "\u001C", translationInfo);

        try {
            transInfo = jsonUtil.serialize(translationInfo);
            resp = jsonUtil.serialize(response);

        } catch (IOException e) {
            System.out.println(e.getCause());
        }

        System.out.println(transInfo);
        System.out.println(response.x12Document.getCurrentDocumentBuffer());

        assertTrue(resp.contains("BR\\u001D77\\u001DA0\\u001D20200225\\u001D\\u001D\\u001D\\u001D\\u001D\\u001D1428\\u001C"));
        assertTrue(resp.contains("PO1\\u001D\\u001D1\\u001DBX\\u001D113.42\\u001D\\u001DFS\\u001D0105LF1169400\\u001CDD\\u001DR\\u001D74\\u001CLM\\u001DDF\\u001CLQ\\u001D0\\u001DA0A\\u001C"));
    }

    public static Record225 parseEdi511Record225(String rec225) {
        Record225 record225 = new Record225();
        record225.documentIdentifierCode = rec225.substring(3, 3 + 3).trim();
        record225.routingIdentifierCode = rec225.substring(6, 6 + 3).trim();
        record225.mediaStatusCode = rec225.substring(9, 9 + 1).trim();
        record225.vendorReferenceNumber = rec225.substring(10, 32).trim();
        record225.unitOfSaleCode = rec225.substring(42, 42 + 2).trim();
        record225.quantity = convertToEdiQuantity(rec225.substring(44, 44 + 5).trim());
        record225.documentNumber = rec225.substring(49, 49 + 14).trim();
        record225.demandCode = rec225.substring(63, 63 + 1).trim();
        record225.supplementalAddress = rec225.substring(64, 64 + 6).trim();
        record225.signalCode = rec225.substring(70, 70 + 1).trim();
        record225.fundCode = rec225.substring(71, 71 + 2).trim();
        record225.distributionCode = rec225.substring(73, 73 + 3).trim();
        record225.cognizanceCode = rec225.substring(76, 76 + 2).trim();
        record225.projectCode = rec225.substring(78, 78 + 3).trim();
        record225.priorityCode = rec225.substring(81, 81 + 2).trim();
        record225.adviceCode = rec225.substring(83, 83 + 2).trim();
        record225.unitPrice = convertToEdiCurrency(rec225.substring(85, 85 + 12).trim());
        record225.cageCode = rec225.substring(97, 97 + 5).trim();
        record225.dateCreated = rec225.substring(102, 102 + 8);
        record225.requiredDeliveryDate = rec225.substring(110, 110 + 8).trim();

        return record225;
    }

    public static Record235 parseEdi511Record235(String rec235) {
        Record235 record235 = new Record235();
        record235.customerId = rec235.substring(6, 6 + 3).trim();
        record235.vendorId = rec235.substring(38, 38 + 32).trim();

        return record235;
    }
}
