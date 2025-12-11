package logicole.common.datamodels.communications.gfebs.purchaseorder;

import javax.xml.bind.annotation.XmlRegistry;

@XmlRegistry
public class PurchaseOrderFactory {

    public PurchaseOrderDocument createPurchaseOrderDocumentType() {
        return new PurchaseOrderDocument();
    }

    public PurchaseOrderHeaderType createPurchaseOrderHeaderType() {
        return new PurchaseOrderHeaderType();
    }

    public PurchaseOrderDetailType createPurchaseOrderDetailType() {
        return new PurchaseOrderDetailType();
    }
}