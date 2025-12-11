package logicole.servers.abi.business.dataquality;

import logicole.common.datamodels.abi.PackagingDetail;
import logicole.common.datamodels.abi.staging.AbiCatalogStaging;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.abi.dao.staging.AbiCatalogStagingDao;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.HashMap;
import java.util.List;

@ApplicationScoped
public class ABiCatalogStagingLookup extends BaseManager {

    private HashMap<String, Integer> enterpriseProductIdLookup;
    private HashMap<String, Integer> enterprisePackagedIdLookup;

    @Inject
    private AbiCatalogStagingDao abiCatalogStagingDao;


    public Integer getEnterpriseProductIdentifierCount(String enterpriseProductIdentifier) {
        Integer count = 0;
        if (enterpriseProductIdLookup == null) {
            this.logger.info("***** Building Enterprise Product Id Lookup Hash");
            buildEnterpriseProductIdLookup();
        }
        if (enterpriseProductIdLookup.containsKey(enterpriseProductIdentifier)) {
            count = enterpriseProductIdLookup.get(enterpriseProductIdentifier);
        }
        return count;
    }

    public Integer buildEnterpriseProductIdLookup() {
        this.logger.info("Building EnterpriseProductId Lookup Table.");
        enterpriseProductIdLookup = new HashMap<>();
        List<AbiCatalogStaging> query = abiCatalogStagingDao.getEnterpriseProductIdentifierQuery();
        this.logger.info("Building EnterpriseProductId Lookup Table - Got Query Results. Now building table.");
        query.forEach(record -> {
            String enterpriseProductId = record.enterpriseProductIdentifier;
            if (!StringUtil.isBlankOrNull(enterpriseProductId)) {
                addToLookup(enterpriseProductIdLookup, enterpriseProductId);
            }
        });
        Integer entryCount = enterpriseProductIdLookup.keySet().size();
        this.logger.info("EnterpriseProductId Lookup Table Build is complete.  Number of EnterpriseProductIds in Lookup: " + entryCount);
        return entryCount;
    }

    private void addToLookup(HashMap<String, Integer> lookupTable, String key) {
        if (lookupTable != null) {
            if (lookupTable.containsKey(key)) {
                Integer count = lookupTable.get(key);
                count++;
                lookupTable.put(key, count);
            } else {
                lookupTable.put(key, 1);
            }
        }
    }

    public Integer getEnterprisePackageIdentifierCount(String enterprisePackageIdentifier) {
        Integer count = 0;
        if (enterprisePackagedIdLookup == null) {
            this.logger.info("***** Building Enterprise Package Id Lookup Hash");
            buildEnterprisePackageIdLookup();
        }
        if (enterprisePackagedIdLookup.containsKey(enterprisePackageIdentifier)) {
            count = enterprisePackagedIdLookup.get(enterprisePackageIdentifier);
        }
        return count;
    }

    public Integer buildEnterprisePackageIdLookup() {
        this.logger.info("Building EnterprisePackageId Lookup Table.");
        enterprisePackagedIdLookup = new HashMap<>();
        List<AbiCatalogStaging> query = abiCatalogStagingDao.getEnterprisePackageIdentifierQuery();
        this.logger.info("Building EnterprisePackageId Lookup Table - Got Query Results. Now building table.");
        query.forEach(record -> {
            List<PackagingDetail> packaging = record.packaging;
            if (packaging != null) {
                for (PackagingDetail entry : packaging) {
                    String enterprisePackagedIdentifier = entry.enterprisePackageIdentifier;
                    if (!StringUtil.isBlankOrNull(enterprisePackagedIdentifier)) {
                        addToLookup(enterprisePackagedIdLookup, enterprisePackagedIdentifier);
                    }
                }
            }
        });
        Integer entryCount = enterprisePackagedIdLookup.keySet().size();
        this.logger.info("EnterprisePackageId Lookup Table Build is complete.  Number of EnterprisePackageIds in Lookup: " + entryCount);
        return entryCount;
    }
}
