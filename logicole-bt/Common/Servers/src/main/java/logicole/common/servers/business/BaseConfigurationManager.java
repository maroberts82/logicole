package logicole.common.servers.business;

import logicole.common.datamodels.Configuration;
import logicole.common.servers.persistence.BaseConfigurationDao;

import java.util.List;


public abstract class BaseConfigurationManager<D extends BaseConfigurationDao> {

    private D dao;

    public BaseConfigurationManager(D dao) {
        this.dao = dao;
    }

    public String getValue(String name, String defaultValue){
        String value = defaultValue;
        Configuration configuration = dao.findByName(name);
        if (configuration != null) {
            value = configuration.value;
        }
        return value;
    }

    public String getValue(String name) {
        return getValue(name, null);
    }

    public Configuration addUpdateConfiguration(Configuration configuration) {
        Configuration persistedConfiguration;
        if (configuration.getId() != null) {
            persistedConfiguration = dao.findById(configuration.getId());
            persistedConfiguration.name = configuration.name;
            persistedConfiguration.value = configuration.value;
            persistedConfiguration = dao.update(persistedConfiguration);
        } else {
            Configuration newConfiguration = new Configuration();
            newConfiguration.name = configuration.name;
            newConfiguration.value = configuration.value;
            newConfiguration.owner = getOwnerFromDatabaseName();
            persistedConfiguration= dao.insert(newConfiguration);
        }
        return persistedConfiguration;
    }

    public List<Configuration> getAllConfigurations() {
        return dao.findAll();
    }

    public Configuration getConfiguration(String id) {
        return dao.findById(id);
    }

    public Configuration getConfigurationByName(String name) {
        return dao.findByName(name);
    }

    private String getOwnerFromDatabaseName() {
        return dao.getDatabaseName();
    }

}
