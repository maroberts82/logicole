package logicole.common.datamodels.communications.gfebs.purchaseorder;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlType;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "PurchaseOrderHeaderType", propOrder = {
        "suid",
        "blockNumber"
})
public class PurchaseOrderHeaderType {

    @XmlElement(name = "SUID", required = true)
    public String suid;
    @XmlElement(name = "BlockNumber", required = true)
    public String blockNumber;
}
