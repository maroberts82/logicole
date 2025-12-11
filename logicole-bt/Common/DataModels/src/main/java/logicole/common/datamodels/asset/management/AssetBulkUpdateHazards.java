package logicole.common.datamodels.asset.management;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class AssetBulkUpdateHazards {
    public String updateAction;
    public EEnvironmentalHazard hazard;
}
