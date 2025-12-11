package logicole.servers.communications.dao;

import logicole.common.datamodels.communications.webserviceclient.WebServiceClientConfig;
import logicole.common.servers.persistence.query.Query;

import javax.enterprise.context.Dependent;

@Dependent
public class WebServiceClientConfigDao extends BaseCommunicationsDao<WebServiceClientConfig> {
    private static final String COLLECTION_NAME = "WebServiceClientConfig";
    private static final String CLIENT_NAME = "clientName";
    private static final String PRICE_LOOKUP_CONFIG = "PriceLookup";

    public WebServiceClientConfigDao() {
        super(WebServiceClientConfig.class, COLLECTION_NAME);
    }

    public WebServiceClientConfig getPriceLookupConfig() {
        Query<WebServiceClientConfig> query = getQuery();

        query.and(
                query.criteria(CLIENT_NAME).equal(PRICE_LOOKUP_CONFIG)
        );

        return query.get();
    }
}
