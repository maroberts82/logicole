package logicole.common.datamodels.communications.gfebs.acknowledgement;

import javax.xml.bind.annotation.*;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "", propOrder = {
        "suid",
        "blockNumber",
        "documentType"
})
@XmlRootElement(name = "AcknowledgementHeader")
public class AcknowledgementHeader {

    @XmlElement(name = "SUID", required = true)
    public String suid;
    @XmlElement(name = "BlockNumber", required = true)
    public String blockNumber;
    @XmlElement(name = "DocumentType")
    public String documentType;
}
