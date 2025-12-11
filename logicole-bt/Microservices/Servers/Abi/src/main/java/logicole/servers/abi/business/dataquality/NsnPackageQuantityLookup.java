package logicole.servers.abi.business.dataquality;

import logicole.common.datamodels.abi.PackagingDetail;
import logicole.common.datamodels.abi.staging.AbiCatalogStaging;
import logicole.common.servers.business.BaseManager;
import logicole.servers.abi.dao.staging.AbiCatalogStagingDao;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

@ApplicationScoped
public class NsnPackageQuantityLookup extends BaseManager {
    private HashMap<String, List<Integer>> nsnQuantityLookup = null;

    @Inject
    private AbiCatalogStagingDao abiCatalogStagingDao;

    private void buildLookupTable() {
        this.logger.info("Building NSN/PackageQuantity Lookup Table.");
        nsnQuantityLookup = new HashMap<>();
        List<AbiCatalogStaging> records = abiCatalogStagingDao.buildNsnPackageQuantityQuery();
        records.forEach(record -> {
            List<PackagingDetail> packaging = record.packaging;
            if (packaging != null) {
                processPackagingDetails(packaging);
            }
        });

        int numNsns = nsnQuantityLookup.keySet().size();
        this.logger.info("NSN/PackageQuantity Lookup Table Build is complete.  Number of NSNs in Lookup: " + numNsns);
    }

    public List<Integer> getPackQuantitiesForNsn(String nsn) {
        if (nsnQuantityLookup == null) {
            buildLookupTable();
        }
        List<Integer> result = null;
        if (nsnQuantityLookup.containsKey(nsn)) {
            result = nsnQuantityLookup.get(nsn);
        }
        return result;
    }

    private void processPackagingDetails(List<PackagingDetail> packaging) {
        for (PackagingDetail packagingDetail : packaging
        ) {
            List<String> nsnList = packagingDetail.nsn;
            Integer packageQuantity = packagingDetail.packageQuantity;
            if ((nsnList != null) && packageQuantity != null) {
                for (String nsn : nsnList) {
                    addToMap(nsn, packageQuantity);
                }
            }
        }
    }

    private void addToMap(String nsn, Integer packageQuantity) {
        if (!nsnQuantityLookup.containsKey(nsn)) {
            List<Integer> packageQuantityList = new ArrayList<>();
            nsnQuantityLookup.put(nsn, packageQuantityList);
        }
        List<Integer> packageQuantityList = nsnQuantityLookup.get(nsn);
        if (!packageQuantityList.contains(packageQuantity)) {
            packageQuantityList.add(packageQuantity);
        }
    }
}
