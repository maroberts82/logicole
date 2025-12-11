package logicole.servers.communications.business.outbound;

import logicole.common.general.util.JSONUtil;
import logicole.servers.communications.business.X12.X12DateProcessor;
import logicole.common.datamodels.communications.x12.X12Document;
import logicole.servers.communications.business.X12DocumentManager;
import logicole.servers.communications.business.translation.datamodel.*;
import logicole.servers.communications.business.translation.managers.outbound.WarehouseInventoryAdjustmentAdviceEdi947Manager;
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
public class WarehouseInventoryAdjustmentAdviceEdi947ManagerTest {

    @Mock
    private X12Document x12Document;
    @Mock
    private UnitOfMeasureManager unitOfMeasureManager;
    @Mock
    private X12DateProcessor x12DateProcessor;
    @Mock
    private JSONUtil jsonUtil1;
    @Mock
    private EdiEnvelopeManager ediEnvelopeManager;
    @Mock
    private X12DocumentManager x12DocumentManager;
    @Mock
    private EdiValidationManager ediValidationManager;

    @Spy
    @InjectMocks
    private WarehouseInventoryAdjustmentAdviceEdi947Manager spy;


    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void translateWarehouseInventoryAdjustmentAdvice() {

        LowLevelOutboundTranslationResponse response;
        Record100 record100 = MaterialDueInAndReceiptBsm527ManagerTest.parseRecord100("100BSMFTPE947A    FILE TRANSFER PROTOCOL (FTP)ANSI X.12 947 TXN SET - AMMA                  1751BSMAMMA 10.0.0.7                                                                                                                                                 DMLSS-qlnk-S                        no_edi_pw                                                                   BSM            DA\n");
        Record112 record112 = MaterialDueInAndReceiptBsm527ManagerTest.parseRecord112("112SL4701              10        SL4701              DMLSSBSMFA          ZZ        170217061           001860316P\n");
        Record125 record125 = MaterialDueInAndReceiptBsm527ManagerTest.parseRecord125("125      D9JAZK00                                             752                                                                                                                \n");
        Record225 record225 = MaterialDueInAndReceiptBsm527ManagerTest.parseRecord225("225D9JSMS 55092                           PR0016023W45MXE00630001       7HUIZ                 20200303                             A                                                                                                                A C                           \n");

        String rec100 = "";
        String rec112 = "";
        String rec125 = "";
        String rec225 = "";
        String transInfo = "";
        String resp = "";
        JSONUtil jsonUtil = new JSONUtil();


        WarehouseInventoryAdjustmentAdviceInfo translationInfo = new WarehouseInventoryAdjustmentAdviceInfo();
        translationInfo.record100 = record100;
        translationInfo.record112 = record112;
        translationInfo.record125 = record125;
        translationInfo.lineItems.add(record225);

        when(x12DocumentManager.fixControlCharacters("\u001D")).thenReturn("\u001D");
        when(x12DocumentManager.fixControlCharacters("\u001F")).thenReturn("\u001F");
        when(x12DocumentManager.fixControlCharacters("\u001C")).thenReturn("\u001C");
        when(x12DocumentManager.createX12Document(anyString(), anyString(), anyString(), anyString())).thenCallRealMethod();
        when(x12DocumentManager.createEmptyDocument(anyString(), anyString(), anyString(), anyString())).thenCallRealMethod();
        when(x12DocumentManager.createSegment(anyString())).thenCallRealMethod();
        when(x12DateProcessor.getEightDigitX12DateValue()).thenReturn("20200217");
        when(x12DateProcessor.getFourDigitX12TimeFormat()).thenReturn("1620");
        when(unitOfMeasureManager.getAnsiUnitOfMeasureByDodUnitOfMeasure(anyString())).thenReturn(record225.unitOfSaleCode);

        response = spy.translateWarehouseInventoryAdjustmentAdvice("\u001D", "\u001F", "\u001C", translationInfo);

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

        System.out.println(transInfo);
        System.out.println(response.x12Document.getCurrentDocumentBuffer());

        assertTrue(response.x12Document.getCurrentDocumentBuffer().contains("W15\u001D20200217\u001D\u001D\u001D00\u001DNU\u001C"));
        assertTrue(response.x12Document.getCurrentDocumentBuffer().contains("N1\u001DSB\u001D\u001DM4\u001DAZK\u001D\u001DFR\u001C"));

    }

