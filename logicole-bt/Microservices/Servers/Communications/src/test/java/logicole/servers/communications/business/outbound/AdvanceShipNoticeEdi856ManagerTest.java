package logicole.servers.communications.business.outbound;

import logicole.common.general.util.DateUtil;
import logicole.common.general.util.JSONUtil;
import logicole.servers.communications.business.X12.X12DateProcessor;
import logicole.common.datamodels.communications.x12.X12Document;
import logicole.servers.communications.business.X12DocumentManager;
import logicole.servers.communications.business.translation.datamodel.AdvanceShipNoticeEdi856TranslationInfo;
import logicole.servers.communications.business.translation.datamodel.LowLevelOutboundTranslationResponse;
import logicole.servers.communications.business.translation.datamodel.OrderStatusInquiryEdi869LineItem;
import logicole.servers.communications.business.translation.datamodel.Record100;
import logicole.servers.communications.business.translation.datamodel.Record112;
import logicole.servers.communications.business.translation.datamodel.Record125;
import logicole.servers.communications.business.translation.datamodel.Record225;
import logicole.servers.communications.business.translation.datamodel.Record235;
import logicole.servers.communications.business.translation.managers.outbound.AdvanceShipNoticeEdi856Manager;
import logicole.servers.communications.business.translation.utility.EdiEnvelopeManager;
import logicole.servers.communications.business.translation.utility.EdiValidationManager;
import logicole.servers.communications.business.translation.utility.ModeOfShipmentManager;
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

