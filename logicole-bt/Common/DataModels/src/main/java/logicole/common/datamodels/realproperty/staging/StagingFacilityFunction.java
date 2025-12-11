package logicole.common.datamodels.realproperty.staging;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;

@JsonIgnoreProperties(ignoreUnknown = true)
public class StagingFacilityFunction extends PersistedEntity {
    public String siteDodaac;
    public String installationName;
    public String rpsuid;
    public String siteName;
    public String dmlssFacilitySerial;
    public String facilityNumber;
    public String facilityName;
    public String facilityRpuid;
    public String functionalCategoryCode;
    public String functionalCategoryCodeName;
    public String functionalCatCodeServiceAgency;
    public String functionalGrossAreaValue;
    public String functionalGrossAreaUom;
    public String primaryLocation;
}
