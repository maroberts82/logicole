package logicole.servers.communications.business.outbound;

import logicole.common.general.util.JSONUtil;
import logicole.common.datamodels.communications.x12.X12Document;
import logicole.servers.communications.business.X12DocumentManager;
import logicole.servers.communications.business.translation.datamodel.LowLevelOutboundTranslationResponse;
import logicole.servers.communications.business.translation.datamodel.Record100;
import logicole.servers.communications.business.translation.datamodel.Record112;
import logicole.servers.communications.business.translation.datamodel.Record200;
import logicole.servers.communications.business.translation.datamodel.Record210;
import logicole.servers.communications.business.translation.datamodel.TextMessageEdi864LineItem;
import logicole.servers.communications.business.translation.datamodel.TextMessageEdi864TranslationInfo;
import logicole.servers.communications.business.translation.managers.outbound.TextMessageEdi864Manager;
import logicole.servers.communications.business.translation.utility.EdiEnvelopeManager;
import logicole.servers.communications.business.translation.utility.EdiValidationManager;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.Spy;
import org.mockito.junit.MockitoJUnitRunner;

import java.io.IOException;

import static logicole.servers.communications.business.outbound.MaterialDueInAndReceiptBsm527ManagerTest.parseRecord112;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class TextMessageEdi864ManagerTest {

    @Mock
    private X12Document x12Document;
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
    private TextMessageEdi864Manager spy;

    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void translateEdi846Test() {
        LowLevelOutboundTranslationResponse response;
        Record100 record100 = MaterialDueInAndReceiptBsm527ManagerTest.parseRecord100("100DFSFTPE864F    FILE TRANSFER PROTOCOL (FTP)ANSI X.12 864 TXN SET                           1 DFAS    000.000.000.000                                                                                                                                          qfir                                                                                                                                 \n");
        Record112 record112 = parseRecord112("112FM6917              10        AF864               557665370           01        557665370           000005297P\n");
        Record200 headerRecord200 = this.parseRecord200("200H\n");
        Record210 headerRecord210 = this.parseRecord210("210AJ200131001FM6917000002YY  000003                                                                                                                                                                                                                              \n");
        Record200 detailRecord200 = this.parseRecord200("200D\n");
        Record210 detailRecord210_1 = this.parseRecord210("210200100001F49281058905   A  R1AA6B031L4EFNR2D         018000001000001PG00000369901      A              20028                                                                                                                          0010000220010I            \n");
        Record210 detailRecord210_2 = this.parseRecord210("2102002100016509015697067  A  R1AA6B131C0SMSR2D         000000001000001VI00000112811      A              20029AF20022000001BB20023000001AF20028000001TD20029000001                                                                      0021000220021I            \n");

        String transInfo = "";
        JSONUtil jsonUtil = new JSONUtil();

        TextMessageEdi864TranslationInfo translationInfo = new TextMessageEdi864TranslationInfo();
        TextMessageEdi864LineItem lineItemHeader = new TextMessageEdi864LineItem();
        TextMessageEdi864LineItem lineItemDetail = new TextMessageEdi864LineItem();

        translationInfo.record100 = record100;
        translationInfo.record112 = record112;
        lineItemHeader.record200 = headerRecord200;
        lineItemHeader.record210s.add(headerRecord210);
        translationInfo.lineItems.add(lineItemHeader);
        lineItemDetail.record200 = detailRecord200;
        lineItemDetail.record210s.add(detailRecord210_1);
        lineItemDetail.record210s.add(detailRecord210_2);
        translationInfo.lineItems.add(lineItemDetail);

        when(x12DocumentManager.fixControlCharacters("\u001D")).thenReturn("\u001D");
        when(x12DocumentManager.fixControlCharacters("\u001F")).thenReturn("\u001F");
        when(x12DocumentManager.fixControlCharacters("\u001C")).thenReturn("\u001C");
        when(x12DocumentManager.createX12Document(anyString(), anyString(), anyString(), anyString())).thenCallRealMethod();
        when(x12DocumentManager.createEmptyDocument(anyString(), anyString(), anyString(), anyString())).thenCallRealMethod();
        when(x12DocumentManager.createSegment(anyString())).thenCallRealMethod();

        response = spy.translateEdi864TextMessage(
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

        assertTrue(response.x12Document.getCurrentDocumentBuffer().contains("BMG\u001D00\u001DMonthly DMLSS Due-In/Due-Out file to SMAS\u001CMIT\u001DH\u001CMSG\u001DAJ200131001FM6917000002YY  000003\u001CMIT\u001DD\u001CMSG\u001D200100001F49281058905   A  R1AA6B031L4EFNR2D         018000001000001PG00000369901      A              20028                                                                                                                          0010000220010I\u001CMSG\u001D2002100016509015697067  A  R1AA6B131C0SMSR2D         000000001000001VI00000112811      A              20029AF20022000001BB20023000001AF20028000001TD20029000001                                                                      0021000220021I\u001C"));
    }

    private Record200 parseRecord200(String rec200) {
        Record200 record200 = new Record200();

        record200.recordType = rec200.substring(3, 3 + 1).trim();

        return record200;
    }

    private Record210 parseRecord210(String rec210) {
        Record210 record210 = new Record210();

        record210.detailMessage = rec210.substring(3, 3 + 255).trim();

        return record210;
    }
}
