package logicole.common.datamodels.space.cobie.importdata;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.realproperty.InstallationRef;
import logicole.common.datamodels.realproperty.SiteRef;
import logicole.common.datamodels.realproperty.facility.FacilityRef;

@JsonIgnoreProperties(ignoreUnknown = true)
public class AssetAttributesCOBieImportData {
    public FacilityRef facilityRef;
    public SiteRef siteRef;
    public InstallationRef installationRef;
}
