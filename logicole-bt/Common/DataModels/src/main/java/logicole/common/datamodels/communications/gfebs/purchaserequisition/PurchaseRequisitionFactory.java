package logicole.common.datamodels.communications.gfebs.purchaserequisition;

import javax.xml.bind.JAXBElement;
import javax.xml.bind.annotation.XmlElementDecl;
import javax.xml.bind.annotation.XmlRegistry;
import javax.xml.namespace.QName;

@XmlRegistry
public class PurchaseRequisitionFactory {

    private static final QName _PurchaseRequisitionDocument_QNAME = new QName("", "PurchaseRequisitionDocument");

    public PurchaseRequisitionDocument createPurchaseRequisitionDocument() {
        return new PurchaseRequisitionDocument();
    }

    public PurchaseRequisitionDetailType createPurchaseRequisitionDetailType() {
        return new PurchaseRequisitionDetailType();
    }

    public PurchaseRequisitionHeaderType createPurchaseRequisitionHeaderType() {
        return new PurchaseRequisitionHeaderType();
    }

    @XmlElementDecl(namespace = "", name = "PurchaseRequisitionDocument")
    public JAXBElement<PurchaseRequisitionDocument> createPurchaseRequisitionDocument(PurchaseRequisitionDocument value) {
        return new JAXBElement<>(_PurchaseRequisitionDocument_QNAME, PurchaseRequisitionDocument.class, null, value);
    }
}
