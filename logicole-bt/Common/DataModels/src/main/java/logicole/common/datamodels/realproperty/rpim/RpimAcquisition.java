package logicole.common.datamodels.realproperty.rpim;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;

@JsonIgnoreProperties(ignoreUnknown = true)
public class RpimAcquisition extends PersistedEntity {
    public String realPropertySiteUniqueIdentifier;
    public String realPropertyUniqueIdentifier;
    public String facilityNumber;
    public String acquisitionBasicCostAmount;
    public String acquisitionCostAmount;
    public String acquisitionDate;
    public String acquisitionFundSourceCode;
    public String acquisitionMethodCode;
    public String acquisitionMethodName;
    public String acquisitionOrganizationCode;
    public String acquisitionOrganizationName;
    public String acquisitionOriginalAssetRecordedCostAmount;
}
