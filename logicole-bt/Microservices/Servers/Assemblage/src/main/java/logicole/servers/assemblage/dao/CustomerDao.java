package logicole.servers.assemblage.dao;

import logicole.common.datamodels.assemblage.*;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.Sort;

import javax.enterprise.context.Dependent;
import java.util.List;

@Dependent
public class CustomerDao extends BaseAssemblageDao<Customer> {

    private static final String COLLECTION_NAME = "Customer";

    private static final String CODE = "code";
    private static final String CUSTOMER_ID = "_id";
    private static final String MANAGED_BY_NODE_REF = "managedByNodeRef";
    private static final String TEXT = "text";

    public CustomerDao() {
        super(Customer.class, COLLECTION_NAME);
    }

    public int updateOrgRefs(OrganizationRef organizationRef) {
        return updateRefs(MANAGED_BY_NODE_REF, organizationRef);
    }

    public List<Customer> getCustomers() {
        Query<Customer> query = getQuery();
        query.order(Sort.ascending(CODE));
        return query.asList();
    }
}
