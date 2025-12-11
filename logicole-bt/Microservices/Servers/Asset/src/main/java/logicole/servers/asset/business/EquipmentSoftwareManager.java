package logicole.servers.asset.business;

import logicole.common.datamodels.Note;
import logicole.common.datamodels.asset.classification.SoftwareNomenclature;
import logicole.common.datamodels.asset.classification.SoftwareNomenclatureRef;
import logicole.common.datamodels.asset.management.LicenseRegistry;
import logicole.common.datamodels.asset.management.MedicalEquipmentSoftware;
import logicole.common.datamodels.asset.management.OperatingSystem;
import logicole.common.datamodels.asset.management.OperatingSystemRef;
import logicole.common.datamodels.asset.management.SoftwareCompany;
import logicole.common.datamodels.asset.management.SoftwareCompanyRef;
import logicole.common.datamodels.asset.management.SoftwareLicense;
import logicole.common.datamodels.general.search.SearchCategory;
import logicole.common.datamodels.general.search.SearchInput;
import logicole.common.datamodels.general.search.SearchResult;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.SearchHelper;
import logicole.servers.asset.dao.MedicalEquipmentSoftwareDao;
import logicole.servers.asset.dao.OperatingSystemDao;
import logicole.servers.asset.dao.SoftwareCompanyDao;
import logicole.servers.asset.dao.SoftwareNomenclatureDao;
import org.bson.Document;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@ApplicationScoped
public class EquipmentSoftwareManager extends BaseAssetManager {

    @Inject
    private SearchHelper searchHelper;
    @Inject
    private AssetHelper assetHelper;
    @Inject
    private MedicalEquipmentSoftwareDao medicalEquipmentSoftwareDao;
    @Inject
    private SoftwareCompanyDao softwareCompanyDao;
    @Inject
    private OperatingSystemDao operatingSystemDao;
    @Inject
    private SoftwareNomenclatureDao softwareNomenclatureDao;
    @Inject
    private StringUtil stringUtil;

    public SearchResult<MedicalEquipmentSoftware> getEquipmentSoftwareSearchResults(SearchInput searchInput) {
        SearchResult<MedicalEquipmentSoftware> searchResult = new SearchResult<>();

        searchHelper.includeAncestrySearchCriteria(getCurrentUser().currentOrgId, searchInput);

        Map<String, SearchCategory> criteriaMap = searchHelper.getSearchCategoryMap(assetHelper.getConfigValue("equipmentSoftwareTextSearchCriteriaFields"));
        Map<String, SearchCategory> facetCategoryMap = searchHelper.getSearchCategoryMap(assetHelper.getConfigValue("equipmentSoftwareTextSearchFacetCategories"));

        List<String> textSearchFields = searchHelper.getSearchConfigValue(assetHelper.getConfigValue("equipmentSoftwareTextSearchFields"));
        List<String> projection = searchHelper.getSearchConfigValue(assetHelper.getConfigValue("equipmentSoftwareTextSearchProjectFields"));
        List<String> sort = searchHelper.getSearchConfigValue(assetHelper.getConfigValue("equipmentSoftwareTextSearchSortFields"));
        int limit = searchHelper.getSearchResultLimit(assetHelper.getConfigValue("searchResultLimit"));

        List<Document> returnDocuments = medicalEquipmentSoftwareDao.aggregateSearch(searchInput, textSearchFields, criteriaMap, facetCategoryMap, projection, limit, sort);
        searchHelper.parseSearchResult(returnDocuments, facetCategoryMap, MedicalEquipmentSoftware.class, searchResult);

        return searchResult;
    }

    public MedicalEquipmentSoftware getEquipmentSoftwareById(String id) {
        return medicalEquipmentSoftwareDao.findById(id);
    }

    public List<SoftwareCompanyRef> getSoftwareCompanies() {
        return softwareCompanyDao.findAll().stream().map(SoftwareCompany::getRef).collect(Collectors.toList());
    }

    public List<OperatingSystemRef> getOperatingSystems() {
        return operatingSystemDao.findAll().stream().map(OperatingSystem::getRef).collect(Collectors.toList());
    }

    public MedicalEquipmentSoftware saveEquipmentSoftware(MedicalEquipmentSoftware medicalEquipmentSoftware) {
        if (StringUtil.isEmptyOrNull(medicalEquipmentSoftware.getId())) {
            medicalEquipmentSoftware.isActive = true;
            processSoftwareLicenses(medicalEquipmentSoftware);
        }
        return medicalEquipmentSoftwareDao.save(medicalEquipmentSoftware);
    }

    public MedicalEquipmentSoftware saveEquipmentSoftwareLicense(MedicalEquipmentSoftware medicalEquipmentSoftware) {
        processSoftwareLicenses(medicalEquipmentSoftware);
        return medicalEquipmentSoftwareDao.saveSoftwareLicense(medicalEquipmentSoftware);
    }

    public List<SoftwareNomenclatureRef> getSoftwareNomenclatures() {
        return softwareNomenclatureDao.findAll().stream().map(SoftwareNomenclature::getRef).collect(Collectors.toList());
    }

    public MedicalEquipmentSoftware addEquipmentSoftwareNote(String id, Note note) {
        return medicalEquipmentSoftwareDao.addNote(id, note);
    }

    public MedicalEquipmentSoftware saveEquipmentSoftwareNote(String id, Note note) {
        return medicalEquipmentSoftwareDao.saveNote(id, note);
    }

    public MedicalEquipmentSoftware removeEquipmentSoftwareNote(String id, Note note) {
        return medicalEquipmentSoftwareDao.removeNote(id, note);
    }

    private MedicalEquipmentSoftware processSoftwareLicenses(MedicalEquipmentSoftware medicalEquipmentSoftware) {
        for (SoftwareLicense license : medicalEquipmentSoftware.licenses) {
            license.quantityAvailable = license.registryList != null ?
                    license.totalQuantity - license.registryList.size() : license.totalQuantity;
            if (StringUtil.isEmptyOrNull(license.controlNumber)) {
                license.controlNumber = stringUtil.getUniqueIdentifier();
            }
        }
        return medicalEquipmentSoftware;
    }

    public List<MedicalEquipmentSoftware> getMedicalEquipmentSoftwareByAssetId(String assetId) {
        List<MedicalEquipmentSoftware> equipmentSoftware = medicalEquipmentSoftwareDao.getMedicalEquipmentSoftwareByAssetId(assetId);
        for (MedicalEquipmentSoftware software : equipmentSoftware) {
            List<SoftwareLicense> relevantLicenses = new ArrayList<>();
            for (SoftwareLicense license : software.licenses) {
                for (LicenseRegistry registry : license.registryList) {
                    if (assetId.equals(registry.assetRef.getId())) {
                        license.registryList = Arrays.asList(registry);
                        relevantLicenses.add(license);
                        break;
                    }
                }
            }
            software.licenses = relevantLicenses;
        }
        return equipmentSoftware;
    }

}
