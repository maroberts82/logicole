package logicole.common.datamodels.space.cobie;

import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.asset.management.CapacityUnit;
import logicole.common.datamodels.asset.management.SpecificationUnit;
import logicole.common.datamodels.space.cobie.staging.COBieEquipmentImportIds;

@JsonIgnoreProperties(ignoreUnknown = true)
public class COBieProcessDataRequest extends PersistedEntity {
    public String processDataType;
    public List<COBieEquipmentImportIds> cobieEquipmentImportIdsList = new ArrayList<>();
    public List<String> idList = new ArrayList<>();
    public List<CapacityUnit> capacityUnits = new ArrayList<>();
    public List<SpecificationUnit> specificationUnits = new ArrayList<>();

    public String processingStatus;
    public List<String> information = new ArrayList<>();
    public List<String> diagnostics = new ArrayList<>();
    public List<String> errors = new ArrayList<>();
}
