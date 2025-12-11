package logicole.servers.asset;

import logicole.apis.asset.IAssetGroupMicroserviceApi;
import logicole.common.datamodels.HealthCheckResult;
import logicole.common.datamodels.asset.classification.NomenclatureRef;
import logicole.common.datamodels.asset.management.AssetGroup;
import logicole.common.datamodels.asset.management.AssetGroupRef;
import logicole.common.datamodels.general.search.ESearchEngine;
import logicole.common.datamodels.general.search.SearchInput;
import logicole.common.datamodels.general.search.SearchResult;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.realproperty.InstallationRef;
import logicole.common.datamodels.realproperty.SiteRef;
import logicole.common.datamodels.realproperty.facility.FacilityRef;
import logicole.common.servers.servers.Microservice;
import logicole.servers.asset.business.AssetGroupManager;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.List;

@ApplicationScoped
public class AssetGroupMicroservice extends Microservice implements IAssetGroupMicroserviceApi {

    @Inject
    private AssetGroupManager assetGroupManager;

    public AssetGroupMicroservice() {
        super("Asset Group");
    }

    @Override
    @PostConstruct
    protected void postConstruct() {
        manager = assetGroupManager;
    }

    @Override
    public AssetGroup getAssetGroupById(String assetGroupId) {
        return assetGroupManager.getAssetGroupById(assetGroupId);
    }

    @Override
    public AssetGroupRef getAssetGroupRefById(String assetGroupId) {
        return assetGroupManager.getAssetGroupRefById(assetGroupId);
    }

    @Override
    public SearchResult<AssetGroup> getAssetGroupSearchResults(SearchInput searchInput) {
        return assetGroupManager.aggregateSearchAssetGroup(searchInput);
    }

    @Override
    public ESearchEngine getAssetGroupSearchEngine() {
        return assetGroupManager.getSearchEngine("assetGroupSearchEngine");
    }

    @Override
    public List<AssetGroupRef> getMedicalEquipmentAssetGroupRefs() {
        return assetGroupManager.getMedicalEquipmentAssetGroupRefs();
    }

    @Override
    public List<AssetGroupRef> getRealPropertyEquipmentAssetGroupRefs(String nomenclatureId, String facilityId) {
        return assetGroupManager.getRealPropertyEquipmentAssetGroupRefs(nomenclatureId, facilityId);
    }

    @Override
    public AssetGroup saveAssetGroup(AssetGroup assetGroup) {
        return assetGroupManager.saveAssetGroup(assetGroup);
    }

    @Override
    public void updateFacilityRefInAssetGroups(FacilityRef facilityRef) {
        assetGroupManager.updateFacilityRefsInAssetGroups(facilityRef);
    }

    @Override
    public void updateInstallationRefsInAssetGroups(InstallationRef installationRef) {
        assetGroupManager.updateInstallationRefsInAssetGroups(installationRef);
    }

    @Override
    public void updateInstallationSiteRefsInAssetGroups(SiteRef installationSiteRef) {
        assetGroupManager.updateInstallationSiteRefsInAssetGroups(installationSiteRef);
    }

    @Override
    public void updateNomenclatureRefInAssetGroups(NomenclatureRef nomenclatureRef) {
        assetGroupManager.updateNomenclatureRefsInAssetGroups(nomenclatureRef);
    }

    @Override
    public void updateOrganizationRefInAssetGroups(OrganizationRef organizationRef) {
        assetGroupManager.updateOrganizationRefsInAssetGroups(organizationRef);
    }

    @Override
    public void deleteAssetGroupById(String assetGroupId) {
        assetGroupManager.deleteAssetGroupById(assetGroupId);
    }

    @Override
    public List<AssetGroup> getAssetGroupsByFacilityId(String facilityId) {
        return assetGroupManager.getAssetGroupsByFacilityId(facilityId);
    }

    @Override
    public List<AssetGroup> getAssetGroupsByFacilityIdAndNomenclatureId(String facilityId, String nomenclatureId) {
        return assetGroupManager.getAssetGroupsByFacilityIdAndNomenclatureId(facilityId, nomenclatureId);
    }

    @Override
    public long getAssetGroupCountByUniqueIndex(AssetGroup assetGroup) {
        return assetGroupManager.getAssetGroupCountByUniqueIndex(assetGroup);
    }

	@Override
	public int syncFacilityManagedByNodeRef(String facilityId, OrganizationRef organizationRef) {
		return assetGroupManager.syncFacilityManagedByNodeRef(facilityId, organizationRef);
	}
}
