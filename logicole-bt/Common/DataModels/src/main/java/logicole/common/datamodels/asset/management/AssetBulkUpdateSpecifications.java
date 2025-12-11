package logicole.common.datamodels.asset.management;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class AssetBulkUpdateSpecifications {
    public String updateAction;
    public Specification specification = new Specification();
}
