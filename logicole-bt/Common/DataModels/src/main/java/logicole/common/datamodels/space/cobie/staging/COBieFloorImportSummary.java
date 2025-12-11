package logicole.common.datamodels.space.cobie.staging;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.realproperty.SiteRef;
import logicole.common.datamodels.realproperty.facility.FacilityRef;

@JsonIgnoreProperties(ignoreUnknown = true)
public class COBieFloorImportSummary extends COBieImportBase {
    public String cobieFloorName;
    public String floorCategory;
    public String floorDescription;
    public Double floorElevation;
    public Double floorHeight;

    public SiteRef siteRef;
    public FacilityRef facilityRef;
}
