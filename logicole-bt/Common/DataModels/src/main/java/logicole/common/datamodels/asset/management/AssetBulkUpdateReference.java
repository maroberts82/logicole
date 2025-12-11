package logicole.common.datamodels.asset.management;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class AssetBulkUpdateReference {
    public String updateAction;
    public ReferenceDocument referenceDocument;
    public ReferenceDocument updatedReferenceDocument;
}
