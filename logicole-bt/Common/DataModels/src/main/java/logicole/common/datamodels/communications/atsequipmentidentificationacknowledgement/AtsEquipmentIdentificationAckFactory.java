package logicole.common.datamodels.communications.atsequipmentidentificationacknowledgement;

import javax.xml.bind.annotation.XmlRegistry;

@XmlRegistry
public class AtsEquipmentIdentificationAckFactory {

    public AtsEquipmentIdentificationAck createAtsEquipmentIdentificationAckDocument() {
        return new AtsEquipmentIdentificationAck();
    }

    public AtsEquipmentIdentificationAck.EquipIdentificationAck createAtsEquipIdentificationAckItem() {
        return new AtsEquipmentIdentificationAck.EquipIdentificationAck();
    }
}
