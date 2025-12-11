package logicole.common.datamodels.communications.gfebs.purchaseorder;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlType;
import java.util.List;

/*
 *                                     2091 - Purchase Order
 * To use this class with com.fasterxml.jackson... you must create the XmlMapper object and
 * register a new JaxbAnnotationModule with the mapper object.
 *
 * There is convenience method getXmlMapper(boolean useSerializationIndentOutputFeature) in XmlDocumentUtil
 * that registers the JaxbAnnotationModule. When working with this class call the XmlDocumentUtil.getXmlMapper(...)
 * method to create a XmlMapper instance.
 *
 */

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "PurchaseOrderDocument", propOrder = {
        "purchaseOrderHeader",
        "purchaseOrderDetail"
})
public class PurchaseOrderDocument {

    @XmlElement(name = "PurchaseOrderHeader", required = true)
    public PurchaseOrderHeaderType purchaseOrderHeader;
    @XmlElement(name = "PurchaseOrderDetail", required = true)
    public List<PurchaseOrderDetailType> purchaseOrderDetail;
}