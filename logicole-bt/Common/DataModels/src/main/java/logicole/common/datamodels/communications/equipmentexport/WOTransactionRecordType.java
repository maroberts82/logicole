package logicole.common.datamodels.communications.equipmentexport;

import javax.xml.bind.annotation.*;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "WOTransactionRecordType", propOrder = {
        "wotid",
        "workOrderID",
        "wotStatChangeCd",
        "wotChangeDate",
        "wotUserID",
        "wotNotesText"
})
public class WOTransactionRecordType {

    @XmlElement(name = "WOTID", required = true)
    public Long wotid;
    @XmlElement(name = "WorkOrderID", required = true)
    public Long workOrderID;
    @XmlElement(name = "WOTStatChangeCd")
    public String wotStatChangeCd;
    @XmlElement(name = "WOTChangeDate", required = true)
    @XmlSchemaType(name = "dateTime")
    public String wotChangeDate;
    @XmlElement(name = "WOTUserID")
    public String wotUserID;
    @XmlElement(name = "WOTNotesText")
    public String wotNotesText;
}
