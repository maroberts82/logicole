package logicole.servers.abi;

import io.swagger.annotations.ApiOperation;
import logicole.apis.abi.IAbiStagingLookupMicroserviceApi;
import logicole.common.datamodels.abi.CriticalItemCategoryRef;
import logicole.common.datamodels.abi.PackageUnit;
import logicole.common.datamodels.abi.staging.CommodityClass;
import logicole.common.servers.servers.Microservice;
import logicole.servers.abi.business.search.AbiSearchManager;
import logicole.servers.abi.business.staging.AbiStagingLookupManager;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.ws.rs.QueryParam;
import java.util.List;

@ApplicationScoped
public class AbiStagingLookupMicroservice extends Microservice implements IAbiStagingLookupMicroserviceApi {
    @Inject
    private AbiStagingLookupManager abiStagingLookupManager;
    @Inject
    private AbiSearchManager abiSearchManager;

    public AbiStagingLookupMicroservice() {
        super("ABi Staging Lookup");
    }

    @PostConstruct
    @Override
    protected void postConstruct(){
        manager = abiStagingLookupManager;
    }

    @Override
    @ApiOperation(value = "Get the list of Product Identifier values.")
    public List<String> getEnterpriseProductIdentifierTypeList() {
        return abiStagingLookupManager.getEnterpriseProductIdentifierTypeList();
    }

    @Override
    @ApiOperation(value = "Get the list of Package Unit values.")
    public List<PackageUnit> getPackageUnitList() {
        return abiStagingLookupManager.getPackageUnitList();
    }

    @Override
    @ApiOperation(value = "Get the list of Product Status values.")
    public List<String> getProductStatusList() {
        return abiStagingLookupManager.getProductStatusList();
    }

    @Override
    @ApiOperation(value = "Get the list of Disposable/Reusable values.")
    public List<String> getDisposableReusableList() {
        return abiStagingLookupManager.getDisposableReusableList();
    }

    @Override
    @ApiOperation(value = "Get the list of Sterile/NonSterile values.")
    public List<String> getSterileNonSterileList() {
        return abiStagingLookupManager.getSterileNonSterileList();
    }

    @Override
    @ApiOperation(value = "Get the list of Hazard Code values.")
    public List<String> getHazardCodeList() {
        return abiStagingLookupManager.getHazardCodeList();
    }

    @Override
    @ApiOperation(value = "Get the list of Latex Code values.")
    public List<String> getLatexCodeList() {
        return abiStagingLookupManager.getLatexCodeList();
    }

    @Override
    @ApiOperation(value = "Get the list of Gender values.")
    public List<String> getGenderList() {
        return abiStagingLookupManager.getGenderList();
    }

    @Override
    @ApiOperation(value = "Get the list of Brand/Generic values.")
    public List<String> getBrandGenericList() {
        return abiStagingLookupManager.getBrandGenericList();
    }

    @Override
    @ApiOperation(value = "Get the list of Dea Code values.")
    public List<String> getDeaCodeList() {
        return abiStagingLookupManager.getDeaCodeList();
    }

    @Override
    @ApiOperation(value = "Get the list of Dosage Form values.")
    public List<String> getDosageFormList() {
        return abiStagingLookupManager.getDosageFormList();
    }

    @Override
    @ApiOperation(value = "Get the list of Drug Category Code values.")
    public List<String> getDrugCategoryCodeList() {
        return abiStagingLookupManager.getDrugCategoryCodeList();
    }

    @Override
    @ApiOperation(value = "returns a list of valid document types for Product Documentation.")
    public List<String> getDocumentTypeList() {
        return abiStagingLookupManager.getDocumentTypeList();
    }

    @Override
    @ApiOperation(value = "returns the list of Commodity Types.")
    public List<String> getCommodityTypeList() {
        return abiStagingLookupManager.getCommodityTypeList();
    }

    @Override
    @ApiOperation(value = "Return a list of Commodity Classes for the given Military Service Code.")
    public List<CommodityClass> getCommodityClassList(@QueryParam("militaryServiceCode") String militaryServiceCode) {
        return abiStagingLookupManager.getCommodityClassList(militaryServiceCode);
    }

    @Override
    @ApiOperation(value = "returns the list of GUDID Identifier Types.")
    public List<String> getGudidIdentifierTypeList() {
        return abiStagingLookupManager.getGudidIdentifierTypeList();
    }

    @Override
    @ApiOperation(value = "returns the list of Net Content Text values.")
    public List<String> getNetContentTextList() {
        return abiStagingLookupManager.getNetContentTextList();
    }

    @Override
    @ApiOperation(value = "return a list of manufacturer names that contain the filterData.")
    public List<String> getManufacturerTypeaheadList() {
        return abiStagingLookupManager.getManufacturerTypeaheadList();
    }

    @Override
    @ApiOperation(value = "return a list of manufacturer names that contain the filterData.")
    public List<String> getProductNounList() {
        return abiSearchManager.getProductNounList();
    }

    @Override
    @ApiOperation(value = "return a list of manufacturer names that contain the filterData.")
    public List<String> getProductTypeList() {
        return abiSearchManager.getProductTypeList();
    }

    @Override
    @ApiOperation(value = "return a list of critical item categories.")
    public List<CriticalItemCategoryRef> getCriticalItemCategoryList() {
        return abiStagingLookupManager.getCriticalItemCategoryList();
    }

    }
