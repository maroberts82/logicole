package logicole.common.datamodels.space.cobie.export;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.ArrayList;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class AssetCOBieExportData {
    public List<AssetCOBieExportNomenclature> nomenclatureList = new ArrayList<>();
    public List<AssetCOBieExportDetails> assetList = new ArrayList<>();
}
