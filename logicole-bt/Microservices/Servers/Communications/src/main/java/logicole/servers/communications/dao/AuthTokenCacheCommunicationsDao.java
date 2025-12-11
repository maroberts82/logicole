package logicole.servers.communications.dao;

import logicole.common.datamodels.communications.transmitproperty.AuthTokenCacheRecord;
import logicole.common.servers.persistence.query.Query;
import logicole.servers.communications.httpclient.HttpClientFactory;

import javax.enterprise.context.Dependent;
import javax.inject.Inject;

@Dependent
public class AuthTokenCacheCommunicationsDao extends BaseCommunicationsDao<AuthTokenCacheRecord> {
    private static final String COLLECTION_NAME = "AuthTokenCache";

    @Inject
    private HttpClientFactory httpClientFactory;

    public AuthTokenCacheCommunicationsDao() {
        super(AuthTokenCacheRecord.class, COLLECTION_NAME);
    }

    public AuthTokenCacheRecord saveCurrentAuthToken(AuthTokenCacheRecord currentAuthToken) {
        AuthTokenCacheRecord cat = getAuthTokenByDmlssHostDodaac(currentAuthToken.dmlssHost.dodaac);

        if (cat == null) {
            return insert(currentAuthToken);
        } else {
            currentAuthToken.setId(cat.getId());
            return update(currentAuthToken);
        }
    }

    public AuthTokenCacheRecord getAuthTokenByDmlssHostDodaac(String dmlssHostDodaac) {
        Query<AuthTokenCacheRecord> query = getQuery();

        query.field("dmlssHost.dodaac").equal(dmlssHostDodaac);
        query.criteria("serverPkiDn").equal(httpClientFactory.getDmlssFormatDistinguishedName());

        return query.get();
    }

    public AuthTokenCacheRecord getAuthTokenByDmlssHostId(String dmlssHostId) {
        Query<AuthTokenCacheRecord> query = getQuery();

        query.field("dmlssHost.id").equal(dmlssHostId);

        return query.get();
    }

}