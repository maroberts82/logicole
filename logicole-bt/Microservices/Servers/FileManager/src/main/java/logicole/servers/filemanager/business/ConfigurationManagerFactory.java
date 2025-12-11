package logicole.servers.filemanager.business;

import logicole.common.servers.business.BaseConfigurationManagerFactory;
import logicole.servers.filemanager.dao.ConfigurationDao;

import javax.enterprise.context.ApplicationScoped;
import javax.enterprise.inject.Produces;
import javax.inject.Inject;

@ApplicationScoped
public class ConfigurationManagerFactory extends BaseConfigurationManagerFactory {

    @Inject
    private ConfigurationDao configurationDao;

    @Produces
    public FileConfigurationManager buildConfigurationManager() {
        return new FileConfigurationManager(configurationDao);
    }
}
