package logicole.common.datamodels.realproperty.facility;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.realproperty.SiteRef;
import logicole.common.general.annotations.LcJsonFormatDate;

import java.util.Date;

@JsonIgnoreProperties(ignoreUnknown = true)
public class FacilitySummary extends PersistedEntity {

    public SiteRef siteRef;
    public String name;
    public String facilityNumber;
    public String facilityRpuid;
    @LcJsonFormatDate
    public Date yearBuilt;
    public String facilityType;
    public String assetType;
    public String constructionType;
    public String commandClaimantCode;
    public Boolean isFacilityActive;
    public String serviceAgencyCode;
    public Double primaryUnitOfMeasureValue;
    public String primaryUnitOfMeasurEuomCode;
    public String interestType;
    public OrganizationRef managedByNodeRef;
    public String marketName;
    public String facilitiesEnterpriseRegion;
}

