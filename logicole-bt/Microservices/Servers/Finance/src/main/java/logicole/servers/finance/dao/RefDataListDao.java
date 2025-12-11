package logicole.servers.finance.dao;

import logicole.common.datamodels.finance.RefDataList;
import logicole.common.servers.persistence.query.Query;

import java.util.List;
import javax.enterprise.context.Dependent;

@Dependent
public class RefDataListDao extends BaseFinanceDao<RefDataList> {

    private static final String COLLECTION_NAME = "RefDataList";

    public RefDataListDao() {
        super(RefDataList.class, COLLECTION_NAME);
    }

    public List<RefDataList> getRefDataListByModule(String module) {
        Query<RefDataList> query = getQuery();
        query.field("module").equal(module);
        query.order("collectionName");

        List<RefDataList> refDataList = query.asList();

        return refDataList;
    }

    public RefDataList getRefDataListByCollectionName(String name) {
        Query<RefDataList> query = getQuery();
        query.field("collectionName").equal(name);
        return query.get();
    }

}
