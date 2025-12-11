package logicole.common.datamodels.communications.gfebs.obligation;

import logicole.common.datamodels.MonetaryValue;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlSchemaType;
import javax.xml.bind.annotation.XmlType;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "", propOrder = {
        "documentNumber",
        "lineItemNumber",
        "subLineNumber",
        "quantity",
        "unitCost",
        "acrn",
        "deliveryDate",
        "unitOfMeasure",
        "vendorPartNumber",
        "changeTypeIndicator"
})
public class ObligationDetail {

    @XmlElement(name = "DocumentNumber", required = true)
    public String documentNumber;
    @XmlElement(name = "LineItemNumber", required = true)
    public String lineItemNumber;
    @XmlElement(name = "SubLineNumber")
    public String subLineNumber;
    @XmlElement(name = "Quantity", required = true)
    public Integer quantity;
    @XmlElement(name = "UnitCost", required = true)
    public MonetaryValue unitCost;
    @XmlElement(name = "ACRN", required = true)
    public String acrn;
    @XmlElement(name = "DeliveryDate", required = true)
    @XmlSchemaType(name = "date")
    public String deliveryDate;
    @XmlElement(name = "UnitOfMeasure", required = true)
    public String unitOfMeasure;
    @XmlElement(name = "VendorPartNumber")
    public String vendorPartNumber;
    @XmlElement(name = "ChangeTypeIndicator", required = true)
    public String changeTypeIndicator;
}