package logicole.servers.realproperty.dao;

import logicole.common.datamodels.general.Configuration;
import logicole.common.servers.persistence.query.Query;

import javax.enterprise.context.Dependent;

@Dependent
public class ConfigurationDao extends BaseRealPropertyDao<Configuration> {
    private static final String COLLECTION_NAME = "Configuration";

    public ConfigurationDao() {
        super(Configuration.class, COLLECTION_NAME);
    }

    public Configuration getConfigProperty(String propertyName ) {
        Query<Configuration> query = this.getQuery();
        query.field("property").equal(propertyName);
        logicole.common.datamodels.general.Configuration configuration = query.get();
        return configuration;
    }

}
