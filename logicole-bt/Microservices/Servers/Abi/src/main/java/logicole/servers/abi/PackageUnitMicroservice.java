package logicole.servers.abi;


import logicole.apis.abi.referencedata.IPackageUnitMicroserviceApi;
import logicole.common.datamodels.abi.PackageUnit;
import logicole.common.datamodels.general.search.SearchInput;
import logicole.common.datamodels.general.search.SearchResult;
import logicole.common.servers.servers.Microservice;
import logicole.servers.abi.business.packageunit.PackageUnitManager;

import java.util.List;
import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;


@ApplicationScoped
public class PackageUnitMicroservice extends Microservice implements IPackageUnitMicroserviceApi {

    @Inject
    private PackageUnitManager packageUnitManager;

    public PackageUnitMicroservice() {
        super("ABi Package Unit Manager");
    }

    @PostConstruct
    @Override
    protected void postConstruct(){
        manager = packageUnitManager;
    }

    @Override
    public PackageUnit getPackageUnitByDodPackUnit(String dodPackUnit) {
        return packageUnitManager.getPackageUnitByDodPackUnit(dodPackUnit);
    }

    @Override
    public PackageUnit getPackageUnitByAnsiPackUnit(String ansiPackUnit) {
        return packageUnitManager.getPackageUnitByAnsiPackUnit(ansiPackUnit);
    }

    @Override
    public List<PackageUnit> getPackageUnitList() {
        return packageUnitManager.getPackageUnitList();
    }

    @Override
    public List<PackageUnit> getSizeUnitList() {
        return packageUnitManager.getSizeUnitList();
    }

    @Override
    public List<PackageUnit> getWeightUnitList() {
        return packageUnitManager.getWeightUnitList();
    }

    @Override
    public SearchResult<PackageUnit> searchForPackageUnits(String unitType, SearchInput searchInput) {
        return packageUnitManager.searchForPackageUnits(unitType, searchInput);
    }


}
