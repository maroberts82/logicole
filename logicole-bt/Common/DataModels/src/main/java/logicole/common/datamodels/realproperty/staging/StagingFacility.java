package logicole.common.datamodels.realproperty.staging;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.organization.OrganizationRef;

@JsonIgnoreProperties(ignoreUnknown = true)
public class StagingFacility extends PersistedEntity {
    public String siteDodaac;
    public String installationName;
    public String rpsuid;
    public String siteName;
    public String dmlssFacilitySerial;
    public String facilityNumber;
    public String facilityName;
    public String facilityRpuid;

    public String addressStateAbbr;
    public String addressStateName;

    public String alternatePocOrgName;
    public String alternatePocDivision;
    public String alternatePocFirstName;
    public String alternatePocLastName;

    public String locationText;
    public String assignedAcres;
    public String addressCity;
    public String conditionCodeRefName;
    public String addressCountry;

    public String measurementPrimaryAreaValue;
    public String maintZone;
    public String originalCost;

    public String constructionTypeRefType;
    public String propertyRecord;
    public String recordTypeRefCode;

    public String statementConditionReqDate;
    public String statementConditionReq;

    public String addressStreetNumber;
    public String addressStreetName;
    public String facilityTypeRefName;
    public String addressPostalCode;

    public String primaryOrgName;
    public String primaryOrgDivision;
    public String primaryPocFirstName;
    public String primaryPocLastName;
    public String recordInActiveInd;

    public String categoryCode;
    public String categoryCodeName;
    public String categoryCodeServiceAgency;
    public String equivalencyReqIndicator;
    public String equivalencyDate;
    public String jcahoInd;
    public String localUseText;
    public String createUser;
    public String createDate;
    public String updateUser;
    public String updateDate;

    public String primaryAreaValue;
    public String measurementSecondAreaValue;
    public String measurementThirdAreaValue;

    public String rpaTypeRefCode;
    public String rpaInterestTypeRefCode;
    public String rpaCommandClaimantRefCode;
    public String rpaOperationStatusRefCode;
    public String rpaUtilization;
    public String annualOperatingCost;
    public String missionDependencyCode;
    public String rpaCurrentUseFunctionRefCode;
    public String rpaDescription;

    public String financialReportingOrgRefCode;

    public String rpaNeighborhoodName;
    public String rpaDesignCategoryCode;
    public String rpaDesignCategoryName;
    public String rpaDesignCategoryServiceBranch;

    public String rpaSustainabilityRefCode;
    public String facilityQrate;

    public String estimateUsefulQty;

    public String replacementFundingOrgRefCode;
    public String replacementFundRefCode;
    public String replacementFundRefName;

    public String modernizationOrgRefCode;
    public String modernizationFundRefCode;
    public String modernizationFundRefName;

    public String rpaConstructionMaterialRefCode;
    public String adaComplianceRefCode;
    public String floorsAboveGround;
    public String floorsBelowGround;

    public String totalCapitalImproveAmount;
    public String cipPhaseIndicator;
    public String handicappedAccessible;
    public String yearBuilt;

    public String plantReplacementValue;
    public String siteReportingComponentRefCode;

    public String acquisitionFundingOrgRefCode;
    public String acquisitionFundRefCode;
    public String acquisitionFundRefName;

    public String rpaHistoricStatusRefCode;

    public String validationUserName;
    public String validationUserId;
    public String validationDate;
    public String builderFacilityGuid;
    public String builderComplexGuid;
    public String conditionCIIndexNumber;
    public String conditionFIIndexNumber;
    public String conditionPIIndexNumber;
    public String conditionFCIIndexNumber;
    public String conditionIndexDate;
    public String validationUserTitle;
    public String builderSyncInd;
    public String rpaPlacedInServiceDate;
    public String acquisitionDate;
    public String dmlesModifiedDate;
    
    public OrganizationRef managedByNodeRef;
}
