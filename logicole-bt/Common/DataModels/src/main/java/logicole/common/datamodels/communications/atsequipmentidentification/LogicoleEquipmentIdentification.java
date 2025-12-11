package logicole.common.datamodels.communications.atsequipmentidentification;

import logicole.common.datamodels.MonetaryValue;

import javax.xml.bind.annotation.*;
import java.util.List;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "", propOrder = {
        "equipIdentification"
})
@XmlRootElement(name = "DMLSSEquipmentIdentification")
public class LogicoleEquipmentIdentification {

    @XmlElement(name = "EquipIdentification", required = true)
    public List<LogicoleEquipmentIdentification.EquipIdentification> equipIdentification;


    @XmlAccessorType(XmlAccessType.FIELD)
    @XmlType(name = "", propOrder = {
            "dmlssMedicalEquipId",
            "dmlssEquipControlNum",
            "rfidTagNum",
            "manufacturerName",
            "manufacturerModelNum",
            "manufacturerSerialNum",
            "equipNomenclatureText",
            "deviceClassName",
            "customerName",
            "customerId",
            "mtfOrgId",
            "mtfOrgName",
            "commonModel",
            "acquisitionDate",
            "acquisitionCostAmount",
            "inspectionDueDate",
            "preventativeMaintenanceDueDate",
            "calibrationDueDate",
            "actionCode",
            "actionDateTime"
    })
    public static class EquipIdentification {

        @XmlElement(name = "DMLSSMedicalEquipId", required = true)
        @XmlSchemaType(name = "unsignedLong")
        public Float dmlssMedicalEquipId;
        @XmlElement(name = "DMLSSEquipControlNum", required = true)
        public String dmlssEquipControlNum;
        @XmlElement(name = "RFIDTagNum", required = true)
        public String rfidTagNum;
        @XmlElement(name = "ManufacturerName")
        public String manufacturerName;
        @XmlElement(name = "ManufacturerModelNum")
        public String manufacturerModelNum;
        @XmlElement(name = "ManufacturerSerialNum")
        public String manufacturerSerialNum;
        @XmlElement(name = "EquipNomenclatureText")
        public String equipNomenclatureText;
        @XmlElement(name = "DeviceClassName")
        public String deviceClassName;
        @XmlElement(name = "CustomerName")
        public String customerName;
        @XmlElement(name = "CustomerId")
        public String customerId;
        @XmlElement(name = "MTFOrgId")
        public String mtfOrgId;
        @XmlElement(name = "MTFOrgName")
        public String mtfOrgName;
        @XmlElement(name = "CommonModel")
        public String commonModel;
        @XmlElement(name = "AcquisitionDate")
        @XmlSchemaType(name = "date")
        public String acquisitionDate;
        @XmlElement(name = "AcquisitionCostAmount")
        public MonetaryValue acquisitionCostAmount;
        @XmlElement(name = "InspectionDueDate")
        @XmlSchemaType(name = "date")
        public String inspectionDueDate;
        @XmlElement(name = "PreventativeMaintenanceDueDate")
        @XmlSchemaType(name = "date")
        public String preventativeMaintenanceDueDate;
        @XmlElement(name = "CalibrationDueDate")
        @XmlSchemaType(name = "date")
        public String calibrationDueDate;
        @XmlElement(name = "ActionCode", required = true)
        public String actionCode;
        @XmlElement(name = "ActionDateTime", required = true)
        @XmlSchemaType(name = "dateTime")
        public String actionDateTime;
    }
}
