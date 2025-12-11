package logicole.servers.asset.dao;

import logicole.common.datamodels.asset.classification.Vendor;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.persistence.query.Query;

import javax.enterprise.context.Dependent;
import java.util.List;

@Dependent
public class VendorDao extends BaseAssetDao<Vendor> {
    
    private static final String COLLECTION_NAME = "Vendor";
    private static final boolean ALLOW_DELETE = false;
    
    private static final String SITE = "siteRef.nodeIdentifier";
    
    VendorDao() { super(Vendor.class, COLLECTION_NAME, ALLOW_DELETE); }
    
    public List<Vendor> getVendorList(String siteIdentifier) {
        Query<Vendor> query = getQuery();
        query.field(SITE).equalIgnoreCase(siteIdentifier);
        return query.asList();
    }
}
