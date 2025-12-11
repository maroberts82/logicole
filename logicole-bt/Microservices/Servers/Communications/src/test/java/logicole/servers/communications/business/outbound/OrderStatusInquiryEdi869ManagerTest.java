package logicole.servers.communications.business.outbound;

import logicole.common.general.util.DateUtil;
import logicole.common.general.util.JSONUtil;
import logicole.servers.communications.business.X12.X12DateProcessor;
import logicole.common.datamodels.communications.x12.X12Document;
import logicole.servers.communications.business.X12DocumentManager;
import logicole.servers.communications.business.translation.datamodel.LowLevelOutboundTranslationResponse;
import logicole.servers.communications.business.translation.datamodel.OrderStatusInquiryEdi869LineItem;
import logicole.servers.communications.business.translation.datamodel.OrderStatusInquiryEdi869TranslationInfo;
import logicole.servers.communications.business.translation.datamodel.Record100;
import logicole.servers.communications.business.translation.datamodel.Record112;
import logicole.servers.communications.business.translation.datamodel.Record125;
import logicole.servers.communications.business.translation.datamodel.Record225;
import logicole.servers.communications.business.translation.datamodel.Record235;
import logicole.servers.communications.business.translation.datamodel.Record245;
import logicole.servers.communications.business.translation.managers.outbound.OrderStatusInquiryEdi869Manager;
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

