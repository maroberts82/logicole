package logicole.common.datamodels.communications.equipmentexport;

import javax.xml.bind.annotation.*;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "OriginatingDataType", propOrder = {
        "exportVersion",
        "emDoDAAC",
        "customerName",
        "customerID",
        "orgName",
        "orgDoDAAC",
        "orgMilSvcId",
        "sourceDoDAAC",
        "leadDocumentNumber"
})
public class OriginatingDataType {

    @XmlElement(name = "ExportVersion", required = true)
    @XmlSchemaType(name = "positiveInteger")
    public Integer exportVersion;
    @XmlElement(name = "EMDoDAAC")
    public String emDoDAAC;
    @XmlElement(name = "CustomerName")
    public String customerName;
    @XmlElement(name = "CustomerID")
    public String customerID;
    @XmlElement(name = "OrgName", required = true)
    public String orgName;
    @XmlElement(name = "OrgDoDAAC", required = true)
    public String orgDoDAAC;
    @XmlElement(name = "OrgMilSvcId", required = true)
    public String orgMilSvcId;
    @XmlElement(name = "SourceDoDAAC", required = true)
    public String sourceDoDAAC;
    @XmlElement(name = "LeadDocumentNumber")
    public String leadDocumentNumber;
}
