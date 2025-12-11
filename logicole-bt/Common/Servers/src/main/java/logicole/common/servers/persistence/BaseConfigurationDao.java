package logicole.common.servers.persistence;

import logicole.common.datamodels.Configuration;
import logicole.common.servers.persistence.query.Query;

import javax.enterprise.context.Dependent;

@Dependent
public class BaseConfigurationDao extends BaseMongoDao<Configuration> {

    private static final String COLLECTION_NAME = "Configuration";
    private static final boolean ALLOW_DELETE = true;

    public String getDatabaseName() {
        return this.databaseName;
    }


    public BaseConfigurationDao(String database) {
        super(Configuration.class, database, COLLECTION_NAME, ALLOW_DELETE);
    }

    public Configuration findByName(String name) {
        Query<Configuration> query = getQuery();
        query.field("name").equal(name);

        return query.get();
    }


}
