package logicole.common.datamodels.communications.iuidregistry;

import javax.xml.bind.annotation.*;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "CustodyType", propOrder = {
        "cage",
        "categoryCode",
        "contractNumber",
        "contractNumberType",
        "contractOrderNumber",
        "dodaac",
        "duns",
        "receivedDate",
        "sentDate",
        "statusCode"
})
public class CustodyType {

    @XmlElement(name = "CAGE")
    public String cage;
    @XmlElement(name = "CategoryCode")
    public String categoryCode;
    @XmlElement(name = "ContractNumber", required = true)
    public String contractNumber;
    @XmlElement(name = "ContractNumberType", required = true)
    @XmlSchemaType(name = "string")
    public ContractType contractNumberType;
    @XmlElement(name = "ContractOrderNumber")
    public String contractOrderNumber;
    @XmlElement(name = "DODAAC")
    public String dodaac;
    @XmlElement(name = "DUNS")
    public Integer duns;
    @XmlElement(name = "ReceivedDate")
    public EffectiveDateType receivedDate;
    @XmlElement(name = "SentDate")
    public EffectiveDateType sentDate;
    @XmlElement(name = "StatusCode", required = true)
    public String statusCode;
}