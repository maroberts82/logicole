package logicole.servers.workorder.dao;

import logicole.common.datamodels.workorder.CmmsErrorType;
import logicole.common.datamodels.workorder.CmmsErrorTypeRef;
import logicole.common.servers.persistence.query.Query;

import javax.enterprise.context.Dependent;

@Dependent
public class CmmsErrorTypeDao extends BaseWorkOrderDao<CmmsErrorType> {

    private static final String COLLECTION_NAME = "CmmsErrorType";
    private static final boolean ALLOW_DELETE = false;

    public CmmsErrorTypeDao() {
        super(CmmsErrorType.class, COLLECTION_NAME, CmmsErrorTypeRef.class, ALLOW_DELETE);
    }

    public CmmsErrorType findByErrorType(String errorType) {
        Query<CmmsErrorType> query = getQuery();
        query.field("errorType").equal(errorType);
        return query.get();
    }

}
