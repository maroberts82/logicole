package logicole.common.datamodels.realproperty;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;

@JsonIgnoreProperties(ignoreUnknown = true)
public class RpirAsset extends PersistedEntity {
    public String realPropertySiteUniqueIdentifier;
    public String rpaName;
    public String rpaTypeCode;
    public String realPropertyUniqueIdentifier;
    public String rpaInterestTypeCode;
    public String rpaPlacedInServiceDate;
    public String rpaCommandClaimantCode;
    public String siteOperationalStatusCode;
    public String rpaUtilizationRate;
    public String rpaAnnualOperatingCostAmount;
    public String rpaMissionDependencyCode;
    public String rpaHistoricStatusDate;
    public String rpaHistoricStatusCode;
    public String rpaPredominantCurrentUseCatCode;
    public String rpaPredominantCurrentUseFacCode;
    public String rpaTotalUnitOfMeasureQuantity;
    public String rpaTotalUnitOfMeasureCode;
    public String SiteReportingComponentCode;
    public String rpaCurrentUseFunctionalCapabilityCode;
    public String rpaDescriptionText;
    public String rpaFinancialReportingOrganizationCode;
    public String rpaNeighborhoodName;
    public String rpaPredominantDesignUseCatCode;
    public String rpaPredominantDesignUseFacCode;
    public String rpaSalvageValueReasonCode;
    public String costSharingPartner;
    public String targetAssetOwner;
    public String disposalCompletionDate;
    public String facilityNumber;
    public String landAcquisitionTractIdentifier;
    public String departmentRegularCode;
    public String subAccountCode;
    public String addressTypeCode;
    public String addresseeTitleName;
    public String addressStreetName;
    public String addressStreetNumber;
    public String addressStreetTypeCode;
    public String addressStreetPostdirectionCode;
    public String addressUnitNumber;
    public String countryCode;
    public String stateOrCountryPrimarySubdivisionCode;
    public String countyCode;
    public String cityCode;
    public String locationDirectionsText;
    public String postalCode;   //  45
}
