package logicole.servers.finance.dao;

import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.ref.ReferenceObject;
import logicole.common.servers.persistence.BaseMongoDao;
import logicole.common.servers.persistence.query.Query;

import java.util.Date;
import java.util.List;

public abstract class BaseFinanceDao<T extends PersistedEntity>
        extends BaseMongoDao<T> {

    private static final String DBNAME = "finance";
    private static final String CLOSED_DATE = "closedDate";
    private static final String EXPIRED_DATE = "expiredDate";
    private static final String RETIRED_DATE = "retiredDate";

    public BaseFinanceDao(Class<T> persistentClass, String collectionName) {
        super(persistentClass, DBNAME, collectionName);
    }

    public BaseFinanceDao(Class<T> persistentClass, String collectionName, boolean allowDelete) {
        super(persistentClass, DBNAME, collectionName, allowDelete);
    }

    public<U extends ReferenceObject> BaseFinanceDao(Class<T> persistentClass, String collectionName, Class<U> refClassType) {
        super(persistentClass, DBNAME, collectionName, refClassType);
    }

    public T findByField(String field, String value, boolean ignoreCase) {
        Query<T> query = getQuery();
        if (ignoreCase) {
            query.field(field).equalIgnoreCase(value);
        } else {
            query.field(field).equal(value);
        }
        return query.get();
    }

    public T createReferenceData(T referenceData) {
        return insert(referenceData);
    }

    void addActiveCriteria(Query<?> query) {
        var now = new Date();
        query.and(
                query.or(
                        query.field(EXPIRED_DATE).doesNotExist(),
                        query.field(EXPIRED_DATE).greaterThan(now)
                ),
                query.or(
                        query.field(RETIRED_DATE).doesNotExist(),
                        query.field(RETIRED_DATE).greaterThan(now)
                ),
                query.or(
                        query.field(CLOSED_DATE).doesNotExist(),
                        query.field(CLOSED_DATE).greaterThan(now)
                )
        );
    }

    public List<T> findByFundingSourceSubType(String fundingSourceSubType) {
        Query<T> query = getQuery();
        query.field("fundingSourceSubTypes").contains(fundingSourceSubType);
        return query.asList();
    }
}
