package logicole.servers.communications.business.outbound;

import logicole.common.general.util.JSONUtil;
import logicole.servers.communications.business.X12.X12DateProcessor;
import logicole.servers.communications.business.X12DocumentManager;
import logicole.servers.communications.business.translation.datamodel.*;
import logicole.servers.communications.business.translation.managers.outbound.ProductTransferAndResaleReportingBsm867Manager;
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

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class ProductTransferAndResaleReportingBsm867ManagerTest {

    @Mock
    private X12DocumentManager x12DocumentManager;
    @Mock
    private EdiEnvelopeManager ediEnvelopeManager;
    @Mock
    private EdiValidationManager ediValidationManager;
    @Mock
    private JSONUtil jsonUtil;
    @Mock
    private X12DateProcessor x12DateProcessor;
    @Mock
    private UnitOfMeasureManager unitOfMeasureManager;

    @Spy
    @InjectMocks
    private ProductTransferAndResaleReportingBsm867Manager spy;

    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void translateBsm867ProductTransferResaleReporting1() {

        LowLevelOutboundTranslationResponse response;
        Record100 record100 = MaterialDueInAndReceiptBsm527ManagerTest.parseRecord100("100BSMFTPE867I    FILE TRANSFER PROTOCOL (FTP)ANSI X.12 867 TXN SET - AMMA                  3887BSMAMMA 10.0.0.7                                                                                                                                                 DMLSS-qlnk-S                        no_edi_pw                                                                   BSM            DA\n");
        Record112 record112 = MaterialDueInAndReceiptBsm527ManagerTest.parseRecord112("112SL4701              10        SL4701              DMLSSBSMFA          ZZ        170217061           001866519P\n");
        Record125 record125 = MaterialDueInAndReceiptBsm527ManagerTest.parseRecord125("125      D7BAZK00                                             890                                                                                                                \n");
        Record225 record225_1 = MaterialDueInAndReceiptBsm527ManagerTest.parseRecord225("225D7BSMSS2601N95                         EA0000001W81NWY00744206W45MXEAJ0ISS   13            20200314                             A 000000002701                                                                                               A   A                             \n");
        Record225 record225_2 = MaterialDueInAndReceiptBsm527ManagerTest.parseRecord225("225D7BSMSS2601N95                         EA0000001W81NWY00744204W45MXEAJ0ISS   13            20200314                             A 000000002701                                                                                               A   A                             \n");
        Record225 record225_3 = MaterialDueInAndReceiptBsm527ManagerTest.parseRecord225("225D7BSMSS2601N95                         EA0000001W81NWY00744205W45MXEAJ0ISS   13            20200314                             A 000000002701                                                                                               A   A                             \n");

        String transInfo = "";
        String resp = "";
        JSONUtil jsonUtil = new JSONUtil();

        ProductTransferAndResaleReportingBsm867Info translationInfo = new ProductTransferAndResaleReportingBsm867Info();
        translationInfo.record100 = record100;
        translationInfo.record112 = record112;
        translationInfo.record125 = record125;

        translationInfo.lineItems.add(record225_1);
        translationInfo.lineItems.add(record225_2);
        translationInfo.lineItems.add(record225_3);

        when(x12DocumentManager.fixControlCharacters("\u001D")).thenReturn("\u001D");
        when(x12DocumentManager.fixControlCharacters("\u001F")).thenReturn("\u001F");
        when(x12DocumentManager.fixControlCharacters("\u001C")).thenReturn("\u001C");
        when(x12DocumentManager.createX12Document(anyString(), anyString(), anyString(), anyString())).thenCallRealMethod();
        when(x12DocumentManager.createEmptyDocument(anyString(), anyString(), anyString(), anyString())).thenCallRealMethod();
        when(x12DocumentManager.createSegment(anyString())).thenCallRealMethod();
        when(x12DateProcessor.getEightDigitX12DateValue()).thenReturn("20200314");
        when(unitOfMeasureManager.getAnsiUnitOfMeasureByDodUnitOfMeasure(anyString())).thenReturn(record225_1.unitOfSaleCode);

        response = spy.translateBsm867ProductTransferResaleReporting(
                "\u001D",
                "\u001F",
                "\u001C", translationInfo);
        try {
            transInfo = jsonUtil.serialize(translationInfo);
            resp = jsonUtil.serialize(response);

        } catch (IOException e) {
            System.out.println(e.getCause());
        }

        System.out.println(transInfo);
        System.out.println(response.x12Document.getCurrentDocumentBuffer());

        assertTrue(response.x12Document.getCurrentDocumentBuffer().contains("BPT\u001D00\u001D\u001D20200314\u001D01\u001C"));
        assertTrue(response.x12Document.getCurrentDocumentBuffer().contains("AMT\u001DJJ\u001D27.01\u001C"));
        assertTrue(response.x12Document.getCurrentDocumentBuffer().contains("REF\u001DWF\u001D\u001D2601N95\u001C"));
        assertTrue(response.x12Document.getCurrentDocumentBuffer().contains("REF\u001DTN\u001DW81NWY00744206\u001D\u001DW8\u001FA\u001C"));
        assertTrue(response.x12Document.getCurrentDocumentBuffer().contains("REF\u001DTN\u001DW81NWY00744204\u001D\u001DW8\u001FA\u001C"));
        assertTrue(response.x12Document.getCurrentDocumentBuffer().contains("REF\u001DTN\u001DW81NWY00744205\u001D\u001DW8\u001FA\u001C"));

    }

    @Test
    public void translateBsm867ProductTransferResaleReporting2() {

        LowLevelOutboundTranslationResponse response;
        Record100 record100 = MaterialDueInAndReceiptBsm527ManagerTest.parseRecord100("100BSMFTPE867I    FILE TRANSFER PROTOCOL (FTP)ANSI X.12 867 TXN SET - AMMA                  3936BSMAMMA 10.0.0.7                                                                                                                                                 DMLSS-qlnp-S                        no_edi_pw                                                                   BSM            DA\n");
        Record112 record112 = MaterialDueInAndReceiptBsm527ManagerTest.parseRecord112("112SL4701              10        SL4701              DMLSSBSMFA          ZZ        097696017           001035177P\n");
        Record125 record125 = MaterialDueInAndReceiptBsm527ManagerTest.parseRecord125("125      D7BA3F00                                             939                                                                                                                \n");
        Record225 record225_1 = MaterialDueInAndReceiptBsm527ManagerTest.parseRecord225("225D7BSMSS1A8504                          EA0000006WX3JN800464314WX3JN7AJ0ISS   13            20200215                             A 000000006606                                                                                               A   A                             \n");

        String transInfo = "";
        String resp = "";
        JSONUtil jsonUtil = new JSONUtil();

        ProductTransferAndResaleReportingBsm867Info translationInfo = new ProductTransferAndResaleReportingBsm867Info();
        translationInfo.record100 = record100;
        translationInfo.record112 = record112;
        translationInfo.record125 = record125;
        translationInfo.lineItems.add(record225_1);

        when(x12DocumentManager.fixControlCharacters("\u001D")).thenReturn("\u001D");
        when(x12DocumentManager.fixControlCharacters("\u001F")).thenReturn("\u001F");
        when(x12DocumentManager.fixControlCharacters("\u001C")).thenReturn("\u001C");
        when(x12DocumentManager.createX12Document(anyString(), anyString(), anyString(), anyString())).thenCallRealMethod();
        when(x12DocumentManager.createEmptyDocument(anyString(), anyString(), anyString(), anyString())).thenCallRealMethod();
        when(x12DocumentManager.createSegment(anyString())).thenCallRealMethod();
        when(x12DateProcessor.getEightDigitX12DateValue()).thenReturn("20200216");
        when(unitOfMeasureManager.getAnsiUnitOfMeasureByDodUnitOfMeasure(anyString())).thenReturn(record225_1.unitOfSaleCode);

        response = spy.translateBsm867ProductTransferResaleReporting(
                "\u001D",
                "\u001F",
                "\u001C", translationInfo);
        try {
            transInfo = jsonUtil.serialize(translationInfo);
            resp = jsonUtil.serialize(response);

        } catch (IOException e) {
            System.out.println(e.getCause());
        }

        System.out.println(transInfo);
        System.out.println(response.x12Document.getCurrentDocumentBuffer());

        assertTrue(response.x12Document.getCurrentDocumentBuffer().contains("BPT\u001D00\u001D\u001D20200216\u001D01\u001C"));
        assertTrue(response.x12Document.getCurrentDocumentBuffer().contains("AMT\u001DJJ\u001D66.06\u001C"));
        assertTrue(response.x12Document.getCurrentDocumentBuffer().contains("REF\u001DTN\u001DWX3JN800464314\u001D\u001DW8\u001FA\u001C"));



    }
}
