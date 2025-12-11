package logicole.servers.dmlss.dao;

import logicole.common.datamodels.general.Configuration;
import logicole.common.servers.persistence.query.Query;

import javax.enterprise.context.Dependent;
import java.util.List;

@Dependent
public class ConfigurationDao extends BaseDmlssDao<Configuration> {
    private static final String COLLECTION_NAME = "Configuration";

    public ConfigurationDao() {
        super(Configuration.class, COLLECTION_NAME);
    }

    public Configuration getConfigProperty(String propertyName ) {
        Query<Configuration> query = this.getQuery();
        query.field("property").equal(propertyName);
        Configuration configuration = query.get();
        return configuration;
    }

    public void setConfigProperty(String propertyName, Object propertyValue){
        Configuration configProperty = getConfigProperty(propertyName);
        if (configProperty == null){
            configProperty = new Configuration(propertyName, propertyValue);
        }else{
            configProperty.value = propertyValue.toString();
        }
        save(configProperty);
    }

    public List<Configuration> getConfigPropertiesByType(String propertyTypeContains) {
        Query<Configuration> query = this.getQuery();
        query.field("property").contains(propertyTypeContains);

        return query.asList();
    }
}
