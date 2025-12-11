package logicole.servers.organization.business;

import logicole.common.servers.business.BaseConfigurationManagerFactory;
import logicole.servers.organization.dao.ConfigurationDao;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.ws.rs.Produces;

@ApplicationScoped
@Produces
public class ConfigurationManagerFactory extends BaseConfigurationManagerFactory {
    @Inject
    private ConfigurationDao configurationDao;

    @Override
    public OrganizationConfigurationManager buildConfigurationManager() {
        return new OrganizationConfigurationManager(configurationDao);
    }
}
