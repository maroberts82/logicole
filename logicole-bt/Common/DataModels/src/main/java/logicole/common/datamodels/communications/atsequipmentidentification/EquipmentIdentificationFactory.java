package logicole.common.datamodels.communications.atsequipmentidentification;

import javax.xml.bind.annotation.XmlRegistry;

@XmlRegistry
public class EquipmentIdentificationFactory {
    public LogicoleEquipmentIdentification createLogicoleEquipmentIdentificationDocument() {
        return new LogicoleEquipmentIdentification();
    }

    public LogicoleEquipmentIdentification.EquipIdentification createEquipIdentificationItem() {
        return new LogicoleEquipmentIdentification.EquipIdentification();
    }
}
