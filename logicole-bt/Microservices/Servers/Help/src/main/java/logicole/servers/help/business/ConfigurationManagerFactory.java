package logicole.servers.help.business;

import logicole.common.servers.business.BaseConfigurationManagerFactory;
import logicole.servers.help.dao.ConfigurationDao;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.ws.rs.Produces;

@ApplicationScoped
@Produces
public class ConfigurationManagerFactory extends BaseConfigurationManagerFactory {

    @Inject
    private ConfigurationDao configurationDao;

    @Override
    public HelpConfigurationManager buildConfigurationManager() {
        return new HelpConfigurationManager(configurationDao);
    }
}
