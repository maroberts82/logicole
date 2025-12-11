package logicole.common.datamodels.communications.gfebs.obligation;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlType;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "", propOrder = {
        "piin",
        "spiin",
        "contractingDodaac",
        "cage",
        "duns",
        "duns4",
        "bpn",
        "federalIndicator",
        "organization",
        "systemId",
        "payOffice"
})
public class ObligationHeader {

    @XmlElement(name = "PIIN", required = true)
    public String piin;
    @XmlElement(name = "SPIIN")
    public String spiin;
    @XmlElement(name = "ContractingDodaac", required = true)
    public String contractingDodaac;
    @XmlElement(name = "CAGE")
    public String cage;
    @XmlElement(name = "DUNS")
    public String duns;
    @XmlElement(name = "DUNS4")
    public String duns4;
    @XmlElement(name = "BPN")
    public String bpn;
    @XmlElement(name = "FederalIndicator", required = true)
    public String federalIndicator;
    @XmlElement(name = "Organization", required = true)
    public String organization;
    @XmlElement(name = "SystemId", required = true)
    public String systemId;
    @XmlElement(name = "PayOffice")
    public String payOffice;
}