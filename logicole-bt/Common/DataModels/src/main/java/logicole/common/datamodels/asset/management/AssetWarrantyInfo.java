package logicole.common.datamodels.asset.management;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.asset.classification.NomenclatureRef;

@JsonIgnoreProperties(ignoreUnknown = true)
public class AssetWarrantyInfo extends PersistedEntity {
    public String identifier;
    public EAssetType assetType;
    public NomenclatureRef nomenclatureRef;
    public AcquisitionInformation acquisitionInformation;
    public Boolean isActive;
}
