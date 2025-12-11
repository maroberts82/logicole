package logicole.servers.abi.dao;

import logicole.common.datamodels.Configuration;
import logicole.common.servers.persistence.BaseConfigurationDao;
import logicole.common.servers.persistence.query.Query;

import javax.enterprise.context.Dependent;

@Dependent
public class ConfigurationDao extends BaseConfigurationDao {

    private static final String DATABASE_NAME = "enterpriseCatalog";

    public ConfigurationDao() {
        super(DATABASE_NAME);
    }

    public String getValue(String name) {
        Query<Configuration> query = getQuery();
        query.field("name").equalIgnoreCase(name);
        return query.findFirst().value;
    }
}
