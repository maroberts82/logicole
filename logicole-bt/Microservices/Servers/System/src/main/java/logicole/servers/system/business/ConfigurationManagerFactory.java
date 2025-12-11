package logicole.servers.system.business;

import logicole.common.servers.business.BaseConfigurationManagerFactory;
import logicole.servers.system.dao.ConfigurationDao;

import javax.enterprise.context.ApplicationScoped;
import javax.enterprise.inject.Produces;
import javax.inject.Inject;

@ApplicationScoped
public class ConfigurationManagerFactory extends BaseConfigurationManagerFactory {

    @Inject
    private ConfigurationDao configurationDao;

    @Produces
    public SystemConfigurationManager buildConfigurationManager() {
        return new SystemConfigurationManager(configurationDao);
    }
}
