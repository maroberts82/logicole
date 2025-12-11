package logicole.servers.communications.business;

import logicole.common.datamodels.communications.ordering.OrderLineItem;
import logicole.common.datamodels.communications.ordering.OrderObject;
import logicole.common.datamodels.communications.xmlorderrequest.OrderRequest;
import logicole.common.datamodels.communications.xmlorderrequest.OrderRequestFactory;
import logicole.servers.communications.business.X12.X12DateProcessor;
import logicole.servers.communications.business.translation.datamodel.PurchaseOrderTranslationInfo;
import logicole.servers.communications.business.translation.datamodel.RequisitionTranslationInfo;
import logicole.servers.communications.business.translation.utility.UnitOfMeasureManager;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.Spy;
import org.mockito.junit.MockitoJUnitRunner;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;

import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class OrderObjectManagerTest {
    @Mock
    private X12DateProcessor x12DateProcessor;
    @Mock
    private OrderRequestFactory orderRequestFactory;
    @Mock
    private UnitOfMeasureManager unitOfMeasureManager;

    @Spy
    @InjectMocks
    private OrderObjectManager spy;

    @Before
    public void setup() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    public void convertToPOTITest() {

        OrderObject orderObject = new OrderObject();
        orderObject.dataElementSeparator = "^";
        orderObject.componentElementSeparator = ">";
        orderObject.segmentTerminator = "~";
        orderObject.docType = "850";
        orderObject.systemId = "BBD";
        orderObject.isBsm = true;
        orderObject.isNora = false;
        orderObject.isSap = true;
        orderObject.milSvcId = "DA";
        orderObject.senderTypeId = "ZZ";
        orderObject.senderId = "TEWLSBSM";
        orderObject.partnerTypeId = "10";
        orderObject.partnerId = "SL4701";
        orderObject.controlNumber = 62373911;
        orderObject.testIndicator = "P";
        orderObject.senderAppId = "TEWLSBSM";
        orderObject.partnerAppId = "SL4701";
        orderObject.contractNumber = "SPE2DX15D6028";
        orderObject.callNumber = "SPE2DX21FNFNH";
        orderObject.customerOrgId = "WK4FV1";
        orderObject.deliveryMethodTypeCode = "JIT";
        orderObject.fundCode = "7H";
        orderObject.dfasDocumentNumber = "WK4FV1";
        orderObject.signalCode = "A";
        orderObject.supplementaryAddress = "WK4FV1";
        orderObject.orderLineItems = new ArrayList<>();

        OrderLineItem orderLineItem = new OrderLineItem();
        orderLineItem.controlLineItemNumber = 1;
        orderLineItem.dueInQuantity = 5;
        orderLineItem.unitOfPurchaseCode = "EA";
        orderLineItem.unitOfPurchasePrice = new BigDecimal(12.59);
        orderLineItem.typeItemId = "NDC";
        orderLineItem.vendorItemNumber = "00409318301";
        orderLineItem.contractTypeCode = "D01";
        orderLineItem.dapaNumber = "V797D40070";
        orderLineItem.documentNumber = "WK4FV110290038";
        orderLineItem.itemId = "F00409318301";
        orderObject.requiredDeliveryDate = new Date();

        orderObject.orderLineItems.add(orderLineItem);

        when(x12DateProcessor.getEightDigitX12DateValue(orderObject.requiredDeliveryDate)).thenReturn("20210203");
        PurchaseOrderTranslationInfo poti = spy.convertToPoti(orderObject);

        Assert.assertNotNull(poti);
        Assert.assertEquals("SPE2DX15D6028", poti.record110.contractNumber);
        Assert.assertEquals("20210203", poti.record170.requiredDeliveryDate);
        Assert.assertFalse(poti.lineItems.isEmpty());
    }

    @Test
    public void convertToRequisitionTranslationInfoTest() {

        OrderObject orderObject = new OrderObject();
        orderObject.dataElementSeparator = "^";
        orderObject.componentElementSeparator = ">";
        orderObject.segmentTerminator = "~";
        orderObject.docType = "511";
        orderObject.systemId = "BBD";
        orderObject.isBsm = false;
        orderObject.isNora = false;
        orderObject.isSap = true;
        orderObject.milSvcId = "DA";
        orderObject.senderTypeId = "ZZ";
        orderObject.senderId = "TEWLSBSM";
        orderObject.partnerTypeId = "10";
        orderObject.partnerId = "SL4701";
        orderObject.controlNumber = 62373911;
        orderObject.testIndicator = "P";
        orderObject.senderAppId = "TEWLSBSM";
        orderObject.partnerAppId = "SL4701";
        orderObject.contractNumber = "SPE2DX15D6028";
        orderObject.callNumber = "SPE2DX21FNFNH";
        orderObject.customerOrgId = "WK4FV1";
        orderObject.deliveryMethodTypeCode = "JIT";
        orderObject.fundCode = "7H";
        orderObject.dfasDocumentNumber = "WK4FV1";
        orderObject.signalCode = "A";
        orderObject.supplementaryAddress = "WK4FV1";
        orderObject.orderLineItems = new ArrayList<>();

        OrderLineItem orderLineItem = new OrderLineItem();
        orderLineItem.controlLineItemNumber = 1;
        orderLineItem.dueInQuantity = 5;
        orderLineItem.unitOfPurchaseCode = "EA";
        orderLineItem.unitOfPurchasePrice = new BigDecimal(12.59);
        orderLineItem.typeItemId = "NDC";
        orderLineItem.vendorItemNumber = "00409318301";
        orderLineItem.contractTypeCode = "D01";
        orderLineItem.dapaNumber = "V797D40070";
        orderLineItem.documentNumber = "WK4FV110290038";
        orderLineItem.itemId = "F00409318301";
        orderObject.requiredDeliveryDate = new Date();

        orderObject.orderLineItems.add(orderLineItem);

        RequisitionTranslationInfo rti = spy.convertToRequisitionTranslationInfo(orderObject);

        Assert.assertNotNull(rti);
        Assert.assertEquals("62373911", rti.record112.controlNumber);
        Assert.assertFalse(rti.lineItems.isEmpty());
    }

    @Test
    public void convertToOrderRequestTest() {

        OrderObject orderObject = new OrderObject();
        orderObject.dataElementSeparator = "^";
        orderObject.componentElementSeparator = ">";
        orderObject.segmentTerminator = "~";
        orderObject.docType = "ECAT";
        orderObject.systemId = "EXT";
        orderObject.isBsm = false;
        orderObject.isNora = false;
        orderObject.isSap = true;
        orderObject.milSvcId = "DA";
        orderObject.senderTypeId = "ZZ";
        orderObject.senderId = "TEWLSBSM";
        orderObject.partnerTypeId = "10";
        orderObject.partnerId = "SL4701";
        orderObject.controlNumber = 62373911;
        orderObject.testIndicator = "P";
        orderObject.senderAppId = "TEWLSBSM";
        orderObject.partnerAppId = "SL4701";
        orderObject.contractNumber = "SPE2DX15D6028";
        orderObject.callNumber = "SPE2DX21FNFNH";
        orderObject.customerOrgId = "WK4FV1";
        orderObject.deliveryMethodTypeCode = "JIT";
        orderObject.fundCode = "7H";
        orderObject.dfasDocumentNumber = "WK4FV1";
        orderObject.signalCode = "A";
        orderObject.supplementaryAddress = "WK4FV1";
        orderObject.sourceOfSupplyCode = "SOS";
        orderObject.orderLineItems = new ArrayList<>();

        OrderLineItem orderLineItem = new OrderLineItem();
        orderLineItem.controlLineItemNumber = 1;
        orderLineItem.dueInQuantity = 5;
        orderLineItem.unitOfPurchaseCode = "EA";
        orderLineItem.unitOfPurchasePrice = new BigDecimal(12.59);
        orderLineItem.typeItemId = "NDC";
        orderLineItem.vendorItemNumber = "00409318301";
        orderLineItem.contractTypeCode = "D01";
        orderLineItem.dapaNumber = "V797D40070";
        orderLineItem.documentNumber = "WK4FV110290038";
        orderLineItem.itemId = "F00409318301";
        orderObject.requiredDeliveryDate = new Date();

        orderObject.orderLineItems.add(orderLineItem);

        OrderRequestFactory orf = new OrderRequestFactory();
        OrderRequest or = orf.createOrderRequestStructure();

        OrderRequest.Payload.XmlInterfaceDocument.DocumentContent.MilstripRecords.MilstripRecord milstripRecord =
                new OrderRequest.Payload.XmlInterfaceDocument.DocumentContent.MilstripRecords.MilstripRecord();

        when(orderRequestFactory.createOrderRequestStructure()).thenReturn(or);
        when(orderRequestFactory.createMilstripRecord()).thenReturn(milstripRecord);

        OrderRequest orderRequest = spy.convertToOrderRequest(orderObject);

        Assert.assertNotNull(orderRequest);
        Assert.assertEquals("WK4FV110290038",
                orderRequest.payload.xmlInterfaceDocument.documentContent.milstripRecords.milstripRecord.get(0).documentNum);
    }
}