import static logicole.servers.communications.business.outbound.MaterialDueInAndReceiptBsm527ManagerTest.parseRecord100;
import static logicole.servers.communications.business.outbound.MaterialDueInAndReceiptBsm527ManagerTest.parseRecord112;
import static logicole.servers.communications.business.outbound.MaterialDueInAndReceiptBsm527ManagerTest.parseRecord125;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class OrderStatusInquiryEdi869ManagerTest {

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
    private MilitaryServiceManager militaryServiceManager;
    @Mock
    private DateUtil dateUtil;

    @Spy
    @InjectMocks
    private OrderStatusInquiryEdi869Manager spy;

    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void translateEdi869AOrderStatusInquiryTest() {
        LowLevelOutboundTranslationResponse response;
        Record100 record100 = parseRecord100("100DLAFTPE869A    FILE TRANSFER PROTOCOL (FTP)EDI-MILS                                1000166   JENNI   10.0.0.7                                                                                                                                                 DMLSS-qlnp-S                        no_edi_pw                                                                   SMSWX3JN7WX3JN7DA                                                                                                                                                                                                                      \n");
        Record112 record112 = parseRecord112("112S36121              10        S36121              097696017           01        097696017           1050598  P                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                       \n");
        Record125 record125 = parseRecord125("125WX3JN7AF1SMS77                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                       \n");
        Record225 record225 = RequisitionEdi511ManagerTest.parseEdi511Record225("225AF1SMSU6515011534910                   PG10   W91S1100277786RWX3JN7J01        132D     10862       2020012720200324         E                                                                                                                                                                                                                                                                                                                                                                                                                                                                                        \n");
        Record235 record235 = RequisitionEdi511ManagerTest.parseEdi511Record235("235   WX3JN7   X91S11                                                                                                          0      651501150                                                                                                                                                                                                                                                                                                                                                                                                                                                                         \n");

        String transInfo = "";
        JSONUtil jsonUtil = new JSONUtil();

        OrderStatusInquiryEdi869TranslationInfo translationInfo = new OrderStatusInquiryEdi869TranslationInfo();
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
        when(x12DateProcessor.getEightDigitX12DateValue()).thenReturn("20200324");
        when(x12DateProcessor.getFourDigitX12TimeFormat()).thenReturn("1406");
        when(unitOfMeasureManager.getAnsiUnitOfMeasureByDodUnitOfMeasure(anyString())).thenReturn(record225.unitOfSaleCode);
        when(militaryServiceManager.convertMilitaryServiceCode(anyString())).thenReturn("DZ");

        response = spy.translateEdi869OrderStatusInquiry(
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

        assertTrue(response.x12Document.getCurrentDocumentBuffer().contains("BSI\u001DZ\u001D20200324\u001DPO\u001D\u001D\u001D1406\u001D77\u001DAF\u001CHL\u001D1\u001D\u001DV\u001CN1\u001DOB\u001D\u001D10\u001DWX3JN7\u001D\u001DFR\u001CHL\u001D2\u001D1\u001DW\u001CLIN\u001D\u001DFS\u001D6515011534910\u001CQTY\u001D01\u001D10\u001DPG\u001CREF\u001DTN\u001DW91S1100277786\u001CN1\u001DZ8\u001D\u001DM4\u001DSMS\u001D\u001DTO\u001CLM\u001DDF\u001CLQ\u001D0\u001DAF1\u001CLQ\u001D79\u001D13\u001CLQ\u001DA9\u001DWX3JN7\u001CLQ\u001DDE\u001DJ\u001CLQ\u001DDF\u001DU\u001CFA1\u001DDZ\u001DD340\u001CFA2\u001DB5\u001D01\u001C"));
    }

    @Test
    public void translateEdi869AOrderStatusInquiryForSAPTest() {
        LowLevelOutboundTranslationResponse response;
        Record100 record100 = parseRecord100("100DLAFTPE869A    FILE TRANSFER PROTOCOL (FTP)EDI-MILS                                1000166   JENNI   10.0.0.7                                                                                                                                                 DMLSS-qlnp-S                        no_edi_pw                                                                   SMSWX3JN7WX3JN7DA                                                                                                                                                                                                                      \n");
        Record112 record112 = parseRecord112("112S36121              10        S36121              097696017           01        097696017           1050598  P                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                       \n");
        Record125 record125 = parseRecord125("125WX3JN7AF1SMS77                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                       \n");
        Record225 record225 = RequisitionEdi511ManagerTest.parseEdi511Record225("225AF1SMSU6515011534910                   PG10   W91S1100277786RWX3JN7J01        132D     10862       2020012720200324         E                                                                                                                                                                                                                                                                                                                                                                                                                                                                                        \n");
        Record235 record235 = RequisitionEdi511ManagerTest.parseEdi511Record235("235   WX3JN7   X91S11                                                                                                          0      651501150                                                                                                                                                                                                                                                                                                                                                                                                                                                                         \n");

        String transInfo = "";
        JSONUtil jsonUtil = new JSONUtil();

        OrderStatusInquiryEdi869TranslationInfo translationInfo = new OrderStatusInquiryEdi869TranslationInfo();
        translationInfo.isSap = true;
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
        when(x12DateProcessor.getEightDigitX12DateValue()).thenReturn("20210706");
        when(x12DateProcessor.getFourDigitX12TimeFormat()).thenReturn("1406");
        when(unitOfMeasureManager.getAnsiUnitOfMeasureByDodUnitOfMeasure(anyString())).thenReturn(record225.unitOfSaleCode);
        when(militaryServiceManager.convertMilitaryServiceCode(anyString())).thenReturn("DZ");

        response = spy.translateEdi869OrderStatusInquiry(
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

        assertTrue(response.x12Document.getCurrentDocumentBuffer().contains("BSI\u001DZ\u001D20210706\u001DPO\u001D\u001D\u001D1406\u001D77\u001DAF\u001C"));
        assertTrue(response.x12Document.getCurrentDocumentBuffer().contains("LIN\u001D\u001DFS\u001D6515011534910\u001C"));
        assertFalse(response.x12Document.getCurrentDocumentBuffer().contains("N1\u001DZ4\u001D\u001DM4\u001DSMS\u001D\u001DTO\u001C"));
        assertTrue(response.x12Document.getCurrentDocumentBuffer().contains("N1\u001DZ8\u001D\u001DM4\u001DSMS\u001D\u001DTO\u001C"));
    }

    @Test
    public void translateEdi869COrderStatusInquiryTest() {
        LowLevelOutboundTranslationResponse response;
        Record100 record100 = parseRecord100("100DLAFTPE869C    FILE TRANSFER PROTOCOL (FTP)EDI-MILS                                2587086   LCROSBY 10.0.0.7                                                                                                                                                 DMLSS-qlnk-S                        no_edi_pw                                                                   SMSW45MXEW45MXEDA                                                                                                                                                                                                                      \n");
        Record112 record112 = parseRecord112("112S36121              10        S36121              170217061           01        170217061           1871168  P                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                       \n");
        Record125 record125 = parseRecord125("125W45MXEAC1SMS77                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                       \n");
        Record225 record225 = RequisitionEdi511ManagerTest.parseEdi511Record225("225AC1SMSS6515012558214                   PG1    W81NWY93475612RYP2086AJ0        132D     23947       20191216                 E                                                                                                                                                                                                                                                                                                                                                                                                                                                                                        \n");
        Record235 record235 = RequisitionEdi511ManagerTest.parseEdi511Record235("235   W45MXE   YP2086                                                                                                          0      651501250                                                                                                                                                                                                                                                                                                                                                                                                                                                                         \n");

        String transInfo = "";
        JSONUtil jsonUtil = new JSONUtil();

        OrderStatusInquiryEdi869TranslationInfo translationInfo = new OrderStatusInquiryEdi869TranslationInfo();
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
        when(x12DateProcessor.getEightDigitX12DateValue()).thenReturn("20200325");
        when(x12DateProcessor.getFourDigitX12TimeFormat()).thenReturn("0851");
        when(unitOfMeasureManager.getAnsiUnitOfMeasureByDodUnitOfMeasure(anyString())).thenReturn(record225.unitOfSaleCode);
        when(militaryServiceManager.convertMilitaryServiceCode(anyString())).thenReturn("DZ");

        response = spy.translateEdi869OrderStatusInquiry(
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

        assertTrue(response.x12Document.getCurrentDocumentBuffer().contains("BSI\u001DZ\u001D20200325\u001DPP\u001D\u001D\u001D0851\u001D77\u001DAC\u001CHL\u001D1\u001D\u001DV\u001CN1\u001DOB\u001D\u001D10\u001DW45MXE\u001D\u001DFR\u001CHL\u001D2\u001D1\u001DW\u001CDTM\u001D097\u001D20200325\u001CLIN\u001D\u001DFS\u001D6515012558214\u001CQTY\u001DQC\u001D1\u001DPG\u001CREF\u001DTN\u001DW81NWY93475612\u001CN1\u001DZ4\u001D\u001DM4\u001DSMS\u001D\u001DTO\u001CN1\u001DZ1\u001D\u001D10\u001DW81NWY\u001CLM\u001DDF\u001CLQ\u001D0\u001DAC1\u001CLQ\u001D79\u001D13\u001CLQ\u001DA9\u001DYP2086\u001CLQ\u001DDE\u001DA\u001CLQ\u001DDF\u001DS\u001CLQ\u001D80\u001D2D\u001CFA1\u001DDZ\u001DD340\u001CFA2\u001DB5\u001DJ0\u001C"));
    }

    @Test
    public void translateEdi869FOrderStatusInquiryTest() {
        LowLevelOutboundTranslationResponse response;
        Record100 record100 = parseRecord100("100GSAFTPE869F    FILE TRANSFER PROTOCOL (FTP)EDI-MILS                                186867    BECERRAV10.0.0.7                                                                                                                                                 DMLSS-qlpa-S                        no_edi_pw                                                                   GSAFM5270FM5270AF                                                                                                                                                                                                                      \n");
        Record112 record112 = parseRecord112("112S36121              10        S36121              691711550           01        691711550           134695   P                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                       \n");
        Record125 record125 = parseRecord125("125FM5270AT1GSA77                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                       \n");
        Record225 record225 = RequisitionEdi511ManagerTest.parseEdi511Record225("225AT1GSAS7520002815918                   EA2    FM527091760104R      A6B        122D       256       2019062520200320         S                                                                                                                                                                                                                                                                                                                                                                                                                                                                                        \n");
        Record235 record235 = RequisitionEdi511ManagerTest.parseEdi511Record235("235   FM5270                                                                                                                   0      752000280                                                                                                                                                                                                                                                                                                                                                                                                                                                                         \n");

        String transInfo = "";
        JSONUtil jsonUtil = new JSONUtil();

        OrderStatusInquiryEdi869TranslationInfo translationInfo = new OrderStatusInquiryEdi869TranslationInfo();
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
        when(x12DateProcessor.getEightDigitX12DateValue()).thenReturn("20200320");
        when(x12DateProcessor.getFourDigitX12TimeFormat()).thenReturn("1605");
        when(unitOfMeasureManager.getAnsiUnitOfMeasureByDodUnitOfMeasure(anyString())).thenReturn(record225.unitOfSaleCode);
        when(militaryServiceManager.convertMilitaryServiceCode(anyString())).thenReturn("DY");

        response = spy.translateEdi869OrderStatusInquiry(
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

        assertTrue(response.x12Document.getCurrentDocumentBuffer().contains("BSI\u001DZ\u001D20200320\u001DPO\u001D\u001D\u001D1605\u001D77\u001DIN\u001CHL\u001D1\u001D\u001DV\u001CN1\u001DOB\u001D\u001D10\u001DFM5270\u001D\u001DFR\u001CHL\u001D2\u001D1\u001DW\u001CDTM\u001D996\u001D20200320\u001CQTY\u001D01\u001D2\u001DEA\u001CREF\u001DTN\u001DFM527091760104\u001CREF\u001DNS\u001D7520002815918\u001CN1\u001DZ8\u001D\u001DM4\u001DGSA\u001D\u001DTO\u001CN1\u001DBS\u001D\u001D10\u001DFM5270\u001CLM\u001DDF\u001CLQ\u001D0\u001DAT1\u001CLQ\u001D74\u001DR\u001CLQ\u001D79\u001D12\u001CLQ\u001D80\u001D2D\u001CLQ\u001DDE\u001DA\u001CLQ\u001DDF\u001DS\u001CFA1\u001DDY\u001DD340\u001CFA2\u001DB5\u001D6B\u001C"));
    }

    @Test
    public void translateEdi869FWith245OrderStatusInquiryTest() {
        LowLevelOutboundTranslationResponse response;
        Record100 record100 = parseRecord100("100GSAFTPE869F    FILE TRANSFER PROTOCOL (FTP)EDI-MILS                                186867    BECERRAV10.0.0.7                                                                                                                                                 DMLSS-qlpa-S                        no_edi_pw                                                                   GSAFM5270FM5270AF                                                                                                                                                                                                                      \n");
        Record112 record112 = parseRecord112("112S36121              10        S36121              691711550           01        691711550           134695   P                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                       \n");
        Record125 record125 = parseRecord125("125FM5270AT1GSA77                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                       \n");
        Record225 record225 = RequisitionEdi511ManagerTest.parseEdi511Record225("225AT1GSAS7520002815918                   EA2    FM527091760104R      A6B        122D       256       2019062520200320         S                                                                                                                                                                                                                                                                                                                                                                                                                                                                                        \n");
        Record235 record235 = RequisitionEdi511ManagerTest.parseEdi511Record235("235   FM5270                          VENDOR_ID                                                                                0      752000280                                                                                                                                                                                                                                                                                                                                                                                                                                                                         \n");
        Record245 record245 = parseRecord245("245111111111111111111111111111111111111111111111111111111122222222222222222222222222222211111111111111111111111111111111111111111133333333333333333333311111111111111111111111111111114444444444444");

        String transInfo = "";
        JSONUtil jsonUtil = new JSONUtil();

        OrderStatusInquiryEdi869TranslationInfo translationInfo = new OrderStatusInquiryEdi869TranslationInfo();
        translationInfo.record100 = record100;
        translationInfo.record112 = record112;
        translationInfo.record125 = record125;

        OrderStatusInquiryEdi869LineItem lineItem = new OrderStatusInquiryEdi869LineItem();
        lineItem.record225 = record225;
        lineItem.record235 = record235;
        lineItem.record245 = record245;

        translationInfo.lineItems.add(lineItem);

        when(x12DocumentManager.fixControlCharacters("\u001D")).thenReturn("\u001D");
        when(x12DocumentManager.fixControlCharacters("\u001F")).thenReturn("\u001F");
        when(x12DocumentManager.fixControlCharacters("\u001C")).thenReturn("\u001C");
        when(x12DocumentManager.createX12Document(anyString(), anyString(), anyString(), anyString())).thenCallRealMethod();
        when(x12DocumentManager.createEmptyDocument(anyString(), anyString(), anyString(), anyString())).thenCallRealMethod();
        when(x12DocumentManager.createSegment(anyString())).thenCallRealMethod();
        when(x12DateProcessor.getEightDigitX12DateValue()).thenReturn("20200320");
        when(x12DateProcessor.getFourDigitX12TimeFormat()).thenReturn("1605");
        when(unitOfMeasureManager.getAnsiUnitOfMeasureByDodUnitOfMeasure(anyString())).thenReturn(record225.unitOfSaleCode);
        when(militaryServiceManager.convertMilitaryServiceCode(anyString())).thenReturn("DY");

        response = spy.translateEdi869OrderStatusInquiry(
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

        assertTrue(response.x12Document.getCurrentDocumentBuffer().contains("BSI\u001DZ\u001D20200320\u001DPO\u001D\u001D\u001D1605\u001D77\u001DIN\u001CHL\u001D1\u001D\u001DV\u001CN1\u001DOB\u001D\u001D10\u001DFM5270\u001D\u001DFR\u001CHL\u001D2\u001D1\u001DW\u001CDTM\u001D996\u001D20200320\u001CLIN\u001D\u001DCN\u001D111111111111111111111111111111111111111111111111\u001DCN\u001D111111122222222222222222222222222222211111111111\u001DCN\u001D111111111111111111111111111111133333333333333333\u001DCN\u001D333311111111111111111111111111111114444444444444\u001DVN\u001DVENDOR_ID\u001CQTY\u001D01\u001D2\u001DEA\u001CREF\u001DTN\u001DFM527091760104\u001CREF\u001DNS\u001D7520002815918\u001CN1\u001DZ8\u001D\u001DM4\u001DGSA\u001D\u001DTO\u001CN1\u001DBS\u001D\u001D10\u001DFM5270\u001CLM\u001DDF\u001CLQ\u001D0\u001DAT1\u001CLQ\u001D74\u001DR\u001CLQ\u001D79\u001D12\u001CLQ\u001D80\u001D2D\u001CLQ\u001DDE\u001DA\u001CLQ\u001DDF\u001DS\u001CFA1\u001DDY\u001DD340\u001CFA2\u001DB5\u001D6B\u001C"));
    }

    public static Record245 parseRecord245(String rec245) {
        Record245 record245 = new Record245();

        record245.longItemDescriptionPart1 = rec245.substring(3, 3 + 48).trim();
        record245.longItemDescriptionPart2 = rec245.substring(51, 51 + 48).trim();
        record245.longItemDescriptionPart3 = rec245.substring(99, 99 + 48).trim();
        record245.longItemDescriptionPart4 = rec245.substring(147, 147 + 48).trim();

        return record245;
    }
}
