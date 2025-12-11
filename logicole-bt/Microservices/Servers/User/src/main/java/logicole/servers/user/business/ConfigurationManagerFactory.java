package logicole.servers.user.business;

import logicole.common.servers.business.BaseConfigurationManagerFactory;
import logicole.servers.user.dao.ConfigurationDao;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.ws.rs.Produces;

@ApplicationScoped
@Produces
public class ConfigurationManagerFactory extends BaseConfigurationManagerFactory {

    @Inject
    private ConfigurationDao configurationDao;

    @Override
    public UserConfigurationManager buildConfigurationManager() {
        return new UserConfigurationManager(configurationDao);
    }
}
