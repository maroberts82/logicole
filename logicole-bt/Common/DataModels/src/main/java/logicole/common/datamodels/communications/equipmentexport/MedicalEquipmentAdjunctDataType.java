package logicole.common.datamodels.communications.equipmentexport;

import javax.xml.bind.annotation.*;
import java.util.List;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "MedicalEquipmentAdjunctDataType", propOrder = {
        "meNotes",
        "maintCost",
        "maintData",
        "workOrderList"
})
public class MedicalEquipmentAdjunctDataType {

    @XmlElement(name = "MENotes", required = true)
    public MedicalEquipmentAdjunctDataType.MENotes meNotes;
    @XmlElement(name = "MaintCost", required = true)
    public MedicalEquipmentAdjunctDataType.MaintCost maintCost;
    @XmlElement(name = "MaintData", required = true)
    public MedicalEquipmentAdjunctDataType.MaintData maintData;
    @XmlElement(name = "WorkOrderList", required = true)
    public MedicalEquipmentAdjunctDataType.WorkOrderList workOrderList;


    @XmlAccessorType(XmlAccessType.FIELD)
    @XmlType(name = "", propOrder = {
            "row"
    })
    public static class MENotes {

        @XmlElement(name = "ROW")
        public List<MENotesRecordType> row;
        @XmlAttribute(name = "count")
        @XmlSchemaType(name = "nonNegativeInteger")
        public Integer count;
    }


    @XmlAccessorType(XmlAccessType.FIELD)
    @XmlType(name = "", propOrder = {
            "row"
    })
    public static class MaintCost {

        @XmlElement(name = "ROW")
        public List<MaintCostRecordType> row;
        @XmlAttribute(name = "count")
        @XmlSchemaType(name = "nonNegativeInteger")
        public Integer count;
    }


    @XmlAccessorType(XmlAccessType.FIELD)
    @XmlType(name = "", propOrder = {
            "row"
    })
    public static class MaintData {

        @XmlElement(name = "ROW")
        public List<MaintDataRecordType> row;
        @XmlAttribute(name = "count")
        @XmlSchemaType(name = "nonNegativeInteger")
        public Integer count;
    }


    @XmlAccessorType(XmlAccessType.FIELD)
    @XmlType(name = "", propOrder = {
            "workOrder"
    })
    public static class WorkOrderList {

        @XmlElement(name = "WorkOrder")
        public List<WorkOrderRecordType> workOrder;
        @XmlAttribute(name = "count")
        @XmlSchemaType(name = "nonNegativeInteger")
        public Integer count;
    }
}
