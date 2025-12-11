package logicole.servers.communications.business;

import logicole.common.datamodels.communications.ImageData.ImageData;
import logicole.common.datamodels.communications.ordering.OrderLineItem;
import logicole.common.datamodels.communications.ordering.OrderObject;
import logicole.common.datamodels.communications.response.CommunicationResponse;
import logicole.common.datamodels.communications.translationrequests.PurchaseOrderSubmitRequest;
import logicole.common.datamodels.organization.Organization;
import logicole.common.general.util.JSONUtil;
import logicole.common.datamodels.communications.x12.X12Document;
import logicole.servers.communications.business.translation.datamodel.LowLevelOutboundTranslationResponse;
import logicole.servers.communications.business.translation.datamodel.PurchaseOrderTranslationInfo;
import logicole.servers.communications.business.translation.datamodel.RequisitionTranslationInfo;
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
public class SapTranslationManagerTest {
    @Mock
    private OrderObjectManager orderObjectManager;
    @Mock
    private X12TranslationManager x12TranslationManager;
    @Mock
    private JSONUtil jsonUtil;
    @Mock
    private CommunicationsAdminManager communicationsAdminManager;
    @Mock
    private ImageData imageData;
    @Mock
    private CommunicationsResponseManager communicationsResponseManager;
    @Mock
    private CommunicationsTranslationManager communicationsTranslationManager;

    @Spy
    @InjectMocks
    private SapTranslationManager spy;

    @Before
    public void setup() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    public void translateSapOrderObject850Test() {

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

        PurchaseOrderSubmitRequest request = new PurchaseOrderSubmitRequest();
        request.orderObject = orderObject;
        request.communicationResponse = new CommunicationResponse();

        request.organization = new Organization();
        request.organization.setId("5b63588ad42dfdb7dc83e433");

        ImageData imageData = new ImageData();
        imageData.setId("5b63588ad42dfdb7dc83e433");

        request.imageData = imageData;

        LowLevelOutboundTranslationResponse lowLevelOutboundTranslationResponse = new LowLevelOutboundTranslationResponse();
        lowLevelOutboundTranslationResponse.x12Document = new X12Document();
        lowLevelOutboundTranslationResponse.x12Document.setSegmentTerminator("~");
        lowLevelOutboundTranslationResponse.x12Document.setComponentElementSeparator(">");
        lowLevelOutboundTranslationResponse.x12Document.setComponentElementSeparator("^");
        PurchaseOrderTranslationInfo poti = new PurchaseOrderTranslationInfo();

        when(communicationsTranslationManager.translateCommonPurchaseOrder(request)).thenReturn(request);

        PurchaseOrderSubmitRequest result = spy.translateSapOrderObject(request);

        Assert.assertNotNull(result.imageData);
    }

    @Test
    public void translateSapOrderObject860Test() {

        OrderObject orderObject = new OrderObject();
        orderObject.dataElementSeparator = "^";
        orderObject.componentElementSeparator = ">";
        orderObject.segmentTerminator = "~";
        orderObject.docType = "860";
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

        PurchaseOrderSubmitRequest request = new PurchaseOrderSubmitRequest();
        request.orderObject = orderObject;
        request.communicationResponse = new CommunicationResponse();

        request.organization = new Organization();
        request.organization.setId("5b63588ad42dfdb7dc83e433");

        ImageData imageData = new ImageData();
        imageData.setId("5b63588ad42dfdb7dc83e433");

        request.imageData = imageData;

        LowLevelOutboundTranslationResponse lowLevelOutboundTranslationResponse = new LowLevelOutboundTranslationResponse();
        lowLevelOutboundTranslationResponse.x12Document = new X12Document();
        lowLevelOutboundTranslationResponse.x12Document.setSegmentTerminator("~");
        lowLevelOutboundTranslationResponse.x12Document.setComponentElementSeparator(">");
        lowLevelOutboundTranslationResponse.x12Document.setComponentElementSeparator("^");
        PurchaseOrderTranslationInfo poti = new PurchaseOrderTranslationInfo();

        when(communicationsTranslationManager.translateCommonPurchaseOrder(request)).thenReturn(request);

        PurchaseOrderSubmitRequest result = spy.translateSapOrderObject(request);

        Assert.assertNotNull(result.imageData);
    }

    @Test
    public void translateSapOrderObject511Test() {

        OrderObject orderObject = new OrderObject();
        orderObject.dataElementSeparator = "^";
        orderObject.componentElementSeparator = ">";
        orderObject.segmentTerminator = "~";
        orderObject.docType = "511";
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

        PurchaseOrderSubmitRequest request = new PurchaseOrderSubmitRequest();
        request.orderObject = orderObject;
        request.communicationResponse = new CommunicationResponse();

        request.organization = new Organization();
        request.organization.setId("5b63588ad42dfdb7dc83e433");

        ImageData imageData = new ImageData();
        imageData.setId("5b63588ad42dfdb7dc83e433");

        request.imageData = imageData;

        LowLevelOutboundTranslationResponse lowLevelOutboundTranslationResponse = new LowLevelOutboundTranslationResponse();
        lowLevelOutboundTranslationResponse.x12Document = new X12Document();
        lowLevelOutboundTranslationResponse.x12Document.setSegmentTerminator("~");
        lowLevelOutboundTranslationResponse.x12Document.setComponentElementSeparator(">");
        lowLevelOutboundTranslationResponse.x12Document.setComponentElementSeparator("^");
        RequisitionTranslationInfo rti = new RequisitionTranslationInfo();

        when(communicationsTranslationManager.translateCommonPurchaseOrder(request)).thenReturn(request);

        PurchaseOrderSubmitRequest result = spy.translateSapOrderObject(request);

        Assert.assertNotNull(result.imageData);
    }
}
