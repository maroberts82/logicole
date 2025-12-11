package logicole.servers.workorder.dao;

import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.maintenance.EMaintenanceDomain;
import logicole.common.datamodels.ref.ReferenceObject;
import logicole.common.servers.persistence.BaseMongoDao;
import logicole.common.servers.persistence.query.Constraint;
import logicole.common.servers.persistence.query.Query;

import java.util.List;

public class BaseWorkOrderDao<T extends PersistedEntity> extends BaseMongoDao<T> {

    public static final String DBNAME = "workOrder";
    static final String WORK_ORDER_DOMAIN = "workOrderDomain";

    public BaseWorkOrderDao(Class<T> persistentClass, String collectionName, boolean allowDelete) {
        super(persistentClass, DBNAME, collectionName, allowDelete);
    }

    public <U extends ReferenceObject> BaseWorkOrderDao(Class<T> persistentClass, String collectionName, Class<U> refClass, boolean allowDelete) {
        super(persistentClass, DBNAME, collectionName, refClass, allowDelete);
    }

    void includeDomainQueryFilter(List<Constraint> filters, Query<T> query, EMaintenanceDomain domain) {
        filters.add(createDomainQueryCriteria(query, domain));
    }

    void includeDomainQueryFilter(Query<T> query, EMaintenanceDomain domain) {
        query.field(WORK_ORDER_DOMAIN).equal(domain.toString());
    }

    Constraint createDomainQueryCriteria(Query<T> query, EMaintenanceDomain domain) {
        return query.criteria(WORK_ORDER_DOMAIN).equal(domain.toString());
    }
}
