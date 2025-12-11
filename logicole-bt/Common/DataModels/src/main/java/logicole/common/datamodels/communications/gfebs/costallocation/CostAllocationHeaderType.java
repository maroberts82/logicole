package logicole.common.datamodels.communications.gfebs.costallocation;

import javax.xml.bind.annotation.*;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "CostAllocationHeaderType", propOrder = {
        "suid",
        "fileDate",
        "documentCount",
        "blockNumber",
        "correctionCode"
})
public class CostAllocationHeaderType {

    @XmlElement(name = "SUID", required = true)
    public String suid;
    @XmlElement(name = "FileDate", required = true)
    @XmlSchemaType(name = "dateTime")
    public String fileDate;
    @XmlElement(name = "DocumentCount", required = true)
    @XmlSchemaType(name = "positiveInteger")
    public Integer documentCount;
    @XmlElement(name = "BlockNumber", required = true)
    public String blockNumber;
    @XmlElement(name = "CorrectionCode")
    public String correctionCode;
}