package logicole.common.datamodels.asset.management;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.asset.classification.NomenclatureRef;
import logicole.common.datamodels.realproperty.facility.FacilityRef;

import java.util.ArrayList;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class AssetBulkUpdateResult {
    public String id;
    public String identifier;
    public NomenclatureRef nomenclatureRef;
    public FacilityRef facilityRef;
    public List<String> errorMessages = new ArrayList<>();

    public AssetBulkUpdateResult() { }

    @JsonIgnore
    public AssetBulkUpdateResult(String id, String identifier, NomenclatureRef nomenclatureRef, FacilityRef facilityRef) {
        this.id = id;
        this.identifier = identifier;
        this.nomenclatureRef = nomenclatureRef;
        this.facilityRef = facilityRef;
    }
}
