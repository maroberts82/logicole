package logicole.servers.abi.dao.staging;

import logicole.common.datamodels.abi.MmcNsnMap;
import logicole.common.general.util.ObjectMapper;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.persistence.query.Query;
import logicole.servers.abi.dao.BaseAbiDao;

import javax.enterprise.context.Dependent;
import javax.inject.Inject;
import java.util.List;

@Dependent
public class MmcNsnMapDao extends BaseAbiDao<MmcNsnMap> {

    @Inject
    private ObjectMapper objectMapper;

    public MmcNsnMapDao() {
        super(MmcNsnMap.class, "mmcNsnMap");
    }

    private static final String PACKAGE_QUANTITY = "packageQuantity";
    private static final String MMC_PRODUCT_IDENTIFIER = "mmcProductIdentifier";

    public List<MmcNsnMap> getNsnList(Integer packageQuantity, List<Integer> mmcProductIdentifierList) {
        Query<MmcNsnMap> query = getQuery();
        query.criteria(MMC_PRODUCT_IDENTIFIER).in(mmcProductIdentifierList);
        query.criteria(PACKAGE_QUANTITY).equal(packageQuantity);
        query.order("nsn");
        return query.asList();
    }

    public Long getRecordCount() {
        Query<MmcNsnMap> query = getQuery();
        return query.count();
    }

    public List<MmcNsnMap> getData(String collectionQueryObject) {
        Query<MmcNsnMap> query = getQuery();
        MmcNsnMap queryObject;

        if (!StringUtil.isEmptyOrNull(collectionQueryObject)) {
            queryObject = objectMapper.stringToJson(MmcNsnMap.class, collectionQueryObject);

            if (queryObject.mmcProductIdentifier != null) {
                query.criteria(MMC_PRODUCT_IDENTIFIER).equal(queryObject.mmcProductIdentifier);
            }
            if (queryObject.packageQuantity != null) {
                query.criteria(PACKAGE_QUANTITY).equal(queryObject.packageQuantity);
            }
            if (!StringUtil.isBlankOrNull(queryObject.nsn)) {
                query.criteria("nsn").equalIgnoreCase(queryObject.nsn);
            }
        }
        return query.asList();
    }

    public List<MmcNsnMap> getAllData() {
        Query<MmcNsnMap> query = getQuery();
        query.order(MMC_PRODUCT_IDENTIFIER);
        query.order(PACKAGE_QUANTITY);
        query.order("nsn");
        return query.asList();
    }

    public boolean recordAlreadyExists(Integer mmcProductIdentifier, Integer packageQuantity, String nsn) {
        Query<MmcNsnMap> query = getQuery();
        query.criteria(MMC_PRODUCT_IDENTIFIER).equal(mmcProductIdentifier);
        query.criteria(PACKAGE_QUANTITY).equal(packageQuantity);
        query.criteria("nsn").equal(nsn);
        return (query.count() > 0);
    }

    public List<MmcNsnMap> getByMmcProductIdentifier(Integer mmcProductIdentifier) {
        Query<MmcNsnMap> query = getQuery();
        query.criteria(MMC_PRODUCT_IDENTIFIER).equal(mmcProductIdentifier);
        query.order(PACKAGE_QUANTITY);
        query.order("nsn");
        return query.asList();
    }
}
