package logicole.servers.abi.business.staging;

import logicole.common.datamodels.abi.CriticalItemCategory;
import logicole.common.datamodels.abi.CriticalItemCategoryRef;
import logicole.common.datamodels.abi.PackageUnit;
import logicole.common.datamodels.abi.staging.CommodityClass;
import logicole.common.servers.business.BaseManager;
import logicole.servers.abi.business.ABiConfigurationManager;
import logicole.servers.abi.dao.packageunit.PackageUnitDao;
import logicole.servers.abi.dao.staging.*;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.validation.constraints.NotNull;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@ApplicationScoped
public class AbiStagingLookupManager extends BaseManager {

    @Inject
    private EnterpriseProductIdentifierTypeDao enterpriseProductIdentifierTypeDao;
    @Inject
    private AbiStagingLookupDao abiStagingLookupDao;
    @Inject
    private AbiBrandGenericListDao abiBrandGenericListDao;
    @Inject
    private AbiNetContentTextListDao abiNetContentTextListDao;
    @Inject
    private AbiGudidIdentifierTypeListDao abiGudidIdentifierTypeListDao;
    @Inject
    private ABiConfigurationManager abiConfigurationManager;
    @Inject
    private AbiDeaCodeListDao abiDeaCodeListDao;
    @Inject
    private AbiDosageFormListDao abiDosageFormListDao;
    @Inject
    private PackageUnitDao packageUnitDao;
    @Inject
    private CommodityTypeDao commodityTypeDao;
    @Inject
    private CommodityClassDao commodityClassDao;
    @Inject
    private CriticalItemCategoryDao criticalItemCategoryDao;

    @PostConstruct
    public void setBaseDao(){
        baseMongoDao =  abiStagingLookupDao;
    }

    public List<String> getEnterpriseProductIdentifierTypeList() {
        return enterpriseProductIdentifierTypeDao.getEnterpriseProductIdentifierTypeList();
    }

    public List<String> getProductStatusList() {
        return abiStagingLookupDao.getProductStatusList();
    }

    public List<String> getDisposableReusableList() {
        return abiStagingLookupDao.getDisposableReusableList();
    }

    public List<String> getSterileNonSterileList() {
        return abiStagingLookupDao.getSterileNonSterileList();
    }

    public List<String> getHazardCodeList() {
        return abiStagingLookupDao.getHazardCodeList();
    }

    public List<String> getLatexCodeList() {
        return abiStagingLookupDao.getLatexCodeList();
    }

    public List<String> getGenderList() {
        return abiStagingLookupDao.getGenderList();
    }

    public List<String> getBrandGenericList() {
        return abiBrandGenericListDao.getBrandGenericList();
    }

    public List<String> getDeaCodeList() {
        return abiDeaCodeListDao.getDeaCodeList();
    }

    public List<String> getDosageFormList() {
        return abiDosageFormListDao.getDosageFormList();
    }

    public List<String> getDrugCategoryCodeList() {
        return abiStagingLookupDao.getDrugCategoryCodeList();
    }

    public List<String> getDocumentTypeList() {
        return abiConfigurationManager.getDocumentTypes();
    }

    public List<String> getCommodityTypeList() {
        return commodityTypeDao.getCommodityTypeList();
    }

    public List<CommodityClass> getCommodityClassList(@NotNull String militaryServiceCode) {
        return commodityClassDao.getCommodityClasses(militaryServiceCode);
    }

    public List<String> getGudidIdentifierTypeList() {
        return abiGudidIdentifierTypeListDao.getGudidIdentifierTypeList();
    }

    public List<String> getNetContentTextList() {
        return abiNetContentTextListDao.getNetContentTextList();
    }

    public List<PackageUnit> getPackageUnitList() {
        return packageUnitDao.getPackageUnitList();
    }

    public List<String> getManufacturerTypeaheadList() {
        List<String> values = abiStagingLookupDao.getManufacturerTypeaheadList();
        Collections.sort(values);
        return values;
    }

    public List<CriticalItemCategoryRef> getCriticalItemCategoryList() {
        List<CriticalItemCategory> criticalItemCategories = criticalItemCategoryDao.findAll();
        List<CriticalItemCategoryRef> criticalItemCategoryRefs = criticalItemCategories.stream()
                .map(criticalItemCategory -> {
                    CriticalItemCategoryRef ref = (CriticalItemCategoryRef)criticalItemCategory.getRef();
                    return ref;
                })
                .sorted((i1, i2)-> i1.name.compareTo(i2.name))
                .collect(Collectors.toList());

        return criticalItemCategoryRefs;
    }
}
