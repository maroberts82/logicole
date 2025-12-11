package logicole.common.datamodels.communications.xmlorderrequest;

import javax.enterprise.context.ApplicationScoped;
import javax.xml.bind.annotation.XmlRegistry;
import java.util.ArrayList;

@ApplicationScoped
@XmlRegistry
public class OrderRequestFactory {

    public OrderRequest createOrderRequestStructure() {
        OrderRequest orderRequest = createOrderRequest();
        orderRequest.daascRoute = createDaascRoute();
        orderRequest.payload = createPayload();
        orderRequest.payload.xmlInterfaceDocument = createXmlInterfaceDocument();
        orderRequest.payload.xmlInterfaceDocument.documentHeader = createDocumentHeader();
        orderRequest.payload.xmlInterfaceDocument.documentHeader.contentVersion = createContentVersion();
        orderRequest.payload.xmlInterfaceDocument.documentContent = createDocumentContent();
        orderRequest.payload.xmlInterfaceDocument.documentContent.milstripRecords = createMilstripRecords();
        orderRequest.payload.xmlInterfaceDocument.documentContent.milstripRecords.milstripRecord = new ArrayList<>();

        return orderRequest;
    }

    public OrderRequest createOrderRequest() {
        return new OrderRequest();
    }

    public OrderRequest.DaascRoute createDaascRoute() {
        return new OrderRequest.DaascRoute();
    }

    public OrderRequest.Payload createPayload() {
        return new OrderRequest.Payload();
    }

    public OrderRequest.Payload.XmlInterfaceDocument createXmlInterfaceDocument() {
        return new OrderRequest.Payload.XmlInterfaceDocument();
    }

    public OrderRequest.Payload.XmlInterfaceDocument.DocumentHeader createDocumentHeader() {
        return new OrderRequest.Payload.XmlInterfaceDocument.DocumentHeader();
    }

    public OrderRequest.Payload.XmlInterfaceDocument.DocumentHeader.ContentVersion createContentVersion() {
        return new OrderRequest.Payload.XmlInterfaceDocument.DocumentHeader.ContentVersion();
    }

    public OrderRequest.Payload.XmlInterfaceDocument.DocumentContent createDocumentContent() {
        return new OrderRequest.Payload.XmlInterfaceDocument.DocumentContent();
    }

    public OrderRequest.Payload.XmlInterfaceDocument.DocumentContent.MilstripRecords createMilstripRecords() {
        return new OrderRequest.Payload.XmlInterfaceDocument.DocumentContent.MilstripRecords();
    }

    public OrderRequest.Payload.XmlInterfaceDocument.DocumentContent.MilstripRecords.MilstripRecord createMilstripRecord() {
        return new OrderRequest.Payload.XmlInterfaceDocument.DocumentContent.MilstripRecords.MilstripRecord();
    }
}
