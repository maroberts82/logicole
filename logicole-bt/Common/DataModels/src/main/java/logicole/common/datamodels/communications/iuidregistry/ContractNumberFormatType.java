package logicole.common.datamodels.communications.iuidregistry;

import javax.xml.bind.annotation.*;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "ContractNumberFormatType", propOrder = {
        "enterpriseIdentifier",
        "year",
        "procurementInstrumentTypeCode",
        "serializedIdentifier",
        "orderNumber"
})
public class ContractNumberFormatType {

    @XmlElement(name = "EnterpriseIdentifier", required = true)
    public String enterpriseIdentifier;
    @XmlElement(name = "Year", required = true)
    public String year;
    @XmlElement(name = "ProcurementInstrumentTypeCode", required = true)
    @XmlSchemaType(name = "token")
    public ProcurementInstrumentTypeCodeType procurementInstrumentTypeCode;
    @XmlElement(name = "SerializedIdentifier", required = true)
    public String serializedIdentifier;
    @XmlElement(name = "OrderNumber")
    public String orderNumber;
}