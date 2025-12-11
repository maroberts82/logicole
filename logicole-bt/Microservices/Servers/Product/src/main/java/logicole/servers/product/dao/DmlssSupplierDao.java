package logicole.servers.product.dao;

import logicole.common.datamodels.product.DmlssSupplier;
import logicole.common.servers.persistence.query.Query;

import javax.enterprise.context.Dependent;

@Dependent
public class DmlssSupplierDao extends BaseProductDao<DmlssSupplier>{
    public DmlssSupplierDao() {
        super(DmlssSupplier.class,  "DmlssSupplierNames");
    }

    public DmlssSupplier getDmlssSupplier(String siteDoddac, String sosCd) {
        Query<DmlssSupplier> query = getQuery();
        query.filter("siteDodaac", siteDoddac);
        query.filter("sosCode", sosCd);
        return query.findFirst();
    }
}
