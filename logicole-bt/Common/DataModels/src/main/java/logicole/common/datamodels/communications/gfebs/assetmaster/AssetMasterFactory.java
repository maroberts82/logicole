package logicole.common.datamodels.communications.gfebs.assetmaster;

import javax.xml.bind.annotation.XmlRegistry;

@XmlRegistry
public class AssetMasterFactory {

    public AssetMasterDocument createAssetMasterDocumentType() {
        return new AssetMasterDocument();
    }

    public AssetMasterDetailType createAssetMasterDetailType() {
        return new AssetMasterDetailType();
    }

    public AssetMasterHeaderType createAssetMasterHeaderType() {
        return new AssetMasterHeaderType();
    }
}
