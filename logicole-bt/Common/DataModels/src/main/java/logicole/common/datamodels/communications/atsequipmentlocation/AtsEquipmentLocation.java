package logicole.common.datamodels.communications.atsequipmentlocation;

import javax.xml.bind.annotation.*;
import java.util.List;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "", propOrder = {
        "equipLocation"
})
@XmlRootElement(name = "ATSEquipmentLocation")

public class AtsEquipmentLocation {

    @XmlElement(name = "EquipLocation", required = true)
    public List<AtsEquipmentLocation.EquipLocation> equipLocation;


    @XmlAccessorType(XmlAccessType.FIELD)
    @XmlType(name = "", propOrder = {
            "dmlssMedicalEquipId",
            "dmlssEquipControlNum",
            "rfidTagNum",
            "assetLocationText",
            "locationDateTime",
            "atsStatusText",
            "atsScannedByText"
    })
    public static class EquipLocation {

        @XmlElement(name = "DMLSSMedicalEquipId")
        public String dmlssMedicalEquipId;
        @XmlElement(name = "DMLSSEquipControlNum")
        public String dmlssEquipControlNum;
        @XmlElement(name = "RFIDTagNum", required = true)
        public String rfidTagNum;
        @XmlElement(name = "AssetLocationText", required = true)
        public Object assetLocationText;
        @XmlElement(name = "LocationDateTime", required = true)
        @XmlSchemaType(name = "dateTime")
        public String locationDateTime;
        @XmlElement(name = "ATSStatusText")
        public String atsStatusText;
        @XmlElement(name = "ATSScannedByText")
        public String atsScannedByText;
    }
}
