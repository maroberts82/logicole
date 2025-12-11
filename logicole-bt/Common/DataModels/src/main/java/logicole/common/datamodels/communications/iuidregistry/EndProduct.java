package logicole.common.datamodels.communications.iuidregistry;

import javax.xml.bind.annotation.*;
import java.util.List;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "", propOrder = {
        "contractNumber",
        "contractNumberType",
        "contractOrderNumber",
        "primeContractorIdentifier",
        "contractInfo"
})
@XmlRootElement(name = "EndProduct")
public class EndProduct {

    @XmlElement(name = "ContractNumber")
    public String contractNumber;
    @XmlElement(name = "ContractNumberType")
    @XmlSchemaType(name = "string")
    public ContractType contractNumberType;
    @XmlElement(name = "ContractOrderNumber")
    public String contractOrderNumber;
    @XmlElement(name = "PrimeContractorIdentifier")
    public String primeContractorIdentifier;
    @XmlElement(name = "ContractInfo", required = true)
    public List<ContractInfo> contractInfo;
}