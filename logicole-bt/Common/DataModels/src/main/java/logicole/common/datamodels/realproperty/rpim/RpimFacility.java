package logicole.common.datamodels.realproperty.rpim;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;

@JsonIgnoreProperties(ignoreUnknown = true)
public class RpimFacility extends PersistedEntity {
    public String realPropertySiteUniqueIdentifier;
    public String realPropertyUniqueIdentifier;
    public String facilityNumber;
    public String cipPhaseIndicator;
    public String constructionMaterialCode;
    public String constructionMaterialDescription;
    public String constructionTypeCode;
    public String constructionTypeDescription;
    public String facilityAmericansWithDisabilitiesActComplianceCode;
    public String facilityAmericansWithDisabilitiesActComplianceName;
    public String facilityBookValueAmount;
    public String facilityBuiltDate;
    public String facilityConditionIndex;
    public String facilityCurrentPeriodDepreciationAmount;
    public String facilityDepthQuantity;
    public String facilityDepthUnitOfMeasureCode;
    public String facilityDepthUnitOfMeasurementName;
    public String facilityEstimatedUsefulLifeAdjustmentQuantity;
    public String facilityEstimatedUsefulLifeQuantity;
    public String facilityHeightQuantity;
    public String facilityHeightUnitOfMeasureCode;
    public String facilityHeightUnitOfMeasureName;
    public String facilityLengthQuantity;
    public String facilityLengthUnitOfMeasureCode;
    public String facilityLengthUnitOfMeasureName;
    public String facilityModuleQuantity;
    public String facilityPlantReplacementValueAmount;
    public String facilityReplacementProgramFundCode;
    public String facilityReplacementProgramOrganizationCode;
    public String facilityReplacementProgramOrganizationName;
    public String facilityRestorationAndModernizationProgramFundCode;
    public String facilityRestorationAndModernizationProgramOrganizationCode;
    public String facilityRestorationAndModernizationProgramOrganizationName;
    public String facilitySustainabilityCode;
    public String facilitySustainabilityDescription;
    public String facilityTotalAccumulatedDepreciationAmount;
    public String facilityTotalCapitalImprovementCostAmount;
    public String facilityWidthQuantity;
    public String facilityWidthUnitOfMeasureCode;
    public String facilityWidthUnitOfMeasureName;
    public String floorAboveGroundQuantity;
    public String floorBelowGroundQuantity;
}
