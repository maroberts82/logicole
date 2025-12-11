package logicole.gateway.services.abi.referencedata;

import logicole.apis.abi.referencedata.IPackageUnitMicroserviceApi;
import logicole.common.datamodels.abi.PackageUnit;
import logicole.common.datamodels.general.search.SearchInput;
import logicole.common.datamodels.general.search.SearchResult;
import logicole.common.datamodels.user.CurrentUser;
import logicole.gateway.common.BaseGatewayService;
import logicole.gateway.services.product.ProductService;

import java.util.List;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

@ApplicationScoped
public class PackageUnitService extends BaseGatewayService<IPackageUnitMicroserviceApi> {

    @Inject
    ProductService serviceProduct;

    public PackageUnitService() {
        super("Abi");
    }

    public CurrentUser getCurrentUser() {
        return currentUserBT.getCurrentUser();
    }

    public PackageUnit getPackageUnitByDodPackUnit(String dodPackUnit) {
        return microservice.getPackageUnitByDodPackUnit(dodPackUnit);
    }

    public PackageUnit getPackageUnitByAnsiPackUnit(String ansiPackUnit) {
        return microservice.getPackageUnitByAnsiPackUnit(ansiPackUnit);
    }

    public List<PackageUnit> getPackageUnitList() {
        return microservice.getPackageUnitList();
    }

    public List<PackageUnit> getSizeUnitList() {
        return microservice.getSizeUnitList();
    }

    public List<PackageUnit> getWeightUnitList() {
        return microservice.getWeightUnitList();
    }

    public SearchResult<PackageUnit> searchForPackageUnits(String unitType, SearchInput searchInput) {
        return microservice.searchForPackageUnits(unitType, searchInput);
    }


}
