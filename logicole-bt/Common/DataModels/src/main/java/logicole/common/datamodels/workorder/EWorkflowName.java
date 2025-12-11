package logicole.common.datamodels.workorder;

public enum EWorkflowName {
    STANDARD_WORK_ORDER("StandardWorkOrder"),
    STANDARD_SERVICE_REQUEST("StandardServiceRequest"),
    STANDARD_MEDICAL_EQUIPMENT_WORK_ORDER("StandardMedicalEquipmentWorkOrder");

    public final String displayText;

    EWorkflowName(String displayText) {
        this.displayText = displayText;
    }
}
