package logicole.common.datamodels.communications.gfebs.wbsfundingsource;

import javax.xml.bind.annotation.*;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "", propOrder = {
        "sourceSystemID",
        "systemDateTime",
        "recordCount"
})
public class WbsElementHeader {

    @XmlElement(name = "SourceSystemID", required = true)
    public String sourceSystemID;
    @XmlElement(name = "SystemDateTime", namespace = "", required = true)
    @XmlSchemaType(name = "dateTime")
    public String systemDateTime;
    @XmlElement(name = "RecordCount", required = true)
    public String recordCount;
}