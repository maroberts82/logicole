package logicole.servers.organization.dao;

import logicole.common.datamodels.organization.Provider;
import logicole.common.datamodels.ref.ReferenceObject;
import logicole.common.servers.persistence.query.Query;

import javax.enterprise.context.Dependent;
import java.util.List;

@Dependent
public class ProviderDao extends BaseOrganizationDao<Provider> {

    private static final String PROVIDER_TYPE = "type";
    private static final String COLLECTION_NAME = "Provider";

    public ProviderDao() {
        super(Provider.class, COLLECTION_NAME, ReferenceObject.class);
    }

    public List<Provider> getFinancialServiceProviders() {
        Query<Provider> query = getQuery();
        query.field(PROVIDER_TYPE).equal("financialSystemConfigProvider");
        return query.asList();
    }

    public boolean hasProviderTypeBeenUsed(String providerType) {
        Query<Provider> query = getQuery();
        query.field(PROVIDER_TYPE).equal(providerType);
        return query.count() > 0;
    }
    public List<Provider> getProvidersByType(String providerType) {
        Query<Provider> query = getQuery();
        query.field(PROVIDER_TYPE).equal(providerType);
        return query.asList();
    }


}
