package logicole.common.datamodels.realproperty;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;

@JsonIgnoreProperties(ignoreUnknown = true)
public class RpirSite extends PersistedEntity {
    public String installationCode;
    public String installationName;
    public String realPropertySiteUniqueIdentifier;
    public String siteCode;
    public String siteName;
    public String siteReportingComponentCode;
    public String siteCommandClaimantCode;
    public String siteCreationDate;
    public String siteCloseDate;
    public String siteReleaseDate;
    public String siteOperationalStatusCode;
    public String sitePrimaryActivityCode;
    public String sitePrimaryIndicator;
    public String siteRuralUrbanCode;
    public String siteLatitudeCoordinate;
    public String siteLongitudeCoordinate;
    public String siteLandTotalAreaQuantity;
    public String siteLandTotalAreaUnitOfMeasureCode;
    public String congressionalDistrictCode;
    public String epaRegionCode;
    public String gsaRegionCode;
    public String metroStatisticalAreaCode;
    public String leasedSiteIndicator;
    public String addressStreetTypeCode;
    public String addressTypeCode;
    public String locationDirectionsText;
    public String addressStreetNumber;
    public String addressStreetName;
    public String addressStreetPostdirectionCode;
    public String addressUnitNumber;
    public String addresseeTitleName;
    public String cityCode;
    public String cityName;
    public String countyCode;
    public String countyName;
    public String countryCode;
    public String countryName;
    public String postalCode;
    public String stateOrCountryPrimarySubdivisionCode;
    public String stateName;
    public String federalOrStateCode;
}
