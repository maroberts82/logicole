package logicole.common.datamodels.asset.management;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.product.Capacity;

@JsonIgnoreProperties(ignoreUnknown = true)
public class AssetBulkUpdateCapacities {
    public String updateAction;
    public Capacity capacity = new Capacity();
}
