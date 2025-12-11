package logicole.servers.communications.business.pricelookup;

import logicole.common.datamodels.communications.EntityGlobalLocationNumber;
import logicole.common.datamodels.general.Configuration;
import logicole.common.general.logging.ILogger;
import logicole.common.general.util.DateUtil;
import logicole.common.general.util.XmlUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.servers.communications.business.EntityGlobalLocationNumberManager;
import logicole.servers.communications.business.translation.datamodel.LowLevelInboundTranslationResponse;
import logicole.servers.communications.business.translation.datamodel.inbound.PurchaseOrderAcknowledgement;
import logicole.servers.communications.dao.ConfigurationDao;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.Spy;
import org.mockito.junit.MockitoJUnitRunner;

import java.io.IOException;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class PriceLookupTest {

    @Mock
    private ConfigurationDao configurationDao;
    @Mock
    private DateUtil dateUtil;
    @Mock
    private EntityGlobalLocationNumberManager entityGlobalLocationNumberManager;
    @Mock
    private ILogger logger;
    @Mock
    private StringUtil stringUtil;
    @Mock
    private XmlUtil xmlUtil;

    @Spy
    @InjectMocks
    private PriceLookupManager spy;

    @Before
    public void setup() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    public void buildSoapEnvelopesTest() throws IOException {
        EntityGlobalLocationNumber eGLN = new EntityGlobalLocationNumber();
        EntityGlobalLocationNumber entityGlobalLocationNumber;
        eGLN.entityIdentifier = "W36N0P";
        List<String> envelopes;
        LowLevelInboundTranslationResponse response = new LowLevelInboundTranslationResponse();
        PurchaseOrderAcknowledgement result = new PurchaseOrderAcknowledgement();
        String stringXml = "<request><d4p1:OrderItem><d4p1:ACTIVE_ITEM_PRICE_DT>08/09/2021 07:26:16 AM</d4p1:ACTIVE_ITEM_PRICE_DT><d4p1:CALLING_APPLICATION_NM>DMLSS</d4p1:CALLING_APPLICATION_NM><d4p1:CLIN>1</d4p1:CLIN><d4p1:CONTRACT_NUM>SPE2DX15D1106</d4p1:CONTRACT_NUM><d4p1:CUST_DODAAC>W36N0P</d4p1:CUST_DODAAC><d4p1:DELIVERY_ORDER_NUM>SPE2DX21FP6NB</d4p1:DELIVERY_ORDER_NUM><d4p1:ITEM_PRICE_AMT>1063.51</d4p1:ITEM_PRICE_AMT><d4p1:ORDERING_CUST_ID>YMEPHB</d4p1:ORDERING_CUST_ID><d4p1:ORDERING_CUST_QUALIFIER>10</d4p1:ORDERING_CUST_QUALIFIER><d4p1:ORDER_ID>W36XTM11814394</d4p1:ORDER_ID><d4p1:PACK_CD>EA</d4p1:PACK_CD><d4p1:PRICING_AGREEMENT_NUM>36F79721D0141B</d4p1:PRICING_AGREEMENT_NUM><d4p1:PRODUCT_NUM>55292020111</d4p1:PRODUCT_NUM><d4p1:PRODUCT_NUMBER_TYPE_CD>N4</d4p1:PRODUCT_NUMBER_TYPE_CD><d4p1:PV_CREDIT_IND>N</d4p1:PV_CREDIT_IND></d4p1:OrderItem></request>";

        Configuration configCallingAppName = new Configuration();
        configCallingAppName.property = "plws.callingApplicationName";
        configCallingAppName.value = "LOGICOLE";

        Configuration configOrderingCustomerQualifier = new Configuration();
        configOrderingCustomerQualifier.property = "plws.orderingCustomerQualifier";
        configOrderingCustomerQualifier.value = "10";

        Configuration configMaximumItems = new Configuration();
        configMaximumItems.property = "plws.maximumItems";
        configMaximumItems.value = "80";

        result.quantity = "2";
        result.contractLineItemNumber = "1";
        result.contractNumber = "SPE2DX15D1106";
        result.receiverGLN = "075564906";
        result.callNumber = "SPE2DX21FP6NB";
        result.unitOfPurchasePrice = "1063.51";
        result.customerReferenceNumber = "YMEPHB";
        result.documentNumber = "W36XTM11814394";
        result.getAcknowledgmentUnitOfMeasure = "EA";
        result.dapaNumber = "36F79721D0141B";
        result.itemIdVendorNumber = "55292020111";
        result.typeItemIdOriginalValue = "N4";

        response.translationResults.add(result);

        when(dateUtil.getCurrentUTCDate()).thenCallRealMethod();
        when(xmlUtil.serialize(any(), anyBoolean())).thenReturn(stringXml);
        when(entityGlobalLocationNumberManager.getEntityGlobalLocationNumberByGln(result.receiverGLN)).thenReturn(eGLN);
        when(configurationDao.getPlwsCallingApplicationName()).thenReturn(configCallingAppName);
        when(configurationDao.getPlwsOrderingCustomerQualifier()).thenReturn(configOrderingCustomerQualifier);
        when(configurationDao.getPlwsMaximumItems()).thenReturn(configMaximumItems);

        envelopes = spy.buildSoapEnvelopes(response);

        assertEquals(1, envelopes.size());
    }
}
