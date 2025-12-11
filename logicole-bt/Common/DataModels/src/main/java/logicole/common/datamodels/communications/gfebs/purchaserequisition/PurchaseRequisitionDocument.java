package logicole.common.datamodels.communications.gfebs.purchaserequisition;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlType;
import java.util.List;

/*
 *                                     2090 - Purchase Requisition
 * To use this class with com.fasterxml.jackson... you must create the XmlMapper object and
 * register a new JaxbAnnotationModule with the mapper object.
 *
 * There is convenience method getXmlMapper(boolean useSerializationIndentOutputFeature) in XmlDocumentUtil
 * that registers the JaxbAnnotationModule. When working with this class call the XmlDocumentUtil.getXmlMapper(...)
 * method to create a XmlMapper instance.
 *
 */

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "PurchaseRequisitionDocument", propOrder = {
        "purchaseRequisitionHeader",
        "purchaseRequisitionDetail"
})
public class PurchaseRequisitionDocument {

    @XmlElement(name = "PurchaseRequisitionHeader", required = true)
    public PurchaseRequisitionHeaderType purchaseRequisitionHeader;
    @XmlElement(name = "PurchaseRequisitionDetail", required = true)
    public List<PurchaseRequisitionDetailType> purchaseRequisitionDetail;
}
