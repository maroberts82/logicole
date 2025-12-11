package logicole.common.datamodels.asset.management;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.space.SpaceRef;

@JsonIgnoreProperties(ignoreUnknown = true)
public class AssetBulkUpdateSpace {
    public String updateAction;
    public SpaceRef spaceRef;
}
