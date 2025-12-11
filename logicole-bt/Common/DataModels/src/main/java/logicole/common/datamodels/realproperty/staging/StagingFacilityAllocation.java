package logicole.common.datamodels.realproperty.staging;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;

@JsonIgnoreProperties(ignoreUnknown = true)
public class StagingFacilityAllocation extends PersistedEntity {
    public String siteDodaac;
    public String installationName;
    public String rpsuid;
    public String siteName;
    public String dmlssFacilitySerial;
    public String facilityNumber;
    public String facilityName;
    public String facilityRpuid;
    public String userOrganizationRefCode;
    public String sustainmentFundRefCode;
    public String sustainmentFundRefName;
    public String sustainmentOrgRefCode;
    public String operationalFundRefCode;
    public String operationalFundRefName;
    public String operationalOrgRefCode;
    public String categoryCode;
    public String categoryCodeName;
    public String categoryCodeServiceAgency;
    public String sizeQty;
    public String sizeQtyUom;
    public String sharedUseType;
    public String reimbAgrmntSupportRefCode;
    public String dmlssAllocSerial;
}
