package logicole.common.datamodels.asset.management;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.workorder.Standards;

@JsonIgnoreProperties(ignoreUnknown = true)
public class AssetBulkUpdateStandards {
    public String updateAction;
    public Standards standards;
}
