package logicole.common.datamodels.space.cobie.importdata;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import logicole.common.datamodels.asset.businesscontact.BusinessContactRef;
import logicole.common.datamodels.realproperty.InstallationRef;
import logicole.common.datamodels.realproperty.SiteRef;
import logicole.common.datamodels.realproperty.facility.FacilityRef;
import logicole.common.datamodels.space.SpaceRef;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class AssetEquipmentCOBieImportData {
    public FacilityRef facilityRef;
    public List<SpaceRef> spaceRefList;
    public List<BusinessContactRef> businessContactRefList;
    public SiteRef siteRef;
    public InstallationRef installationRef;
}