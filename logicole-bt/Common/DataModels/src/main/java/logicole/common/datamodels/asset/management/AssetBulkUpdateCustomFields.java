package logicole.common.datamodels.asset.management;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.general.customfield.CustomFieldValue;

@JsonIgnoreProperties(ignoreUnknown = true)
public class AssetBulkUpdateCustomFields {
    public String updateAction;
    public CustomFieldValue customFieldValue = new CustomFieldValue();
}
