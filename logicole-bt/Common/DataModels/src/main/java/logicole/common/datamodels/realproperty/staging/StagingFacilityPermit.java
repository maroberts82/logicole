package logicole.common.datamodels.realproperty.staging;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;

@JsonIgnoreProperties(ignoreUnknown = true)
public class StagingFacilityPermit extends PersistedEntity {
    public String siteDodaac;
    public String installationName;
    public String rpsuid;
    public String siteName;
    public String dmlssFacilitySerial;
    public String facilityNumber;
    public String facilityName;
    public String facilityRpuid;
    public String permitNumber;
    public String permitOrgName;
    public String permitOrgDivision;
    public String expirationDate;
    public String issueDate;
    public String permitTypeName;
    public String purpose;
    public String regulatoryRequirement;
}
