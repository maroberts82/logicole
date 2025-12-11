package logicole.common.datamodels.space.cobie.export;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class AssetCOBieExportNomenclature {
    public String facilitySystemCode;
    public String facilitySystemDescription;
    public String facilitySubsystemCode;
    public String facilitySubsystemDescription;
    public String assemblyCategoryCode;
    public String assemblyCategoryDescription;
    public String nomenclatureCode;
    public String nomenclatureText;
}
