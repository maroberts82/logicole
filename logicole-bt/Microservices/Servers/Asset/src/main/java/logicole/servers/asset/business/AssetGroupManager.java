package logicole.servers.asset.business;

import logicole.common.datamodels.asset.classification.NomenclatureRef;
import logicole.common.datamodels.asset.management.AssetGroup;
import logicole.common.datamodels.asset.management.AssetGroupRef;
import logicole.common.datamodels.general.Configuration;
import logicole.common.datamodels.general.search.SearchCategory;
import logicole.common.datamodels.general.search.SearchInput;
import logicole.common.datamodels.general.search.SearchResult;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.realproperty.InstallationRef;
import logicole.common.datamodels.realproperty.SiteRef;
import logicole.common.datamodels.realproperty.facility.FacilityRef;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.SearchHelper;
import logicole.servers.asset.dao.AssetConfigurationDao;
import logicole.servers.asset.dao.AssetGroupDao;
import org.bson.Document;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@ApplicationScoped
public class AssetGroupManager extends BaseAssetManager {

    @Inject
    private AssetGroupDao assetGroupDao;
    @Inject
    private SearchHelper searchHelper;
    @Inject
    private AssetConfigurationDao configurationDao;

    public List<AssetGroupRef> getMedicalEquipmentAssetGroupRefs() {
        List<AssetGroup> groups = assetGroupDao.getMedicalEquipmentAssetGroups();
        ArrayList<AssetGroupRef> assetGroupRefs = new ArrayList<>();
        groups.forEach(assetGroup -> assetGroupRefs.add(assetGroup.getRef()));
        return assetGroupRefs;
    }

    public List<AssetGroupRef> getRealPropertyEquipmentAssetGroupRefs(String nomenclatureId, String facilityId) {
        List<AssetGroup> groups = assetGroupDao.getRealPropertyEquipmentAssetGroups(nomenclatureId, facilityId);
        ArrayList<AssetGroupRef> assetGroupRefs = new ArrayList<>();
        groups.forEach(assetGroup -> assetGroupRefs.add(assetGroup.getRef()));
        return assetGroupRefs;
    }

    public AssetGroup getAssetGroupById(String assetGroupId) {
        return assetGroupDao.getAssetGroupById(assetGroupId);
    }

    public AssetGroupRef getAssetGroupRefById(String assetGroupId) {
        return assetGroupDao.getAssetGroupRefById(assetGroupId);
    }

    public SearchResult<AssetGroup> aggregateSearchAssetGroup(SearchInput searchInput) {
        SearchResult<AssetGroup> searchResult = new SearchResult<>();

        searchHelper.includeAncestrySearchCriteria(getCurrentUser().currentOrgId, searchInput);

        Map<String, SearchCategory> criteriaMap = searchHelper.getSearchCategoryMap(getConfigValue("assetGroupTextSearchCriteriaFields"));
        Map<String, SearchCategory> facetCategoryMap = searchHelper.getSearchCategoryMap(getConfigValue("assetGroupTextSearchFacetCategories"));

        List<String> textSearchFields = searchHelper.getSearchConfigValue(getConfigValue("assetGroupTextSearchFields"));
        List<String> projection = searchHelper.getSearchConfigValue(getConfigValue("assetGroupTextSearchProjectFields"));
        List<String> sort = searchHelper.getSearchConfigValue(getConfigValue("assetGroupTextSearchSortFields"));
        searchResult.limit = getSearchResultLimit();

        List<Document> rtnDocs = assetGroupDao.aggregateSearch(searchInput, textSearchFields, criteriaMap, facetCategoryMap, projection, searchResult.limit, sort);
        searchHelper.parseSearchResult(rtnDocs, facetCategoryMap, AssetGroup.class, searchResult);

        return searchResult;
    }

    private String getConfigValue(String name) {
        Configuration config = configurationDao.getConfigProperty(name);
        if (config != null)
            return config.value;
        else
            return null;
    }

    public AssetGroup saveAssetGroup(AssetGroup assetGroup) {
        AssetGroup returnedAssetGroup;
        if (StringUtil.isEmptyOrNull(assetGroup.getId())) {
            returnedAssetGroup = assetGroupDao.insert(assetGroup);
        } else {
            returnedAssetGroup = assetGroupDao.update(assetGroup);
        }
        return returnedAssetGroup;

    }

    public void updateFacilityRefsInAssetGroups(FacilityRef facilityRef) {
        int count = assetGroupDao.updateFacilityRef(facilityRef);
        logger.info("Updated FacilityRef {} in {} AssetGroup.", facilityRef.getId(), count);
    }

    public void updateInstallationRefsInAssetGroups(InstallationRef installationRef) {
        int count = assetGroupDao.updateInstallationRef(installationRef);
        logger.info("Updated InstallationRef {} in {} AssetGroups.", installationRef.getId(), count);
    }

    public void updateInstallationSiteRefsInAssetGroups(SiteRef installationSiteRef) {
        int count = assetGroupDao.updateInstallationSiteRef(installationSiteRef);
        logger.info("Updated InstallationSiteRef {} in {} AssetGroup.", installationSiteRef.getId(), count);
    }

    public void updateNomenclatureRefsInAssetGroups(NomenclatureRef nomenclatureRef) {
        int count = assetGroupDao.updateNomenclatureRef(nomenclatureRef);
        logger.info("Updated NomenclatureRef {} in {} AssetGroups.", nomenclatureRef.getId(), count);

    }

    public void updateOrganizationRefsInAssetGroups(OrganizationRef organizationRef) {
        int count = assetGroupDao.updateOrganizationRef(organizationRef);
        logger.info("Updated OrganizationRef {} in {} AssetGroups.", organizationRef.getId(), count);
    }

    public void deleteAssetGroupById(String assetGroupId) {
        assetGroupDao.deleteById(assetGroupId);
    }

    public List<AssetGroup> getAssetGroupsByFacilityId(String facilityId) {
        return assetGroupDao.getAssetGroupsByFacilityId(facilityId);
    }

    public List<AssetGroup> getAssetGroupsByFacilityIdAndNomenclatureId(String facilityId, String nomenclatureId) {
        return assetGroupDao.getAssetGroupsByFacilityIdAndNomenclatureId(facilityId, nomenclatureId);
    }

    public long getAssetGroupCountByUniqueIndex(AssetGroup assetGroup) {
        return assetGroupDao.getAssetGroupCountByUniqueIndex(assetGroup);
    }
    
    public int syncFacilityManagedByNodeRef(String facilityId, OrganizationRef organizationRef) {
    	return assetGroupDao.syncFacilityManagedByNodeRef(facilityId, organizationRef);
    }
}
