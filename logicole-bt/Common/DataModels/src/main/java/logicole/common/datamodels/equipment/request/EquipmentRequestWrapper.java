package logicole.common.datamodels.equipment.request;

import logicole.common.datamodels.notification.EmailMessage;

import java.util.ArrayList;
import java.util.List;

public class EquipmentRequestWrapper {
    public EquipmentRequest equipmentRequest;
    public List<EmailMessage> messages = new ArrayList<>();
}
