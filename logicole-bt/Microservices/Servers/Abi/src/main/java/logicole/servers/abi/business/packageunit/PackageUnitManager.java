package logicole.servers.abi.business.packageunit;

import logicole.common.datamodels.abi.PackageUnit;
import logicole.common.datamodels.general.search.SearchInput;
import logicole.common.datamodels.general.search.SearchResult;
import logicole.common.servers.business.BaseManager;
import logicole.servers.abi.dao.packageunit.PackageUnitDao;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.List;

@ApplicationScoped
public class PackageUnitManager extends BaseManager {

    @Inject
    private PackageUnitDao packageUnitDao;

    @PostConstruct
    public void setBaseDao() {
        baseMongoDao = packageUnitDao;
    }


    public PackageUnit getPackageUnitByDodPackUnit(String dodPackUnit) {
        return packageUnitDao.getPackageUnitByDodPackUnit(dodPackUnit);
    }

    public PackageUnit getPackageUnitByAnsiPackUnit(String ansiPackUnit) {
        return packageUnitDao.getPackageUnitByAnsiPackUnit(ansiPackUnit);
    }

    public List<PackageUnit> getPackageUnitList() {
        return packageUnitDao.getPackageUnitList();
    }

    public List<PackageUnit> getSizeUnitList() {
        return packageUnitDao.getSizeUnitList();
    }

    public List<PackageUnit> getWeightUnitList() {
        return packageUnitDao.getWeightUnitList();
    }

    public SearchResult<PackageUnit> searchForPackageUnits(String unitType, SearchInput searchInput) {
        SearchResult<PackageUnit> result = packageUnitDao.getPackageUnitsByCodeOrName(unitType, searchInput.searchText, searchInput.resultSetOffset, searchInput.resultSetSize);
        return result;
    }

}

