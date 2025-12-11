package logicole.common.datamodels.asset.lookup;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;

@JsonIgnoreProperties(ignoreUnknown = true)
public class MilitaryStandard1691Summary extends PersistedEntity {
    public String jsn;
    public String description;
    public String nomenclature;
}