    @Test
    public void translateMultiple225WarehouseInventoryAdjustmentAdvice() {

        LowLevelOutboundTranslationResponse response;
        Record100 record100 = MaterialDueInAndReceiptBsm527ManagerTest.parseRecord100("100BSMFTPE947A    FILE TRANSFER PROTOCOL (FTP)ANSI X.12 947 TXN SET - AMMA                  1750BSMAMMA 10.0.0.7                                                                                                                                                 DMLSS-qlnk-S                        no_edi_pw                                                                   BSM            DA    \n");
        Record112 record112 = MaterialDueInAndReceiptBsm527ManagerTest.parseRecord112("112SL4701              10        SL4701              DMLSSBSMFA          ZZ        170217061           001858084P\n");
        Record125 record125 = MaterialDueInAndReceiptBsm527ManagerTest.parseRecord125("125      DACAZK00                                             751                                                                                                                \n");
        Record225 record225_1 = MaterialDueInAndReceiptBsm527ManagerTest.parseRecord225("225DACSMS 030104                          CS0000008W45MXE00590002       7HITG                 20200228                             A                                                                                                                AJM                           \n");
        Record225 record225_2 = MaterialDueInAndReceiptBsm527ManagerTest.parseRecord225("225DACSMS 6818                            BX0000414W45MXE00590002       7HITG                 20200228                             A                                                                                                                JAM                           \n");
        Record225 record225_3 = MaterialDueInAndReceiptBsm527ManagerTest.parseRecord225("225DACSMS 6818                            BX0000367W45MXE00590002       7HITG                 20200228                             A                                                                                                                AJM                           \n");

        String rec100 = "";
        String rec112 = "";
        String rec125 = "";
        String rec225 = "";
        String transInfo = "";
        String resp = "";
        JSONUtil jsonUtil = new JSONUtil();


        WarehouseInventoryAdjustmentAdviceInfo translationInfo = new WarehouseInventoryAdjustmentAdviceInfo();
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
        when(x12DateProcessor.getEightDigitX12DateValue()).thenReturn("20200304");
        when(x12DateProcessor.getFourDigitX12TimeFormat()).thenReturn("0024");
        when(unitOfMeasureManager.getAnsiUnitOfMeasureByDodUnitOfMeasure(anyString())).thenReturn(record225_1.unitOfSaleCode);
        when(unitOfMeasureManager.getAnsiUnitOfMeasureByDodUnitOfMeasure(anyString())).thenReturn(record225_2.unitOfSaleCode);
        when(unitOfMeasureManager.getAnsiUnitOfMeasureByDodUnitOfMeasure(anyString())).thenReturn(record225_3.unitOfSaleCode);

        response = spy.translateWarehouseInventoryAdjustmentAdvice("\u001D", "\u001F", "\u001C", translationInfo);

        try {
            transInfo = jsonUtil.serialize(translationInfo);
            resp = jsonUtil.serialize(response);

        } catch (IOException e) {
            System.out.println(e.getCause());
        }

        System.out.println(transInfo);
        System.out.println(response.x12Document.getCurrentDocumentBuffer());

        assertTrue(response.x12Document.getCurrentDocumentBuffer().contains("W15\u001D20200304\u001D\u001D\u001D00\u001DNU\u001C"));
        assertTrue(response.x12Document.getCurrentDocumentBuffer().contains("W19\u001DAC\u001D367\u001DBX\u001D\u001DA3\u001D6818\u001CN9\u001DTN\u001DW45MXE00590002\u001C"));
    }

}
