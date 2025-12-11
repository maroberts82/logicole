package logicole.common.datamodels.space.cobie.staging;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.general.annotations.LcJsonFormatDate;

import java.util.Date;

@JsonIgnoreProperties(ignoreUnknown = true)
public class COBieFacilityImport extends COBieImportBase {
    public String facilityNumber;
    public String createUserEmail;
    @LcJsonFormatDate
    public Date createdDate;
    public String facilityType;
    public String installationName;
    public String siteName;
    public String linearUnitCode;
    public String facilityUnitOfMeasure;
    public String volumeUnitCode;
    public String currencyUnitCode;
    public Double grossArea;
    public String externalSystemName;
    public String externalInstallationObjectTypeCode;
    public String externalInstallationObjectId;
    public String externalSiteObjectTypeCode;
    public String externalSiteObjectId;
    public String externalFacilityObjectTypeCode;
    public String externalFacilityObjectId;
    public String facilityName;
    public String installationDescription;
    public String siteDescription;
    public String phaseCode;
}
