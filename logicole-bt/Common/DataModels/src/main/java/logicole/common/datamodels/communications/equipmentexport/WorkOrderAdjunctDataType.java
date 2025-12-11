package logicole.common.datamodels.communications.equipmentexport;

import javax.xml.bind.annotation.*;
import java.util.List;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "WorkOrderAdjunctDataType", propOrder = {
        "workOrderPerform",
        "workOrderNote",
        "woTransaction",
        "genericPart"
})
public class WorkOrderAdjunctDataType {
    @XmlElement(name = "WorkOrderPerform", required = true)
    public WorkOrderAdjunctDataType.WorkOrderPerform workOrderPerform;
    @XmlElement(name = "WorkOrderNote")
    public WorkOrderAdjunctDataType.WorkOrderNote workOrderNote;
    @XmlElement(name = "WOTransaction", required = true)
    public WorkOrderAdjunctDataType.WOTransaction woTransaction;
    @XmlElement(name = "GenericPart", required = true)
    public WorkOrderAdjunctDataType.GenericPart genericPart;


    @XmlAccessorType(XmlAccessType.FIELD)
    @XmlType(name = "", propOrder = {
            "row"
    })
    public static class GenericPart {

        @XmlElement(name = "ROW")
        public List<GenericPartRecordType> row;
        @XmlAttribute(name = "count")
        @XmlSchemaType(name = "nonNegativeInteger")
        public Integer count;
    }


    @XmlAccessorType(XmlAccessType.FIELD)
    @XmlType(name = "", propOrder = {
            "row"
    })
    public static class WOTransaction {

        @XmlElement(name = "ROW")
        public List<WOTransactionRecordType> row;
        @XmlAttribute(name = "count")
        @XmlSchemaType(name = "nonNegativeInteger")
        public Integer count;
    }


    @XmlAccessorType(XmlAccessType.FIELD)
    @XmlType(name = "", propOrder = {
            "row"
    })
    public static class WorkOrderNote {

        @XmlElement(name = "ROW")
        public List<WorkOrderNoteRecordType> row;
        @XmlAttribute(name = "count")
        @XmlSchemaType(name = "nonNegativeInteger")
        public Integer count;
    }


    @XmlAccessorType(XmlAccessType.FIELD)
    @XmlType(name = "", propOrder = {
            "row"
    })
    public static class WorkOrderPerform {

        @XmlElement(name = "ROW")
        public List<WorkOrderPerformRecordType> row;
        @XmlAttribute(name = "count")
        @XmlSchemaType(name = "nonNegativeInteger")
        public Integer count;
    }
}