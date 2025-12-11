package logicole.servers.abi.business.dataquality;

import logicole.common.datamodels.abi.PackageUnit;
import logicole.common.servers.business.BaseManager;
import logicole.servers.abi.dao.packageunit.PackageUnitDao;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.ArrayList;
import java.util.List;

@ApplicationScoped
public class PackageUnitLookup extends BaseManager {
    private List<String> ansiPackageUnitLookup;

    @Inject
    private PackageUnitDao packageUnitDao;

    private void buildLookupTable() {
        ansiPackageUnitLookup = new ArrayList<>();

        List<PackageUnit> packageUnits = packageUnitDao.getPackageUnitList();
        for (PackageUnit pkgUnit : packageUnits) {
            ansiPackageUnitLookup.add(pkgUnit.ansiPackUnit);
        }
        Integer numEntries = ansiPackageUnitLookup.size();
        this.logger.info("Package Unit Lookup Table Build is complete.  Number of ANSI Pack Units in Lookup: " + numEntries);
    }

    public boolean doesPackageUnitExist(String ansiPackageUnit) {
        if (ansiPackageUnitLookup == null) {
            buildLookupTable();
        }
        return ansiPackageUnitLookup.contains(ansiPackageUnit);
    }
}
