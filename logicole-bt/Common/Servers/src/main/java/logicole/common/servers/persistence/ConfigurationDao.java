package logicole.common.servers.persistence;

import logicole.common.datamodels.general.Configuration;
import logicole.common.servers.persistence.query.Query;

import javax.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class ConfigurationDao extends BaseMongoDao<Configuration> {

    public ConfigurationDao() {
        this.setClassType(Configuration.class);
        this.collectionName = "Configuration";
        this.setAllowDelete(false);
    }

    public void setDatabaseInfo(String databaseName) {
        this.databaseName = databaseName;
        this.initializeDatabase();
    }

    public Configuration getConfigurationByName(String property) {
        Query<Configuration> query = getQuery();
        query.field("property").equal(property);
        return query.get();
    }
}
