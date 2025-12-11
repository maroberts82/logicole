package logicole.servers.workorder.dao;

import logicole.common.datamodels.general.Configuration;
import logicole.common.servers.persistence.query.Query;

import javax.enterprise.context.Dependent;

@Dependent
public class ConfigurationDao extends BaseWorkOrderDao<Configuration> {
    private static final String COLLECTION_NAME = "Configuration";
    private static final boolean ALLOW_DELETE = false;

    public ConfigurationDao() {
        super(Configuration.class, COLLECTION_NAME, ALLOW_DELETE);
    }

    public Configuration getConfigProperty(String propertyName) {
        Query<Configuration> query = this.getQuery();
        query.field("property").equal(propertyName);
        return query.get();
    }
}
