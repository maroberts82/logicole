package logicole.common.datamodels.communications.atsequipmentlocation;

import javax.xml.bind.annotation.XmlRegistry;

@XmlRegistry
public class AtsEquipmentLocationFactory {

    public AtsEquipmentLocation createATSEquipmentLocation() {
        return new AtsEquipmentLocation();
    }

    public AtsEquipmentLocation.EquipLocation createATSEquipmentLocationEquipLocation() {
        return new AtsEquipmentLocation.EquipLocation();
    }
}
