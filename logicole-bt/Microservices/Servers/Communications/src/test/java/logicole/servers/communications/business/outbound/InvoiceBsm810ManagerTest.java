package logicole.servers.communications.business.outbound;

import logicole.common.general.util.DateUtil;
import logicole.common.general.util.JSONUtil;
import logicole.servers.communications.business.X12.X12DateProcessor;
import logicole.common.datamodels.communications.x12.X12Document;
import logicole.servers.communications.business.X12DocumentManager;
import logicole.servers.communications.business.translation.datamodel.InvoiceBsm810TranslationInfo;
import logicole.servers.communications.business.translation.datamodel.LowLevelOutboundTranslationResponse;
import logicole.servers.communications.business.translation.datamodel.Record100;
import logicole.servers.communications.business.translation.datamodel.Record112;
import logicole.servers.communications.business.translation.datamodel.Record125;
import logicole.servers.communications.business.translation.datamodel.Record225;
import logicole.servers.communications.business.translation.datamodel.Record235;
import logicole.servers.communications.business.translation.managers.outbound.InvoiceBsm810Manager;
import logicole.servers.communications.business.translation.utility.EdiEnvelopeManager;
import logicole.servers.communications.business.translation.utility.EdiValidationManager;
import org.apache.commons.lang3.StringUtils;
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
import static logicole.servers.communications.business.outbound.MaterialDueInAndReceiptBsm527ManagerTest.parseRecord225;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class InvoiceBsm810ManagerTest {

    @Mock
    private X12Document x12Document;
    @Mock
    private JSONUtil jsonUtil1;
    @Mock
    private X12DateProcessor x12DateProcessor;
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
    private InvoiceBsm810Manager spy;

    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void translateBsm810SingleLineItemTest() {
        LowLevelOutboundTranslationResponse response;
        Record100 record100 = parseRecord100("100BSMFTPE810P    FILE TRANSFER PROTOCOL (FTP)ANSI X.12 810 TXN SET - AMMA                   388BSMAMMA 10.0.0.7                                                                                                                                                 DMLSS-qlnl-S                        no_edi_pw                                                                   BSM            DA    \n");
        Record112 record112 = parseRecord112("112SL4701              10        SL4701              DMLSSBSMFA          ZZ        108910068           000870420P\n");
        Record125 record125 = parseRecord125("125W45NQ8      00                                             388GARZA-HIGGINS, ROSA             553-1294        US BANK                         XXXXXXXXXXX068315568628455564535\n");
        Record225 record225 = parseRecord225("225                                         0000001W45NQ800524699       J0                                                           -00000009002                210     CF9WILLIAMG14                                       CF9AC6J             CF9   W45NQ80001                 \n");
        Record235 record235 = parseRecord235ForTdsValue("235-0000000090.02\n");
        String transInfo = "";
        String resp = "";
        JSONUtil jsonUtil = new JSONUtil();

        InvoiceBsm810TranslationInfo translationInfo = new InvoiceBsm810TranslationInfo();
        translationInfo.record100 = record100;
        translationInfo.record112 = record112;
        translationInfo.record125 = record125;
        translationInfo.lineItems.add(record225);
        translationInfo.record235 = record235;

        when(x12DocumentManager.fixControlCharacters("\u001D")).thenReturn("\u001D");
        when(x12DocumentManager.fixControlCharacters("\u001F")).thenReturn("\u001F");
        when(x12DocumentManager.fixControlCharacters("\u001C")).thenReturn("\u001C");
        when(x12DocumentManager.createX12Document(anyString(), anyString(), anyString(), anyString())).thenCallRealMethod();
        when(x12DocumentManager.createEmptyDocument(anyString(), anyString(), anyString(), anyString())).thenCallRealMethod();
        when(x12DocumentManager.createSegment(anyString())).thenCallRealMethod();
        when(x12DateProcessor.getEightDigitX12DateValue()).thenReturn("20200221");

        response = spy.translateBsm810("\u001D", "\u001F", "\u001C", translationInfo);

        try {
            transInfo = jsonUtil.serialize(translationInfo);
            resp = jsonUtil.serialize(response);
        } catch (IOException e) {
            System.out.println(e.getCause());
        }

        System.out.println(transInfo);
        System.out.println(response.x12Document.getCurrentDocumentBuffer());

        assertTrue(response.x12Document.getCurrentDocumentBuffer().contains("BIG\u001D20200221\u001D388\u001D\u001D\u001D\u001D\u001DN4\u001D00\u001DF\u001CPER\u001DIC\u001DGARZA-HIGGINS, ROSA\u001DTE\u001D553-1294\u001CN1\u001DII\u001D\u001D10\u001DW45NQ8\u001D\u001DFR\u001CN1\u001DPB\u001DUS BANK\u001CDTM\u001D097\u001D20200221\u001CFA1\u001DDL\u001CFA2\u001DBL\u001DXXXXXXXXXXX06831\u001CFA2\u001D18\u001D5568628455564535\u001CIT1\u001D1\u001D1\u001DUL\u001D-90.02\u001DST\u001CREF\u001D88\u001DW45NQ80001\u001CREF\u001DAS\u001DCF9\u001CREF\u001DCR\u001DCF9AC6J\u001CREF\u001DFU\u001DJ0\u001CREF\u001DIK\u001DCF9WILLIAMG14\u001CREF\u001DRE\u001D210\u001CREF\u001DTN\u001DW45NQ800524699\u001CTDS\u001D-9002\u001CCTT\u001D1\u001C"));
    }

    @Test
    public void translateBsm810MultipleLineItemTest() {
        LowLevelOutboundTranslationResponse response;
        Record100 record100 = parseRecord100("100BSMFTPE810P    FILE TRANSFER PROTOCOL (FTP)ANSI X.12 810 TXN SET - AMMA                   763BSMAMMA 10.0.0.7                                                                                                                                                 DMLSS-qhju-S                        no_edi_pw                                                                   BSM            DA    \n");
        Record112 record112 = parseRecord112("112SL4701              10        SL4701              DMLSSBSMFA          ZZ        114950892           000948522P\n");
        Record125 record125 = parseRecord125("125W68MX4      00                                             763DONAHO, JOHN                    253-968-0892    US BANK                         XXXXXXXXXXX617475568628455563602\n");
        Record225 record225 = parseRecord225("225                                         0000001W68MX400555934       J0                                                           000000000006                1112    1                                                   CEB0051F            CEB   W68MX40001                 \n");
        Record225 record225_1 = parseRecord225("225                                         0000001W68MX400555942       J0                                                           000000000002                1110    1                                                   CEB0050G            CEB   W68MX40001                 \n");
        Record225 record225_2 = parseRecord225("225                                         0000001W68MX400555960       J0                                                           -00000000008                1095    1                                                   CAR008MS            CAR   W68MX40001                 \n");
        Record235 record235 = parseRecord235ForTdsValue("235 0000000000.00\n");
        String transInfo = "";
        String resp = "";
        JSONUtil jsonUtil = new JSONUtil();

        InvoiceBsm810TranslationInfo translationInfo = new InvoiceBsm810TranslationInfo();
        translationInfo.record100 = record100;
        translationInfo.record112 = record112;
        translationInfo.record125 = record125;
        translationInfo.lineItems.add(record225);
        translationInfo.lineItems.add(record225_1);
        translationInfo.lineItems.add(record225_2);
        translationInfo.record235 = record235;

        when(x12DocumentManager.fixControlCharacters("\u001D")).thenReturn("\u001D");
        when(x12DocumentManager.fixControlCharacters("\u001F")).thenReturn("\u001F");
        when(x12DocumentManager.fixControlCharacters("\u001C")).thenReturn("\u001C");
        when(x12DocumentManager.createX12Document(anyString(), anyString(), anyString(), anyString())).thenCallRealMethod();
        when(x12DocumentManager.createEmptyDocument(anyString(), anyString(), anyString(), anyString())).thenCallRealMethod();
        when(x12DocumentManager.createSegment(anyString())).thenCallRealMethod();
        when(x12DateProcessor.getEightDigitX12DateValue()).thenReturn("20200221");

        response = spy.translateBsm810("\u001D", "\u001F", "\u001C", translationInfo);

        try {
            transInfo = jsonUtil.serialize(translationInfo);
            resp = jsonUtil.serialize(response);
        } catch (IOException e) {
            System.out.println(e.getCause());
        }

        System.out.println(transInfo);
        System.out.println(response.x12Document.getCurrentDocumentBuffer());

        assertTrue(response.x12Document.getCurrentDocumentBuffer().contains("BIG\u001D20200221\u001D763\u001D\u001D\u001D\u001D\u001DN4\u001D00\u001DF\u001CPER\u001DIC\u001DDONAHO, JOHN\u001DTE\u001D253-968-0892\u001CN1\u001DII\u001D\u001D10\u001DW68MX4\u001D\u001DFR\u001CN1\u001DPB\u001DUS BANK\u001CDTM\u001D097\u001D20200221\u001CFA1\u001DDL\u001CFA2\u001DBL\u001DXXXXXXXXXXX61747\u001CFA2\u001D18\u001D5568628455563602\u001CIT1\u001D1\u001D1\u001DUL\u001D0.06\u001DST\u001CREF\u001D88\u001DW68MX40001\u001CREF\u001DAS\u001DCEB\u001CREF\u001DCR\u001DCEB0051F\u001CREF\u001DFU\u001DJ0\u001CREF\u001DIK\u001D1\u001CREF\u001DRE\u001D1112\u001CREF\u001DTN\u001DW68MX400555934\u001CIT1\u001D2\u001D1\u001DUL\u001D0.02\u001DST\u001CREF\u001D88\u001DW68MX40001\u001CREF\u001DAS\u001DCEB\u001CREF\u001DCR\u001DCEB0050G\u001CREF\u001DFU\u001DJ0\u001CREF\u001DIK\u001D1\u001CREF\u001DRE\u001D1110\u001CREF\u001DTN\u001DW68MX400555942\u001CIT1\u001D3\u001D1\u001DUL\u001D-0.08\u001DST\u001CREF\u001D88\u001DW68MX40001\u001CREF\u001DAS\u001DCAR\u001CREF\u001DCR\u001DCAR008MS\u001CREF\u001DFU\u001DJ0\u001CREF\u001DIK\u001D1\u001CREF\u001DRE\u001D1095\u001CREF\u001DTN\u001DW68MX400555960\u001CTDS\u001D000\u001CCTT\u001D3\u001C"));
    }

    public static Record235 parseRecord235ForTdsValue(String rec235) {
        Record235 record235 = new Record235();
        double totalAmount = Double.parseDouble(rec235.substring(3, 3 + 14).trim());
        String tAmountString = String.valueOf(totalAmount).replace(".", "");

        if (tAmountString.length() < 3) {
            tAmountString = StringUtils.leftPad(tAmountString, 3,  "0");
        }

        record235.totalAmount = tAmountString;

        return record235;
    }
}
