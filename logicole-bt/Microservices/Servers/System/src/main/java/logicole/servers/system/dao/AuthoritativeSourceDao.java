package logicole.servers.system.dao;

import logicole.common.datamodels.system.AuthoritativeSource;
import logicole.common.datamodels.system.AuthoritativeSourceRef;
import logicole.common.servers.persistence.query.Query;

import javax.enterprise.context.Dependent;

@Dependent
public class AuthoritativeSourceDao extends BaseSystemDao<AuthoritativeSource> {

    private static final String COLLECTION_NAME = "AuthoritativeSource";
    private static final boolean ALLOW_DELETE = false;

    public AuthoritativeSourceDao() {
        super(AuthoritativeSource.class, COLLECTION_NAME, AuthoritativeSourceRef.class, ALLOW_DELETE);
    }

    public AuthoritativeSource findByCode(String code) {
        Query<AuthoritativeSource> query = getQuery();
        query.field("code").equal(code);
        return query.get();
    }

}
