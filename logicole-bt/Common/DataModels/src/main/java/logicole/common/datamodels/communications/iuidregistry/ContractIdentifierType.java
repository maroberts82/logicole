package logicole.common.datamodels.communications.iuidregistry;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlType;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "ContractIdentifierType", propOrder = {
        "procurementInstrumentNumber",
        "nonDoDNumber"
})
public class ContractIdentifierType {

    @XmlElement(name = "ProcurementInstrumentNumber")
    public ContractNumberFormatType procurementInstrumentNumber;
    @XmlElement(name = "NonDoDNumber")
    public String nonDoDNumber;
}