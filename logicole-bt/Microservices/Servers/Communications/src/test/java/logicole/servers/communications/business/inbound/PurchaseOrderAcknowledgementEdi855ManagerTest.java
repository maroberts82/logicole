package logicole.servers.communications.business.inbound;

import logicole.common.general.util.JSONUtil;
import logicole.servers.communications.business.X12DocumentManager;
import logicole.servers.communications.business.translation.datamodel.LowLevelInboundTranslationResponse;
import logicole.servers.communications.business.translation.managers.inbound.PurchaseOrderAcknowledgementEdi855Manager;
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

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class PurchaseOrderAcknowledgementEdi855ManagerTest {
    @Mock
    private UnitOfMeasureManager unitOfMeasureManager;
    @Mock
    private X12DocumentManager x12DocumentManager;
    @Mock
    private EdiValidationManager ediValidationManager;

    @Spy
    @InjectMocks
    private PurchaseOrderAcknowledgementEdi855Manager spy;

    @Before
    public void setup() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    public void translatePurchaseOrderAcknowledgement() {
        LowLevelInboundTranslationResponse response = new LowLevelInboundTranslationResponse();
        String ediDocument = "ISA^00^          ^00^          ^01^007941230      ^01^040700445      ^200427^0909^U^00401^500024094^0^P^|~GS^PR^007941230^040700445^20200427^0909^20395^X^004010~ST^855^20395~BAK^00^AC^SPE2DV17D3000^20200427^SPE2DV20FC7EV^^^^20200427~N9^CR^W33BRA~N9^WF^USE~N9^FU^J0~N1^BY^^1^040700445~N1^SE^^1^007941230~N1^ST^^10^W33BRA~N1^BT^^10^W33BRA~PO1^1^2^EA^10.12^^VC^603413661056~ACK^IA^0^EA^068^20200504~N9^PL^SP020095H5020~N9^CH^13661056~N9^RQ^W33XTL01154351~PO1^2^2^EA^10.12^^VC^603413662067~ACK^IA^0^EA^068^20200504~N9^PL^SP020095H5020~N9^CH^13662067~N9^RQ^W33XTL01154352~CTT^2~SE^21^20395~GE^1^20395~IEA^1^500024094~\n";
        String responseInfo = null;
        JSONUtil jsonUtil = new JSONUtil();

        when(x12DocumentManager.fixControlCharacters(ediDocument)).thenReturn(ediDocument);
        when(x12DocumentManager.parseX12Document(ediDocument)).thenCallRealMethod();
        when(unitOfMeasureManager.getDodUnitOfMeasureByAnsiUnitOfMeasure(anyString())).thenReturn("EA");

        response = spy.translatePurchaseOrderAcknowledgement(ediDocument);

        assertTrue(response.translationErrors.isEmpty());
    }

    @Test
    public void translatePurchaseOrderAcknowledgementWithFalse() {
        LowLevelInboundTranslationResponse response = new LowLevelInboundTranslationResponse();
        String ediDocument = "ISA^00^          ^00^          ^01^007941230      ^01^040700445      ^200427^0909^U^00401^500024094^0^P^|~GS^PR^007941230^040700445^20200427^0909^20395^X^004010~ST^855^20395~BAK^00^AC^SPE2DV17D3000^20200427^SPE2DV20FC7EV^^^^20200427~N9^CR^W33BRA~N9^WF^USE~N9^FU^J0~N1^BY^^1^040700445~N1^SE^^1^007941230~N1^ST^^10^W33BRA~N1^BT^^10^W33BRA~PO1^1^2^EA^10.12^^VC^603413661056~ACK^IA^0^EA^068^20200504~N9^PL^SP020095H5020~N9^CH^13661056~N9^RQ^W33XTL01154351~PO1^2^2^EA^10.12^^VC^603413662067~ACK^IA^0^EA^068^20200504~N9^PL^SP020095H5020~N9^CH^13662067~N9^RQ^W33XTL01154352~CTT^2~SE^21^20395~GE^1^20395~IEA^1^500024094~\n";
        String responseInfo = null;
        JSONUtil jsonUtil = new JSONUtil();

        when(x12DocumentManager.fixControlCharacters(ediDocument)).thenReturn(ediDocument);
        when(x12DocumentManager.parseX12Document(ediDocument)).thenCallRealMethod();
        when(unitOfMeasureManager.getDodUnitOfMeasureByAnsiUnitOfMeasure(anyString())).thenReturn("EA");

        response = spy.translatePurchaseOrderAcknowledgement(ediDocument, false);

        assertTrue(response.translationErrors.isEmpty());
    }

    @Test
    public void translatePurchaseOrderAcknowledgementWithTrue() {
        LowLevelInboundTranslationResponse response = new LowLevelInboundTranslationResponse();
        String ediDocument = "ISA^00^          ^00^          ^01^007941230      ^01^040700445      ^200427^0909^U^00401^500024094^0^P^|~GS^PR^007941230^040700445^20200427^0909^20395^X^004010~ST^855^20395~BAK^00^AC^SPE2DV17D3000^20200427^SPE2DV20FC7EV^^^^20200427~N9^CR^W33BRA~N9^WF^USE~N9^FU^J0~N1^BY^^1^040700445~N1^SE^^1^007941230~N1^ST^^10^W33BRA~N1^BT^^10^W33BRA~PO1^1^2^EA^10.12^^VC^603413661056~ACK^IA^0^EA^068^20200504~N9^PL^SP020095H5020~N9^CH^13661056~N9^RQ^W33XTL01154351~PO1^2^2^EA^10.12^^VC^603413662067~ACK^IA^0^EA^068^20200504~N9^PL^SP020095H5020~N9^CH^13662067~N9^RQ^W33XTL01154352~CTT^2~SE^21^20395~GE^1^20395~IEA^1^500024094~\n";
        String responseInfo = null;
        JSONUtil jsonUtil = new JSONUtil();

        when(x12DocumentManager.fixControlCharacters(ediDocument)).thenReturn(ediDocument);
        when(x12DocumentManager.parseX12Document(ediDocument)).thenCallRealMethod();
        when(unitOfMeasureManager.getDodUnitOfMeasureByAnsiUnitOfMeasure(anyString())).thenReturn("EA");

        response = spy.translatePurchaseOrderAcknowledgement(ediDocument, true);

        try {
            responseInfo = jsonUtil.serialize(response);

        } catch (IOException e) {
            System.out.println(e.getCause());
        }

//        System.out.println(responseInfo);

        assertTrue(responseInfo.contains("dmlssStyleResults\":[\"855    603413661056                    EA2                                            IA   00000010.12               20200504                  SPE2DV17D3000            SPE2DV20FC7EV      1                 VCN   SP020095H5020                 \",\"855    603413662067                    EA2                                            IA   00000010.12               20200504                  SPE2DV17D3000            SPE2DV20FC7EV      2                 VCN   SP020095H5020                 \"]"));
    }
}
