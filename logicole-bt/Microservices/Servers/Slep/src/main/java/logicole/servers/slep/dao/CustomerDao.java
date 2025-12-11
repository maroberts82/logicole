package logicole.servers.slep.dao;

import java.util.List;

import javax.enterprise.context.Dependent;

import logicole.common.datamodels.slep.APIFetchListFilter;
import logicole.common.datamodels.slep.SlepCustomer;
import logicole.common.servers.persistence.query.Query;

@Dependent
public class CustomerDao extends BaseSlepDao<SlepCustomer, String> {

    private static final String COLLECTION_NAME = "SlepCustomer";
    
    public CustomerDao() {
        super(SlepCustomer.class, COLLECTION_NAME);
    }
    
    public List<SlepCustomer> getCustomers(APIFetchListFilter filter) {
        Query<SlepCustomer> query = getQuery();
        
        if (filter==null) {
            return query.asList();
        }
        
        return DaoUtil.getEntityListWithFilter(filter, query);
    }
}
