package logicole.common.datamodels.communications.gfebs.purchaserequisition;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlType;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "PurchaseRequisitionHeaderType", propOrder = {
        "suid",
        "blockNumber",
        "documentType"
})
public class PurchaseRequisitionHeaderType {

    @XmlElement(name = "SUID", required = true)
    public String suid;
    @XmlElement(name = "BlockNumber", required = true)
    public String blockNumber;
    @XmlElement(name = "DocumentType")
    public String documentType;
}
