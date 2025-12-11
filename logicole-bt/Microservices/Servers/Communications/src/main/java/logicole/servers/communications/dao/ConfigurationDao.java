package logicole.servers.communications.dao;

import logicole.common.datamodels.general.Configuration;
import logicole.common.servers.persistence.query.Query;

import javax.enterprise.context.Dependent;

@Dependent
public class ConfigurationDao extends BaseCommunicationsDao<Configuration> {
    private static final String COLLECTION_NAME = "Configuration";
    private static final String PROPERTY = "property";

    public ConfigurationDao() {
        super(Configuration.class, COLLECTION_NAME);
    }

    public Configuration getPlwsCallingApplicationName() {
        Query<Configuration> query = this.getQuery();
        query.field(PROPERTY).equal("plws.callingApplicationName");
        return query.get();
    }

    public Configuration getPlwsOrderingCustomerQualifier() {
        Query<Configuration> query = this.getQuery();
        query.field(PROPERTY).equal("plws.orderingCustomerQualifier");
        return query.get();
    }

    public Configuration getPlwsMaximumItems() {
        Query<Configuration> query = this.getQuery();
        query.field(PROPERTY).equal("plws.maximumItems");
        return query.get();
    }
}
