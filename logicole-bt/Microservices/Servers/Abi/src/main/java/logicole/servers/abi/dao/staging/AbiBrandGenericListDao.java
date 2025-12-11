package logicole.servers.abi.dao.staging;

import logicole.common.datamodels.abi.staging.BrandGenericList;
import logicole.common.servers.persistence.query.Query;
import logicole.servers.abi.dao.BaseAbiDao;

import javax.enterprise.context.Dependent;
import java.util.ArrayList;
import java.util.List;

@Dependent
public class AbiBrandGenericListDao extends BaseAbiDao<BrandGenericList> {

    public AbiBrandGenericListDao() {
        super(BrandGenericList.class, "brandGenericList");
    }

    public List<String> getBrandGenericList() {
        Query<BrandGenericList> query = this.getQuery();
        List<BrandGenericList> records = query.asList();
        List<String> values = new ArrayList<>();
        for (BrandGenericList record : records
        ) {
            values.add(record.name);
        }
        return values;
    }
}
