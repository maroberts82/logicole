package logicole.common.datamodels.communications.equipmentexport;

import logicole.common.datamodels.MonetaryValue;

import javax.xml.bind.annotation.*;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "MaintCostRecordType", propOrder = {
        "meid",
        "mcFiscalYearTm",
        "mcDownTime",
        "mcUnschdWOQty",
        "mcoPartCostAmt",
        "mcouTimeQty",
        "mcouLabCstAmt",
        "mcosTimeQty",
        "mcosLabCstAmt",
        "mccPartCostAmt",
        "mccuTimeQty",
        "mccuLabCstAmt",
        "mccsTimeQty",
        "mccsLabCstAmt"
})
public class MaintCostRecordType {

    @XmlElement(name = "MEID", required = true)
    public Long meid;
    @XmlElement(name = "MCFiscalYearTm", required = true)
    @XmlSchemaType(name = "dateTime")
    public String mcFiscalYearTm;
    @XmlElement(name = "MCDownTime")
    public Float mcDownTime;
    @XmlElement(name = "MCUnschdWOQty")
    public Float mcUnschdWOQty;
    @XmlElement(name = "MCOPartCostAmt")
    public MonetaryValue mcoPartCostAmt;
    @XmlElement(name = "MCOUTimeQty")
    public Float mcouTimeQty;
    @XmlElement(name = "MCOULabCstAmt")
    public MonetaryValue mcouLabCstAmt;
    @XmlElement(name = "MCOSTimeQty")
    public Float mcosTimeQty;
    @XmlElement(name = "MCOSLabCstAmt")
    public MonetaryValue mcosLabCstAmt;
    @XmlElement(name = "MCCPartCostAmt")
    public MonetaryValue mccPartCostAmt;
    @XmlElement(name = "MCCUTimeQty")
    public Float mccuTimeQty;
    @XmlElement(name = "MCCULabCstAmt")
    public MonetaryValue mccuLabCstAmt;
    @XmlElement(name = "MCCSTimeQty")
    public Float mccsTimeQty;
    @XmlElement(name = "MCCSLabCstAmt")
    public MonetaryValue mccsLabCstAmt;
}
