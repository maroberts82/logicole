package logicole.common.datamodels.communications.gfebs.wbsfundingsource;

import javax.xml.bind.annotation.*;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "", propOrder = {
        "sourceSystemID",
        "systemDateTime",
        "responsibleCostCenter",
        "recordCount"
})
public class ResponsibleCostCenterHeader {

    @XmlElement(name = "SourceSystemID", required = true)
    public String sourceSystemID;
    @XmlElement(name = "SystemDateTime", namespace = "", required = true)
    @XmlSchemaType(name = "dateTime")
    public String systemDateTime;
    @XmlElement(name = "ResponsibleCostCenter", required = true)
    public String responsibleCostCenter;
    @XmlElement(name = "RecordCount", required = true)
    public String recordCount;
}