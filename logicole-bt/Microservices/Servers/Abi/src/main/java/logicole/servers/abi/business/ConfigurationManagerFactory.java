package logicole.servers.abi.business;

import logicole.common.servers.business.BaseConfigurationManagerFactory;
import logicole.servers.abi.dao.ConfigurationDao;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

@ApplicationScoped
public class ConfigurationManagerFactory extends BaseConfigurationManagerFactory {

    @Inject
    private ConfigurationDao configurationDao;

    @Override
    public ABiConfigurationDataManager buildConfigurationManager() {
        return new ABiConfigurationDataManager(configurationDao);
    }
}
