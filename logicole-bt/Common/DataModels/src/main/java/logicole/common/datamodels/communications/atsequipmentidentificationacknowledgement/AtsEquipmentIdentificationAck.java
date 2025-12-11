package logicole.common.datamodels.communications.atsequipmentidentificationacknowledgement;

import javax.xml.bind.annotation.*;
import java.util.List;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "", propOrder = {
        "equipIdentificationAck"
})
@XmlRootElement(name = "ATSEquipmentIdentificationAck")
public class AtsEquipmentIdentificationAck {

    @XmlElement(name = "EquipIdentificationAck", required = true)
    public List<AtsEquipmentIdentificationAck.EquipIdentificationAck> equipIdentificationAck;

    @XmlAccessorType(XmlAccessType.FIELD)
    @XmlType(name = "", propOrder = {
            "dmlssMedicalEquipId",
            "dmlssEquipControlNum",
            "rfidTagNum",
            "acknowledgementStatusCode",
            "acknowledgementDateTime"
    })
    public static class EquipIdentificationAck {

        @XmlElement(name = "DMLSSMedicalEquipId", required = true)
        public String dmlssMedicalEquipId;
        @XmlElement(name = "DMLSSEquipControlNum", required = true)
        public String dmlssEquipControlNum;
        @XmlElement(name = "RFIDTagNum", required = true)
        public String rfidTagNum;
        @XmlElement(name = "AcknowledgementStatusCode", required = true, defaultValue = "A")
        public String acknowledgementStatusCode;
        @XmlElement(name = "AcknowledgementDateTime", required = true)
        @XmlSchemaType(name = "dateTime")
        public String acknowledgementDateTime;
    }
}