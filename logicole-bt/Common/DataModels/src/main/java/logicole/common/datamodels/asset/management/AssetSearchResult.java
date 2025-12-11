package logicole.common.datamodels.asset.management;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.asset.classification.NomenclatureRef;
import logicole.common.datamodels.organization.OrganizationRef;

@JsonIgnoreProperties(ignoreUnknown = true)
public class AssetSearchResult {
    public String id;
    public String identifier;
    public EAssetType assetType;
    public Boolean isActive;
    public NomenclatureRef nomenclatureRef;
    public LocationInformation locationInformation;
    public OrganizationRef managedByNodeRef;
    public AssetGroupRef assetGroupRef;
    public Features features = new Features();

    public AssetSearchResult() {
    }
}