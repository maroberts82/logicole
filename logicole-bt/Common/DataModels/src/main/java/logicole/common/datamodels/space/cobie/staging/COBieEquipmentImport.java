package logicole.common.datamodels.space.cobie.staging;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class COBieEquipmentImport {
    public COBieComponentImport componentImport;
    public COBieTypeImport typeImport;
}
