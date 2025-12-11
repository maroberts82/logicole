package logicole.common.datamodels.workorder;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.Date;

@JsonIgnoreProperties(ignoreUnknown = true)
public class EquipmentInspection {

    public String equipmentId;
    public String equipmentInspectionStatus;
    public String comment;
    public Date statusDate;
}