import static logicole.servers.communications.business.outbound.MaterialDueInAndReceiptBsm527ManagerTest.parseRecord100;
import static logicole.servers.communications.business.outbound.MaterialDueInAndReceiptBsm527ManagerTest.parseRecord112;
import static logicole.servers.communications.business.outbound.MaterialDueInAndReceiptBsm527ManagerTest.parseRecord125;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class AdvanceShipNoticeEdi856ManagerTest {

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
    private ModeOfShipmentManager modeOfShipmentManager;

    @Spy
    @InjectMocks
    private AdvanceShipNoticeEdi856Manager spy;

    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void translateEdi869AOrderStatusInquiryTest() {
        LowLevelOutboundTranslationResponse response;
        Record100 record100 = parseRecord100("100DLAFTPE856S    FILE TRANSFER PROTOCOL (FTP)EDI-MILS                                252983    WHITET  10.0.0.7                                                                                                                                                 DMLSS-qhiu-S                        no_edi_pw                                                                   S9DFM4425FM4425AF                                                                                                                                                                                                                      \n");
        Record112 record112 = parseRecord112("112S36121              10        S36121              963808860           01        963808860           173597   P                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                       \n");
        Record125 record125 = parseRecord125("125FM4425AS3S9D77                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                       \n");
        Record225 record225 = MaterialDueInAndReceiptEdi527RManagerTest.parseRecord225("225AS3S9DS6515014776093                   EA1    FM442583038014 SX1213A6B9       15        5060               303     20181030SS                                                                                                                                                                                                                                                                                                                                                                                                                                                                                        \n");
        Record235 record235 = this.parseRecord235("235   FM4425           A                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                \n");

        String transInfo = "";
        JSONUtil jsonUtil = new JSONUtil();

        AdvanceShipNoticeEdi856TranslationInfo translationInfo = new AdvanceShipNoticeEdi856TranslationInfo();
        translationInfo.record100 = record100;
        translationInfo.record112 = record112;
        translationInfo.record125 = record125;

        OrderStatusInquiryEdi869LineItem lineItem = new OrderStatusInquiryEdi869LineItem();
        lineItem.record225 = record225;
        lineItem.record235 = record235;

        translationInfo.lineItems.add(lineItem);

        when(x12DocumentManager.fixControlCharacters("\u001D")).thenReturn("\u001D");
        when(x12DocumentManager.fixControlCharacters("\u001F")).thenReturn("\u001F");
        when(x12DocumentManager.fixControlCharacters("\u001C")).thenReturn("\u001C");
        when(x12DocumentManager.createX12Document(anyString(), anyString(), anyString(), anyString())).thenCallRealMethod();
        when(x12DocumentManager.createEmptyDocument(anyString(), anyString(), anyString(), anyString())).thenCallRealMethod();
        when(x12DocumentManager.createSegment(anyString())).thenCallRealMethod();
        when(x12DateProcessor.getEightDigitX12DateValue()).thenReturn("20181030");
        when(x12DateProcessor.getFourDigitX12TimeFormat()).thenReturn("1219");
        when(unitOfMeasureManager.getAnsiUnitOfMeasureByDodUnitOfMeasure(anyString())).thenReturn(record225.unitOfSaleCode);
        when(modeOfShipmentManager.convertModeOfShipment(anyString())).thenReturn("J");

        response = spy.translateEdi856AdvanceShipNotice(
            "\u001D",
            "\u001F",
            "\u001C", translationInfo);

        try {
            transInfo = jsonUtil.serialize(translationInfo);

        } catch (IOException e) {
            System.out.println(e.getCause());
        }

        System.out.println(transInfo);
        System.out.println(response.x12Document.getCurrentDocumentBuffer());

        assertTrue(response.x12Document.getCurrentDocumentBuffer().contains("BSN\u001D77\u001DZZ\u001D20181030\u001D1219\u001D\u001DAS\u001CHL\u001D1\u001D\u001DV\u001CN1\u001DZ4\u001D\u001DM4\u001DS9D\u001D\u001DFR\u001CHL\u001D2\u001D1\u001DW\u001CLIN\u001D\u001DFS\u001D6515014776093\u001CSN1\u001D\u001D1\u001DEA\u001CTD5\u001D\u001D\u001D\u001DJ\u001CREF\u001DFG\u001DFC\u001D\u001DFU\u001F6B\u001CREF\u001DPA\u001D50.6\u001CREF\u001DTN\u001DFM442583038014\u001CDTM\u001D011\u001D20181030\u001CN1\u001DZ1\u001D\u001D10\u001DFM4425\u001D\u001DTO\u001CLM\u001DDF\u001CLQ\u001D0\u001DAS3\u001CLQ\u001DDF\u001DS\u001CLQ\u001DA9\u001DSX1213\u001CLQ\u001D79\u001D15\u001CLQ\u001DAK\u001D9\u001C"));
    }

    @Test
    public void translateEdi869AOrderStatusInquiryMultiTest() {
        LowLevelOutboundTranslationResponse response;
        Record100 record100 = parseRecord100("100DLAFTPE856S    FILE TRANSFER PROTOCOL (FTP)EDI-MILS                                252983    WHITET  10.0.0.7                                                                                                                                                 DMLSS-qhiu-S                        no_edi_pw                                                                   S9DFM4425FM4425AF                                                                                                                                                                                                                      \n");
        Record112 record112 = parseRecord112("112S36121              10        S36121              963808860           01        963808860           173597   P                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                       \n");
        Record125 record125 = parseRecord125("125FM4425AS3S9D77                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                       \n");
        Record225 record225 = MaterialDueInAndReceiptEdi527RManagerTest.parseRecord225("225AS3S9DS6515014776093                   EA1    FM442583038014 SX1213A6B9       15        5060               303     20181030SS                                                                                                                                                                                                                                                                                                                                                                                                                                                                                        \n");
        Record235 record235 = this.parseRecord235("235   FM4425           A                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                \n");
        Record225 record225_1 = MaterialDueInAndReceiptEdi527RManagerTest.parseRecord225("225AS3S9DS6515014776093                   EA1    FM442583038014 SX1213A6B9       15        5060               303     20181030SS                                                                                                                                                                                                                                                                                                                                                                                                                                                                                        \n");
        Record235 record235_1 = this.parseRecord235("235   FM4425           A                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                \n");

        String transInfo = "";
        JSONUtil jsonUtil = new JSONUtil();

        AdvanceShipNoticeEdi856TranslationInfo translationInfo = new AdvanceShipNoticeEdi856TranslationInfo();
        translationInfo.record100 = record100;
        translationInfo.record112 = record112;
        translationInfo.record125 = record125;

        OrderStatusInquiryEdi869LineItem lineItem = new OrderStatusInquiryEdi869LineItem();
        lineItem.record225 = record225;
        lineItem.record235 = record235;

        OrderStatusInquiryEdi869LineItem lineItem_1 = new OrderStatusInquiryEdi869LineItem();
        lineItem_1.record225 = record225_1;
        lineItem_1.record235 = record235_1;

        translationInfo.lineItems.add(lineItem);
        translationInfo.lineItems.add(lineItem_1);

        when(x12DocumentManager.fixControlCharacters("\u001D")).thenReturn("\u001D");
        when(x12DocumentManager.fixControlCharacters("\u001F")).thenReturn("\u001F");
        when(x12DocumentManager.fixControlCharacters("\u001C")).thenReturn("\u001C");
        when(x12DocumentManager.createX12Document(anyString(), anyString(), anyString(), anyString())).thenCallRealMethod();
        when(x12DocumentManager.createEmptyDocument(anyString(), anyString(), anyString(), anyString())).thenCallRealMethod();
        when(x12DocumentManager.createSegment(anyString())).thenCallRealMethod();
        when(x12DateProcessor.getEightDigitX12DateValue()).thenReturn("20181030");
        when(x12DateProcessor.getFourDigitX12TimeFormat()).thenReturn("1219");
        when(unitOfMeasureManager.getAnsiUnitOfMeasureByDodUnitOfMeasure(anyString())).thenReturn(record225.unitOfSaleCode);
        when(modeOfShipmentManager.convertModeOfShipment(anyString())).thenReturn("J");

        response = spy.translateEdi856AdvanceShipNotice(
            "\u001D",
            "\u001F",
            "\u001C", translationInfo);

        try {
            transInfo = jsonUtil.serialize(translationInfo);

        } catch (IOException e) {
            System.out.println(e.getCause());
        }

        System.out.println(transInfo);
        System.out.println(response.x12Document.getCurrentDocumentBuffer());

        assertTrue(response.x12Document.getCurrentDocumentBuffer().contains("BSN\u001D77\u001DZZ\u001D20181030\u001D1219\u001D\u001DAS\u001CHL\u001D1\u001D\u001DV\u001CN1\u001DZ4\u001D\u001DM4\u001DS9D\u001D\u001DFR\u001CHL\u001D2\u001D1\u001DW\u001CLIN\u001D\u001DFS\u001D6515014776093\u001CSN1\u001D\u001D1\u001DEA\u001CTD5\u001D\u001D\u001D\u001DJ\u001CREF\u001DFG\u001DFC\u001D\u001DFU\u001F6B\u001CREF\u001DPA\u001D50.6\u001CREF\u001DTN\u001DFM442583038014\u001CDTM\u001D011\u001D20181030\u001CN1\u001DZ1\u001D\u001D10\u001DFM4425\u001D\u001DTO\u001CLM\u001DDF\u001CLQ\u001D0\u001DAS3\u001CLQ\u001DDF\u001DS\u001CLQ\u001DA9\u001DSX1213\u001CLQ\u001D79\u001D15\u001CLQ\u001DAK\u001D9\u001CHL\u001D3\u001D1\u001DW\u001CLIN\u001D\u001DFS\u001D6515014776093\u001CSN1\u001D\u001D1\u001DEA\u001CTD5\u001D\u001D\u001D\u001DJ\u001CREF\u001DFG\u001DFC\u001D\u001DFU\u001F6B\u001CREF\u001DPA\u001D50.6\u001CREF\u001DTN\u001DFM442583038014\u001CDTM\u001D011\u001D20181030\u001CN1\u001DZ1\u001D\u001D10\u001DFM4425\u001D\u001DTO\u001CLM\u001DDF\u001CLQ\u001D0\u001DAS3\u001CLQ\u001DDF\u001DS\u001CLQ\u001DA9\u001DSX1213\u001CLQ\u001D79\u001D15\u001CLQ\u001DAK\u001D9\u001C"));
    }

    public static Record235 parseRecord235(String rec235) {
        Record235 record235 = MaterialDueInAndReceiptEdi527RManagerTest.parseRecord235(rec235);
        record235.shipmentMode = rec235.substring(23, 23 + 1).trim();
        record235.tcnGbl = rec235.substring(24, 24 + 17).trim();

        return record235;
    }
}
