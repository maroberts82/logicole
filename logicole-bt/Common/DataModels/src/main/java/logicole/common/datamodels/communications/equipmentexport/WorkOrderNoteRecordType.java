package logicole.common.datamodels.communications.equipmentexport;

import javax.xml.bind.annotation.*;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "WorkOrderNoteRecordType", propOrder = {
        "workOrderID",
        "workOrderNoteID",
        "workOrderNoteTx"
})
public class WorkOrderNoteRecordType {

    @XmlElement(name = "WorkOrderID", required = true)
    public Long workOrderID;
    @XmlElement(name = "WorkOrderNoteID")
    @XmlSchemaType(name = "unsignedShort")
    public Integer workOrderNoteID;
    @XmlElement(name = "WorkOrderNoteTx")
    public String workOrderNoteTx;
}
