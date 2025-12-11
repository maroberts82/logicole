package logicole.common.datamodels.space.cobie.staging;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class COBieEquipmentImportIds {
    public String cobieComponentImportId;
    public String cobieTypeImportId;
}
